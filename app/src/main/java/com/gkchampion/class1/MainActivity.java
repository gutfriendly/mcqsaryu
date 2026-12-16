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
import java.util.Collections;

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

        // Additional Festivals of India questions (40 total in this topic)
        add("Festivals of India","Which festival is famous for decorating homes with lamps?",new String[]{"Diwali","Holi","Bihu","Eid"},0,"People light diyas and decorate homes during Diwali.");
        add("Festivals of India","Which festival is celebrated with bonfires in many parts of North India?",new String[]{"Lohri","Onam","Easter","Pongal"},0,"Lohri is celebrated with bonfires, songs and dance.");
        add("Festivals of India","Which festival is associated with Lord Ganesha?",new String[]{"Ganesh Chaturthi","Janmashtami","Baisakhi","Eid"},0,"Ganesh Chaturthi celebrates the birth of Lord Ganesha.");
        add("Festivals of India","Which festival is celebrated with a big boat race in Kerala?",new String[]{"Onam","Diwali","Holi","Lohri"},0,"Boat races are a popular part of Onam celebrations in Kerala.");
        add("Festivals of India","Which festival marks the harvest season in Punjab?",new String[]{"Baisakhi","Pongal","Onam","Eid"},0,"Baisakhi is a harvest festival celebrated in Punjab.");
        add("Festivals of India","Which festival is celebrated by the Parsi community as their New Year?",new String[]{"Navroz","Holi","Dussehra","Pongal"},0,"Navroz is celebrated as the Parsi New Year.");
        add("Festivals of India","Which festival is celebrated with colours and water?",new String[]{"Holi","Christmas","Eid","Lohri"},0,"People play with colours and water during Holi.");
        add("Festivals of India","Which festival celebrates the birth of Jesus Christ?",new String[]{"Christmas","Diwali","Onam","Baisakhi"},0,"Christmas celebrates the birth of Jesus Christ.");
        add("Festivals of India","Which festival is celebrated with a decorated Christmas tree?",new String[]{"Christmas","Pongal","Holi","Bihu"},0,"Many families decorate a Christmas tree during Christmas.");
        add("Festivals of India","Which festival is known for worshipping the Sun God in Bihar?",new String[]{"Chhath Puja","Lohri","Onam","Eid"},0,"Chhath Puja is dedicated to the Sun God.");
        add("Festivals of India","Which festival is celebrated in Assam with traditional Bihu dance?",new String[]{"Bihu","Pongal","Diwali","Navroz"},0,"Bihu is an important festival of Assam.");
        add("Festivals of India","Which festival is celebrated by offering prayers after a month of fasting?",new String[]{"Eid-ul-Fitr","Christmas","Holi","Onam"},0,"Eid-ul-Fitr follows the month of Ramadan.");
        add("Festivals of India","Which festival is famous for Durga Puja pandals?",new String[]{"Durga Puja","Lohri","Pongal","Baisakhi"},0,"Durga Puja is celebrated with beautifully decorated pandals.");
        add("Festivals of India","Which festival celebrates the bond of love between brothers and sisters?",new String[]{"Raksha Bandhan","Holi","Pongal","Bihu"},0,"Raksha Bandhan celebrates the sibling bond.");
        add("Festivals of India","Which festival is celebrated with sugarcane and sweet rice in Tamil Nadu?",new String[]{"Pongal","Onam","Lohri","Eid"},0,"Pongal is celebrated with a special sweet rice dish.");
        add("Festivals of India","Which festival is associated with the story of Lord Rama returning to Ayodhya?",new String[]{"Diwali","Baisakhi","Bihu","Easter"},0,"Diwali is linked with Lord Rama's return to Ayodhya.");
        add("Festivals of India","Which festival is celebrated by decorating a small hill of cow dung in some regions?",new String[]{"Govardhan Puja","Christmas","Eid","Lohri"},0,"Govardhan Puja is celebrated on the day after Diwali in many places.");
        add("Festivals of India","Which festival is celebrated in spring with yellow clothes in Punjab?",new String[]{"Basant Panchami","Onam","Christmas","Eid"},0,"Basant Panchami welcomes spring and is associated with yellow.");
        add("Festivals of India","Which festival is also called the festival of harvest in Kerala?",new String[]{"Onam","Holi","Diwali","Lohri"},0,"Onam is a harvest festival of Kerala.");
        add("Festivals of India","Which festival includes the worship of Goddess Saraswati?",new String[]{"Basant Panchami","Eid","Christmas","Lohri"},0,"Goddess Saraswati is worshipped on Basant Panchami.");
        add("Festivals of India","Which festival is celebrated with a nine-night dance called Garba?",new String[]{"Navratri","Pongal","Eid","Christmas"},0,"Garba is a popular dance during Navratri in Gujarat.");
        add("Festivals of India","Which festival celebrates the victory of Goddess Durga over Mahishasura?",new String[]{"Durga Puja","Lohri","Baisakhi","Pongal"},0,"Durga Puja celebrates Goddess Durga's victory over evil.");
        add("Festivals of India","Which festival is celebrated by decorating hands with mehndi before Eid?",new String[]{"Eid","Christmas","Bihu","Pongal"},0,"Many people apply mehndi as part of Eid celebrations.");
        add("Festivals of India","Which festival is celebrated with a special meal called sewaiyan in many homes?",new String[]{"Eid-ul-Fitr","Holi","Lohri","Onam"},0,"Sewaiyan is a popular sweet dish during Eid-ul-Fitr.");
        add("Festivals of India","Which festival is celebrated in Maharashtra with public Ganesh idols?",new String[]{"Ganesh Chaturthi","Baisakhi","Onam","Bihu"},0,"Ganesh Chaturthi is widely celebrated in Maharashtra.");
        add("Festivals of India","Which festival is celebrated with bonfires to mark the end of winter in North India?",new String[]{"Lohri","Easter","Onam","Navroz"},0,"Lohri is celebrated around the winter harvest season.");
        add("Festivals of India","Which festival is celebrated by Christians to remember the resurrection of Jesus?",new String[]{"Easter","Diwali","Holi","Pongal"},0,"Easter celebrates the resurrection of Jesus Christ.");
        add("Festivals of India","Which festival is known for the famous Mysuru procession?",new String[]{"Mysuru Dasara","Lohri","Eid","Bihu"},0,"Mysuru Dasara is known for its grand procession.");
        add("Festivals of India","Which festival is celebrated in Gujarat with kite flying on 14 January?",new String[]{"Uttarayan","Onam","Christmas","Eid"},0,"Uttarayan is Gujarat's popular kite-flying festival.");
        add("Festivals of India","Which festival is celebrated with a large community feast called langar at many gurdwaras?",new String[]{"Gurpurab","Holi","Pongal","Christmas"},0,"Gurpurab commemorates Sikh Gurus and includes community service and langar.");

        // Additional My Body questions (40 total in this topic)
        add("My Body","Which body part helps us hear sounds?",new String[]{"Ears","Eyes","Nose","Hands"},0,"We hear sounds with our ears.");
        add("My Body","Which body part helps us see?",new String[]{"Eyes","Ears","Feet","Tongue"},0,"Our eyes help us see the world.");
        add("My Body","Which body part helps us walk?",new String[]{"Legs","Ears","Teeth","Hair"},0,"We use our legs and feet to walk.");
        add("My Body","Which body part helps us chew food?",new String[]{"Teeth","Nose","Eyes","Elbows"},0,"Our teeth help us bite and chew food.");
        add("My Body","What covers and protects the outside of our body?",new String[]{"Skin","Bones","Blood","Hair"},0,"Skin covers and protects our body.");
        add("My Body","Which body part joins the head to the body?",new String[]{"Neck","Knee","Wrist","Ankle"},0,"The neck joins our head to our body.");
        add("My Body","Which body part bends in the middle of our arm?",new String[]{"Elbow","Ankle","Neck","Waist"},0,"The elbow helps our arm bend.");
        add("My Body","Which body part bends our leg?",new String[]{"Knee","Wrist","Shoulder","Finger"},0,"The knee helps our leg bend.");
        add("My Body","Which part of the body has fingerprints?",new String[]{"Fingers","Ears","Toes only","Hair"},0,"The tips of our fingers have unique fingerprints.");
        add("My Body","Which organ helps us breathe in and out?",new String[]{"Lungs","Stomach","Heart","Brain"},0,"The lungs help us breathe.");
        add("My Body","What protects our heart and lungs?",new String[]{"Rib cage","Skull","Kneecap","Fingers"},0,"The rib cage protects the heart and lungs.");
        add("My Body","Which body part helps us hold a pencil?",new String[]{"Fingers","Knees","Toes","Ears"},0,"We use our fingers and hands to hold a pencil.");
        add("My Body","Which part of the body helps us stand straight?",new String[]{"Backbone","Tongue","Nose","Teeth"},0,"The backbone helps support our body.");
        add("My Body","Which organ sends messages around the body?",new String[]{"Brain","Stomach","Liver","Skin"},0,"The brain controls the body and sends messages through nerves.");
        add("My Body","Which body part helps us talk?",new String[]{"Mouth","Knee","Elbow","Foot"},0,"We use our mouth and tongue to speak.");
        add("My Body","Which part of the body helps us chew and smile?",new String[]{"Mouth","Ankle","Shoulder","Back"},0,"Our mouth helps us eat, speak and smile.");
        add("My Body","What do we use to clap?",new String[]{"Hands","Feet","Ears","Eyes"},0,"We clap by bringing our hands together.");
        add("My Body","Which body part is at the end of each leg?",new String[]{"Foot","Hand","Elbow","Neck"},0,"A foot is at the end of each leg.");
        add("My Body","Which body part connects the hand to the arm?",new String[]{"Wrist","Ankle","Knee","Neck"},0,"The wrist connects the hand to the arm.");
        add("My Body","Which body part connects the foot to the leg?",new String[]{"Ankle","Wrist","Elbow","Shoulder"},0,"The ankle connects the foot to the leg.");
        add("My Body","Which organ helps clean the air we breathe?",new String[]{"Nose","Teeth","Knee","Fingers"},0,"The nose filters, warms and moistens the air we breathe.");
        add("My Body","Which body part has nails?",new String[]{"Fingers and toes","Ears only","Nose only","Elbows only"},0,"We have nails on our fingers and toes.");
        add("My Body","Which part of the body helps us balance while standing?",new String[]{"Inner ears","Teeth","Tongue","Hair"},0,"The inner ears help our body keep balance.");
        add("My Body","What carries blood around the body?",new String[]{"Blood vessels","Food pipe","Windpipe","Bones"},0,"Blood vessels carry blood throughout the body.");
        add("My Body","Which tube carries food from the mouth to the stomach?",new String[]{"Food pipe","Windpipe","Blood vessel","Nerve"},0,"The food pipe carries swallowed food to the stomach.");
        add("My Body","Which tube carries air towards the lungs?",new String[]{"Windpipe","Food pipe","Food tube","Blood vessel"},0,"The windpipe carries air towards the lungs.");
        add("My Body","Which part of the body helps us bend our arm?",new String[]{"Elbow joint","Ankle joint","Knee cap","Jaw"},0,"The elbow joint lets the arm bend.");
        add("My Body","Which body part helps us taste sweet or salty food?",new String[]{"Tongue","Ear","Skin","Hair"},0,"The tongue helps us taste different flavours.");
        add("My Body","What should we use to brush our teeth?",new String[]{"Toothbrush","Hairbrush","Comb","Towel"},0,"A toothbrush is used to clean our teeth.");
        add("My Body","How many legs does a healthy human usually have?",new String[]{"Two","One","Three","Four"},0,"A human usually has two legs.");

        // Additional Animal Baby Names questions (40 total in this topic)
        add("Animal Baby Names","What is a baby sheep called?",new String[]{"Lamb","Calf","Foal","Cub"},0,"A baby sheep is called a lamb.");
        add("Animal Baby Names","What is a baby pig called?",new String[]{"Piglet","Kitten","Chick","Kid"},0,"A baby pig is called a piglet.");
        add("Animal Baby Names","What is a baby deer called?",new String[]{"Fawn","Foal","Puppy","Calf"},0,"A baby deer is called a fawn.");
        add("Animal Baby Names","What is a baby kangaroo called?",new String[]{"Joey","Cub","Chick","Lamb"},0,"A baby kangaroo is called a joey.");
        add("Animal Baby Names","What is a baby rabbit called?",new String[]{"Kit","Calf","Foal","Duckling"},0,"A baby rabbit is called a kit or kitten.");
        add("Animal Baby Names","What is a baby chicken called?",new String[]{"Chick","Duckling","Cub","Kid"},0,"A baby chicken is called a chick.");
        add("Animal Baby Names","What is a baby goose called?",new String[]{"Gosling","Foal","Lamb","Puppy"},0,"A baby goose is called a gosling.");
        add("Animal Baby Names","What is a baby frog called?",new String[]{"Tadpole","Caterpillar","Calf","Fawn"},0,"A young frog is called a tadpole.");
        add("Animal Baby Names","What is a baby butterfly before it becomes a butterfly?",new String[]{"Caterpillar","Tadpole","Gosling","Joey"},0,"A butterfly begins life as a caterpillar.");
        add("Animal Baby Names","What is a baby bear called?",new String[]{"Cub","Calf","Foal","Chick"},0,"A baby bear is called a cub.");
        add("Animal Baby Names","What is a baby fox called?",new String[]{"Kit","Lamb","Duckling","Calf"},0,"A baby fox is called a kit or cub.");
        add("Animal Baby Names","What is a baby whale called?",new String[]{"Calf","Puppy","Foal","Chick"},0,"A baby whale is called a calf.");
        add("Animal Baby Names","What is a baby dolphin called?",new String[]{"Calf","Cub","Lamb","Piglet"},0,"A baby dolphin is called a calf.");
        add("Animal Baby Names","What is a baby camel called?",new String[]{"Calf","Chick","Kitten","Gosling"},0,"A baby camel is called a calf.");
        add("Animal Baby Names","What is a baby donkey called?",new String[]{"Foal","Cub","Lamb","Duckling"},0,"A baby donkey is called a foal.");
        add("Animal Baby Names","What is a baby owl called?",new String[]{"Owlet","Calf","Joey","Piglet"},0,"A baby owl is called an owlet.");
        add("Animal Baby Names","What is a baby eagle called?",new String[]{"Eaglet","Kit","Foal","Lamb"},0,"A baby eagle is called an eaglet.");
        add("Animal Baby Names","What is a baby swan called?",new String[]{"Cygnet","Chick","Calf","Cub"},0,"A baby swan is called a cygnet.");
        add("Animal Baby Names","What is a baby fish called?",new String[]{"Fry","Foal","Puppy","Kid"},0,"A very young fish is called a fry.");
        add("Animal Baby Names","What is a baby insect called after it hatches from an egg?",new String[]{"Larva","Calf","Foal","Cub"},0,"Many insects hatch from eggs as larvae.");
        add("Animal Baby Names","What is a baby giraffe called?",new String[]{"Calf","Lamb","Chick","Kitten"},0,"A baby giraffe is called a calf.");
        add("Animal Baby Names","What is a baby zebra called?",new String[]{"Foal","Cub","Piglet","Gosling"},0,"A baby zebra is called a foal.");
        add("Animal Baby Names","What is a baby camel's name?",new String[]{"Calf","Joey","Chick","Fawn"},0,"A young camel is called a calf.");
        add("Animal Baby Names","What is a baby leopard called?",new String[]{"Cub","Lamb","Foal","Duckling"},0,"A baby leopard is called a cub.");
        add("Animal Baby Names","What is a baby tiger called?",new String[]{"Cub","Calf","Kit","Chick"},0,"A baby tiger is called a cub.");
        add("Animal Baby Names","What is a baby squirrel called?",new String[]{"Kit","Foal","Gosling","Calf"},0,"A baby squirrel is called a kit or kitten.");
        add("Animal Baby Names","What is a baby seal called?",new String[]{"Pup","Lamb","Chick","Joey"},0,"A baby seal is called a pup.");
        add("Animal Baby Names","What is a baby dog called?",new String[]{"Puppy","Piglet","Fawn","Cygnet"},0,"A baby dog is called a puppy.");
        add("Animal Baby Names","What is a baby cat called?",new String[]{"Kitten","Calf","Foal","Owlet"},0,"A baby cat is called a kitten.");
        add("Animal Baby Names","What is a baby horse called?",new String[]{"Foal","Cub","Gosling","Fry"},0,"A baby horse is called a foal.");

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
        addCard("📚  " + allQuestions.size() + " question bank", "A fresh random quiz every time • 30% of the question bank per game", 0xFFF0F4FF);
        addCard("🎯  Learn as you play", "Tap an answer to see instantly whether it is right. Then move to the next question!", 0xFFF0FFF7);
        addGap(content, 8);
        Button start = bigButton("🚀  START RANDOM QUIZ", purple);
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
        topicCard("🪔  Festivals of India", "Random practice from the festival question bank", "Festivals of India", 0xFFFFF3E8);
        topicCard("💖  My Body", "Random practice from the body question bank", "My Body", 0xFFFFEFF5);
        topicCard("🐣  Animal Baby Names", "Random practice from the animal question bank", "Animal Baby Names", 0xFFEFFFF7);
        Button all = bigButton("🌟  RANDOM QUIZ FROM ALL TOPICS", purple);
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
            startRun(randomSample(chosen), false);
        });
    }

    private List<Question> randomSample(List<Question> pool) {
        List<Question> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled);
        int count = Math.max(1, (int) Math.ceil(shuffled.size() * 0.30));
        List<Question> sample = new ArrayList<>(shuffled.subList(0, count));
        Collections.shuffle(sample);
        List<Question> randomized = new ArrayList<>();
        for (Question q : sample) randomized.add(shuffleOptions(q));
        return randomized;
    }

    private Question shuffleOptions(Question q) {
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < q.options.length; i++) order.add(i);
        Collections.shuffle(order);
        String[] shuffledOptions = new String[q.options.length];
        int newAnswer = -1;
        for (int i = 0; i < order.size(); i++) {
            int oldIndex = order.get(i);
            shuffledOptions[i] = q.options[oldIndex];
            if (oldIndex == q.answer) newAnswer = i;
        }
        return new Question(q.topic, q.question, shuffledOptions, newAnswer, q.explanation);
    }

    private void startAll() {
        startRun(randomSample(allQuestions), false);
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

        Button again = bigButton("🔁  PLAY A NEW RANDOM QUIZ", purple);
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
