package com.gkchampion.class1;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static class Question {
        final String topic, question, explanation;
        final String[] options;
        final int answer;
        Question(String topic, String question, String[] options, int answer, String explanation) {
            this.topic = topic;
            this.question = question;
            this.options = options;
            this.answer = answer;
            this.explanation = explanation;
        }
    }

    private final List<Question> allQuestions = new ArrayList<>();
    private List<Question> runQuestions = new ArrayList<>();
    private final List<Question> wrongQuestions = new ArrayList<>();

    private int index = 0, score = 0, selected = -1;
    private boolean answered = false, reviewMode = false;

    private LinearLayout root, content, optionsBox;
    private TextView feedback, progressLabel;
    private TextView[] optionCards = new TextView[4];
    private Button nextButton;

    private final int ink = Color.rgb(39, 48, 82);
    private final int purple = Color.rgb(112, 86, 230);
    private final int pink = Color.rgb(255, 126, 164);
    private final int sky = Color.rgb(91, 174, 242);
    private final int page = Color.rgb(248, 247, 255);
    private final int card = Color.WHITE;
    private final int green = Color.rgb(31, 145, 91);
    private final int red = Color.rgb(207, 65, 75);
    private final int muted = Color.rgb(111, 116, 139);

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(95, 76, 205));
        getWindow().setNavigationBarColor(Color.rgb(95, 76, 205));
        loadQuestions();
        runQuestions = new ArrayList<>(allQuestions);
        showHome();
    }

    private void loadQuestions() {
        add("Festivals of India","Which festival is known as the Festival of Lights?",new String[]{"Holi","Diwali","Eid","Christmas"},1,"Diwali is called the Festival of Lights.");
        add("Festivals of India","Which festival is celebrated by flying colourful kites?",new String[]{"Baisakhi","Pongal","Makar Sankranti","Onam"},2,"Makar Sankranti is popularly celebrated with kite flying in many parts of India.");
        add("Festivals of India","Which festival is known as the Festival of Colours?",new String[]{"Holi","Diwali","Dussehra","Christmas"},0,"Holi is the Festival of Colours.");
        add("Festivals of India","Onam is mainly celebrated in which state?",new String[]{"Punjab","Kerala","Gujarat","Rajasthan"},1,"Onam is a major festival of Kerala.");
        add("Festivals of India","Which festival celebrates the birth of Lord Krishna?",new String[]{"Ganesh Chaturthi","Janmashtami","Raksha Bandhan","Baisakhi"},1,"Janmashtami celebrates the birth of Lord Krishna.");
        add("Festivals of India","Which festival is celebrated after the month of Ramadan?",new String[]{"Eid-ul-Fitr","Christmas","Diwali","Pongal"},0,"Eid-ul-Fitr marks the end of Ramadan.");
        add("Festivals of India","Which festival celebrates the victory of good over evil?",new String[]{"Dussehra","Onam","Baisakhi","Pongal"},0,"Dussehra celebrates the victory of good over evil.");
        add("Festivals of India","Christmas is celebrated on which date?",new String[]{"1 January","15 August","25 December","26 January"},2,"Christmas is celebrated on 25 December.");
        add("Festivals of India","Which harvest festival is widely celebrated in Tamil Nadu?",new String[]{"Pongal","Holi","Eid","Diwali"},0,"Pongal is a harvest festival celebrated in Tamil Nadu.");
        add("Festivals of India","Raksha Bandhan celebrates the bond between whom?",new String[]{"Friends","Brother and sister","Teacher and student","Parents and children"},1,"Raksha Bandhan celebrates the bond between brothers and sisters.");

        add("My Body","How many sense organs do we have?",new String[]{"Three","Four","Five","Six"},2,"The five sense organs are eyes, ears, nose, tongue and skin.");
        add("My Body","Which organ pumps blood in our body?",new String[]{"Brain","Heart","Lungs","Stomach"},1,"The heart pumps blood around the body.");
        add("My Body","Which part of our body helps us to smell?",new String[]{"Eyes","Ears","Nose","Tongue"},2,"We smell with our nose.");
        add("My Body","How many bones does an adult human usually have?",new String[]{"106","206","306","406"},1,"An adult human usually has 206 bones.");
        add("My Body","Which organs help us to breathe?",new String[]{"Lungs","Heart","Kidneys","Stomach"},0,"We breathe with the help of our lungs.");
        add("My Body","Which part of the body helps us to think?",new String[]{"Brain","Hands","Legs","Teeth"},0,"The brain helps us think, learn and remember.");
        add("My Body","Which organ helps us to taste food?",new String[]{"Nose","Tongue","Ears","Eyes"},1,"We taste food with our tongue.");
        add("My Body","How many fingers do we have on both hands, including thumbs?",new String[]{"Eight","Ten","Twelve","Twenty"},1,"We have ten digits on our two hands.");
        add("My Body","Which part protects our brain?",new String[]{"Ribs","Skull","Backbone","Kneecap"},1,"The skull is the bone structure that protects the brain.");
        add("My Body","Which organ helps to digest food?",new String[]{"Stomach","Heart","Lungs","Brain"},0,"The stomach helps break down food during digestion.");

        add("Animal Baby Names","What is a baby dog called?",new String[]{"Kitten","Puppy","Calf","Cub"},1,"A baby dog is called a puppy.");
        add("Animal Baby Names","What is a baby cat called?",new String[]{"Kitten","Puppy","Foal","Chick"},0,"A baby cat is called a kitten.");
        add("Animal Baby Names","What is a baby cow called?",new String[]{"Cub","Calf","Lamb","Kid"},1,"A baby cow is called a calf.");
        add("Animal Baby Names","What is a baby lion called?",new String[]{"Cub","Puppy","Calf","Foal"},0,"A baby lion is called a cub.");
        add("Animal Baby Names","What is a baby horse called?",new String[]{"Chick","Foal","Lamb","Kid"},1,"A baby horse is called a foal.");
        add("Animal Baby Names","What is a baby sheep called?",new String[]{"Calf","Lamb","Cub","Kitten"},1,"A baby sheep is called a lamb.");
        add("Animal Baby Names","What is a baby goat called?",new String[]{"Kid","Foal","Chick","Puppy"},0,"A baby goat is called a kid.");
        add("Animal Baby Names","What is a baby duck called?",new String[]{"Chick","Duckling","Calf","Cub"},1,"A baby duck is called a duckling.");
        add("Animal Baby Names","What is a baby elephant called?",new String[]{"Calf","Puppy","Lamb","Kitten"},0,"A baby elephant is called a calf.");
        add("Animal Baby Names","What is the larva of a butterfly called?",new String[]{"Caterpillar","Tadpole","Duckling","Foal"},0,"A butterfly's larva is called a caterpillar.");
    }

    private void add(String t, String q, String[] o, int a, String e) {
        allQuestions.add(new Question(t, q, o, a, e));
    }

    private void base() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(page);

        TextView brand = label("🌈  GK CHAMPION", 19, ink, true);
        brand.setGravity(Gravity.CENTER);
        brand.setPadding(0, dp(17), 0, dp(14));
        root.addView(brand, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(8), dp(18), dp(28));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    private void showHome() {
        base();
        addHero("Hello, Twinkle! 👋", "Ready to become a GK superstar?");
        addCard("⭐  Twinkle Saryu Dalal", "Class 1  •  GK Quiz Practice", 0xFFFFF0F5);
        addCard("📚  30 fun questions", "Festivals of India  •  My Body  •  Animal Baby Names", 0xFFF0F4FF);
        addCard("🎯  Learn as you play", "Tap an answer to see instantly whether it is right. Then move to the next question!", 0xFFF0FFF7);
        addGap(content, 8);
        Button start = bigButton("🚀  START ALL 30 QUESTIONS", purple);
        content.addView(start, match());
        start.setOnClickListener(v -> startAll());
        addGap(content, 10);
        Button topics = bigButton("📖  PRACTISE A TOPIC", sky);
        content.addView(topics, match());
        topics.setOnClickListener(v -> showTopics());
        addText("You can do it, Twinkle! 🌟", 15, muted, true, Gravity.CENTER);
    }

    private void showTopics() {
        base();
        addHero("Pick your adventure! 🎈", "Choose what you want to practise.");
        topicCard("🪔  Festivals of India", "10 colourful festival questions", "Festivals of India", 0xFFFFF3E8);
        topicCard("💖  My Body", "10 questions about our amazing body", "My Body", 0xFFFFEFF5);
        topicCard("🐣  Animal Baby Names", "10 adorable animal family questions", "Animal Baby Names", 0xFFEFFFF7);
        Button all = bigButton("🌟  ALL 30 QUESTIONS", purple);
        content.addView(all, match());
        all.setOnClickListener(v -> startAll());
        addGap(content, 8);
        Button home = bigButton("HOME", ink);
        content.addView(home, match());
        home.setOnClickListener(v -> showHome());
    }

    private void topicCard(String title, String desc, String topic, int color) {
        LinearLayout box = cardBox(color);
        TextView t = label(title, 19, ink, true);
        TextView d = label(desc, 14, muted, false);
        box.addView(t);
        addGap(box, 5);
        box.addView(d);
        content.addView(box, match());
        addGap(content, 12);
        box.setOnClickListener(v -> {
            List<Question> chosen = new ArrayList<>();
            for (Question q : allQuestions) if (q.topic.equals(topic)) chosen.add(q);
            startRun(chosen, false);
        });
    }

    private void startAll() {
        startRun(new ArrayList<>(allQuestions), false);
    }

    private void startRun(List<Question> list, boolean review) {
        runQuestions = list;
        index = 0;
        score = 0;
        selected = -1;
        answered = false;
        reviewMode = review;
        wrongQuestions.clear();
        showQuestion();
    }

    private void showQuestion() {
        if (index >= runQuestions.size()) {
            showResult();
            return;
        }

        // Reset state for EVERY new question. This prevents the previous answer
        // from locking the next question.
        selected = -1;
        answered = false;

        Question q = runQuestions.get(index);
        base();

        LinearLayout topCard = cardBox(0xFFEFEAFF);
        progressLabel = label("QUESTION " + (index + 1) + " OF " + runQuestions.size(), 13, purple, true);
        topCard.addView(progressLabel);
        addGap(topCard, 8);

        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(runQuestions.size());
        bar.setProgress(index + 1);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(purple));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFDCD6FA));
        topCard.addView(bar, new LinearLayout.LayoutParams(-1, dp(9)));
        content.addView(topCard, match());
        addGap(content, 12);

        addCard("📚  " + q.topic, "Twinkle, think carefully and tap one answer!", 0xFFFFFFFF);
        LinearLayout questionCard = cardBox(0xFFFFFFFF);
        TextView qText = label(q.question, 21, ink, true);
        qText.setLineSpacing(dp(3), 1.0f);
        questionCard.addView(qText);
        content.addView(questionCard, match());
        addGap(content, 14);

        addText("CHOOSE ONE ANSWER", 13, muted, true, Gravity.LEFT);
        optionsBox = new LinearLayout(this);
        optionsBox.setOrientation(LinearLayout.VERTICAL);
        content.addView(optionsBox, match());

        for (int i = 0; i < 4; i++) {
            final int choice = i;
            TextView option = label((char)('A' + i) + "     " + q.options[i], 17, ink, true);
            option.setGravity(Gravity.CENTER_VERTICAL);
            option.setMinHeight(dp(60));
            option.setPadding(dp(17), dp(14), dp(14), dp(14));
            option.setBackground(round(0xFFFFFFFF, 18, 0xFFE3E5F2, 2));
            option.setElevation(dp(2));
            optionCards[i] = option;
            optionsBox.addView(option, match());
            addGap(optionsBox, 10);
            option.setOnClickListener(v -> chooseAnswer(choice));
        }

        feedback = label("", 16, ink, true);
        feedback.setPadding(dp(16), dp(14), dp(16), dp(14));
        feedback.setVisibility(View.GONE);
        feedback.setBackground(round(0xFFFFFFFF, 16, 0xFFE4E6EF, 1));
        content.addView(feedback, match());
        addGap(content, 12);

        nextButton = bigButton("CHECK ANSWER", purple);
        content.addView(nextButton, match());
        nextButton.setOnClickListener(v -> {
            if (!answered) {
                if (selected == -1) {
                    feedback.setVisibility(View.VISIBLE);
                    feedback.setText("👆 First tap the answer you think is right!");
                    feedback.setTextColor(ink);
                } else {
                    revealAnswer();
                }
            } else {
                index++;
                showQuestion();
            }
        });
    }

    private void chooseAnswer(int choice) {
        if (answered) return;
        selected = choice;
        for (int i = 0; i < 4; i++) {
            if (i == choice) {
                optionCards[i].setBackground(round(0xFFECE8FF, 18, purple, 3));
                optionCards[i].setTextColor(purple);
            } else {
                optionCards[i].setBackground(round(0xFFFFFFFF, 18, 0xFFE3E5F2, 2));
                optionCards[i].setTextColor(ink);
            }
        }
        feedback.setVisibility(View.VISIBLE);
        feedback.setText("👍 You chose " + (char)('A' + choice) + ". Tap CHECK ANSWER!");
        feedback.setTextColor(purple);
    }

    private void revealAnswer() {
        if (answered || selected < 0) return;
        answered = true;
        Question q = runQuestions.get(index);
        boolean correct = selected == q.answer;

        if (correct) {
            score++;
            optionCards[selected].setBackground(round(0xFFE3F8EB, 18, green, 3));
            optionCards[selected].setTextColor(green);
            feedback.setText("🎉 HURRAY! THAT IS CORRECT!\n\n" + q.explanation);
            feedback.setTextColor(green);
        } else {
            wrongQuestions.add(q);
            optionCards[selected].setBackground(round(0xFFFFE9E9, 18, red, 3));
            optionCards[selected].setTextColor(red);
            optionCards[q.answer].setBackground(round(0xFFE3F8EB, 18, green, 3));
            optionCards[q.answer].setTextColor(green);
            feedback.setText("💛 GOOD TRY! LET'S LEARN!\nCorrect answer: " +
                    (char)('A' + q.answer) + ". " + q.options[q.answer] +
                    "\n\n" + q.explanation);
            feedback.setTextColor(ink);
        }

        for (TextView option : optionCards) option.setClickable(false);
        nextButton.setText(index == runQuestions.size() - 1 ? "🏆  SEE MY SCORE" : "➡️  NEXT QUESTION");
        nextButton.setBackground(round(pink, 18, pink, 1));
    }

    private void showResult() {
        base();
        addHero("You did it, Twinkle! 🏆", "Every question makes you smarter!");
        LinearLayout scoreCard = cardBox(0xFFEFEAFF);
        TextView scoreTitle = label("YOUR SCORE", 15, purple, true);
        scoreTitle.setGravity(Gravity.CENTER);
        scoreCard.addView(scoreTitle);
        TextView scoreValue = label(score + " / " + runQuestions.size(), 42, ink, true);
        scoreValue.setGravity(Gravity.CENTER);
        scoreCard.addView(scoreValue);
        TextView name = label("Twinkle Saryu Dalal", 17, ink, true);
        name.setGravity(Gravity.CENTER);
        scoreCard.addView(name);
        content.addView(scoreCard, match());
        addGap(content, 14);

        String remark = score == runQuestions.size()
                ? "🌟 SUPERSTAR! A perfect score!"
                : score >= runQuestions.size() * 0.7
                ? "🎉 Wonderful work! Keep shining!"
                : "💪 Great effort! Practise once more!";
        addCard("💌  " + remark, "You answered " + score + " correctly out of " + runQuestions.size() + ".", 0xFFFFF3E8);

        if (!wrongQuestions.isEmpty()) {
            Button retry = bigButton("💡  PRACTISE " + wrongQuestions.size() + " MISSED QUESTIONS", sky);
            content.addView(retry, match());
            retry.setOnClickListener(v -> startRun(new ArrayList<>(wrongQuestions), true));
            addGap(content, 10);
        } else {
            addCard("🥇  Amazing!", "You got every answer right. Keep it up!", 0xFFEFFFF7);
        }

        Button again = bigButton("🔁  PLAY ALL QUESTIONS AGAIN", purple);
        content.addView(again, match());
        again.setOnClickListener(v -> startAll());
        addGap(content, 9);
        Button home = bigButton("🏠  HOME", ink);
        content.addView(home, match());
        home.setOnClickListener(v -> showHome());
    }

    private void addHero(String title, String subtitle) {
        LinearLayout hero = cardBox(0xFFEFEAFF);
        TextView t = label(title, 27, ink, true);
        TextView s = label(subtitle, 15, muted, false);
        hero.addView(t);
        addGap(hero, 7);
        hero.addView(s);
        content.addView(hero, match());
        addGap(content, 14);
    }

    private void addCard(String title, String desc, int color) {
        LinearLayout box = cardBox(color);
        box.addView(label(title, 17, ink, true));
        addGap(box, 5);
        box.addView(label(desc, 14, muted, false));
        content.addView(box, match());
        addGap(content, 12);
    }

    private LinearLayout cardBox(int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(17), dp(16), dp(17), dp(16));
        box.setBackground(round(color, 20, 0xFFE9E7F2, 1));
        box.setElevation(dp(3));
        return box;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void addText(String value, int size, int color, boolean bold, int gravity) {
        TextView t = label(value, size, color, bold);
        t.setGravity(gravity);
        t.setPadding(0, dp(5), 0, dp(9));
        content.addView(t, match());
    }

    private Button bigButton(String value, int color) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setTextColor(Color.WHITE);
        b.setPadding(dp(12), dp(8), dp(12), dp(8));
        b.setBackground(round(color, 18, color, 1));
        b.setElevation(dp(2));
        return b;
    }

    private GradientDrawable round(int fill, int radius, int stroke, int strokeWidth) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(strokeWidth), stroke);
        return d;
    }

    private void addGap(LinearLayout parent, int height) {
        View gap = new View(this);
        parent.addView(gap, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
