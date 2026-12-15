package com.gkchampion.class1;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    static class Question {
        String topic, question, explanation;
        String[] options;
        int answer;
        Question(String t, String q, String[] o, int a, String e) {
            topic=t; question=q; options=o; answer=a; explanation=e;
        }
    }

    private final List<Question> questions = new ArrayList<>();
    private final List<Integer> wrong = new ArrayList<>();
    private int index=0, score=0, selected=-1, runTotal=30;
    private boolean answered=false, reviewMode=false;
    private LinearLayout root, content, optionList;
    private TextView progress, questionText, feedback;
    private Button[] optionButtons = new Button[4];
    private Button nextButton;

    private final int navy = Color.rgb(28, 42, 74);
    private final int blue = Color.rgb(67, 97, 238);
    private final int pale = Color.rgb(241, 245, 255);
    private final int green = Color.rgb(30, 140, 85);
    private final int red = Color.rgb(190, 55, 55);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        loadQuestions();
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
    private void add(String t,String q,String[] o,int a,String e){questions.add(new Question(t,q,o,a,e));}

    private void base(String title) {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22),dp(18),dp(22),dp(24));
        scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        TextView brand = text("🌟  GK CHAMPION",18,navy,true);
        brand.setGravity(Gravity.CENTER);
        brand.setPadding(0,dp(16),0,dp(12));
        root.addView(brand);
    }
    private void showHome() {
        base("Home");
        addTitle(content,"Hello, Twinkle! 👋",28);
        addText(content,"Class 1 • GK Quiz Level 2",17,navy,true);
        addText(content,"Your fun practice for the written MCQ round.",15,Color.DKGRAY,false);
        addGap(content,18);
        addCard(content,"📚  30 Multiple Choice Questions","3 topics • 4 options each • Learn the correct answers");
        addCard(content,"🎯  Topics","Festivals of India\nMy Body\nAnimal Baby Names");
        addGap(content,12);
        Button start=button("START QUIZ",blue); content.addView(start,matchWrap()); start.setOnClickListener(v->startQuiz(false));
        addGap(content,10);
        Button practice=button("PRACTICE BY TOPIC",navy); content.addView(practice,matchWrap());
        practice.setOnClickListener(v->showTopics());
        addText(content,"Tip: Read each question carefully and choose one answer.",13,Color.GRAY,false);
    }
    private void showTopics() {
        base("Topics"); addTitle(content,"Choose a topic",25);
        String[] topics={"Festivals of India","My Body","Animal Baby Names"};
        for(String topic:topics){Button b=button(topic,blue);content.addView(b,matchWrap());addGap(content,8);b.setOnClickListener(v->startTopic(topic));}
        Button all=button("ALL 30 QUESTIONS",navy);content.addView(all,matchWrap());all.setOnClickListener(v->startQuiz(false));
    }
    private void startTopic(String topic) {
        // Build a topic-only run by moving matching questions to the front.
        List<Question> copy=new ArrayList<>(questions);
        questions.clear();
        for(Question q:copy) if(q.topic.equals(topic)) questions.add(q);
        for(Question q:copy) if(!q.topic.equals(topic)) questions.add(q);
        startQuiz(true);
    }
    private void startQuiz(boolean topicMode) {
        index=0;score=0;wrong.clear();answered=false;reviewMode=false;runTotal=topicMode?10:30;
        // Restore canonical question order if a topic shuffle occurred.
        if(questions.size()==30) { /* topic run still uses first 10 matching questions */ }
        showQuestion();
    }
    private void showQuestion() {
        if(index>=runTotal || index>=questions.size()) { showResult(); return; }
        Question q=questions.get(index);
        base("Quiz");
        progress=text((index+1)+" / "+runTotal+"     •     "+q.topic,14,blue,true);
        content.addView(progress); addGap(content,14);
        questionText=text(q.question,22,navy,true); content.addView(questionText); addGap(content,18);
        optionList=new LinearLayout(this);optionList.setOrientation(LinearLayout.VERTICAL);content.addView(optionList);
        for(int i=0;i<4;i++){
            final int choice=i; Button b=button((char)('A'+i)+".  "+q.options[i],pale);
            b.setTextColor(navy);b.setGravity(Gravity.CENTER_VERTICAL);b.setPadding(dp(16),dp(15),dp(12),dp(15));
            optionList.addView(b,matchWrap());addGap(optionList,9);optionButtons[i]=b;
            b.setOnClickListener(v->{if(!answered) choose(choice);});
        }
        feedback=text("",15,navy,false);content.addView(feedback);addGap(content,12);
        nextButton=button("CHECK ANSWER",blue);content.addView(nextButton,matchWrap());
        nextButton.setOnClickListener(v->{if(!answered){if(selected<0){feedback.setText("Please select an answer first.");return;}reveal();}else{index++;showQuestion();}});
    }
    private void choose(int choice){selected=choice;for(int i=0;i<4;i++)optionButtons[i].setBackground(round(i==choice?0xFFDCE5FF:0xFFF1F5FF,14));}
    private void reveal(){
        answered=true;Question q=questions.get(index);
        if(selected==q.answer)score++;else wrong.add(index);
        for(int i=0;i<4;i++){
            optionButtons[i].setEnabled(false);
            if(i==q.answer)optionButtons[i].setBackground(round(0xFFDDF5E7,14));
            else if(i==selected)optionButtons[i].setBackground(round(0xFFFFE1E1,14));
        }
        String result=selected==q.answer?"Correct! 🎉":"Not quite. The correct answer is "+(char)('A'+q.answer)+". "+q.options[q.answer]+".";
        feedback.setText(result+"\n"+q.explanation);
        feedback.setTextColor(selected==q.answer?green:red);
        nextButton.setText(index==runTotal-1?"SEE RESULT":"NEXT QUESTION");
        selected=-1;
    }
    private void showResult(){
        base("Result");
        addTitle(content,"Quiz completed! 🎉",27);
        addText(content,"Twinkle Saryu Dalal",18,navy,true);
        addGap(content,14);
        if(reviewMode) {
            addCard(content,"Review completed","You practised "+runTotal+" questions you had missed.");
            addText(content,"Keep practising and you will improve! 🌟",18,blue,true);
        } else {
            addCard(content,"Your score",""+score+" / "+runTotal+" correct answers");
            String remark=score>=runTotal*0.8?"Excellent work! 🌟":score>=runTotal*0.5?"Good effort! Keep practising!":"Keep learning. You can do it!";
            addText(content,remark,18,blue,true);
        }
        addGap(content,14);
        if(!wrong.isEmpty()){
            addText(content,"Questions to practise again: "+wrong.size(),15,red,true);
            Button retry=button("RETRY WRONG ANSWERS",navy);content.addView(retry,matchWrap());
            retry.setOnClickListener(v->startWrongReview());
        } else addText(content,"Perfect score! You got every answer right.",16,green,true);
        addGap(content,10);
        Button again=button("PLAY AGAIN",blue);content.addView(again,matchWrap());again.setOnClickListener(v->{restoreOrder();startQuiz(false);});
        Button home=button("HOME",navy);content.addView(home,matchWrap());home.setOnClickListener(v->{restoreOrder();showHome();});
    }
    private void startWrongReview(){
        List<Question> selectedQuestions=new ArrayList<>();
        for(int i:wrong)selectedQuestions.add(questions.get(i));
        questions.clear();questions.addAll(selectedQuestions);
        index=0;score=0;wrong.clear();reviewMode=true;showReviewQuestion();
    }
    private void showReviewQuestion(){
        if(index>=questions.size()){showResult();return;}
        Question q=questions.get(index);base("Review");
        addText(content,"Review • "+(index+1)+" / "+questions.size(),14,blue,true);addGap(content,12);
        addTitle(content,q.question,22);
        for(int i=0;i<4;i++){final int c=i;Button b=button((char)('A'+i)+".  "+q.options[i],pale);b.setTextColor(navy);content.addView(b,matchWrap());addGap(content,8);b.setOnClickListener(v->{for(int j=0;j<4;j++){};feedback.setText(c==q.answer?"Correct! 🎉":"Correct answer: "+q.options[q.answer]);feedback.setTextColor(c==q.answer?green:red);});}
        feedback=text("",15,navy,false);content.addView(feedback);
        Button next=button("NEXT",blue);content.addView(next,matchWrap());next.setOnClickListener(v->{index++;showReviewQuestion();});
    }
    private void restoreOrder(){
        questions.clear();loadQuestions();
    }
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    private void addTitle(LinearLayout p,String s,int size){TextView t=text(s,size,navy,true);t.setPadding(0,dp(12),0,dp(8));p.addView(t);}
    private void addText(LinearLayout p,String s,int size,int color,boolean bold){TextView t=text(s,size,color,bold);t.setPadding(0,dp(5),0,dp(5));p.addView(t);}
    private void addGap(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private void addCard(LinearLayout p,String title,String desc){LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(16),dp(14),dp(16),dp(14));box.setBackground(round(0xFFF1F5FF,16));TextView a=text(title,17,navy,true),b=text(desc,14,Color.DKGRAY,false);box.addView(a);box.addView(b);p.addView(box,matchWrap());addGap(p,12);}
    private Button button(String s,int color){Button b=new Button(this);b.setText(s);b.setTextSize(15);b.setAllCaps(false);b.setTypeface(null,Typeface.BOLD);b.setTextColor(color==pale?navy:Color.WHITE);b.setBackground(round(color,14));return b;}
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private LinearLayout.LayoutParams matchWrap(){return new LinearLayout.LayoutParams(-1,-2);}
    private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+0.5f);}
}
