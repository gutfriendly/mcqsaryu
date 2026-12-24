package com.gkchampion.class1;

import android.app.Activity;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;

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

    private static class LearningQuestion {
        final String prompt, hint, explanation;
        final String[] options;
        final int answer;
        LearningQuestion(String p, String h, String[] o, int a, String e) {
            prompt=p; hint=h; options=o; answer=a; explanation=e;
        }
    }

    private String selectedProfile = "";
    private String currentModule = "";
    private TextToSpeech speech;
    private SharedPreferences progressStore;
    private boolean soundEnabled = true;
    private final List<Question> allQuestions = new ArrayList<>();
    private final List<Question> twinkleMathQuestions = new ArrayList<>();
    private List<Question> runQuestions = new ArrayList<>();
    private final List<Question> wrongQuestions = new ArrayList<>();
    private final Map<Integer, Boolean> firstAttemptResults = new HashMap<>();

    private int index = 0, score = 0, selected = -1;
    private boolean answered = false, reviewMode = false;
    private boolean quizActive = false;
    private android.window.OnBackInvokedCallback systemBackCallback;
    private boolean systemBackRegistered = false;
    private boolean backDialogShowing = false;
    private boolean puzzleBoardActive = false;
    private boolean puzzleHubActive = false;
    private boolean activePuzzleIsMaze = false;
    private int activePuzzleLevel = 1;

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
        progressStore = getSharedPreferences("learning_progress", MODE_PRIVATE);
        soundEnabled = progressStore.getBoolean("sound_enabled", true);
        speech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) speech.setLanguage(Locale.UK);
        });
        loadQuestions();
        buildTwinkleMaths();
        runQuestions = new ArrayList<>(allQuestions);
        showHome();
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        registerSystemBackHandler();
    }

    private void registerSystemBackHandler() {
        if (android.os.Build.VERSION.SDK_INT >= 33 && !systemBackRegistered) {
            systemBackCallback = this::handleAppBack;
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, systemBackCallback);
            systemBackRegistered = true;
        }
    }

    private void unregisterSystemBackHandler() {
        if (android.os.Build.VERSION.SDK_INT >= 33 && systemBackRegistered && systemBackCallback != null) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(systemBackCallback);
            systemBackRegistered = false;
        }
    }

    @Override
    protected void onPause() {
        unregisterSystemBackHandler();
        super.onPause();
    }

    private void handleAppBack() {
        if (isFinishing() || backDialogShowing) return;
        // During a quiz, Back means go to the previous question/page, not exit the app.
        if (puzzleBoardActive) {
            puzzleBoardActive = false;
            showPuzzleHub();
            return;
        }
        if (puzzleHubActive) {
            puzzleHubActive = false;
            showLearningHome();
            return;
        }
        if (quizActive) {
            if (index > 0) {
                index--;
                showQuestion();
            } else {
                quizActive = false;
                showLearningHome();
            }
            return;
        }
        if (!selectedProfile.isEmpty()) { selectedProfile = ""; showHome(); return; }
        backDialogShowing = true;
        new android.app.AlertDialog.Builder(this)
                .setTitle("Take a little break?")
                .setMessage("Would you like to close Learning World?")
                .setNegativeButton("STAY", (d, w) -> {})
                .setPositiveButton("EXIT APP", (d, w) -> finish())
                .setOnDismissListener(d -> backDialogShowing = false).show();
    }

    @Override
    public void onBackPressed() {
        handleAppBack();
    }

    // Some Android devices deliver the hardware Back key through key dispatch
    // rather than the legacy callback. Keep navigation consistent on both paths.
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (android.os.Build.VERSION.SDK_INT < 33 && event.getKeyCode() == KeyEvent.KEYCODE_BACK
                && event.getAction() == KeyEvent.ACTION_UP) {
            handleAppBack();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    protected void onDestroy() {
        unregisterSystemBackHandler();
        if (speech != null) { speech.stop(); speech.shutdown(); }
        super.onDestroy();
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










        // Twinkle Class 1+ — Level 3 topics (22 December 2026)
        add("Important Days and Dates","When is India's Independence Day celebrated?",new String[]{"15 August","26 January","2 October","14 November"},0,"India celebrates Independence Day on 15 August.");
        add("Important Days and Dates","When is Republic Day celebrated in India?",new String[]{"15 August","26 January","5 September","1 May"},1,"Republic Day is celebrated on 26 January.");
        add("Important Days and Dates","When is Children's Day celebrated in India?",new String[]{"14 November","5 June","2 October","21 June"},0,"Children's Day in India is celebrated on 14 November.");
        add("Important Days and Dates","When is Teachers' Day celebrated in India?",new String[]{"5 September","14 November","26 January","15 August"},0,"Teachers' Day is celebrated on 5 September.");
        add("Important Days and Dates","When do we celebrate Gandhi Jayanti?",new String[]{"2 October","15 August","26 January","25 December"},0,"Gandhi Jayanti is celebrated on 2 October.");
        add("Important Days and Dates","World Environment Day is observed on which date?",new String[]{"5 June","22 April","21 June","1 December"},0,"World Environment Day is observed on 5 June.");
        add("Important Days and Dates","When is International Yoga Day?",new String[]{"21 June","5 September","14 November","2 October"},0,"International Yoga Day is celebrated on 21 June.");
        add("Important Days and Dates","Earth Day is celebrated on which date?",new String[]{"22 April","5 June","15 August","26 January"},0,"Earth Day is celebrated on 22 April.");
        add("Important Days and Dates","When is Christmas celebrated?",new String[]{"25 December","1 January","14 November","2 October"},0,"Christmas is celebrated on 25 December.");
        add("Important Days and Dates","Which day comes first in a new year?",new String[]{"1 January","31 December","15 August","26 January"},0,"The new year begins on 1 January.");

        add("National Symbols","What is the national animal of India?",new String[]{"Tiger","Lion","Elephant","Deer"},0,"The Bengal tiger is India's national animal.");
        add("National Symbols","What is the national bird of India?",new String[]{"Peacock","Parrot","Sparrow","Eagle"},0,"The Indian peacock is our national bird.");
        add("National Symbols","What is the national flower of India?",new String[]{"Lotus","Rose","Sunflower","Jasmine"},0,"The lotus is India's national flower.");
        add("National Symbols","What is the national anthem of India?",new String[]{"Jana Gana Mana","Vande Mataram","Saare Jahan Se Achha","Hum Honge Kamyab"},0,"Jana Gana Mana is India's national anthem.");
        add("National Symbols","What is the national tree of India?",new String[]{"Banyan tree","Neem tree","Mango tree","Pine tree"},0,"The banyan tree is India's national tree.");
        add("National Symbols","What is the national fruit of India?",new String[]{"Mango","Apple","Banana","Grapes"},0,"Mango is recognised as India's national fruit.");
        add("National Symbols","Which colours are on the Indian national flag?",new String[]{"Saffron, white and green","Red, blue and yellow","Green, pink and black","Blue, white and red"},0,"The Indian flag has saffron, white and green with a navy-blue Ashoka Chakra.");
        add("National Symbols","What is shown in the centre of the Indian flag?",new String[]{"Ashoka Chakra","A star","A flower","A lion"},0,"The navy-blue Ashoka Chakra is in the centre of the white band.");
        add("National Symbols","What is India's national aquatic animal?",new String[]{"Ganges river dolphin","Blue whale","Crocodile","Turtle"},0,"The Ganges river dolphin is India's national aquatic animal.");
        add("National Symbols","What is the national song of India?",new String[]{"Vande Mataram","Jana Gana Mana","Raghupati Raghav","Sare Jahan Se Achha"},0,"Vande Mataram is India's national song.");

        add("Plants","Which part of a plant absorbs water from the soil?",new String[]{"Roots","Flowers","Fruits","Leaves"},0,"Roots absorb water and minerals from the soil.");
        add("Plants","Which part of a plant usually makes food?",new String[]{"Leaves","Roots","Flowers","Seeds"},0,"Leaves make food for the plant using sunlight.");
        add("Plants","Which part of a plant grows into a fruit?",new String[]{"Flower","Root","Stem","Thorn"},0,"After fertilisation, a flower can develop into a fruit.");
        add("Plants","Which part holds a plant upright?",new String[]{"Stem","Petal","Fruit","Seed"},0,"The stem supports the plant and carries water.");
        add("Plants","Which of these is a tree?",new String[]{"Mango","Rose","Mint","Grass"},0,"Mango is a fruit-bearing tree.");
        add("Plants","Which plant grows well in a desert?",new String[]{"Cactus","Lotus","Fern","Rice"},0,"A cactus can store water and live in dry deserts.");
        add("Plants","Which plant is known for its very large leaves that float on water?",new String[]{"Lotus","Cactus","Pine","Neem"},0,"Lotus leaves can float on the surface of water.");
        add("Plants","What do plants need from the Sun to make food?",new String[]{"Sunlight","Sound","Moonlight only","Plastic"},0,"Plants use sunlight to make their food.");
        add("Plants","Which of these is a seed?",new String[]{"Bean","Stone","Button","Pebble"},0,"A bean is a seed that can grow into a new plant.");
        add("Plants","Which tree is famous for its hanging roots?",new String[]{"Banyan","Coconut","Pine","Apple"},0,"The banyan tree has hanging roots called aerial roots.");

        add("Monuments of India","Where is the Taj Mahal?",new String[]{"Agra","Delhi","Jaipur","Mumbai"},0,"The Taj Mahal is in Agra, Uttar Pradesh.");
        add("Monuments of India","Which monument is in New Delhi and honours soldiers?",new String[]{"India Gate","Taj Mahal","Hawa Mahal","Charminar"},0,"India Gate is a war memorial in New Delhi.");
        add("Monuments of India","Which monument is famous for its red sandstone fort walls in Delhi?",new String[]{"Red Fort","Qutub Minar","Gateway of India","Sanchi Stupa"},0,"The Red Fort is a famous monument in Delhi.");
        add("Monuments of India","Where is the Hawa Mahal located?",new String[]{"Jaipur","Agra","Kolkata","Chennai"},0,"Hawa Mahal is in Jaipur, Rajasthan.");
        add("Monuments of India","Which tall tower is located in Delhi?",new String[]{"Qutub Minar","Charminar","Vijay Stambha","Leaning Tower"},0,"Qutub Minar is a famous tower in Delhi.");
        add("Monuments of India","Where is the Gateway of India?",new String[]{"Mumbai","Delhi","Bhopal","Lucknow"},0,"The Gateway of India is in Mumbai, Maharashtra.");
        add("Monuments of India","Which monument is famous for four minarets in Hyderabad?",new String[]{"Charminar","India Gate","Taj Mahal","Hawa Mahal"},0,"Charminar is a famous monument in Hyderabad.");
        add("Monuments of India","The Sun Temple at Konark is in which state?",new String[]{"Odisha","Punjab","Kerala","Assam"},0,"The Konark Sun Temple is in Odisha.");
        add("Monuments of India","Which famous monument was built by Shah Jahan in memory of Mumtaz Mahal?",new String[]{"Taj Mahal","Red Fort","India Gate","Qutub Minar"},0,"Shah Jahan built the Taj Mahal in memory of Mumtaz Mahal.");
        add("Monuments of India","Where is the Golden Temple located?",new String[]{"Amritsar","Jaipur","Agra","Pune"},0,"The Golden Temple is in Amritsar, Punjab.");

        add("Our Houses","What is a house made of ice called?",new String[]{"Igloo","Tent","Houseboat","Caravan"},0,"An igloo is a shelter made from blocks of snow or ice.");
        add("Our Houses","What is a house that floats on water called?",new String[]{"Houseboat","Igloo","Hut","Apartment"},0,"A houseboat is a home or boat designed to float on water.");
        add("Our Houses","Which house can be carried from place to place?",new String[]{"Caravan","Bungalow","Flat","Igloo"},0,"A caravan is a movable home.");
        add("Our Houses","What is a temporary home made of cloth called?",new String[]{"Tent","Palace","Flat","Pucca house"},0,"A tent is a temporary shelter made with cloth or other materials.");
        add("Our Houses","What do we call a strong house made with bricks and cement?",new String[]{"Pucca house","Kutcha house","Tent","Igloo"},0,"A pucca house is built with strong materials such as bricks and cement.");
        add("Our Houses","What is a small simple house often made of mud called?",new String[]{"Kutcha house","Apartment","Bungalow","Houseboat"},0,"A kutcha house may be made with mud, straw or other local materials.");
        add("Our Houses","Why do houses in snowy places often have sloping roofs?",new String[]{"So snow can slide off","To collect more snow","To make rooms dark","To stop doors opening"},0,"Sloping roofs help snow slide off instead of piling up.");
        add("Our Houses","What is a home with many floors and flats called?",new String[]{"Apartment building","Tent","Hut","Igloo"},0,"An apartment building has many homes on different floors.");
        add("Our Houses","What do we call a house built on raised poles in flood-prone areas?",new String[]{"Stilt house","Igloo","Houseboat","Caravan"},0,"Stilt houses are raised above the ground to help protect them from water.");
        add("Our Houses","Which room is usually used for cooking?",new String[]{"Kitchen","Bedroom","Bathroom","Balcony"},0,"We cook food in the kitchen.");

        add("Shapes","How many sides does a triangle have?",new String[]{"Three","Four","Five","Six"},0,"A triangle has three sides.");
        add("Shapes","How many sides does a square have?",new String[]{"Four","Three","Five","Six"},0,"A square has four equal sides.");
        add("Shapes","Which shape has no corners?",new String[]{"Circle","Square","Triangle","Rectangle"},0,"A circle has no corners.");
        add("Shapes","How many sides does a rectangle have?",new String[]{"Four","Three","Five","Six"},0,"A rectangle has four sides.");
        add("Shapes","Which 3D shape looks like a ball?",new String[]{"Sphere","Cube","Cone","Cylinder"},0,"A sphere is round like a ball.");
        add("Shapes","Which shape has six equal square faces?",new String[]{"Cube","Cone","Sphere","Cylinder"},0,"A cube has six square faces.");
        add("Shapes","Which shape looks like an ice-cream cone?",new String[]{"Cone","Cube","Sphere","Cylinder"},0,"A cone has a circular base and comes to a point.");
        add("Shapes","How many corners does a rectangle have?",new String[]{"Four","Two","Three","Five"},0,"A rectangle has four corners.");
        add("Shapes","Which shape is like the face of a dice?",new String[]{"Square","Circle","Triangle","Oval"},0,"Each face of a standard dice is a square.");
        add("Shapes","Which shape is long and round like a tin can?",new String[]{"Cylinder","Cube","Cone","Pyramid"},0,"A cylinder has two circular flat ends and one curved surface.");


        // Extra Level 3 bank: 30 questions per Twinkle topic.
        add("Important Days and Dates","Which day is observed as World Water Day?",new String[]{"22 March","5 June","21 June","1 May"},0,"World Water Day is observed on 22 March.");
        add("Important Days and Dates","When is World Health Day?",new String[]{"7 April","1 January","10 December","8 March"},0,"World Health Day is observed on 7 April.");
        add("Important Days and Dates","Which date is International Women's Day?",new String[]{"8 March","5 September","14 November","22 April"},0,"International Women's Day is observed on 8 March.");
        add("Important Days and Dates","When is National Science Day celebrated in India?",new String[]{"28 February","15 August","26 January","5 June"},0,"National Science Day is celebrated on 28 February.");
        add("Important Days and Dates","Which day is World Teachers' Day?",new String[]{"5 October","5 September","14 November","1 December"},0,"World Teachers' Day is observed on 5 October.");
        add("Important Days and Dates","When is World AIDS Day?",new String[]{"1 December","1 January","8 March","22 March"},0,"World AIDS Day is observed on 1 December.");
        add("Important Days and Dates","Which date is International Literacy Day?",new String[]{"8 September","21 June","7 April","10 December"},0,"International Literacy Day is observed on 8 September.");
        add("Important Days and Dates","When is National Youth Day in India?",new String[]{"12 January","26 January","15 August","14 November"},0,"National Youth Day is celebrated on 12 January.");
        add("Important Days and Dates","Which day is World Food Day?",new String[]{"16 October","5 June","22 April","1 May"},0,"World Food Day is observed on 16 October.");
        add("Important Days and Dates","When is National Sports Day in India?",new String[]{"29 August","15 August","26 January","1 January"},0,"National Sports Day is celebrated on 29 August.");
        add("Important Days and Dates","Which date is Constitution Day in India?",new String[]{"26 November","26 January","15 August","2 October"},0,"Constitution Day is observed on 26 November.");
        add("Important Days and Dates","Which day is World Bicycle Day?",new String[]{"3 June","22 March","11 July","16 October"},0,"World Bicycle Day is observed on 3 June.");
        add("Important Days and Dates","When is World Environment Day?",new String[]{"5 June","5 July","15 August","26 January"},0,"World Environment Day is observed on 5 June.");
        add("Important Days and Dates","Which day is Children's Day in India?",new String[]{"14 November","20 November","5 September","2 October"},0,"India celebrates Children's Day on 14 November.");
        add("Important Days and Dates","When is Gandhi Jayanti?",new String[]{"2 October","14 November","5 September","15 August"},0,"Gandhi Jayanti is celebrated on 2 October.");
        add("Important Days and Dates","Which date begins a new calendar year?",new String[]{"1 January","31 December","25 December","14 April"},0,"A new calendar year begins on 1 January.");
        add("Important Days and Dates","When is International Yoga Day?",new String[]{"21 June","5 June","8 March","7 April"},0,"International Yoga Day is celebrated on 21 June.");
        add("Important Days and Dates","Which date is Earth Day?",new String[]{"22 April","5 June","15 August","26 January"},0,"Earth Day is celebrated on 22 April.");
        add("Important Days and Dates","When is Teachers' Day celebrated in India?",new String[]{"5 September","5 October","14 November","2 October"},0,"Teachers' Day in India is celebrated on 5 September.");
        add("Important Days and Dates","Which day is observed as World Population Day?",new String[]{"11 July","1 May","16 November","2 October"},0,"World Population Day is observed on 11 July.");
        add("National Symbols","Which animal appears on India's State Emblem?",new String[]{"Four lions","Tiger","Elephant","Horse"},0,"The State Emblem is adapted from Ashoka's Lion Capital.");
        add("National Symbols","What is India's national river?",new String[]{"Ganga","Yamuna","Godavari","Narmada"},0,"The Ganga is India's national river.");
        add("National Symbols","India's national calendar is based on which era?",new String[]{"Saka Era","Vikram Samvat","Gregorian only","Hijri Era"},0,"India's national calendar is based on the Saka Era.");
        add("National Symbols","What is the motto below India's State Emblem?",new String[]{"Satyameva Jayate","Jai Hind","Vande Mataram","Unity in Diversity"},0,"Satyameva Jayate means Truth Alone Triumphs.");
        add("National Symbols","Which is India's national bird?",new String[]{"Indian peacock","Parrot","Swan","Eagle"},0,"The Indian peacock is the national bird.");
        add("National Symbols","Which is India's national flower?",new String[]{"Lotus","Rose","Marigold","Jasmine"},0,"The lotus is India's national flower.");
        add("National Symbols","Which is India's national tree?",new String[]{"Banyan","Neem","Peepal","Mango"},0,"The banyan is India's national tree.");
        add("National Symbols","Which is India's national animal?",new String[]{"Bengal tiger","Asiatic lion","Elephant","Leopard"},0,"The Bengal tiger is India's national animal.");
        add("National Symbols","What is India's national aquatic animal?",new String[]{"Ganges river dolphin","Blue whale","Sea turtle","Crocodile"},0,"The Ganges river dolphin is India's national aquatic animal.");
        add("National Symbols","What is India's national song?",new String[]{"Vande Mataram","Jana Gana Mana","Sare Jahan Se Achha","Ae Mere Watan"},0,"Vande Mataram is India's national song.");
        add("National Symbols","What is India's national anthem?",new String[]{"Jana Gana Mana","Vande Mataram","Sare Jahan Se Achha","Raghupati Raghav"},0,"Jana Gana Mana is India's national anthem.");
        add("National Symbols","Which colour is at the top of India's flag?",new String[]{"Saffron","White","Green","Blue"},0,"The top band of India's flag is saffron.");
        add("National Symbols","What is the colour of the Ashoka Chakra?",new String[]{"Navy blue","Red","Green","Yellow"},0,"The Ashoka Chakra is navy blue.");
        add("National Symbols","How many spokes are in the Ashoka Chakra?",new String[]{"24","12","18","30"},0,"The Ashoka Chakra has 24 spokes.");
        add("National Symbols","Which fruit is recognised as India's national fruit?",new String[]{"Mango","Apple","Banana","Orange"},0,"Mango is recognised as India's national fruit.");
        add("National Symbols","What does the white band of the flag stand for?",new String[]{"Peace and truth","Only farming","The sea","Mountains"},0,"The white band is associated with peace and truth.");
        add("National Symbols","What does the green band of the flag represent?",new String[]{"Growth and auspiciousness","Snow","Fire","Night"},0,"The green band is associated with growth and auspiciousness.");
        add("National Symbols","Which symbol is at the centre of India's flag?",new String[]{"Ashoka Chakra","Lotus","Lion","Star"},0,"The Ashoka Chakra is in the centre of the white band.");
        add("National Symbols","Which animal is India's national heritage animal?",new String[]{"Elephant","Tiger","Peacock","Camel"},0,"The Indian elephant is recognised as the national heritage animal.");
        add("National Symbols","How many colours are in the main bands of India's national flag?",new String[]{"Three","Two","Four","Five"},0,"The three bands are saffron, white and green.");
        add("Plants","Which part takes in water from the soil?",new String[]{"Roots","Leaves","Flowers","Fruit"},0,"Roots absorb water and minerals from the soil.");
        add("Plants","Which part carries water around the plant?",new String[]{"Stem","Petal","Seed","Fruit"},0,"The stem carries water and supports the plant.");
        add("Plants","Which part can grow into a new plant?",new String[]{"Seed","Thorn","Bark","Petal"},0,"A seed can grow into a new plant.");
        add("Plants","Which part often attracts insects with colour and smell?",new String[]{"Flower","Root","Stem","Bark"},0,"Flowers often attract pollinators.");
        add("Plants","Which plant gives us cotton?",new String[]{"Cotton plant","Rose plant","Mango tree","Cactus"},0,"Cotton fibres grow around the seeds of the cotton plant.");
        add("Plants","Which plant gives us tea leaves?",new String[]{"Tea plant","Tulsi","Neem","Lotus"},0,"Tea is made from leaves of the tea plant.");
        add("Plants","Which plant material is used to make paper?",new String[]{"Bamboo","Cactus","Rose","Tulsi"},0,"Bamboo is one plant material used to make paper.");
        add("Plants","Which plant is often grown in homes and used in traditional remedies?",new String[]{"Tulsi","Pine","Coconut","Sunflower"},0,"Tulsi is commonly grown in homes.");
        add("Plants","Which part of a carrot do we eat?",new String[]{"Root","Flower","Seed","Leaf"},0,"A carrot is a root vegetable.");
        add("Plants","Which part of spinach do we eat?",new String[]{"Leaves","Roots","Flowers","Bark"},0,"Spinach is a leafy vegetable.");
        add("Plants","Which plant grows in water and has a beautiful flower?",new String[]{"Lotus","Cactus","Pine","Rose"},0,"Lotus is an aquatic plant.");
        add("Plants","Which plant stores water in its thick stem?",new String[]{"Cactus","Rice","Mango","Fern"},0,"A cactus stores water in its thick stem.");
        add("Plants","What do plants release during photosynthesis?",new String[]{"Oxygen","Smoke","Dust","Salt"},0,"Plants release oxygen during photosynthesis.");
        add("Plants","What do plants need to make food?",new String[]{"Sunlight, water and air","Only stones","Only darkness","Plastic and sand"},0,"Plants use sunlight, water and carbon dioxide to make food.");
        add("Plants","What is the baby plant inside a seed called?",new String[]{"Embryo","Petal","Bark","Thorn"},0,"A seed contains an embryo that can develop into a plant.");
        add("Plants","Which tree gives us coconuts?",new String[]{"Coconut palm","Neem","Banyan","Pine"},0,"Coconuts grow on the coconut palm.");
        add("Plants","Which plant is a climber?",new String[]{"Money plant","Mango tree","Coconut tree","Banyan tree"},0,"A money plant climbs with support.");
        add("Plants","Which plant is a creeper?",new String[]{"Pumpkin","Rose","Neem","Tulsi"},0,"Pumpkin plants spread along the ground.");
        add("Plants","What is the beginning of a seed's growth called?",new String[]{"Germination","Evaporation","Digestion","Melting"},0,"The beginning of a seed's growth is called germination.");
        add("Plants","Which part protects a tree trunk?",new String[]{"Bark","Petal","Fruit","Root hair"},0,"Bark is the outer protective covering of a tree trunk.");
        add("Monuments of India","Which monument is known as a symbol of love?",new String[]{"Taj Mahal","India Gate","Red Fort","Charminar"},0,"The Taj Mahal is widely known as a symbol of love.");
        add("Monuments of India","In which city is the Red Fort?",new String[]{"Delhi","Agra","Jaipur","Mumbai"},0,"The Red Fort is in Delhi.");
        add("Monuments of India","Which monument has four tall minarets?",new String[]{"Charminar","Qutub Minar","India Gate","Sanchi Stupa"},0,"Charminar is famous for its four minarets.");
        add("Monuments of India","Where is the Gateway of India?",new String[]{"Mumbai","Chennai","Kolkata","Delhi"},0,"The Gateway of India is in Mumbai.");
        add("Monuments of India","Which famous palace is in Jaipur and has many small windows?",new String[]{"Hawa Mahal","Taj Mahal","Red Fort","Gol Gumbaz"},0,"Hawa Mahal is a famous palace in Jaipur.");
        add("Monuments of India","Where is Qutub Minar located?",new String[]{"Delhi","Agra","Hyderabad","Bhopal"},0,"Qutub Minar is in Delhi.");
        add("Monuments of India","Which famous stupa is in Madhya Pradesh?",new String[]{"Sanchi Stupa","Gol Gumbaz","Hawa Mahal","Victoria Memorial"},0,"The Great Stupa at Sanchi is in Madhya Pradesh.");
        add("Monuments of India","Where is the Sun Temple at Konark?",new String[]{"Odisha","Gujarat","Punjab","Kerala"},0,"The Konark Sun Temple is in Odisha.");
        add("Monuments of India","Which famous monument is in Amritsar?",new String[]{"Golden Temple","India Gate","Charminar","Hawa Mahal"},0,"The Golden Temple is in Amritsar.");
        add("Monuments of India","Which famous palace is in Mysuru?",new String[]{"Mysore Palace","Hawa Mahal","Lake Palace","Red Fort"},0,"Mysore Palace is in Karnataka.");
        add("Monuments of India","Where is the Victoria Memorial?",new String[]{"Kolkata","Delhi","Agra","Jaipur"},0,"The Victoria Memorial is in Kolkata.");
        add("Monuments of India","Which fort is in Hyderabad?",new String[]{"Golconda Fort","Red Fort","Agra Fort","Gwalior Fort"},0,"Golconda Fort is in Hyderabad.");
        add("Monuments of India","Which fort is famous in Jaisalmer?",new String[]{"Jaisalmer Fort","Red Fort","Agra Fort","Amer Fort"},0,"Jaisalmer Fort is in Rajasthan.");
        add("Monuments of India","Where are the Ajanta Caves?",new String[]{"Maharashtra","Bihar","Assam","Punjab"},0,"The Ajanta Caves are in Maharashtra.");
        add("Monuments of India","Which famous temple is in Bodh Gaya, Bihar?",new String[]{"Mahabodhi Temple","India Gate","Charminar","Hawa Mahal"},0,"The Mahabodhi Temple is in Bodh Gaya.");
        add("Monuments of India","Which famous temple is at Mahabalipuram?",new String[]{"Shore Temple","Taj Mahal","Qutub Minar","Sanchi Stupa"},0,"The Shore Temple is in Tamil Nadu.");
        add("Monuments of India","Which fort is located in Agra?",new String[]{"Agra Fort","Red Fort","Amer Fort","Golconda Fort"},0,"Agra Fort is in Agra, Uttar Pradesh.");
        add("Monuments of India","Which New Delhi monument honours soldiers?",new String[]{"India Gate","Hawa Mahal","Taj Mahal","Charminar"},0,"India Gate is a war memorial in New Delhi.");
        add("Monuments of India","Where is Amer Fort?",new String[]{"Jaipur","Mumbai","Kochi","Patna"},0,"Amer Fort is near Jaipur in Rajasthan.");
        add("Monuments of India","Which monument in Delhi is a tall brick minaret?",new String[]{"Qutub Minar","Charminar","India Gate","Gateway of India"},0,"Qutub Minar is a historic minaret in Delhi.");
        add("Our Houses","Which house is made from blocks of snow?",new String[]{"Igloo","Tent","Houseboat","Caravan"},0,"An igloo is built from blocks of snow.");
        add("Our Houses","Which home floats on water?",new String[]{"Houseboat","Igloo","Hut","Apartment"},0,"A houseboat is a home that floats on water.");
        add("Our Houses","Which shelter can be moved from place to place?",new String[]{"Caravan","Bungalow","Palace","Flat"},0,"A caravan is a movable home.");
        add("Our Houses","What is a temporary shelter made of cloth called?",new String[]{"Tent","Flat","Palace","Apartment"},0,"A tent is a temporary shelter.");
        add("Our Houses","What is a strong house made with bricks and cement called?",new String[]{"Pucca house","Kutcha house","Tent","Igloo"},0,"A pucca house is built with strong materials.");
        add("Our Houses","What is a simple house made with mud and straw often called?",new String[]{"Kutcha house","Apartment","Bungalow","Houseboat"},0,"A kutcha house may use mud and straw.");
        add("Our Houses","Why do houses in rainy places often have sloping roofs?",new String[]{"So rainwater runs off","To hold water","To make rooms dark","To stop doors opening"},0,"Sloping roofs help rainwater flow down.");
        add("Our Houses","What is a house with many flats called?",new String[]{"Apartment building","Tent","Hut","Igloo"},0,"An apartment building contains many homes.");
        add("Our Houses","What is a house built on tall poles called?",new String[]{"Stilt house","Igloo","Houseboat","Caravan"},0,"Stilt houses are raised above the ground.");
        add("Our Houses","Which room is used for cooking?",new String[]{"Kitchen","Bedroom","Bathroom","Study room"},0,"We cook food in the kitchen.");
        add("Our Houses","Which room is usually used for sleeping?",new String[]{"Bedroom","Kitchen","Garage","Bathroom"},0,"We usually sleep in a bedroom.");
        add("Our Houses","Where do we take a bath?",new String[]{"Bathroom","Kitchen","Balcony","Dining room"},0,"We take a bath in the bathroom.");
        add("Our Houses","Where is a car usually parked at home?",new String[]{"Garage","Kitchen","Bedroom","Verandah"},0,"A garage is used to park a car.");
        add("Our Houses","Which part of a house lets fresh air and sunlight enter?",new String[]{"Window","Wall","Floor","Roof tile"},0,"Windows let in light and fresh air.");
        add("Our Houses","What protects a house from rain and strong sun from above?",new String[]{"Roof","Floor","Doorbell","Stairs"},0,"The roof covers and protects the house.");
        add("Our Houses","What do we use to enter or leave a room?",new String[]{"Door","Window grill","Ceiling","Chimney"},0,"We use a door to enter or leave a room.");
        add("Our Houses","What is a small, simple house in the countryside often called?",new String[]{"Cottage","Skyscraper","Apartment tower","Office"},0,"A cottage is a small, simple house.");
        add("Our Houses","What is a very tall building with many floors called?",new String[]{"Skyscraper","Igloo","Tent","Hut"},0,"A skyscraper is a very tall building.");
        add("Our Houses","Why should we keep our house clean?",new String[]{"To stay healthy","To waste water","To make it dusty","To attract insects"},0,"A clean home helps keep us healthy.");
        add("Our Houses","Which part of a house connects rooms between floors?",new String[]{"Stairs","Window","Roof","Sink"},0,"Stairs help people move between floors.");
        add("Shapes","Which shape has three sides?",new String[]{"Triangle","Square","Circle","Rectangle"},0,"A triangle has three sides.");
        add("Shapes","Which shape has four equal sides?",new String[]{"Square","Triangle","Circle","Oval"},0,"A square has four equal sides.");
        add("Shapes","Which shape has no corners?",new String[]{"Circle","Square","Triangle","Rectangle"},0,"A circle has no corners.");
        add("Shapes","Which 3D shape looks like a ball?",new String[]{"Sphere","Cube","Cone","Cylinder"},0,"A sphere is round like a ball.");
        add("Shapes","Which 3D shape looks like a dice?",new String[]{"Cube","Cone","Sphere","Cylinder"},0,"A cube has six square faces.");
        add("Shapes","Which shape looks like an ice-cream cone?",new String[]{"Cone","Cube","Sphere","Cylinder"},0,"A cone has a circular base and a point.");
        add("Shapes","How many corners does a rectangle have?",new String[]{"Four","Two","Three","Five"},0,"A rectangle has four corners.");
        add("Shapes","Which shape has two long sides and two short sides?",new String[]{"Rectangle","Square","Circle","Triangle"},0,"A rectangle often has two longer and two shorter sides.");
        add("Shapes","Which shape has five sides?",new String[]{"Pentagon","Hexagon","Triangle","Square"},0,"A pentagon has five sides.");
        add("Shapes","Which shape has six sides?",new String[]{"Hexagon","Pentagon","Octagon","Triangle"},0,"A hexagon has six sides.");
        add("Shapes","Which shape has eight sides?",new String[]{"Octagon","Hexagon","Pentagon","Square"},0,"An octagon has eight sides.");
        add("Shapes","Which shape is like an egg?",new String[]{"Oval","Square","Triangle","Cube"},0,"An oval is egg-shaped.");
        add("Shapes","Which 3D shape looks like a tin can?",new String[]{"Cylinder","Cube","Cone","Pyramid"},0,"A cylinder has two circular ends and a curved side.");
        add("Shapes","Which 3D shape has one circular base and a pointed top?",new String[]{"Cone","Sphere","Cube","Cuboid"},0,"A cone has one circular base and a point.");
        add("Shapes","Which shape is used for the face of a standard dice?",new String[]{"Square","Circle","Triangle","Oval"},0,"Each face of a standard dice is a square.");
        add("Shapes","How many sides does a hexagon have?",new String[]{"Six","Five","Seven","Eight"},0,"A hexagon has six sides.");
        add("Shapes","How many sides does an octagon have?",new String[]{"Eight","Six","Five","Four"},0,"An octagon has eight sides.");
        add("Shapes","Which shape has all points equally far from its centre?",new String[]{"Circle","Triangle","Square","Rectangle"},0,"Every point on a circle is the same distance from its centre.");
        add("Shapes","Which 3D shape looks like a brick?",new String[]{"Cuboid","Sphere","Cone","Cylinder"},0,"A brick is usually shaped like a cuboid.");
        add("Shapes","Which 3D shape can roll in every direction like a ball?",new String[]{"Sphere","Cube","Cuboid","Pyramid"},0,"A sphere can roll in any direction.");
        addBookTopics();
    }

    private void addBookTopics() {
        addBookTopic("The Sky", new String[][]{
            {"What do we see in the sky during the day?", "Sun", "Moon", "Stars", "Fish", "The Sun gives us daylight."},
            {"What do we see shining in the sky at night?", "Stars", "Trees", "Cars", "Flowers", "Stars can be seen in the night sky."},
            {"Which object gives us light at night and changes shape?", "Moon", "Sunflower", "Mountain", "Bus", "The Moon appears in different shapes."},
            {"What is a group of stars forming a pattern called?", "Constellation", "River", "Forest", "Island", "A constellation is a pattern of stars."},
            {"What do clouds contain?", "Tiny water droplets", "Sand", "Leaves", "Paper", "Clouds are made of tiny water droplets or ice crystals."},
            {"Which object helps us see faraway stars?", "Telescope", "Spoon", "Clock", "Comb", "A telescope helps us observe faraway objects."},
            {"What is the blue-looking space above us called?", "Sky", "Soil", "Road", "Ocean floor", "We call the space above us the sky."},
        });
        addBookTopic("Mountains, Plains and Seas", new String[][]{
            {"What is a very high landform called?", "Mountain", "Valley", "Pond", "Road", "A mountain is a very high natural landform."},
            {"What is a large area of flat land called?", "Plain", "Mountain", "Cave", "Island", "Plains are broad areas of mostly flat land."},
            {"What is a very large body of salty water called?", "Sea", "Pond", "Well", "Puddle", "Seas contain salty water."},
            {"What is the low land between hills or mountains called?", "Valley", "Plateau", "Desert", "Island", "A valley lies between hills or mountains."},
            {"Which landform is surrounded by water?", "Island", "Plain", "Mountain", "Valley", "An island is land surrounded by water."},
            {"What do we call the top of a mountain?", "Peak", "Beach", "Riverbank", "Plain", "The highest point of a mountain is its peak."},
            {"Which place has sand beside the sea?", "Beach", "Forest", "Valley", "Cave", "A beach is found along the shore."},
        });
        addBookTopic("Weather and Seasons", new String[][]{
            {"What do we use when it rains?", "Umbrella", "Sunglasses only", "Fan", "Blanket", "An umbrella helps keep us dry in rain."},
            {"Which season is usually very hot?", "Summer", "Winter", "Monsoon", "Autumn", "Summer is generally the hottest season."},
            {"Which season is usually cold?", "Winter", "Summer", "Spring", "Monsoon", "Winter is generally the cold season."},
            {"Which season brings much rain in India?", "Monsoon", "Summer", "Winter", "Spring", "The monsoon season brings rain."},
            {"What do we wear to keep warm in winter?", "Woollen sweater", "Swimsuit", "Cotton shorts", "Raincoat only", "Woollen clothes help keep us warm."},
            {"What tells us how hot or cold the air is?", "Temperature", "Shape", "Colour", "Sound", "Temperature tells us how hot or cold it is."},
            {"What should we drink more of on a hot day?", "Water", "Paint", "Oil", "Ink", "Water helps keep our body hydrated."},
        });
        addBookTopic("Plants Around Us", new String[][]{
            {"Which part of a plant takes in water from soil?", "Roots", "Flowers", "Fruits", "Leaves", "Roots absorb water from the soil."},
            {"Which part of most plants makes food?", "Leaves", "Roots", "Flowers", "Seeds", "Leaves make food using sunlight."},
            {"Which part holds a plant upright?", "Stem", "Petal", "Fruit", "Seed", "The stem supports the plant."},
            {"What do seeds grow into?", "New plants", "Stones", "Clouds", "Shells", "Seeds can grow into new plants."},
            {"What do plants need from the Sun?", "Sunlight", "Music", "Plastic", "Soap", "Plants need sunlight to make food."},
            {"Which plant part is often colourful and attracts insects?", "Flower", "Root", "Bark", "Stem", "Flowers can attract pollinators."},
            {"What should we do to help plants grow?", "Water them", "Pull out roots", "Cover with plastic", "Break branches", "Plants need water and care."},
        });
        addBookTopic("Flowers", new String[][]{
            {"Which flower is India's national flower?", "Lotus", "Rose", "Lily", "Tulip", "The lotus is India's national flower."},
            {"Which flower is often red and has thorns on its plant?", "Rose", "Sunflower", "Lotus", "Jasmine", "Rose plants often have thorns."},
            {"Which flower turns its face towards sunlight?", "Sunflower", "Lotus", "Rose", "Marigold", "Sunflowers are known for turning towards sunlight when young."},
            {"Which flower is commonly used to make garlands?", "Marigold", "Cactus flower", "Apple blossom", "Pine cone", "Marigolds are commonly used in garlands."},
            {"Which flower is known for its sweet smell and small white petals?", "Jasmine", "Cactus", "Mushroom", "Fern", "Jasmine flowers are known for their fragrance."},
            {"Which flower grows in water?", "Lotus", "Rose", "Hibiscus", "Marigold", "Lotus grows in ponds and other still water."},
            {"What helps a flower become a fruit?", "Pollination", "Painting", "Freezing", "Cutting", "Pollination helps many flowers develop into fruits."},
        });
        addBookTopic("Fruits and Vegetables", new String[][]{
            {"Which fruit is called the king of fruits in India?", "Mango", "Apple", "Grapes", "Pear", "Mango is often called the king of fruits in India."},
            {"Which vegetable is orange and grows underground?", "Carrot", "Cucumber", "Cabbage", "Cauliflower", "Carrots are orange roots that grow underground."},
            {"Which of these is a leafy vegetable?", "Spinach", "Potato", "Onion", "Apple", "Spinach is a leafy green vegetable."},
            {"Which fruit has many tiny seeds on its outside?", "Strawberry", "Banana", "Orange", "Mango", "Strawberries have tiny seeds on their outer surface."},
            {"Which vegetable is used to make french fries?", "Potato", "Radish", "Peas", "Pumpkin", "French fries are usually made from potatoes."},
            {"Which fruit is usually yellow and curved?", "Banana", "Watermelon", "Plum", "Cherry", "A ripe banana is often yellow and curved."},
            {"Which of these is a citrus fruit?", "Orange", "Potato", "Coconut", "Grapes", "Orange is a citrus fruit."},
        });
        addBookTopic("Animals Around Us", new String[][]{
            {"Which animal is commonly kept as a pet and barks?", "Dog", "Cat", "Cow", "Goat", "Dogs bark."},
            {"Which animal says meow?", "Cat", "Horse", "Duck", "Sheep", "Cats meow."},
            {"Which farm animal gives us milk?", "Cow", "Tiger", "Fox", "Wolf", "Cows give us milk."},
            {"Which animal is known as the ship of the desert?", "Camel", "Elephant", "Horse", "Deer", "Camels are called ships of the desert."},
            {"Which animal has a long trunk?", "Elephant", "Lion", "Rabbit", "Dog", "An elephant has a long trunk."},
            {"Which animal gives us wool?", "Sheep", "Hen", "Duck", "Cat", "Sheep provide wool."},
            {"Which animal is known for hopping and carrying its baby in a pouch?", "Kangaroo", "Giraffe", "Zebra", "Bear", "A kangaroo carries its baby in a pouch."},
        });
        addBookTopic("Land Animals", new String[][]{
            {"Which is the fastest land animal?", "Cheetah", "Elephant", "Tortoise", "Panda", "The cheetah is the fastest land animal."},
            {"Which animal has black and white stripes?", "Zebra", "Lion", "Camel", "Deer", "A zebra has black and white stripes."},
            {"Which is the largest land animal?", "African elephant", "Fox", "Rabbit", "Goat", "The African elephant is the largest land animal."},
            {"Which animal is called the king of the jungle?", "Lion", "Horse", "Cow", "Monkey", "The lion is popularly called the king of the jungle."},
            {"Which animal has a very long neck?", "Giraffe", "Tiger", "Bear", "Pig", "A giraffe has a long neck."},
            {"Which animal carries a hard shell on its back?", "Tortoise", "Deer", "Wolf", "Horse", "A tortoise has a protective shell."},
            {"Which animal sleeps upside down?", "Bat", "Elephant", "Camel", "Giraffe", "Many bats rest hanging upside down."},
        });
        addBookTopic("Animals That Live in Water", new String[][]{
            {"Which animal breathes through gills?", "Fish", "Cat", "Cow", "Hen", "Most fish use gills to take oxygen from water."},
            {"Which is the largest animal on Earth?", "Blue whale", "Dolphin", "Shark", "Octopus", "The blue whale is the largest animal known."},
            {"Which sea animal has eight arms?", "Octopus", "Shark", "Whale", "Turtle", "An octopus has eight arms."},
            {"Which animal is known for jumping out of water and being playful?", "Dolphin", "Camel", "Lion", "Goat", "Dolphins are intelligent, playful sea mammals."},
            {"Which sea animal has a hard shell and flippers?", "Sea turtle", "Jellyfish", "Seahorse", "Starfish", "Sea turtles have shells and flippers."},
            {"Which fish is famous for its sharp teeth?", "Shark", "Goldfish", "Clownfish", "Seahorse", "Some sharks have many sharp teeth."},
            {"Where does a crab usually live?", "Near the sea or in water", "On a tall tree", "In a cupboard", "In a desert tent", "Many crabs live near coasts or in water."},
        });
        addBookTopic("Animals with Wings", new String[][]{
            {"Which bird can copy some human sounds?", "Parrot", "Penguin", "Ostrich", "Kiwi", "Parrots can copy sounds they hear."},
            {"Which bird is known for its beautiful colourful tail?", "Peacock", "Crow", "Sparrow", "Pigeon", "A peacock has colourful tail feathers."},
            {"Which bird hoots at night?", "Owl", "Hen", "Duck", "Parrot", "Owls are often active at night and make a hooting sound."},
            {"Which insect has colourful wings and visits flowers?", "Butterfly", "Ant", "Earthworm", "Snail", "Butterflies have colourful wings."},
            {"Which bird cannot fly and lives in very cold regions?", "Penguin", "Eagle", "Crow", "Parrot", "Penguins cannot fly and are excellent swimmers."},
            {"Which bird is a symbol of peace?", "Dove", "Crow", "Vulture", "Owl", "A dove is commonly used as a symbol of peace."},
            {"Which bird lays eggs in a nest?", "Sparrow", "Cat", "Dog", "Cow", "Sparrows build nests and lay eggs."},
        });
        addBookTopic("Homes of Animals", new String[][]{
            {"Where does a lion live?", "Den", "Kennel", "Stable", "Coop", "A lion may rest in a den."},
            {"What is a bird's home called?", "Nest", "Burrow", "Stable", "Web", "Many birds build nests."},
            {"Where does a rabbit live?", "Burrow", "Kennel", "Hive", "Stable", "Rabbits may live in burrows."},
            {"What is a dog's home called?", "Kennel", "Nest", "Hive", "Den", "A kennel is a shelter for a dog."},
            {"Where do bees live together?", "Beehive", "Stable", "Kennel", "Burrow", "Bees live together in a hive."},
            {"What is a horse's shelter called?", "Stable", "Coop", "Nest", "Web", "A stable is a shelter for horses."},
            {"Where does a spider live and catch insects?", "Web", "Hive", "Stable", "Kennel", "A spider spins a web."},
        });
        addBookTopic("What We Wear", new String[][]{
            {"What do we wear on our feet?", "Shoes", "Gloves", "Cap", "Scarf", "Shoes protect our feet."},
            {"What do we wear when it rains?", "Raincoat", "Woollen cap only", "Sunglasses", "Sandals only", "A raincoat helps keep us dry."},
            {"Which clothes keep us warm in winter?", "Woollen clothes", "Cotton summer clothes", "Swimwear", "Thin paper clothes", "Woollen clothes help keep us warm."},
            {"What do we wear on our head to protect it from the Sun?", "Cap", "Socks", "Belt", "Gloves", "A cap can protect our head from sunlight."},
            {"Which clothing is often worn at school?", "Uniform", "Party costume", "Swimming suit", "Nightdress", "Many schools have a uniform."},
            {"What do we wear on our hands in cold weather?", "Gloves", "Shoes", "Tie", "Belt", "Gloves keep our hands warm."},
            {"What should we wear for comfortable exercise?", "Sports clothes", "Heavy winter coat", "Party dress", "Rain boots indoors", "Comfortable sports clothes help us move."},
        });
        addBookTopic("Cars, Boats and Planes", new String[][]{
            {"Which vehicle travels on roads?", "Car", "Boat", "Ship", "Submarine", "Cars travel on roads."},
            {"Which vehicle travels on water?", "Boat", "Bus", "Bicycle", "Train", "Boats travel on water."},
            {"Which vehicle flies in the sky?", "Aeroplane", "Car", "Scooter", "Tractor", "Aeroplanes fly in the sky."},
            {"Which vehicle carries many people in a city?", "Bus", "Skateboard", "Wheelbarrow", "Toy car", "A bus can carry many passengers."},
            {"Which vehicle runs on railway tracks?", "Train", "Car", "Boat", "Aeroplane", "Trains run on railway tracks."},
            {"Which vehicle is used by firefighters?", "Fire engine", "School bus", "Sailboat", "Bicycle", "Fire engines help firefighters reach fires."},
            {"Which vehicle can travel under water?", "Submarine", "Aeroplane", "Tractor", "Rickshaw", "A submarine can travel underwater."},
        });
        addBookTopic("Jobs", new String[][]{
            {"Who teaches children at school?", "Teacher", "Doctor", "Farmer", "Pilot", "A teacher helps children learn."},
            {"Who treats sick people?", "Doctor", "Chef", "Driver", "Tailor", "A doctor helps sick people."},
            {"Who grows crops?", "Farmer", "Pilot", "Singer", "Postman", "A farmer grows crops."},
            {"Who flies an aeroplane?", "Pilot", "Dentist", "Baker", "Plumber", "A pilot flies an aeroplane."},
            {"Who brings letters to our homes?", "Postperson", "Chef", "Carpenter", "Guard", "A postperson delivers letters."},
            {"Who stitches our clothes?", "Tailor", "Doctor", "Firefighter", "Teacher", "A tailor stitches clothes."},
            {"Who puts out fires?", "Firefighter", "Farmer", "Artist", "Shopkeeper", "Firefighters help put out fires."},
        });
        addBookTopic("Where Are They Going?", new String[][]{
            {"Where does a student go to learn?", "School", "Hospital", "Airport", "Farm", "Students go to school to learn."},
            {"Where do we go to see a doctor?", "Hospital", "Cinema", "Playground", "Library", "A hospital provides medical care."},
            {"Where do we go to buy vegetables?", "Market", "Airport", "School", "Museum", "We buy vegetables at a market."},
            {"Where do people go to catch a train?", "Railway station", "Post office", "Zoo", "Beach", "People board trains at railway stations."},
            {"Where do we borrow books?", "Library", "Garage", "Kitchen", "Stadium", "A library lends books."},
            {"Where do we go to watch a movie?", "Cinema", "Bank", "Farm", "Hospital", "A cinema shows movies."},
            {"Where do aeroplanes take off and land?", "Airport", "Bus stop", "Harbour", "Market", "Aeroplanes use airports."},
        });
        addBookTopic("Fun and Games", new String[][]{
            {"Which game is played with a bat and ball?", "Cricket", "Chess", "Ludo", "Carrom", "Cricket is played with a bat and ball."},
            {"Which game uses black and white squares?", "Chess", "Football", "Swimming", "Hide-and-seek", "Chess is played on a board with black and white squares."},
            {"Which game do we play by kicking a ball into a goal?", "Football", "Badminton", "Carrom", "Ludo", "Players kick the ball to score goals in football."},
            {"Which game uses a shuttlecock?", "Badminton", "Cricket", "Basketball", "Chess", "Badminton is played with a shuttlecock."},
            {"Which game has snakes and ladders?", "Snakes and Ladders", "Hockey", "Tennis", "Football", "Snakes and Ladders is a board game."},
            {"Which game is played by jumping over a rope?", "Skipping", "Chess", "Carrom", "Cricket", "Skipping uses a rope."},
            {"What should we do before playing outdoor games?", "Warm up", "Push friends", "Skip water", "Ignore safety", "Warming up helps prepare our bodies."},
        });
        addBookTopic("Bats and Balls", new String[][]{
            {"Which sport uses a bat and wickets?", "Cricket", "Football", "Hockey", "Swimming", "Cricket uses a bat, ball and wickets."},
            {"How many players are on the field for one cricket team?", "Eleven", "Five", "Seven", "Nine", "A cricket team has eleven players."},
            {"Which sport uses a racket and a small ball over a net?", "Tennis", "Cricket", "Football", "Kabaddi", "Tennis players use rackets and a ball."},
            {"Which sport uses a large ball and a hoop?", "Basketball", "Cricket", "Badminton", "Chess", "Basketball players aim to throw the ball through a hoop."},
            {"What do we use to hit a ball in baseball?", "Bat", "Spoon", "Racket", "Stick of chalk", "A bat is used in baseball."},
            {"Which sport uses a bat and a ball on a table?", "Table tennis", "Football", "Hockey", "Swimming", "Table tennis is played on a table with small bats."},
            {"What should we wear to protect our head while batting?", "Helmet", "Scarf", "Slippers", "Tie", "A helmet protects a batter's head."},
        });
        addBookTopic("Making Music", new String[][]{
            {"Which instrument has black and white keys?", "Piano", "Drum", "Flute", "Cymbals", "A piano has black and white keys."},
            {"Which instrument do we beat with our hands or sticks?", "Drum", "Flute", "Violin", "Harmonium", "A drum makes sound when it is struck."},
            {"Which instrument is played by blowing air?", "Flute", "Tabla", "Drum", "Guitar", "A flute is a wind instrument."},
            {"Which instrument has strings that we pluck?", "Guitar", "Drum", "Trumpet", "Flute", "A guitar has strings."},
            {"Which Indian instrument has two hand-played drums?", "Tabla", "Piano", "Flute", "Violin", "Tabla is a pair of hand drums."},
            {"What do we call a person who sings?", "Singer", "Painter", "Driver", "Farmer", "A singer uses their voice to make music."},
            {"What helps us keep the beat in a song?", "Rhythm", "Colour", "Shape", "Smell", "Rhythm is the pattern of beats in music."},
        });
        addBookTopic("The Five Senses", new String[][]{
            {"Which sense organ helps us see?", "Eyes", "Ears", "Nose", "Tongue", "Our eyes help us see."},
            {"Which sense organ helps us hear?", "Ears", "Eyes", "Skin", "Hands", "Our ears help us hear sounds."},
            {"Which sense organ helps us smell?", "Nose", "Tongue", "Eyes", "Feet", "Our nose helps us smell."},
            {"Which body part helps us taste food?", "Tongue", "Elbow", "Knee", "Hair", "Our tongue helps us taste."},
            {"Which sense helps us feel hot, cold and touch?", "Touch", "Hearing", "Sight", "Smell", "Our skin helps us feel touch and temperature."},
            {"What do we use to listen to music?", "Ears", "Nose", "Eyes", "Teeth", "We hear music with our ears."},
            {"Which sense helps us know a flower smells sweet?", "Smell", "Sight", "Hearing", "Touch", "Our nose helps us smell a flower."},
        });
        addBookTopic("Materials", new String[][]{
            {"What material is a window often made of?", "Glass", "Cotton", "Wool", "Paper", "Many windows are made of glass."},
            {"What material comes from sheep?", "Wool", "Plastic", "Glass", "Iron", "Sheep provide wool."},
            {"Which material is used to make many books?", "Paper", "Stone", "Rubber", "Glass", "Paper is used to make many books."},
            {"Which material is strong and used to make gates?", "Metal", "Cotton", "Paper", "Wool", "Metal is strong and is used for gates."},
            {"Which material comes from trees and is used for furniture?", "Wood", "Glass", "Plastic", "Wool", "Wood comes from trees."},
            {"Which material can stretch and is used in rubber bands?", "Rubber", "Glass", "Stone", "Paper", "Rubber can stretch."},
            {"Which material is soft and used to make many clothes?", "Cotton", "Brick", "Steel", "Glass", "Cotton is a soft natural fibre."},
        });
        addBookTopic("Things We Use", new String[][]{
            {"Which object helps us tell the time?", "Clock", "Plate", "Pillow", "Shoe", "A clock tells us the time."},
            {"Which object do we use to write with?", "Pencil", "Spoon", "Comb", "Cup", "We use a pencil to write."},
            {"Which object helps us cut paper?", "Scissors", "Pillow", "Bottle", "Brush", "Scissors are used to cut paper."},
            {"Which object do we use to clean our teeth?", "Toothbrush", "Fork", "Ruler", "Eraser", "A toothbrush cleans our teeth."},
            {"Which object helps us see our reflection?", "Mirror", "Book", "Bag", "Chair", "A mirror shows our reflection."},
            {"Which object keeps water for drinking?", "Bottle", "Pencil", "Shoe", "Toy car", "A bottle can hold drinking water."},
            {"Which object helps us measure a line?", "Ruler", "Spoon", "Plate", "Blanket", "A ruler measures length."},
        });
        addBookTopic("Computers", new String[][]{
            {"Which part of a computer shows pictures and words?", "Monitor", "Mouse", "Keyboard", "Speaker", "The monitor displays pictures and words."},
            {"Which device helps us type letters?", "Keyboard", "Monitor", "Speaker", "Printer", "We type using a keyboard."},
            {"Which device moves the pointer on a computer?", "Mouse", "Printer", "Speaker", "Monitor", "A mouse moves the pointer."},
            {"Which machine prints words on paper?", "Printer", "Monitor", "Mouse", "Keyboard", "A printer prints on paper."},
            {"What do we use to listen to sound from a computer?", "Speakers", "Keyboard", "Mouse pad", "Printer", "Speakers play sound."},
            {"Which part is often called the brain of the computer?", "CPU", "Monitor", "Mouse", "Speaker", "The CPU processes instructions."},
            {"What should we do before using a computer?", "Use it with an adult's guidance", "Eat over the keyboard", "Pull the wires", "Touch wet hands to it", "Children should use devices safely with adult guidance."},
        });
        addBookTopic("Stories", new String[][]{
            {"Who is the main person or animal in a story called?", "Character", "Page number", "Cover", "Title only", "A character takes part in a story."},
            {"What do we call the place where a story happens?", "Setting", "Ending", "Letter", "Picture frame", "The setting is where a story takes place."},
            {"What do we learn from a story?", "A message or lesson", "A shoe size", "A weather report", "A price tag", "Many stories teach us a lesson."},
            {"What is the beginning of a story?", "The part that starts it", "The last page only", "The book cover", "The answer key", "The beginning introduces the story."},
            {"Who writes a story?", "Author", "Reader only", "Printer only", "Shopkeeper", "An author writes a story."},
            {"What do pictures help us do in a storybook?", "Understand the story", "Cook food", "Measure height", "Tell temperature", "Pictures help us understand what is happening."},
            {"What should we do after reading a story?", "Think about what happened", "Tear the pages", "Hide the book", "Draw on every page", "Thinking about a story helps us understand it."},
        });
        addBookTopic("Rhymes", new String[][]{
            {"What is a rhyme?", "Words with similar ending sounds", "Words with opposite meanings", "A number", "A drawing", "Rhyming words have similar ending sounds."},
            {"Which word rhymes with cat?", "Hat", "Dog", "Sun", "Pen", "Cat and hat rhyme."},
            {"Which word rhymes with sun?", "Fun", "Tree", "Book", "Cup", "Sun and fun rhyme."},
            {"Which word rhymes with cake?", "Lake", "Ball", "Fish", "Moon", "Cake and lake rhyme."},
            {"Which word rhymes with star?", "Car", "Tree", "Hen", "Cup", "Star and car rhyme."},
            {"What do we often clap to in a rhyme?", "The beat", "The colour", "The smell", "The size", "Rhymes often have a rhythm or beat."},
            {"What can help us remember a rhyme?", "Saying it aloud", "Closing the book forever", "Hiding the words", "Skipping every line", "Saying a rhyme aloud helps us remember it."},
        });
        addBookTopic("Story Creatures", new String[][]{
            {"Which creature is a horse with a horn in stories?", "Unicorn", "Dragon", "Mermaid", "Giant", "A unicorn is a mythical horse-like creature with one horn."},
            {"Which story creature is often shown breathing fire?", "Dragon", "Fairy", "Mermaid", "Elf", "Dragons are imaginary creatures in many stories."},
            {"Which imaginary creature is half human and half fish?", "Mermaid", "Unicorn", "Giant", "Dwarf", "A mermaid is shown with a human upper body and fish tail."},
            {"Which tiny magical creature is often shown with wings?", "Fairy", "Dinosaur", "Shark", "Camel", "Fairies are imaginary magical beings."},
            {"Which huge imaginary person appears in many fairy tales?", "Giant", "Mouse", "Sparrow", "Frog", "A giant is a very large imaginary person."},
            {"Which creature changes from a frog-like tadpole as it grows?", "Frog", "Dragon", "Unicorn", "Mermaid", "A frog is a real animal, not a mythical creature."},
            {"Are dragons real animals?", "No, they are imaginary", "Yes, they live in every garden", "They are birds", "They are fish", "Dragons are imaginary creatures in stories."},
        });
        addBookTopic("Cartoons and Movies", new String[][]{
            {"Who makes drawings move in a cartoon?", "Animation", "Gardening", "Cooking", "Painting a wall", "Animation makes drawings or models appear to move."},
            {"What do we call the people who act in a movie?", "Actors", "Farmers", "Pilots", "Tailors", "Actors perform in movies."},
            {"Where do many people watch movies on a big screen?", "Cinema", "Library", "Hospital", "Farm", "A cinema is a place to watch films."},
            {"What should we do if a cartoon shows unsafe behaviour?", "Not copy it", "Copy every action", "Try dangerous stunts", "Ignore adults", "We should not copy unsafe actions from cartoons."},
            {"What tells us the name of a movie?", "Title", "Ticket colour", "Seat number", "Screen size", "The title is the name of a movie."},
            {"Who directs a movie?", "Director", "Audience", "Ticket seller", "Driver", "A director guides how a movie is made."},
            {"What should we choose to watch?", "Age-appropriate programmes", "Anything without asking", "Only very loud videos", "Unknown links", "Children should watch age-appropriate content with guidance."},
        });
        addBookTopic("Sounds", new String[][]{
            {"What makes a sound when we clap?", "Our hands", "Our hair", "Our shoes only", "Our shadow", "Clapping hands makes a sound."},
            {"Which animal makes a moo sound?", "Cow", "Cat", "Dog", "Duck", "A cow says moo."},
            {"Which object rings when someone calls?", "Telephone", "Pillow", "Plate", "Book", "A telephone rings to alert us to a call."},
            {"What do we call a sound that is too loud and unwanted?", "Noise", "Music", "Silence", "Whisper", "Unwanted loud sound is noise."},
            {"Which instrument makes a sound when its strings are plucked?", "Guitar", "Drum", "Bell", "Flute", "A guitar makes sound from vibrating strings."},
            {"What do we use to hear sounds?", "Ears", "Eyes", "Nose", "Tongue", "Our ears help us hear."},
            {"What should we do near very loud sounds?", "Protect our ears and move away", "Stand next to the speaker", "Shout louder", "Put objects in our ears", "Very loud sounds can hurt our hearing."},
        });
        addBookTopic("How Many?", new String[][]{
            {"How many days are there in a week?", "Seven", "Five", "Ten", "Twelve", "There are seven days in a week."},
            {"How many months are there in a year?", "Twelve", "Ten", "Seven", "Four", "There are twelve months in a year."},
            {"How many legs does a spider have?", "Eight", "Six", "Four", "Two", "A spider has eight legs."},
            {"How many wheels does a bicycle usually have?", "Two", "One", "Three", "Four", "A bicycle usually has two wheels."},
            {"How many sides does a triangle have?", "Three", "Four", "Five", "Six", "A triangle has three sides."},
            {"How many fingers are on one hand, including the thumb?", "Five", "Four", "Six", "Ten", "One hand has five digits."},
            {"How many eyes do most people have?", "Two", "One", "Three", "Four", "Most people have two eyes."},
        });
        addBookTopic("Pairs", new String[][]{
            {"Which two things make a pair of shoes?", "Left shoe and right shoe", "Two hats", "Two books", "Two spoons", "Shoes are usually used as a left-right pair."},
            {"Which two things make a pair of gloves?", "One for each hand", "Two socks", "Two caps", "Two plates", "Gloves are worn on both hands."},
            {"Which two things make a pair of socks?", "One for each foot", "Two shirts", "Two bags", "Two cups", "Socks are worn on both feet."},
            {"Which two body parts help us see as a pair?", "Eyes", "Ears", "Hands", "Feet", "We have two eyes."},
            {"Which two body parts help us hear as a pair?", "Ears", "Noses", "Mouths", "Chins", "We have two ears."},
            {"Which two things are a matching pair?", "Two identical mittens", "A spoon and a shoe", "A book and a banana", "A cup and a tree", "A matching pair has two things that go together."},
            {"If you have one pair of apples, how many apples do you have?", "Two", "One", "Three", "Four", "One pair means two."},
        });
        addBookTopic("Day and Night", new String[][]{
            {"What gives us daylight?", "Sun", "Moon", "Stars", "Lamp post", "The Sun lights our day."},
            {"When do we usually see many stars?", "At night", "At noon", "At breakfast only", "In a cupboard", "Stars are easier to see at night."},
            {"What do many people do at night?", "Sleep", "Go to school", "Eat breakfast", "Watch sunrise", "Many people sleep at night."},
            {"What do we call the time when the Sun rises?", "Morning", "Midnight", "Evening", "Night", "Sunrise happens in the morning."},
            {"What do we call the time when the Sun sets?", "Evening", "Morning", "Noon", "Midnight", "Sunset happens in the evening."},
            {"Which object can we see in the sky during both day and night sometimes?", "Moon", "Rainbow only", "Streetlight", "Cloud shadow", "The Moon can sometimes be seen during the day too."},
            {"Why does day and night happen?", "Earth spins", "The Sun switches off", "The Moon makes darkness", "Clouds cover the Earth", "Earth's rotation causes day and night."},
        });
        addBookTopic("Odd One Out", new String[][]{
            {"Which one is not a fruit?", "Carrot", "Apple", "Mango", "Banana", "Carrot is a vegetable; the others are fruits."},
            {"Which one is not a bird?", "Tiger", "Parrot", "Crow", "Peacock", "Tiger is a mammal, not a bird."},
            {"Which one is not used for writing?", "Spoon", "Pencil", "Pen", "Crayon", "A spoon is not a writing tool."},
            {"Which one does not belong with water transport?", "Aeroplane", "Boat", "Ship", "Ferry", "An aeroplane travels in the air."},
            {"Which one is not a season?", "Table", "Summer", "Winter", "Monsoon", "A table is an object, not a season."},
            {"Which one is not a sense organ?", "Elbow", "Eye", "Ear", "Nose", "The elbow is not a sense organ."},
            {"Which one is not a shape?", "Banana", "Circle", "Square", "Triangle", "Banana is a fruit, not a geometric shape."},
        });
        addBookTopic("My India", new String[][]{
            {"What is the capital of India?", "New Delhi", "Mumbai", "Kolkata", "Chennai", "New Delhi is the capital of India."},
            {"What is the currency of India?", "Indian rupee", "Dollar", "Euro", "Yen", "The Indian rupee is India's currency."},
            {"What is the national flag of India called?", "Tiranga", "Union Jack", "Maple Leaf", "Stars and Stripes", "India's national flag is called the Tiranga."},
            {"Which is the national animal of India?", "Bengal tiger", "Lion", "Elephant", "Horse", "The Bengal tiger is India's national animal."},
            {"Which is the national bird of India?", "Peacock", "Parrot", "Crow", "Eagle", "The Indian peacock is the national bird."},
            {"Which is the national flower of India?", "Lotus", "Rose", "Lily", "Tulip", "The lotus is India's national flower."},
            {"What is the national anthem of India?", "Jana Gana Mana", "Vande Mataram", "Twinkle Twinkle", "Happy Birthday", "Jana Gana Mana is India's national anthem."},
        });
        addBookTopic("Famous Indians", new String[][]{
            {"Who is known as the Father of the Nation in India?", "Mahatma Gandhi", "Jawaharlal Nehru", "Sardar Patel", "Bhagat Singh", "Mahatma Gandhi is widely called the Father of the Nation in India."},
            {"Who was India's first Prime Minister?", "Jawaharlal Nehru", "Mahatma Gandhi", "A. P. J. Abdul Kalam", "Sardar Patel", "Jawaharlal Nehru was India's first Prime Minister."},
            {"Who was known as the Iron Man of India?", "Sardar Vallabhbhai Patel", "Rabindranath Tagore", "C. V. Raman", "Sachin Tendulkar", "Sardar Patel is known as the Iron Man of India."},
            {"Who was India's first woman Prime Minister?", "Indira Gandhi", "Sarojini Naidu", "Kalpana Chawla", "Mother Teresa", "Indira Gandhi was India's first woman Prime Minister."},
            {"Who was a famous Indian scientist and former President known as the Missile Man?", "A. P. J. Abdul Kalam", "C. V. Raman", "Homi Bhabha", "Vikram Sarabhai", "Dr A. P. J. Abdul Kalam was known as the Missile Man of India."},
            {"Who wrote India's national anthem?", "Rabindranath Tagore", "Bankim Chandra Chatterjee", "Premchand", "Sarojini Naidu", "Rabindranath Tagore wrote Jana Gana Mana."},
            {"Who was a famous Indian woman astronaut?", "Kalpana Chawla", "Indira Gandhi", "Sarojini Naidu", "M. S. Subbulakshmi", "Kalpana Chawla was an Indian-born astronaut."},
        });
        addBookTopic("Reading Signs", new String[][]{
            {"What does a red traffic light mean?", "Stop", "Go faster", "Turn anywhere", "Play", "A red traffic light means stop."},
            {"What does a green traffic light mean?", "Go when safe", "Stop forever", "Run across", "Park anywhere", "Green means go when the road is clear and safe."},
            {"What does a sign with a walking person usually show?", "Pedestrian crossing", "No food", "Airport", "Hospital bed", "It marks a place where people may cross the road."},
            {"What does a sign with the letter P crossed out mean?", "No parking", "Parking allowed", "Playground", "Pet shop", "A crossed-out P means no parking."},
            {"What does a sign with a hospital symbol tell us?", "Hospital nearby", "Zoo nearby", "Beach nearby", "Cinema nearby", "A hospital sign points to medical help."},
            {"Why should we read signs on the road?", "To stay safe", "To decorate the road", "To play games", "To make noise", "Road signs give safety instructions and information."},
            {"What should we do before crossing a road?", "Look both ways and use a crossing", "Run without looking", "Close our eyes", "Play on the road", "Look both ways and cross at a safe crossing."},
        });
        addBookTopic("Houses of Prayer", new String[][]{
            {"Where do Hindus commonly worship?", "Temple", "Mosque", "Church", "Gurdwara", "A temple is a place of worship for many Hindus."},
            {"Where do Muslims commonly pray?", "Mosque", "Temple", "Church", "Gurdwara", "A mosque is a place where Muslims pray."},
            {"Where do Christians commonly pray?", "Church", "Temple", "Mosque", "Gurdwara", "A church is a place of worship for Christians."},
            {"Where do Sikhs commonly worship?", "Gurdwara", "Church", "Mosque", "Temple", "A gurdwara is a Sikh place of worship."},
            {"What should we do when visiting a place of worship?", "Be respectful and quiet", "Shout loudly", "Run around", "Make a mess", "We should behave respectfully in places of worship."},
            {"What should we do before entering some places of worship?", "Follow the place's rules", "Ignore signs", "Wear muddy shoes everywhere", "Push others", "Different places of worship have different customs and rules."},
            {"Can people of different faiths deserve respect?", "Yes, everyone deserves respect", "No", "Only friends", "Only adults", "We should respect people of all faiths."},
        });
        addBookTopic("Homes, Forts, Towers and Bridges", new String[][]{
            {"What is a strong building where kings lived and stayed safe called?", "Fort", "Tent", "Shop", "School", "A fort was built to protect people and rulers."},
            {"What is a very tall structure often used to see far away called?", "Tower", "Pond", "Tunnel", "Garden", "A tower is a tall structure."},
            {"What helps people cross over a river or road?", "Bridge", "Wall", "Roof", "Fence", "A bridge helps people cross an obstacle."},
            {"Which famous fort is in Delhi?", "Red Fort", "Golden Temple", "India Gate", "Charminar", "The Red Fort is a famous monument in Delhi."},
            {"Which famous bridge connects places across the sea in Mumbai?", "Bandra-Worli Sea Link", "Howrah Bridge", "Lakshman Jhula", "Pamban Bridge", "The Bandra-Worli Sea Link is a well-known sea bridge in Mumbai."},
            {"What do we call a small bridge for people to walk across?", "Footbridge", "Railway engine", "Tunnel", "Chimney", "A footbridge is made for people walking."},
            {"Why were forts built long ago?", "For safety and defence", "For swimming", "For growing crops", "For flying planes", "Forts helped protect towns and rulers."},
        });
    }

    // Each textbook chapter gets 21 practice items from seven core facts.
    // Wording changes across three prompts; answers and explanations stay child-friendly.
    private void addBookTopic(String topic, String[][] facts) {
        String[] starts = new String[]{"", "Choose the correct answer: ", "Think and answer: "};
        for (String[] f : facts) {
            for (String start : starts) {
                add(topic, start + f[0], new String[]{f[1], f[2], f[3], f[4]}, 0, f[5]);
            }
        }
    }
    private void add(String t, String q, String[] o, int a, String e) {
        allQuestions.add(new Question(t, q, o, a, e));
    }

    private void base() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(page);

        TextView brand = label("🌈  LEARNING WORLD", 19, ink, true);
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
        addHero("🌈 LEARNING WORLD", "Choose who is learning today!");
        addCard("🌸  HARISHRI", "UKG Adventure • Letters, sounds, counting, Hindi and writing", 0xFFFFF0F5);
        Button h = bigButton("START HARISHRI'S WORLD", pink);
        content.addView(h, match()); h.setOnClickListener(v -> { selectedProfile="Harishri"; showLearningHome(); });
        addGap(content, 12);
        addCard("🚀  TWINKLE", "Advanced Adventure • Reading, spelling, tables, Maths, Hindi and GK", 0xFFEFEAFF);
        Button t = bigButton("START TWINKLE'S WORLD", purple);
        content.addView(t, match()); t.setOnClickListener(v -> { selectedProfile="Twinkle"; showLearningHome(); });
        addGap(content, 14);
        addCard("🔒  Safe learning", "Offline activities • No YouTube • No ads • No endless scrolling", 0xFFEFFFF7);
    }

    private void showLearningHome() {
        base();
        boolean h = selectedProfile.equals("Harishri");
        addHero("Hello, " + selectedProfile + "! 🌟", h ? "Your UKG learning adventure starts here!" : "Ready for your next learning adventure?");
        int stars = progressStore.getInt(selectedProfile + "_stars", 0);
        int streak = progressStore.getInt(selectedProfile + "_streak", 0);
        int todayCount = progressStore.getInt(selectedProfile + "_today_count", 0);
        String rank = stars >= 100 ? "Learning Legend" : stars >= 50 ? "Bright Explorer" : stars >= 20 ? "Curious Learner" : "Rising Star";
        addCard("⭐  YOUR STARS: " + stars + "   🏅 " + rank,
                "🔥 " + streak + " day learning streak • Keep practising to unlock new badges.", 0xFFFFF6D9);
        addCard("🎯  TODAY'S GOAL: " + Math.min(todayCount, 3) + " / 3 lessons",
                todayCount >= 3 ? "Amazing! Today's learning goal is complete. Take a happy break!" : "Complete three short lessons to finish today's learning goal.", 0xFFEFF5FF);
        ProgressBar dailyBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        dailyBar.setMax(3); dailyBar.setProgress(Math.min(todayCount, 3));
        dailyBar.setProgressTintList(android.content.res.ColorStateList.valueOf(green));
        content.addView(dailyBar, new LinearLayout.LayoutParams(-1, dp(10))); addGap(content, 12);
        Button daily = bigButton("🎁  PLAY TODAY'S MIXED QUEST", pink);
        content.addView(daily, match()); daily.setOnClickListener(v -> { currentModule = "Daily Quest"; playLearningGame("🎁 Daily Mixed Quest", buildDailyQuest()); });
        addGap(content, 12);
        addCard("🗺️  Choose an island", "Complete little challenges to unlock new learning adventures.", 0xFFEFF5FF);
        moduleButton("🔤  ENGLISH ISLAND", "Phonics • Reading • Spelling", 0xFFEAF4FF, "English");
        moduleButton("🔢  MATHS KINGDOM", "Counting • Add • Subtract • Tables", 0xFFFFF2DE, "Maths");
        if (!h) {
            LinearLayout puzzles = cardBox(0xFFEAF8EF);
            puzzles.addView(label("🧩  BRAIN GAMES & SHAPE LAB", 19, ink, true));
            addGap(puzzles, 5);
            puzzles.addView(label("Finger-control maze • Broken-picture shape building • Drag & drop", 14, muted, false));
            content.addView(puzzles, match()); addGap(content, 10);
            puzzles.setOnClickListener(v -> showPuzzleHub());
        }
        moduleButton("🌺  HINDI GARDEN", "वर्णमाला • मात्राएँ • शब्द • वाक्य", 0xFFFFEFF5, "Hindi");
        moduleButton("✏️  WRITING STUDIO", "Trace • Draw • Write", 0xFFEFFFF4, "Writing");
        moduleButton("🧭  GK EXPLORER", "Animals • India • Body • Festivals", 0xFFF0EDFF, "GK");
        addGap(content, 8);
        Button sound = bigButton(soundEnabled ? "🔊 SOUND: ON" : "🔇 SOUND: OFF", sky);
        content.addView(sound, match()); sound.setOnClickListener(v -> {
            soundEnabled = !soundEnabled;
            progressStore.edit().putBoolean("sound_enabled", soundEnabled).apply();
            showLearningHome();
        });
        addGap(content, 8);
        Button parent = bigButton("👨‍👩‍👧 PARENT PROGRESS", sky);
        content.addView(parent, match()); parent.setOnClickListener(v -> showParentProgress());
        addGap(content, 8);
        Button back = bigButton("← CHANGE PROFILE", ink);
        content.addView(back, match()); back.setOnClickListener(v -> showHome());
    }


    private void showPuzzleHub() {
        puzzleBoardActive = false;
        puzzleHubActive = true;
        base();
        Button hubBack = bigButton("← BACK TO TWINKLE", ink);
        content.addView(hubBack, match()); hubBack.setOnClickListener(v -> { puzzleHubActive=false; showLearningHome(); });
        addGap(content, 8);
        addHero("🧩 Twinkle's Brain Games", "Little challenges for clever thinking!");
        addCard("🧭 Maze Explorer", "Use your finger to guide the little star through the maze. Find the finish!", 0xFFEAF4FF);
        Button maze = bigButton("▶ PLAY THE MAZE", purple);
        content.addView(maze, match()); maze.setOnClickListener(v -> showPuzzleBoard(true));
        addGap(content, 12);
        addCard("🧩 Shape Builder", "Broken picture ke colourful pieces ko finger se drag karke jodo.", 0xFFFFF2DE);
        Button shapes = bigButton("▶ PLAY SHAPE PUZZLE", green);
        content.addView(shapes, match()); shapes.setOnClickListener(v -> showPuzzleBoard(false));
        addGap(content, 12);
        addText("Learn by moving, trying and discovering. No timer and no pressure!", 14, muted, false, Gravity.CENTER);
    }

    private void showPuzzleBoard(boolean mazeMode) {
        showPuzzleBoard(mazeMode, 1);
    }

    private void showPuzzleBoard(boolean mazeMode, int requestedLevel) {
        activePuzzleIsMaze = mazeMode;
        activePuzzleLevel = Math.max(1, Math.min(20, requestedLevel));
        puzzleHubActive = false;
        puzzleBoardActive = true;
        base();
        Button pageBack = bigButton("← BACK TO PUZZLE GAMES", ink);
        content.addView(pageBack, match());
        pageBack.setOnClickListener(v -> { puzzleBoardActive=false; showPuzzleHub(); });
        addGap(content, 6);
        addHero(mazeMode ? "🧭 Maze Explorer • Level " + activePuzzleLevel : "🧩 Shape Builder • Level " + activePuzzleLevel,
                mazeMode ? "Finger se raasta follow karo aur ghar tak pahucho!" : "HOUSE (घर): named pieces ko drag karke jodo!");
        PuzzleBoardView board = new PuzzleBoardView(mazeMode, activePuzzleLevel);
        content.addView(board, new LinearLayout.LayoutParams(-1, dp(430)));
        addGap(content, 8);
        LinearLayout levelNav = new LinearLayout(this); levelNav.setOrientation(LinearLayout.HORIZONTAL);
        Button previous = bigButton("← PREVIOUS", sky);
        Button next = bigButton(mazeMode ? (activePuzzleLevel == 20 ? "🏆 FINISHED" : "NEXT →") : "HOUSE PARTS", green);
        levelNav.addView(previous, new LinearLayout.LayoutParams(0, dp(52), 1));
        levelNav.addView(next, new LinearLayout.LayoutParams(0, dp(52), 1));
        content.addView(levelNav, match());
        previous.setEnabled(activePuzzleLevel > 1);
        previous.setOnClickListener(v -> showPuzzleBoard(mazeMode, activePuzzleLevel - 1));
        next.setEnabled(mazeMode && activePuzzleLevel < 20);
        if (mazeMode) next.setOnClickListener(v -> showPuzzleBoard(true, activePuzzleLevel + 1));
        Button reset = bigButton("↻ RESTART THIS LEVEL", purple);
        content.addView(reset, match()); reset.setOnClickListener(v -> showPuzzleBoard(mazeMode, activePuzzleLevel));
        Button back = bigButton("← PUZZLE GAMES", ink);
        content.addView(back, match()); back.setOnClickListener(v -> { puzzleBoardActive=false; showPuzzleHub(); });
    }

    private class PuzzleBoardView extends View {
        private final Paint p = new Paint(3);
        private final boolean mazeMode;
        private int level = 1;
        private float pulse = 1f;
        private final int[] colors = {0xFFEF6C8F,0xFF5B9FE8,0xFFFFB547,0xFF39A982,0xFF9A78D5,0xFF49B8C4};
        private final String[] names = {"CIRCLE","SQUARE","TRIANGLE","SPHERE","CUBE","CONE"};
        private final float[] sx = new float[6], sy = new float[6], tx = new float[6], ty = new float[6];
        private final boolean[] placed = new boolean[6];
        private final int[] targetSlot = {3,0,5,2,4,1};
        private int selectedShape = -1, mazeX = 0, mazeY = 0, mazeMoves = 0;
        private boolean mazeWon = false;
        private int shapePiecesDone = 0;
        private float celebrationScale = 1f;
        private float dragX, dragY;
        private final int[][] open = new int[7][7];
        PuzzleBoardView(boolean maze, int requestedLevel) { super(MainActivity.this); mazeMode=maze; level=requestedLevel; setLayerType(View.LAYER_TYPE_SOFTWARE,null); if(mazeMode) generateMaze(level); }
        private void generateMaze(int seed) {
            // Deterministic randomized depth-first maze: every level has a connected route.
            for(int y=0;y<7;y++) for(int x=0;x<7;x++) open[y][x]=0;
            boolean[][] visited=new boolean[7][7];
            java.util.Random random=new java.util.Random(7919L*seed+37);
            java.util.ArrayList<int[]> stack=new java.util.ArrayList<>();
            stack.add(new int[]{0,0}); visited[0][0]=true; open[0][0]=1;
            int[][] dirs={{1,0},{-1,0},{0,1},{0,-1}};
            while(!stack.isEmpty()) {
                int[] cur=stack.get(stack.size()-1); java.util.ArrayList<int[]> choices=new java.util.ArrayList<>();
                for(int[] d:dirs){int nx=cur[0]+d[0],ny=cur[1]+d[1];if(nx>=0&&nx<7&&ny>=0&&ny<7&&!visited[ny][nx])choices.add(d);}
                if(choices.isEmpty()){stack.remove(stack.size()-1);continue;}
                int[] d=choices.get(random.nextInt(choices.size()));int nx=cur[0]+d[0],ny=cur[1]+d[1];
                visited[ny][nx]=true;open[ny][nx]=1;stack.add(new int[]{nx,ny});
            }
            // Open a few extra connections on later levels to vary the challenge.
            int extras=Math.min(10,seed/2);
            for(int i=0;i<extras;i++){int x=random.nextInt(7),y=random.nextInt(7);if((x+y)%2==0)open[y][x]=1;}
            mazeX=0;mazeY=0;mazeMoves=0;mazeWon=false;
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); c.drawColor(0xFFF8F7FF);
            if (mazeMode) drawMaze(c); else drawShapes(c);
        }
        private void text(Canvas c,String t,float x,float y,int size,int color,boolean bold) {
            p.setColor(color); p.setTextSize(dp(size)); p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT); p.setStyle(Paint.Style.FILL); c.drawText(t,x,y,p);
        }
        private void drawMaze(Canvas c) {
            float cell=Math.min((getWidth()-dp(36))/7f,(getHeight()-dp(95))/7f), left=(getWidth()-cell*7)/2f, top=dp(42);
            text(c,"LEVEL "+level+" / 20   START ⭐",left,dp(25),13,ink,true);
            for(int y=0;y<7;y++) for(int x=0;x<7;x++) {
                float l=left+x*cell,t=top+y*cell;
                p.setStyle(Paint.Style.FILL); p.setColor(open[y][x]==1?0xFFD9E5F4:0xFF59627F); c.drawRoundRect(l+2,t+2,l+cell-2,t+cell-2,dp(5),dp(5),p);
                if(x==6&&y==6) { p.setColor(0xFFB8E8C9); c.drawRoundRect(l+2,t+2,l+cell-2,t+cell-2,dp(5),dp(5),p); text(c,"🏠",l+cell*.25f,t+cell*.68f,20,green,true); }
            }
            float px=left+mazeX*cell+cell/2, py=top+mazeY*cell+cell/2;
            p.setColor(0xFFFFC83D); c.drawCircle(px,py,cell*.32f,p); text(c,"★",px-cell*.18f,py+cell*.16f,18,ink,true);
            text(c,mazeWon?"YOU DID IT! 🎉":"Moves: "+mazeMoves+"   Follow the open path",dp(18),getHeight()-dp(18),14,mazeWon?green:ink,true);
        }
        private void drawShape(Canvas c,int i,float x,float y,float r,boolean ghost) {
            p.setColor(colors[i]); p.setStyle(Paint.Style.FILL); p.setStrokeWidth(dp(2));
            if(i==0) c.drawCircle(x,y,r,p);
            else if(i==3) { c.drawCircle(x,y,r,p); p.setColor(0x66FFFFFF); c.drawCircle(x-r*.32f,y-r*.32f,r*.22f,p); }
            else if(i==1) c.drawRect(x-r,y-r,x+r,y+r,p);
            else if(i==4) { c.drawRect(x-r,y-r,x+r,y+r,p); p.setStyle(Paint.Style.STROKE);p.setColor(0xFF35415F);c.drawLine(x-r,y-r,x-r*.45f,y-r*1.35f,p);c.drawLine(x+r,y-r,x+r*1.55f,y-r*1.35f,p);c.drawLine(x-r*.45f,y-r*1.35f,x+r*1.55f,y-r*1.35f,p);c.drawLine(x+r*1.55f,y-r*1.35f,x+r,y-r,p); }
            else if(i==2) { Path path=new Path(); path.moveTo(x,y-r); path.lineTo(x+r,y+r); path.lineTo(x-r,y+r); path.close(); c.drawPath(path,p); }
            else { Path path=new Path(); path.moveTo(x,y-r);path.lineTo(x+r,y+r*.7f);path.lineTo(x-r,y+r*.7f);path.close();c.drawPath(path,p);p.setStyle(Paint.Style.STROKE);p.setColor(0xFF35415F);c.drawOval(x-r,y+r*.48f,x+r,y+r*.9f,p); }
        }
        private void drawShapes(Canvas c) {
            // A friendly tangram-style house assembled from six separate pieces.
            text(c,"SHAPE ASSEMBLY  •  HOUSE (घर)",dp(16),dp(25),15,ink,true);
            text(c,"Find each piece by its name and join it",dp(16),dp(48),11,muted,false);
            float cx=getWidth()/2f, top=dp(95), unit=Math.min(getWidth()/5.4f,dp(68));
            float roofY=top+unit*.9f, bodyY=top+unit*2.55f;
            // Soft target silhouette and dotted piece outlines.
            p.setStyle(Paint.Style.FILL); p.setColor(0xFFE8EAF7);
            Path silhouette=new Path(); silhouette.moveTo(cx,top); silhouette.lineTo(cx+unit*2,roofY); silhouette.lineTo(cx+unit*1.65f,roofY); silhouette.lineTo(cx+unit*1.65f,bodyY+unit); silhouette.lineTo(cx-unit*1.65f,bodyY+unit); silhouette.lineTo(cx-unit*1.65f,roofY); silhouette.lineTo(cx-unit*2,roofY); silhouette.close(); c.drawPath(silhouette,p);
            p.setColor(0xFFB9BED8); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2)); c.drawRoundRect(cx-unit*1.65f,roofY,cx+unit*1.65f,bodyY+unit,dp(8),dp(8),p);
            text(c,"DRAG EACH PIECE INTO THE SHADOW",dp(18),bodyY+unit+dp(28),11,muted,true);
            // Six parts: roof halves, two wall halves, door, and window.
            float[][] targets={{cx-unit*.72f,top+unit*.55f},{cx+unit*.72f,top+unit*.55f},{cx-unit*.78f,bodyY},{cx+unit*.78f,bodyY},{cx,bodyY+unit*.45f},{cx-unit*.85f,bodyY+unit*.35f}};
            float[][] starts={{unit*.8f,getHeight()-dp(145)},{unit*2.2f,getHeight()-dp(145)},{unit*3.8f,getHeight()-dp(145)},{unit*1.5f,getHeight()-dp(65)},{unit*3.0f,getHeight()-dp(65)},{unit*4.5f,getHeight()-dp(65)}};
            for(int i=0;i<6;i++){
                sx[i]=starts[i][0]; sy[i]=starts[i][1]; tx[i]=targets[i][0]; ty[i]=targets[i][1];
                if(!placed[i]){
                    p.setColor(0x55705AE6);p.setStyle(Paint.Style.FILL);c.drawCircle(tx[i],ty[i],unit*.38f,p);
                    if(selectedShape!=i) drawHousePiece(c,i,sx[i],sy[i],unit*.34f);
                    if(selectedShape!=i) text(c,housePieceName(i),sx[i]-dp(30),sy[i]+unit*.58f,9,ink,true);
                } else {
                    drawHousePiece(c,i,tx[i],ty[i],unit*.34f);
                    text(c,housePieceName(i),tx[i]-dp(30),ty[i]+unit*.58f,9,green,true);
                }
            }
            if(selectedShape>=0) drawHousePiece(c,selectedShape,dragX,dragY,unit*.4f);
            int count=0;for(boolean b:placed)if(b)count++;
            if(count==6){
                p.setColor(0xFFFFD45C); p.setStyle(Paint.Style.FILL);
                c.drawCircle(cx,top+unit*2.0f,dp(12)*celebrationScale,p);
            }
            text(c,count==6?"BEAUTIFUL! PUZZLE COMPLETE! ⭐":"Pieces joined: "+count+" / 6",dp(18),getHeight()-dp(12),14,count==6?green:ink,true);
        }
        private String housePieceName(int i) {
            switch(i) {
                case 0: return "ROOF 1";
                case 1: return "ROOF 2";
                case 2: return "WALL 1";
                case 3: return "WALL 2";
                case 4: return "DOOR";
                default: return "WINDOW";
            }
        }
        private void drawHousePiece(Canvas c,int i,float x,float y,float r){
            p.setStyle(Paint.Style.FILL); p.setColor(colors[i]); p.setStrokeWidth(dp(2));
            Path a=new Path();
            if(i==0){a.moveTo(x-r,y+r);a.lineTo(x-r,y-r);a.lineTo(x+r,y+r);a.close();}
            else if(i==1){a.moveTo(x-r,y+r);a.lineTo(x+r,y-r);a.lineTo(x+r,y+r);a.close();}
            else if(i==2){a.moveTo(x-r,y-r);a.lineTo(x+r,y-r);a.lineTo(x+r,y+r);a.close();}
            else if(i==3){a.moveTo(x-r,y-r);a.lineTo(x+r,y-r);a.lineTo(x-r,y+r);a.close();}
            else if(i==4){c.drawRoundRect(x-r*.42f,y-r,x+r*.42f,y+r,dp(5),dp(5),p);return;}
            else {c.drawRoundRect(x-r,y-r*.65f,x+r,y+r*.65f,dp(4),dp(4),p);p.setColor(0xFFFFFFFF);p.setStyle(Paint.Style.STROKE);c.drawLine(x,y-r*.6f,x,y+r*.6f,p);return;}
            c.drawPath(a,p); p.setColor(0xFFFFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));c.drawPath(a,p);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e) {
            float x=e.getX(),y=e.getY();
            if(mazeMode) {
                if(e.getAction()==android.view.MotionEvent.ACTION_DOWN||e.getAction()==android.view.MotionEvent.ACTION_MOVE) {
                    float cell=Math.min((getWidth()-dp(36))/7f,(getHeight()-dp(95))/7f),left=(getWidth()-cell*7)/2f,top=dp(42);
                    int nx=(int)((x-left)/cell),ny=(int)((y-top)/cell);
                    if(nx>=0&&nx<7&&ny>=0&&ny<7&&!mazeWon) {
                        int guard=0;
                        while((mazeX!=nx||mazeY!=ny)&&guard++<14) {
                            int stepX=mazeX,stepY=mazeY;
                            if(mazeX!=nx) stepX+=nx>mazeX?1:-1; else if(mazeY!=ny) stepY+=ny>mazeY?1:-1;
                            if(open[stepY][stepX]!=1) break;
                            mazeX=stepX;mazeY=stepY;mazeMoves++;
                            if(mazeX==6&&mazeY==6){mazeWon=true;break;}
                        }
                        invalidate();
                    }
                    return true;
                }
                return true;
            }
            if(e.getAction()==android.view.MotionEvent.ACTION_DOWN) {
                // Start positions are laid out by the first draw pass; generous hit area helps small fingers.
                for(int i=0;i<6;i++) if(!placed[i]&&Math.hypot(x-sx[i],y-sy[i])<dp(58)){selectedShape=i;dragX=x;dragY=y;invalidate();return true;}
            } else if(e.getAction()==android.view.MotionEvent.ACTION_MOVE&&selectedShape>=0){dragX=x;dragY=y;invalidate();return true;}
            else if(e.getAction()==android.view.MotionEvent.ACTION_UP&&selectedShape>=0){
                int i=selectedShape; if(Math.hypot(x-tx[i],y-ty[i])<dp(62)){placed[i]=true;
                    ValueAnimator pop=ValueAnimator.ofFloat(0.75f,1.18f,1f); pop.setDuration(260);
                    pop.addUpdateListener(a->{celebrationScale=(Float)a.getAnimatedValue();invalidate();}); pop.start();
                    if(soundEnabled && speech!=null) speech.speak("Great job!",TextToSpeech.QUEUE_FLUSH,null,null);}
                selectedShape=-1;invalidate();return true;
            }
            return true;
        }
    }

    private void showParentProgress(){
        base(); addHero("Parent progress 📊", "Learning progress stays separate for each child.");
        for(String profile:new String[]{"Harishri","Twinkle"}){
            int stars=progressStore.getInt(profile+"_stars",0);
            int streak=progressStore.getInt(profile+"_streak",0);
            int today=progressStore.getInt(profile+"_today_count",0);
            addCard((profile.equals("Harishri")?"🌸 ":"🚀 ")+profile+" • "+stars+" stars",
                    (profile.equals("Harishri")?"UKG learning profile":"Advanced learning profile")+" • 🔥 "+streak+" day streak",
                    profile.equals("Harishri")?0xFFFFF0F5:0xFFEFEAFF);
            int completed=progressStore.getInt(profile+"_lessons_completed",0);
            addText("Lessons completed: "+completed+"  •  Today's lessons: "+today,14,muted,false,Gravity.LEFT);
        }
        addCard("Screen-time suggestion","Aim for short guided sessions (about 15–20 minutes), then take a break. The app has no video feed or autoplay.",0xFFEFFFF7);
        Button back=bigButton("← BACK TO LEARNING",ink);content.addView(back,match());back.setOnClickListener(v->showLearningHome());
    }

    private void moduleButton(String title, String desc, int color, String module) {
        LinearLayout box = cardBox(color);
        box.addView(label(title, 19, ink, true)); addGap(box, 5);
        box.addView(label(desc, 14, muted, false));
        content.addView(box, match()); addGap(content, 10);
        box.setOnClickListener(v -> openModule(module));
    }

    private void openModule(String module) {
        currentModule = module;
        if (module.equals("GK")) { showTopics(); return; }
        if (module.equals("Maths") && selectedProfile.equals("Twinkle")) { showTwinkleMathTopics(); return; }
        if (module.equals("Writing")) { showWritingStudio(); return; }
        base();
        boolean h = selectedProfile.equals("Harishri");
        addHero(module + (module.equals("Maths") ? " Kingdom 🔢" : module.equals("English") ? " Island 🔤" : " Garden 🌺"),
                h ? "UKG level • Learn step by step" : "Challenge level • Learn by doing");
        if (module.equals("English")) {
            moduleLesson("🔠 Letter names & sounds", "Recognise letters and their sounds", buildEnglishLetters(h));
            moduleLesson("🧩 Build and read words", "Blend sounds to read simple words", buildEnglishWords(h));
            moduleLesson("📝 Spelling adventure", "Listen, look and choose the correct spelling", buildSpelling(h));
            if (!h) moduleLesson("📖 Sentence explorer", "Read a sentence and understand it", buildSentences());
        } else if (module.equals("Hindi")) {
            moduleLesson("अक्षर पहचान", "स्वर और व्यंजन पहचानो", buildHindiLetters(h));
            moduleLesson("मात्रा पहचान", "आ, इ, ई, उ, ऊ की मात्राएँ पहचानो", buildMatras());
            moduleLesson("मात्रा और शब्द", "मात्रा लगाकर शब्द पढ़ो", buildHindiWords(h));
            if (!h) moduleLesson("वाक्य पढ़ो", "छोटे वाक्य समझो", buildHindiSentences());
        } else if (module.equals("Maths")) {
            moduleLesson("🔢 Number explorer", "Count, compare and number names", buildCounting(h));
            moduleLesson("➕ Addition workshop", "Objects and number sums", buildAddition(h));
            moduleLesson("➖ Subtraction station", "Take away and find what remains", buildSubtraction(h));
            if (!h) {
                moduleLesson("✖️ Multiplication groups", "Equal groups become multiplication", buildMultiplication(false));
                addTableBuilderCard();
                moduleLesson("🏗️ Table challenge", "Practise tables after building them", buildTablePractice(false));
                moduleLesson("➗ Sharing game", "Share objects equally", buildDivision());
            } else {
                moduleLesson("🍎 Equal groups explorer", "A gentle pre-multiplication game with objects", buildMultiplication(true));
            }
            moduleLesson("🧠 Number puzzles", "Patterns and little word problems", buildPatterns(h));
        }
        Button home = bigButton("← LEARNING WORLD", ink); content.addView(home, match());
        home.setOnClickListener(v -> showLearningHome());
    }

    private void showTwinkleMathTopics() {
        base();
        addHero("🔢 Maths Kingdom", "Choose a chapter. Learn first, then practise!");
        String[][] topics = {
            {"Learning Basics", "Counting, number recognition and simple maths"},
            {"Ordinal Numbers", "First, second, third and positions"},
            {"Numbers Up to 50", "Read, count and understand numbers to 50"},
            {"Shapes", "Recognise flat and solid shapes"},
            {"Numbers Up to 100", "Tens, ones and number names to 100"},
            {"Numerals on Abacus", "See tens and ones with beads"},
            {"Comparison of Numbers", "Greater than, smaller than and equal"},
            {"Ordering of Numbers", "Arrange numbers from small to big"},
            {"Addition of Three Numbers", "Add three groups step by step"},
            {"Multiplication", "Equal groups and repeated addition"},
            {"Data Handling", "Read simple picture and tally charts"},
            {"Money", "Recognise rupees and add small amounts"},
            {"Time", "Clock, hours, days and daily routine"},
            {"Measurement", "Long/short, heavy/light and units"}
        };
        for (int i=0;i<topics.length;i++) {
            final String topic=topics[i][0];
            LinearLayout b=cardBox(i%2==0?0xFFFFF3E4:0xFFEAF5FF);
            b.addView(label("📘  "+(i+1)+". "+topic,17,ink,true));
            addGap(b,4); b.addView(label(topics[i][1]+" • 30 questions",13,muted,false));
            content.addView(b,match()); addGap(content,8);
            b.setOnClickListener(v->{ArrayList<Question> pool=new ArrayList<>();for(Question q:twinkleMathQuestions)if(q.topic.equals("Maths • "+topic))pool.add(q);startRun(randomSample(pool,30),false);});
        }
        addGap(content,8);
        Button mixed=bigButton("🌟 MIXED MATHS CHALLENGE • 30 QUESTIONS",purple);
        content.addView(mixed,match());
        mixed.setOnClickListener(v->startRun(randomSample(twinkleMathQuestions,30),false));
        addGap(content,8);
        Button back=bigButton("← LEARNING WORLD",ink);content.addView(back,match());back.setOnClickListener(v->showLearningHome());
    }

    private String littleObjects(int count, String emoji) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < Math.min(count, 12); i++) out.append(emoji);
        return out.toString();
    }

    // Turn every maths hint into a tiny, concrete classroom story for a Class 1 child.
    private String kidFriendlyMathExplanation(String topic, String question, String correct, String original) {
        String q = question.toLowerCase(Locale.US);
        java.util.regex.Matcher pair = java.util.regex.Pattern.compile("(\\d+)\\s*[-−]\\s*(\\d+)").matcher(question);
        if ((q.contains("pair") || q.contains("pairs")) && !pair.find()) {
            return "A pair means TWO things together. Imagine Saryu and one friend standing side by side: 👧🏻👧🏻. "
                    + "That is one pair because there are 2 people. Two shoes also make one pair: 👟👟. "
                    + "So whenever you hear 'a pair', remember: pair = 2 things.";
        }
        if (pair.find()) {
            int total = Integer.parseInt(pair.group(1)), take = Integer.parseInt(pair.group(2));
            if (total <= 10 && take <= total) {
                int left = total - take;
                return "Let's use apples! Saryu has " + total + " apples: " + littleObjects(total, "🍎") + ".\n"
                        + "Now " + take + (take == 1 ? " apple is" : " apples are") + " given away / taken away: "
                        + littleObjects(take, "🍎") + ".\n"
                        + "Count the apples still with Saryu: " + littleObjects(left, "🍎") + ".\n"
                        + "There are " + left + " apples left. Taking away means the number becomes smaller. "
                        + total + " − " + take + " = " + left + ".";
            }
            return "Subtraction means taking away. Start with " + total + ". Take away " + take
                    + ". Count backwards " + take + " steps: the answer is " + (total-take) + ".";
        }
        java.util.regex.Matcher add = java.util.regex.Pattern.compile("(\\d+)\\s*\\+\\s*(\\d+)(?:\\s*\\+\\s*(\\d+))?").matcher(question);
        if (add.find()) {
            int x=Integer.parseInt(add.group(1)), y=Integer.parseInt(add.group(2));
            int z=add.group(3)==null?0:Integer.parseInt(add.group(3));
            int sum=x+y+z;
            String story="Imagine Saryu has "+x+" apples "+littleObjects(x,"🍎")+". Her friend gives her "+y
                    +" more "+littleObjects(y,"🍎")+". Put the groups together and count: "+x+"... ";
            if(z>0) story += "First "+x+" + "+y+" = "+(x+y)+". Then add "+z+" more "+littleObjects(z,"🍎")+". ";
            return story+"Addition means putting groups together. "+x+" + "+y+(z>0?" + "+z:"")+" = "+sum+".";
        }
        java.util.regex.Matcher groups = java.util.regex.Pattern.compile("(\\d+)\\s*groups?\\s*(?:with|of)\\s*(\\d+)").matcher(q);
        boolean hasGroups = groups.find();
        if (hasGroups || topic.equals("Multiplication")) {
            int g=hasGroups?Integer.parseInt(groups.group(1)):2;
            int each=hasGroups?Integer.parseInt(groups.group(2)):2;
            return "Multiplication is a quick way to count equal groups. Imagine "+g+" plates, with "+each
                    +" apples on every plate. 🍽️ "+littleObjects(each,"🍎")
                    + " Count "+each+" apples again and again: "+each+" + "+each+(g>2?" + ...":"")
                    +". There are "+(g*each)+" apples altogether. Equal groups help us multiply!";
        }
        if (q.contains("ordinal") || q.contains("position") || q.contains("place") || q.contains("race") || topic.equals("Ordinal Numbers"))
            return "Ordinal numbers tell us the POSITION or place of someone in a line. Imagine children standing in a queue: "
                    +"👧🏻 first, 👦🏻 second, 👧🏼 third. First means number 1st, second means 2nd, and third means 3rd. "
                    +"We are not counting how many children; we are telling who is standing where.";
        if (q.contains("shape") || topic.equals("Shapes"))
            return "Let's look around the room! A clock is like a CIRCLE ⏰, a book is like a RECTANGLE 📕, "
                    +"and a pizza slice is like a TRIANGLE 🍕. Touch the corners and trace the sides with your finger. "
                    +"A circle has no corners; a triangle has 3 sides; a square has 4 equal sides. "
                    + original;
        if (q.contains("abacus") || topic.equals("Numerals on Abacus"))
            return "Imagine an abacus has two columns. The TENS column is for bundles of ten, and the ONES column is for single beads. "
                    +"For example, 3 tens means 10 + 10 + 10 = 30. Add 4 single beads and you get 34. "
                    +"Say it with me: 3 tens and 4 ones make 34. " + original;
        if (q.contains("greater") || q.contains("smaller") || q.contains("sign") || topic.equals("Comparison of Numbers"))
            return "Let's compare two piles of toys. The pile with MORE toys has the greater number. The pile with FEWER toys "
                    +"has the smaller number. The open mouth of the sign faces the bigger number: 8 > 3. "
                    +"If both piles have the same number, use =. " + original;
        if (topic.equals("Ordering of Numbers"))
            return "Imagine children standing from shortest to tallest. We arrange numbers from SMALLEST to BIGGEST in the same way. "
                    +"First find the number with the fewest value, then the next one, and finish with the biggest. " + original;
        if (topic.equals("Data Handling") || q.contains("chart") || q.contains("tally"))
            return "A chart is like counting things in groups. Look at each picture or tally mark one by one. "
                    +"One picture/mark means one item (unless the chart says otherwise). Count the first group, count the next group, "
                    +"then put the numbers together if the question asks for the total. " + original;
        if (topic.equals("Money") || q.contains("₹") || q.contains("coin"))
            return "Let's play shop! Money helps us buy things. A ₹5 coin is worth five rupees, while a ₹1 coin is worth one rupee. "
                    +"When we get more money, add the rupees. For example, ₹2 + ₹3 = ₹5. "
                    +"Count the rupees carefully; the symbol ₹ means rupees. " + original;
        if (topic.equals("Time") || q.contains("o'clock") || q.contains("minute") || q.contains("hour"))
            return "Look at a clock. The SHORT hand tells the hour. When the LONG hand points to 12, we say 'o'clock'. "
                    +"For example, short hand on 4 and long hand on 12 means 4 o'clock. "
                    +"One hour has 60 minutes. " + original;
        if (topic.equals("Measurement") || q.contains("longer") || q.contains("heavier") || q.contains("measure"))
            return "Let's compare real things. Put a pencil beside a ruler to see which is longer. Lift an empty bag and a bag with books "
                    +"to feel which is heavier. A ruler measures length; a weighing scale measures weight. "
                    +"We compare objects by looking, lining them up, or weighing them. " + original;
        if (topic.equals("Addition of Three Numbers"))
            return "Let's count three little groups. First count the apples in the first group and the second group together. "
                    +"Then add the third group. You can use your fingers or draw little circles. Addition means joining groups. " + original;
        if (q.contains("before") || q.contains("after") || q.contains("next") || q.contains("comes"))
            return "Use a number line. When we move one step to the RIGHT, the number gets one bigger. "
                    +"When we move one step to the LEFT, the number gets one smaller. Say the numbers aloud as you hop. " + original;
        if (q.contains("tens") || q.contains("ones") || topic.equals("Numbers Up to 100"))
            return "Numbers have tens and ones. Think of 24 as 2 bundles of ten and 4 single sticks. "
                    +"Two tens are 20, and 4 ones are 4. Put them together: 20 + 4 = 24. " + original;
        if (q.contains("how many") || q.contains("count"))
            return "Point to each object and count it only once: one, two, three... You can touch each object as you say its number. "
                    +"The last number you say tells how many objects there are. " + original;
        return "Let's learn with a small example. Use your fingers, toys, pencils or apples to act out the question. "
                + original + " Now say the steps aloud and count slowly. The correct answer is " + correct + ".";
    }

    private void mathQ(String topic,String question,String a,String b,String c,String d,int answer,String teach) {
        String[] choices = new String[]{a,b,c,d};
        String childExplanation = kidFriendlyMathExplanation(topic, question, choices[answer], teach)
                + "\n\nLet's do it together: (1) Look carefully. (2) Use fingers, toys or a small drawing. "
                + "(3) Count slowly. (4) Say how you found the answer. You can try again if you make a mistake!";
        twinkleMathQuestions.add(new Question("Maths • "+topic,question,choices,answer,childExplanation));
    }

    private void buildTwinkleMaths() {
        // 1. Learning Basics — 21 questions
        String t="Learning Basics";
        String[][] basics={
          {"Which number comes after 4?","3","5","6","2","1","Start at 4 and count one more: 5 comes next."},
          {"Which number comes before 8?","7","9","6","10","0","Count backwards from 8: 7 comes just before it."},
          {"How many sides does a triangle have?","2","3","4","5","1","A triangle has three straight sides. Count them: one, two, three."},
          {"Which is the biggest number?","6","2","9","4","2","Compare the numbers. Nine is more than six, four and two."},
          {"Which is the smallest number?","8","3","5","7","1","Three is the smallest because it has the least value."},
          {"How many fingers are on one hand?","4","5","6","10","1","Count the fingers on one hand: one to five."},
          {"What is 2 + 1?","2","3","4","1","1","Start with two. Add one more: three."},
          {"What is 5 - 1?","3","4","5","6","1","Five take away one leaves four."},
          {"Which number is even?","3","5","8","7","2","Eight can be shared into pairs with none left over."},
          {"Which number is odd?","2","4","7","8","2","Seven cannot be split into equal pairs; one is left over."},
          {"How many days are in one week?","5","6","7","8","2","A week has seven days. Say them: Monday to Sunday."},
          {"How many wheels does a bicycle have?","1","2","3","4","1","A bicycle has two wheels. Count both wheels."},
          {"Which comes next: 2, 4, 6, __?","7","8","9","10","1","We are counting by twos: 2, 4, 6, then 8."},
          {"Which number name is for 10?","Two","Ten","Twelve","Twenty","1","The number 10 is read as ten."},
          {"What is 0 + 6?","0","5","6","7","2","Adding zero does not change the number. Six stays six."},
          {"What is 3 + 3?","5","6","7","8","1","Three and three more make six. Count 3, then 4, 5, 6."},
          {"Which object is round?","Ball","Book","Door","Ruler","0","A ball is round like a sphere."},
          {"How many corners has a square?","2","3","4","5","2","A square has four corners. Touch each corner as you count."},
          {"Which is a pair?","2 things","3 things","4 things","5 things","0","A pair means two things together."},
          {"What comes after 19?","18","20","21","29","1","After nineteen comes twenty."},
          {"What is 10 + 0?","0","1","10","11","2","Zero more means nothing is added, so the answer remains ten."}
        };
        for(String[] q:basics) mathQ(t,q[0],q[1],q[2],q[3],q[4],Integer.parseInt(q[5]),q[6]);
        for(int i=0;i<9;i++){int a=i+2,b=i+3,sum=a+b;mathQ(t,"Count on: "+a+" + "+b+" = ?", ""+sum,""+(sum+1),""+(sum-1),""+(sum+2),0,"Start at "+a+" and count "+b+" more steps. You reach "+sum+".");}

        // 2. Ordinal Numbers
        t="Ordinal Numbers";
        String[] ord={"first","second","third","fourth","fifth","sixth","seventh","eighth","ninth","tenth"};
        for(int i=0;i<30;i++){int pos=i%10;String scene=i%3==0?"What is the position number ":i%3==1?"In a race, what do we call runner number ":"In a line, who is standing at place ";mathQ(t,scene+(pos+1)+"?",ord[pos],ord[(pos+1)%10],ord[(pos+2)%10],"last",0,"Ordinal numbers tell position. Place "+(pos+1)+" is called "+ord[pos]+".");}

        // 3. Numbers Up to 50
        t="Numbers Up to 50";
        for(int i=0;i<30;i++){int n=10+i;int kind=i%3; if(kind==0) mathQ(t,"What number comes after "+n+"?", ""+(n+1),""+(n-1),""+(n+2),""+(n+3),0,"Count one step forward from "+n+". The next number is "+(n+1)+"."); else if(kind==1) mathQ(t,"What number comes before "+n+"?", ""+(n-1),""+(n+1),""+(n-2),""+(n+2),0,"Count one step back from "+n+". The number before it is "+(n-1)+"."); else mathQ(t,"Which number is greater?", ""+(n+5),""+(n-2),""+(n-4),""+(n-6),0,"The number with the larger value is greater. "+(n+5)+" is the greatest here.");}

        // 4. Shapes
        t="Shapes";
        String[][] shapes={{"How many sides has a triangle?","3","4","5","0","0","A triangle has three sides."},{"How many sides has a square?","4","3","5","6","0","A square has four equal sides."},{"Which shape has no corners?","Circle","Square","Triangle","Rectangle","0","A circle is round and has no corners."},{"Which shape has 4 sides, with opposite sides equal?","Rectangle","Triangle","Circle","Oval","0","A rectangle has four sides. Opposite sides are equal."},{"Which shape looks like a dice?","Cube","Sphere","Cone","Cylinder","0","A dice is shaped like a cube. It has six square faces."},{"Which shape looks like a ball?","Sphere","Cube","Cone","Cuboid","0","A ball is like a sphere. It is round all over."},{"Which shape has 5 sides?","Pentagon","Triangle","Square","Hexagon","0","A pentagon has five sides. Penta means five."},{"Which shape has 6 sides?","Hexagon","Pentagon","Octagon","Triangle","0","A hexagon has six sides."},{"Which shape has 8 sides?","Octagon","Hexagon","Pentagon","Square","0","An octagon has eight sides."},{"Which shape looks like an ice-cream cone?","Cone","Cube","Sphere","Cylinder","0","A cone has a round base and one pointed top."},{"Which shape looks like a tin can?","Cylinder","Cone","Cube","Sphere","0","A tin can is shaped like a cylinder."}};
        for(int i=0;i<30;i++){String[] q=shapes[i%shapes.length];mathQ(t,q[0],q[1],q[2],q[3],q[4],Integer.parseInt(q[5]),q[6]);}

        // 5. Numbers Up to 100
        t="Numbers Up to 100";
        for(int i=0;i<30;i++){int n=20+i*2;int tens=n/10,ones=n%10; if(i%3==0)mathQ(t,"How many tens are in "+n+"?", ""+tens,""+ones,""+(tens+1),""+(tens+2),0,"In "+n+", the tens digit is "+tens+". So there are "+tens+" tens."); else if(i%3==1)mathQ(t,"What is "+tens+" tens and "+ones+" ones?", ""+n,""+(n+1),""+(n-1),""+(n+10),0,"Put "+tens+" tens ("+(tens*10)+") and "+ones+" ones together: "+n+"."); else mathQ(t,"What number comes after "+n+"?", ""+(n+1),""+(n-1),""+(n+2),""+(n+10),0,"The next number is one more: "+n+" + 1 = "+(n+1)+".");}

        // 6. Numerals on Abacus
        t="Numerals on Abacus";
        for(int i=0;i<30;i++){int tens=(i%8)+1,ones=(i*3)%10,n=tens*10+ones; if(i%3==0)mathQ(t,"An abacus shows "+tens+" tens and "+ones+" ones. What number is it?", ""+n,""+(n+10),""+(n-1),""+(tens+ones),0,"Each bead in the tens column is worth ten. "+tens+" tens make "+(tens*10)+". Add "+ones+" ones: "+n+"."); else if(i%3==1)mathQ(t,"How many ones are in the number "+n+"?", ""+ones,""+tens,""+(ones+1),""+(tens+ones),0,"Look at the ones digit on the right. In "+n+" it is "+ones+"."); else mathQ(t,"How many tens are in the number "+n+"?", ""+tens,""+ones,""+(tens+1),""+(tens+2),0,"Look at the tens digit. In "+n+" there are "+tens+" tens.");}

        // 7. Comparison of Numbers
        t="Comparison of Numbers";
        for(int i=0;i<30;i++){int a=12+i*2,b=a+(i%2==0?3:-2); if(i%3==0)mathQ(t,"Which number is greater: "+a+" or "+b+"?", ""+Math.max(a,b),""+Math.min(a,b),"They are equal","Cannot say",0,"Compare the tens first, then the ones. "+Math.max(a,b)+" is greater than "+Math.min(a,b)+"."); else if(i%3==1)mathQ(t,"Which number is smaller: "+a+" or "+b+"?", ""+Math.min(a,b),""+Math.max(a,b),"They are equal","Cannot say",0,"The smaller number has less value. "+Math.min(a,b)+" is smaller."); else mathQ(t,"Choose the correct sign: "+a+" __ "+a,"<",">","=","+",2,"Both numbers are the same, so we use the equals sign (=).");}

        // 8. Ordering of Numbers
        t="Ordering of Numbers";
        for(int i=0;i<30;i++){int a=5+i,b=a+3,c=a+1; if(i%2==0)mathQ(t,"Which number comes first when arranging "+a+", "+b+", "+c+" from smallest to biggest?", ""+a,""+b,""+c,""+(a-1),0,"Smallest to biggest means start with the least number. Here "+a+" is the smallest."); else mathQ(t,"Which number comes last when arranging "+a+", "+b+", "+c+" from smallest to biggest?", ""+b,""+a,""+c,""+(b+1),0,"When we count from smallest to biggest, the greatest number comes last. Here it is "+b+".");}

        // 9. Addition of Three Numbers
        t="Addition of Three Numbers";
        for(int i=0;i<30;i++){int a=i%5+1,b=(i*2)%5+1,c=(i*3)%5+1,sum=a+b+c;mathQ(t,"Add: "+a+" + "+b+" + "+c+" = ?", ""+sum,""+(sum+1),""+(sum-1),""+(sum+2),0,"Add two numbers first: "+a+" + "+b+" = "+(a+b)+". Now add "+c+" more. The answer is "+sum+".");}

        // 10. Multiplication
        t="Multiplication";
        for(int i=0;i<30;i++){int groups=i%5+2,each=(i%4)+2,ans=groups*each;mathQ(t,"There are "+groups+" groups with "+each+" apples in each. How many apples altogether?", ""+ans,""+(ans+groups),""+(ans-each),""+(groups+each),0,"Multiplication means equal groups. Add "+each+" apples "+groups+" times: "+ans+".");}

        // 11. Data Handling
        t="Data Handling";
        for(int i=0;i<30;i++){int apples=i%5+2,bananas=i%3+1,total=apples+bananas; if(i%3==0)mathQ(t,"A picture chart shows "+apples+" apples and "+bananas+" bananas. How many fruits are there?", ""+total,""+(total+1),""+(total-1),""+apples,0,"Count both groups. "+apples+" apples plus "+bananas+" bananas make "+total+" fruits."); else if(i%3==1)mathQ(t,"There are "+apples+" stars and "+bananas+" moons. Which group has more?", (apples>=bananas?"Stars":"Moons"),(apples>=bananas?"Moons":"Stars"),"Same number","None",0,"Compare "+apples+" with "+bananas+". The group with the larger number has more items."); else mathQ(t,"A tally chart has "+(i+1)+" marks. How many marks are there?", ""+(i+1),""+i,""+(i+2),""+(i+3),0,"Each tally mark counts one. Count all the marks: "+(i+1)+".");}

        // 12. Money
        t="Money";
        for(int i=0;i<30;i++){int a=i%5+1,b=(i*2)%5+1,sum=a+b; if(i%3==0)mathQ(t,"You have ₹"+a+" and get ₹"+b+" more. How much do you have?", "₹"+sum,"₹"+(sum+1),"₹"+(sum-1),"₹"+a,0,"Money amounts are added just like numbers. ₹"+a+" + ₹"+b+" = ₹"+sum+"."); else if(i%3==1)mathQ(t,"Which coin has the greater value?", "₹5 coin","₹1 coin","Both equal","No value",0,"Five rupees is more than one rupee, so the ₹5 coin has greater value."); else mathQ(t,"How many ₹1 coins make ₹"+(i+2)+"?", ""+(i+2),""+(i+1),""+(i+3),""+(i+4),0,"Each ₹1 coin is one rupee. So "+(i+2)+" such coins make ₹"+(i+2)+".");}

        // 13. Time
        t="Time";
        String[] times={"1 o'clock","2 o'clock","3 o'clock","4 o'clock","5 o'clock","6 o'clock","7 o'clock","8 o'clock","9 o'clock","10 o'clock","11 o'clock","12 o'clock"};
        for(int i=0;i<30;i++){int h=i%12; if(i%3==0)mathQ(t,"The short hand points to "+(h+1)+" and the long hand points to 12. What time is it?", times[h],times[(h+1)%12],times[(h+2)%12],"Half past "+(h+1),0,"When the long hand points to 12, it is an exact hour. The short hand tells the hour: "+times[h]+"."); else if(i%3==1)mathQ(t,"How many minutes are in one hour?","60","30","24","100",0,"One full hour has 60 minutes. The minute hand takes 60 minutes to go around."); else mathQ(t,"How many days are in a week?","7","5","6","8",0,"A week has seven days: Monday, Tuesday, Wednesday, Thursday, Friday, Saturday and Sunday.");}

        // 14. Measurement
        t="Measurement";
        String[][] measures={{"Which is longer?","A metre ruler","A small pencil","Both same","A button","0","A metre ruler is longer than a small pencil."},{"Which is heavier?","A school bag with books","An empty paper","Both same","A feather","0","A bag full of books is heavier than an empty paper."},{"What do we use to measure length?","Ruler","Clock","Cup","Scale for weight","0","A ruler helps us measure how long something is."},{"What do we use to know how heavy something is?","Weighing scale","Clock","Ruler","Calendar","0","A weighing scale tells us how heavy an object is."},{"Which holds more water?","Bucket","Small cup","Both same","Spoon","0","A bucket can hold more water than a small cup."},{"Which is shorter?","Eraser","Door","Tree","Bus","0","An eraser is much shorter than a door, tree or bus."},{"Which unit is used for measuring length?","Centimetre","Litre","Kilogram","Hour","0","We use centimetres to measure length."}};
        for(int i=0;i<30;i++){String[] q=measures[i%measures.length];mathQ(t,q[0],q[1],q[2],q[3],q[4],Integer.parseInt(q[5]),q[6]);}
    }

    private ArrayList<LearningQuestion> buildDailyQuest() {
        ArrayList<LearningQuestion> all = new ArrayList<>();
        boolean ukg = selectedProfile.equals("Harishri");
        all.addAll(buildEnglishLetters(ukg));
        all.addAll(buildEnglishWords(ukg));
        all.addAll(buildSpelling(ukg));
        all.addAll(buildHindiLetters(ukg));
        all.addAll(buildHindiWords(ukg));
        all.addAll(buildCounting(ukg));
        all.addAll(buildAddition(ukg));
        all.addAll(buildSubtraction(ukg));
        if (!ukg) {
            all.addAll(buildSentences());
            all.addAll(buildMatras());
            all.addAll(buildHindiSentences());
            all.addAll(buildMultiplication(false));
            all.addAll(buildTablePractice(false));
            all.addAll(buildDivision());
        }
        Collections.shuffle(all);
        return new ArrayList<>(all.subList(0, Math.min(all.size(), ukg ? 30 : 50)));
    }

    private void recordPractice() {
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        String last = progressStore.getString(selectedProfile + "_last_day", "");
        int streak = progressStore.getInt(selectedProfile + "_streak", 0);
        if (!today.equals(last)) {
            Calendar yesterday = Calendar.getInstance();
            yesterday.add(Calendar.DAY_OF_YEAR, -1);
            String yesterdayKey = new SimpleDateFormat("yyyyMMdd", Locale.US).format(yesterday.getTime());
            streak = last.equals(yesterdayKey) ? streak + 1 : 1;
        }
        progressStore.edit()
                .putString(selectedProfile + "_last_day", today)
                .putInt(selectedProfile + "_streak", streak)
                .putInt(selectedProfile + "_today_count", progressStore.getString(selectedProfile + "_count_day", "").equals(today)
                        ? progressStore.getInt(selectedProfile + "_today_count", 0) + 1 : 1)
                .putString(selectedProfile + "_count_day", today)
                .putInt(selectedProfile + "_lessons_completed", progressStore.getInt(selectedProfile + "_lessons_completed", 0) + 1)
                .apply();
    }

    private void moduleLesson(String title, String desc, ArrayList<LearningQuestion> qs) {
        LinearLayout box = cardBox(Color.WHITE);
        box.addView(label(title, 18, ink, true)); addGap(box, 4);
        box.addView(label(desc + " • " + qs.size() + " challenges", 13, muted, false));
        content.addView(box, match()); addGap(content, 9);
        box.setOnClickListener(v -> playLearningGame(title, qs));
    }

    private LearningQuestion lq(String p, String hint, String a, String b, String c, int answer, String explain) {
        return new LearningQuestion(p, hint, new String[]{a,b,c}, answer, explain);
    }

    private ArrayList<LearningQuestion> buildEnglishLetters(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>();
        String[] letters=ukg?new String[]{"A","B","C","D","E","F","G","H","I","J","K","L","M","N","O","P","Q","R","S","T","U","V","W","X","Y","Z"}:new String[]{"A","B","C","D","E","F","G","H","I","J","K","L","M","N","O","P","Q","R","S","T","U","V","W","X","Y","Z"};
        for(int i=0;i<letters.length;i++){ String a=letters[i];
            if(i==0) q.add(lq("Find the letter A", "Say the alphabet aloud.", "A", "B", "C", 0, "This is the letter A."));
            else q.add(lq("Which letter comes after " + letters[i-1] + "?", "Say the alphabet aloud.", a, letters[(i+1)%26], letters[(i+2)%26],0,"The letter is "+a+". Keep saying A to Z!"));
        }
        String[][] sounds={{"Which letter begins APPLE?","A","B","C"},{"Which letter begins BALL?","B","D","P"},{"Which letter begins CAT?","C","K","S"},{"Which letter begins DOG?","D","B","G"},{"Which letter begins SUN?","S","T","C"}};
        for(String[] x:sounds) q.add(lq(x[0],"Listen to the first sound.",x[1],x[2],x[3],0,"The first letter is "+x[1]+"."));
        return q;
    }

    private ArrayList<LearningQuestion> buildEnglishWords(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>();
        String[][] words={{"CAT","A small pet that says meow","CAT","CTA","ACT"},{"BAT","An animal that flies at night","BAT","TAB","BTA"},{"SUN","It shines in the sky","SUN","SNU","UNS"},{"PEN","We write with it","PEN","PNE","NEP"},{"CUP","We drink from it","CUP","PCU","UCP"},{"HEN","A bird that lays eggs","HEN","NHE","EHN"},{"FAN","It gives us air","FAN","AFN","NFA"},{"DOG","A pet animal","DOG","GOD","ODG"},{"RED","A colour","RED","DER","ERD"},{"BUS","A vehicle","BUS","SUB","UBS"},{"FISH","An animal that swims","FISH","FSIH","HIFS"},{"SHIP","It sails on water","SHIP","SIPH","PHIS"},{"TREE","A tall plant","TREE","TERE","REET"},{"GREEN","A colour","GREEN","GEREN","GREN"}};
        for(String[] w:words) q.add(lq("Choose the correct spelling: "+w[1],"Say each sound, then blend it.",w[2],w[3],w[4],0,w[2]+" is spelled "+w[2]+"."));
        return q;
    }

    private ArrayList<LearningQuestion> buildSpelling(boolean ukg) { return buildEnglishWords(ukg); }
    private ArrayList<LearningQuestion> buildSentences() {
        ArrayList<LearningQuestion> q=new ArrayList<>();
        q.add(lq("The cat is sleeping. What is sleeping?","Read the whole sentence.","The cat","The dog","The bird",0,"The cat is sleeping."));
        q.add(lq("I eat an apple. What do I eat?","Find the naming word.","An apple","A ball","A book",0,"I eat an apple."));
        q.add(lq("The sun is hot. What is hot?","Read carefully.","The sun","The moon","The rain",0,"The sun is hot."));
        q.add(lq("Which sentence is correct?","Look at capital letter and full stop.","I like milk.","like I milk","Milk like I",0,"A sentence begins with a capital letter and ends with a full stop."));
        return q;
    }

    private ArrayList<LearningQuestion> buildHindiLetters(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>();
        String[] swar={"अ","आ","इ","ई","उ","ऊ","ऋ","ए","ऐ","ओ","औ","अं","अः"};
        for(int i=0;i<swar.length;i++) q.add(lq("स्वर पहचानो: "+swar[i],"अक्षर को ध्यान से देखो।",swar[i],swar[(i+1)%swar.length],swar[(i+2)%swar.length],0,"यह स्वर है: "+swar[i]));
        String[] v={"क","ख","ग","घ","च","छ","ज","ट","ड","त","द","न","प","फ","ब","म","य","र","ल","व","स","ह"};
        for(int i=0;i<v.length;i++) q.add(lq("व्यंजन पहचानो: "+v[i],"अक्षर बोलकर पहचानो।",v[i],v[(i+1)%v.length],v[(i+2)%v.length],0,"यह व्यंजन है: "+v[i]));
        return q;
    }

    private ArrayList<LearningQuestion> buildMatras(){
        ArrayList<LearningQuestion> q=new ArrayList<>();
        q.add(lq("आ की मात्रा वाला शब्द चुनो","आ की मात्रा ा होती है।","आम","कमल","दिन",0,"आम में आ की मात्रा की ध्वनि है।"));
        q.add(lq("इ की मात्रा वाला शब्द चुनो","इ की मात्रा ि होती है।","किताब","आम","फूल",0,"किताब में इ की मात्रा है।"));
        q.add(lq("ई की मात्रा वाला शब्द चुनो","ई की मात्रा ी होती है।","मछली","कमल","अनार",0,"मछली में ई की मात्रा है।"));
        q.add(lq("उ की मात्रा वाला शब्द चुनो","उ की मात्रा ु होती है।","गुलाब","नदी","आम",0,"गुलाब में उ की मात्रा है।"));
        q.add(lq("ऊ की मात्रा वाला शब्द चुनो","ऊ की मात्रा ू होती है।","फूल","किताब","कमल",0,"फूल में ऊ की मात्रा है।"));
        q.add(lq("ए की मात्रा वाला शब्द चुनो","ए की मात्रा े होती है।","सेब","आम","दिन",0,"सेब में ए की मात्रा है।"));
        q.add(lq("ऐ की मात्रा वाला शब्द चुनो","ऐ की मात्रा ै होती है।","मैना","माला","गुलाब",0,"मैना में ऐ की मात्रा है।"));
        return q;
    }

    private ArrayList<LearningQuestion> buildHindiWords(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>();
        String[][] words={{"कमल","कमल","कलम","कमला"},{"अनार","अनार","अमर","आम"},{"माला","माला","मल","माल"},{"किताब","किताब","कबिता","ताबक"},{"गुलाब","गुलाब","गलब","गुलबा"},{"नदी","नदी","दीन","निद"},{"चिड़िया","चिड़िया","चिड़ीया","चिडिया"},{"खरगोश","खरगोश","खरगोस","गोखरश"}};
        for(String[] w:words) q.add(lq("सही शब्द चुनो: "+w[0],"शब्द को धीरे-धीरे पढ़ो।",w[1],w[2],w[3],0,"सही शब्द है: "+w[1]));
        return q;
    }
    private ArrayList<LearningQuestion> buildHindiSentences(){
        ArrayList<LearningQuestion> q=new ArrayList<>();
        q.add(lq("'राम आम खाता है।' कौन आम खाता है?","वाक्य पढ़ो।","राम","सीता","मोहन",0,"राम आम खाता है।"));
        q.add(lq("'गाय घास खाती है।' गाय क्या खाती है?","वाक्य में उत्तर ढूँढो।","घास","फल","दूध",0,"गाय घास खाती है।"));
        return q;
    }

    private ArrayList<LearningQuestion> buildCounting(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>();
        int max=ukg?20:100;
        for(int n=1;n<=max;n++) { final int x=n; q.add(lq("What comes after "+(x-1)+"?","Count forward.",""+x,""+(x+1),""+(Math.max(0,x-2)),0,"After "+(x-1)+" comes "+x+".")); }
        for(int n=2;n<=20;n+=2) q.add(lq("Which number is bigger? "+n+" or "+(n+1),"Compare the numbers.",""+(n+1),""+n,"They are equal",0,(n+1)+" is bigger."));
        String[][] names={{"1","one"},{"2","two"},{"3","three"},{"4","four"},{"5","five"},{"6","six"},{"7","seven"},{"8","eight"},{"9","nine"},{"10","ten"}};
        for(int i=0;i<names.length;i++){String[] pair=names[i];q.add(lq("What is the number name of "+pair[0]+"?","Say the number aloud.",pair[1],names[(i+1)%10][1],names[(i+2)%10][1],0,pair[0]+" is written as "+pair[1]+"."));}
        return q;
    }
    private ArrayList<LearningQuestion> buildAddition(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>(); int limit=ukg?5:20;
        for(int a=0;a<=limit;a++) for(int b=0;b<=limit && a+b<=limit*2;b+=Math.max(1,limit/5)) { int sum=a+b; int wrong2=sum==0?2:sum-1; q.add(lq("🍎 "+a+" + "+b+" = ?","Count them together. Add the second group.",""+sum,""+(sum+1),""+wrong2,0,a+" plus "+b+" equals "+sum+".")); }
        return q;
    }
    private ArrayList<LearningQuestion> buildSubtraction(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>(); int limit=ukg?10:20;
        for(int a=1;a<=limit;a++) for(int b=0;b<=a;b++) { int ans=a-b; int wrong2=ans==0?2:ans-1; q.add(lq("🎈 "+a+" − "+b+" = ?","Start with "+a+" and take away "+b+".",""+ans,""+(ans+1),""+wrong2,0,a+" minus "+b+" equals "+ans+".")); }
        return q;
    }
    private ArrayList<LearningQuestion> buildMultiplication(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>(); int max=ukg?3:10;
        for(int groups=2;groups<=max;groups++) for(int each=1;each<=5;each++) { int ans=groups*each; q.add(lq("There are "+groups+" groups with "+each+" in each group. How many altogether?","Add equal groups: "+java.util.Collections.nCopies(groups,each).toString(),""+ans,""+(ans+groups),""+Math.max(0,ans-1),0,groups+" groups of "+each+" make "+ans+". That is "+groups+" × "+each+".")); }
        return q;
    }
    private void addTableBuilderCard(){
        LinearLayout box=cardBox(0xFFFFF2DE);
        box.addView(label("🧱 TABLE BUILDER – Make your own table",18,ink,true)); addGap(box,5);
        box.addView(label("Choose a number, then build each line by adding the same number again.",14,muted,false));
        content.addView(box,match()); addGap(content,10); box.setOnClickListener(v->showTableBuilderChoose());
    }

    private void showTableBuilderChoose(){
        base(); addHero("🧱 Build a table yourself!","First choose which number you want to practise.");
        for(int n=2;n<=10;n++){ final int table=n; Button b=bigButton("Build the "+n+" times table",purple);content.addView(b,match());addGap(content,6);b.setOnClickListener(v->showTableBuilderRound(table,1)); }
        Button back=bigButton("← BACK TO MATHS",ink);content.addView(back,match());back.setOnClickListener(v->openModule("Maths"));
    }

    private void showTableBuilderRound(int table,int step){
        if(step>10){
            progressStore.edit().putInt(selectedProfile+"_stars",progressStore.getInt(selectedProfile+"_stars",0)+5).apply();
            recordPractice();
            base();addHero("🏆 Table completed!","You built the "+table+" times table yourself!");
            for(int i=1;i<=10;i++) addText(table+" × "+i+" = "+(table*i),20,ink,true,Gravity.CENTER);
            Button again=bigButton("BUILD ANOTHER TABLE",purple);content.addView(again,match());again.setOnClickListener(v->showTableBuilderChoose());
            Button back=bigButton("← MATHS KINGDOM",ink);content.addView(back,match());back.setOnClickListener(v->openModule("Maths"));return;
        }
        base();addHero("The "+table+" times table","Line "+step+" of 10 • Think, then choose!");
        for(int i=1;i<step;i++) addText(table+" × "+i+" = "+(table*i),18,muted,false,Gravity.CENTER);
        int previous=table*(step-1),answer=table*step;
        String hint=step==1?"Start with one group of "+table+".":"Add "+table+" to the previous answer: "+previous+" + "+table+".";
        addCard(table+" × "+step+" = ?",hint,0xFFFFF6D9);
        StringBuilder visualGroups = new StringBuilder();
        for (int g=0; g<step; g++) {
            if (g>0) visualGroups.append("   +   ");
            for (int k=0; k<table; k++) visualGroups.append("🍎");
        }
        TextView groupsView=label(visualGroups.toString(),20,ink,true);
        groupsView.setGravity(Gravity.CENTER); content.addView(groupsView,match()); addGap(content,8);
        ArrayList<Integer> options=new ArrayList<>();options.add(answer);options.add(answer+table);options.add(Math.max(0,answer-table));Collections.shuffle(options);
        TextView feedback=label("You can work it out!",16,muted,true);content.addView(feedback,match());addGap(content,8);
        for(int value:options){Button b=bigButton(""+value,sky);content.addView(b,match());addGap(content,7);b.setOnClickListener(v->{if(value==answer){feedback.setText("🌟 Yes! "+previous+" + "+table+" = "+answer);feedback.setTextColor(green);}else{feedback.setText("💛 Try again: add "+table+" to "+previous+".");feedback.setTextColor(ink);}for(int j=0;j<content.getChildCount();j++){View child=content.getChildAt(j);if(child instanceof Button)child.setEnabled(false);}Button next=bigButton(value==answer?"NEXT LINE":"TRY AGAIN",pink);content.addView(next,match());next.setOnClickListener(x->{if(value==answer)showTableBuilderRound(table,step+1);else showTableBuilderRound(table,step);});});}
        Button exit=bigButton("CHANGE TABLE",ink);content.addView(exit,match());exit.setOnClickListener(v->showTableBuilderChoose());
    }

    private ArrayList<LearningQuestion> buildTablePractice(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>(); int max=ukg?5:10;
        for(int table=2;table<=max;table++) for(int n=1;n<=10;n++) { int ans=table*n; q.add(lq("Build the table: "+table+" × "+n+" = ?","Add "+table+" one more time to the previous answer.",""+ans,""+(ans+table),""+Math.max(0,ans-table),0,table+" × "+n+" = "+ans+". Repeated addition: "+table+" added "+n+" times.")); }
        return q;
    }
    private ArrayList<LearningQuestion> buildDivision() {
        ArrayList<LearningQuestion> q=new ArrayList<>();
        for(int divisor=2;divisor<=5;divisor++) for(int quotient=1;quotient<=5;quotient++){int total=divisor*quotient;q.add(lq("Share "+total+" sweets equally among "+divisor+" children. How many each?","Make equal groups.",""+quotient,""+(quotient+1),""+Math.max(1,quotient-1),0,total+" shared among "+divisor+" gives "+quotient+" each."));}
        return q;
    }
    private ArrayList<LearningQuestion> buildPatterns(boolean ukg) {
        ArrayList<LearningQuestion> q=new ArrayList<>();
        for(int n=1;n<=20;n++) q.add(lq("Complete the pattern: "+n+", "+(n+2)+", "+(n+4)+", ?","What is being added each time?",""+(n+6),""+(n+5),""+(n+7),0,"Add 2 each time. The next number is "+(n+6)+"."));
        q.add(lq("You have 3 bags with 2 marbles in each. How many marbles?","Draw three groups of two.","6","5","8",0,"2 + 2 + 2 = 6."));
        return q;
    }

    private void playLearningGame(String title, ArrayList<LearningQuestion> source) {
        ArrayList<LearningQuestion> qs=new ArrayList<>(source); Collections.shuffle(qs);
        int count=Math.min(qs.size(), selectedProfile.equals("Harishri")?10:15);
        qs=new ArrayList<>(qs.subList(0,count));
        final ArrayList<LearningQuestion> game=qs;
        final int[] at={0}, points={0};
        final ArrayList<LearningQuestion> missed = new ArrayList<>();
        showLearningQuestion(title,game,at,points,missed);
    }

    private void showLearningQuestion(String title, ArrayList<LearningQuestion> qs, int[] at, int[] points, ArrayList<LearningQuestion> missed) {
        if(at[0]>=qs.size()){ finishLearningGame(title,points[0],qs.size(),missed); return; }
        LearningQuestion q=qs.get(at[0]);
        final ArrayList<String> shuffledOptions = new ArrayList<>(java.util.Arrays.asList(q.options));
        Collections.shuffle(shuffledOptions);
        final String correctOption = q.options[q.answer];
        base();
        addHero(title,"Challenge "+(at[0]+1)+" of "+qs.size()+" • "+selectedProfile);
        addCard(q.prompt,q.hint,0xFFFFFFFF);
        Button listen=bigButton("🔊 LISTEN",sky); content.addView(listen,match()); listen.setOnClickListener(v->speak(q.prompt));
        TextView result=label("Choose your answer!",16,muted,true); content.addView(result,match()); addGap(content,8);
        for(int i=0;i<3;i++){ final int choice=i; Button b=bigButton(shuffledOptions.get(i),0xFF6F68C9); b.setTextColor(Color.WHITE); content.addView(b,match()); addGap(content,8); b.setOnClickListener(v->{
            if(shuffledOptions.get(choice).equals(correctOption)){ points[0]++; result.setText("🌟 Brilliant! "+q.explanation); result.setTextColor(green); }
            else { missed.add(q); result.setText("💛 Good try! "+q.explanation); result.setTextColor(ink); }
            for(int j=0;j<content.getChildCount();j++){View child=content.getChildAt(j); if(child instanceof Button) child.setEnabled(false);}
            Button next=bigButton(at[0]==qs.size()-1?"SEE MY REWARD":"NEXT CHALLENGE",pink); content.addView(next,match()); next.setOnClickListener(x->{at[0]++;showLearningQuestion(title,qs,at,points,missed);});
        }); }
        Button home=bigButton("EXIT TO ISLAND",ink); content.addView(home,match()); home.setOnClickListener(v->openModule(currentModule));
    }

    private void finishLearningGame(String title,int score,int total,ArrayList<LearningQuestion> missed){
        int earned=Math.max(1,score); progressStore.edit().putInt(selectedProfile+"_stars",progressStore.getInt(selectedProfile+"_stars",0)+earned).apply();
        recordPractice();
        progressStore.edit().putInt(selectedProfile+"_lesson_"+currentModule+"_"+title+"_score",score).apply();
        base(); addHero("🏆 Adventure complete!","You kept learning, "+selectedProfile+"!");
        addCard("⭐  "+earned+" stars earned","You answered "+score+" out of "+total+" challenges correctly.",0xFFFFF4D8);
        addCard("💡  Remember","Mistakes help your brain grow. Try again to get even better!",0xFFEFFFF7);
        TextView celebration = label("🌟  ⭐  🎉  ⭐  🌟", 34, purple, true);
        celebration.setGravity(Gravity.CENTER); content.addView(celebration, match());
        celebration.setScaleX(0.4f); celebration.setScaleY(0.4f); celebration.setAlpha(0f);
        celebration.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(650).start();
        if(!missed.isEmpty()){
            Button retry=bigButton("🧠  PRACTISE "+missed.size()+" TRICKY QUESTIONS",sky);
            content.addView(retry,match()); addGap(content,8);
            retry.setOnClickListener(v->playLearningGame("Tricky Questions",new ArrayList<>(missed)));
        }
        Button again=bigButton("PLAY AGAIN",purple);content.addView(again,match());again.setOnClickListener(v->{ if(currentModule.equals("Daily Quest")) playLearningGame("🎁 Daily Mixed Quest",buildDailyQuest()); else openModule(currentModule); });
        Button home=bigButton("LEARNING WORLD",ink);content.addView(home,match());home.setOnClickListener(v->showLearningHome());
    }

    private void speak(String text){
        if(!soundEnabled) return;
        if(speech!=null){
            boolean hindi=text.matches(".*[\u0900-\u097F].*");
            speech.setLanguage(hindi?new Locale("hi","IN"):Locale.UK);
            speech.speak(text,TextToSpeech.QUEUE_FLUSH,null,"lesson");
        }
    }

    private void showWritingStudio(){
        base(); addHero("✏️ Writing Studio","Trace letters with your finger, then practise on paper.");
        addCard("Harishri","Start with big English letters and Hindi अक्षर.",0xFFFFF0F5);
        addCard("Twinkle","Practise words, spellings and short sentences.",0xFFEFEAFF);
        final EditText sample=new EditText(this); sample.setText(selectedProfile.equals("Harishri")?"A  अ  1":"APPLE  कमल  123"); sample.setTextSize(28); sample.setGravity(Gravity.CENTER); content.addView(sample,match());
        final DrawingPad pad=new DrawingPad(this, selectedProfile.equals("Harishri")?"A  अ  1":"APPLE  कमल  123"); LinearLayout.LayoutParams lp=match(); lp.height=dp(260); content.addView(pad,lp);
        Button clear=bigButton("CLEAR & TRY AGAIN",sky);content.addView(clear,match());clear.setOnClickListener(v->pad.clearPad());
        Button say=bigButton("🔊 HEAR THE LETTER / WORD",purple);content.addView(say,match());say.setOnClickListener(v->speak(sample.getText().toString()));
        addCard("Practice tip","Trace the letter on screen, then write it 3 times on paper. Ask a parent to check pencil grip and letter direction.",0xFFEFFFF7);
        Button back=bigButton("← BACK",ink);content.addView(back,match());back.setOnClickListener(v->showLearningHome());
    }

    private class DrawingPad extends View {
        Paint paint=new Paint(3); Paint guidePaint=new Paint(3); Path path=new Path(); String guide;
        DrawingPad(android.content.Context c,String g){super(c);guide=g;setBackground(round(Color.WHITE,16,0xFFB8B8CC,2));paint.setColor(purple);paint.setStrokeWidth(dp(6));paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);guidePaint.setColor(0x338080A0);guidePaint.setTextSize(dp(48));guidePaint.setTextAlign(Paint.Align.CENTER);}
        @Override protected void onDraw(Canvas c){super.onDraw(c); c.drawText(guide,getWidth()/2f,getHeight()/2f,guidePaint); c.drawPath(path,paint);}
        @Override public boolean onTouchEvent(android.view.MotionEvent e){float x=e.getX(),y=e.getY(); if(e.getAction()==android.view.MotionEvent.ACTION_DOWN){path.moveTo(x,y);invalidate();return true;} if(e.getAction()==android.view.MotionEvent.ACTION_MOVE){path.lineTo(x,y);invalidate();return true;} if(e.getAction()==android.view.MotionEvent.ACTION_UP){path.lineTo(x,y);invalidate();return true;}return true;}
        void clearPad(){path.reset();invalidate();}
    }

    private void showTopics() {
        base();
        if(selectedProfile.equals("Harishri")){
            addHero("GK Garden 🌼", "Easy UKG discovery games!");
            ArrayList<Question> easy=buildHarishriGK();
            simpleGkCard("🎨 Colours & shapes", "Recognise everyday colours and shapes", easy, "Colours");
            simpleGkCard("🐾 Animals & nature", "Learn about animals, birds and nature", easy, "Animals");
            simpleGkCard("🏡 My little world", "Body parts and everyday things", easy, "My World");
            Button all=bigButton("🌟 MIXED DISCOVERY GAME",purple);content.addView(all,match());all.setOnClickListener(v->startRun(randomSample(easy,4),false));
        } else {
            addHero("GK Explorer 🧭", "Explore school GK chapters • 10 random questions per round.");
            addHero("🌟 Core GK", "Your original Level 3 topics");
            topicCard("🪔 Festivals of India", "Festival questions", "Festivals of India", 0xFFFFF3E8);
            topicCard("💖 My Body", "Learn about our body", "My Body", 0xFFFFEFF5);
            topicCard("🐣 Animal Baby Names", "Discover animal families", "Animal Baby Names", 0xFFEFFFF7);
            topicCard("📅 Important Days and Dates", "National and world days", "Important Days and Dates", 0xFFEAF4FF);
            topicCard("🇮🇳 National Symbols", "Know India's national symbols", "National Symbols", 0xFFFFF6E5);
            topicCard("🌱 Plants", "Parts of plants and nature", "Plants", 0xFFEFFFF0);
            topicCard("🏛️ Monuments of India", "Famous places and monuments", "Monuments of India", 0xFFF3EEFF);
            topicCard("🏠 Our Houses", "Different kinds of homes", "Our Houses", 0xFFFFF0F2);
            topicCard("🔷 Shapes", "2D and 3D shapes", "Shapes", 0xFFEAFBFA);
            addHero("📘 SCHOOL BOOK GK", "36 new chapters • 21 questions in each chapter");
            topicCard("🌌 The Sky", "21 easy practice questions about the sky", "The Sky", 0xFFEAF4FF);
            topicCard("⛰️ Mountains, Plains and Seas", "21 easy practice questions about mountains, plains and seas", "Mountains, Plains and Seas", 0xFFEFFFF7);
            topicCard("🌦️ Weather and Seasons", "21 easy practice questions about weather and seasons", "Weather and Seasons", 0xFFFFF6E5);
            topicCard("🌿 Plants Around Us", "21 easy practice questions about plants around us", "Plants Around Us", 0xFFEFFFF0);
            topicCard("🌸 Flowers", "21 easy practice questions about flowers", "Flowers", 0xFFFFEFF5);
            topicCard("🍎 Fruits and Vegetables", "21 easy practice questions about fruits and vegetables", "Fruits and Vegetables", 0xFFFFF3E8);
            topicCard("🐾 Animals Around Us", "21 easy practice questions about animals around us", "Animals Around Us", 0xFFEFFFF7);
            topicCard("🦁 Land Animals", "21 easy practice questions about land animals", "Land Animals", 0xFFF3EEFF);
            topicCard("🐟 Animals That Live in Water", "21 easy practice questions about animals that live in water", "Animals That Live in Water", 0xFFEAFBFA);
            topicCard("🦋 Animals with Wings", "21 easy practice questions about animals with wings", "Animals with Wings", 0xFFFFF6E5);
            topicCard("🏡 Homes of Animals", "21 easy practice questions about homes of animals", "Homes of Animals", 0xFFFFF0F2);
            topicCard("👕 What We Wear", "21 easy practice questions about what we wear", "What We Wear", 0xFFEAF4FF);
            topicCard("🚗 Cars, Boats and Planes", "21 easy practice questions about cars, boats and planes", "Cars, Boats and Planes", 0xFFEFFFF7);
            topicCard("👩‍⚕️ Jobs", "21 easy practice questions about jobs", "Jobs", 0xFFFFEFF5);
            topicCard("🧭 Where Are They Going?", "21 easy practice questions about where are they going?", "Where Are They Going?", 0xFFF3EEFF);
            topicCard("🎲 Fun and Games", "21 easy practice questions about fun and games", "Fun and Games", 0xFFFFF3E8);
            topicCard("🏏 Bats and Balls", "21 easy practice questions about bats and balls", "Bats and Balls", 0xFFEAFBFA);
            topicCard("🎵 Making Music", "21 easy practice questions about making music", "Making Music", 0xFFFFF6E5);
            topicCard("👀 The Five Senses", "21 easy practice questions about the five senses", "The Five Senses", 0xFFFFEFF5);
            topicCard("🧱 Materials", "21 easy practice questions about materials", "Materials", 0xFFEAF4FF);
            topicCard("🧰 Things We Use", "21 easy practice questions about things we use", "Things We Use", 0xFFEFFFF7);
            topicCard("💻 Computers", "21 easy practice questions about computers", "Computers", 0xFFF3EEFF);
            topicCard("📖 Stories", "21 easy practice questions about stories", "Stories", 0xFFFFF3E8);
            topicCard("🎶 Rhymes", "21 easy practice questions about rhymes", "Rhymes", 0xFFEAFBFA);
            topicCard("🧚 Story Creatures", "21 easy practice questions about story creatures", "Story Creatures", 0xFFFFF6E5);
            topicCard("🎬 Cartoons and Movies", "21 easy practice questions about cartoons and movies", "Cartoons and Movies", 0xFFFFEFF5);
            topicCard("🔊 Sounds", "21 easy practice questions about sounds", "Sounds", 0xFFEAF4FF);
            topicCard("🔢 How Many?", "21 easy practice questions about how many?", "How Many?", 0xFFEFFFF7);
            topicCard("🧦 Pairs", "21 easy practice questions about pairs", "Pairs", 0xFFFFF3E8);
            topicCard("🌞 Day and Night", "21 easy practice questions about day and night", "Day and Night", 0xFFFFF6E5);
            topicCard("🧩 Odd One Out", "21 easy practice questions about odd one out", "Odd One Out", 0xFFEAFBFA);
            topicCard("🇮🇳 My India", "21 easy practice questions about my india", "My India", 0xFFFFF0F2);
            topicCard("⭐ Famous Indians", "21 easy practice questions about famous indians", "Famous Indians", 0xFFEFFFF7);
            topicCard("🚦 Reading Signs", "21 easy practice questions about reading signs", "Reading Signs", 0xFFEAF4FF);
            topicCard("🛕 Houses of Prayer", "21 easy practice questions about houses of prayer", "Houses of Prayer", 0xFFF3EEFF);
            topicCard("🏰 Homes, Forts, Towers and Bridges", "21 easy questions about buildings and structures", "Homes, Forts, Towers and Bridges", 0xFFEAF4FF);
            Button all=bigButton("🌟 MIXED GK ADVENTURE",purple);content.addView(all,match());all.setOnClickListener(v->startAll());
        }
        Button back=bigButton("← LEARNING WORLD",ink);content.addView(back,match());back.setOnClickListener(v->showLearningHome());
    }

    private ArrayList<Question> buildHarishriGK(){
        ArrayList<Question> q=new ArrayList<>();
        q.add(new Question("Colours","What colour is a ripe banana?",new String[]{"Yellow","Blue","Pink","Black"},0,"A ripe banana is yellow."));
        q.add(new Question("Colours","Which shape has three sides?",new String[]{"Triangle","Circle","Square","Oval"},0,"A triangle has three sides."));
        q.add(new Question("Colours","What colour are most leaves?",new String[]{"Green","Purple","Orange","Blue"},0,"Most healthy leaves are green."));
        q.add(new Question("Colours","Which shape is round?",new String[]{"Circle","Square","Triangle","Rectangle"},0,"A circle is round."));
        q.add(new Question("Animals","Which animal says meow?",new String[]{"Cat","Cow","Dog","Duck"},0,"A cat says meow."));
        q.add(new Question("Animals","Which animal gives us milk?",new String[]{"Cow","Lion","Tiger","Fox"},0,"A cow gives us milk."));
        q.add(new Question("Animals","Which bird can talk like people?",new String[]{"Parrot","Hen","Owl","Crow"},0,"A parrot can copy some human sounds."));
        q.add(new Question("Animals","Where do fish live?",new String[]{"Water","Trees","Desert","Sky"},0,"Fish live in water."));
        q.add(new Question("My World","Which body part helps us see?",new String[]{"Eyes","Ears","Nose","Feet"},0,"We see with our eyes."));
        q.add(new Question("My World","What do we use to brush our teeth?",new String[]{"Toothbrush","Spoon","Comb","Cup"},0,"We use a toothbrush to clean our teeth."));
        q.add(new Question("My World","How many days are there in a week?",new String[]{"Seven","Five","Ten","Two"},0,"There are seven days in a week."));
        q.add(new Question("My World","Which one is a fruit?",new String[]{"Apple","Potato","Carrot","Onion"},0,"An apple is a fruit."));
        return q;
    }

    private void simpleGkCard(String title,String desc,ArrayList<Question> pool,String topic){
        LinearLayout box=cardBox(0xFFFFF3E8);box.addView(label(title,18,ink,true));addGap(box,4);box.addView(label(desc,14,muted,false));content.addView(box,match());addGap(content,9);
        box.setOnClickListener(v->{ArrayList<Question> chosen=new ArrayList<>();for(Question q:pool)if(q.topic.equals(topic))chosen.add(q);startRun(randomSample(chosen),false);});
    }

    private void topicCard(String title,String desc,String topic,int color){
        LinearLayout box=cardBox(color);box.addView(label(title,18,ink,true));addGap(box,4);box.addView(label(desc,14,muted,false));content.addView(box,match());addGap(content,9);
        box.setOnClickListener(v->{List<Question> chosen=new ArrayList<>();for(Question q:allQuestions)if(q.topic.equals(topic))chosen.add(q);startRun(randomSample(chosen),false);});
    }

    private List<Question> randomSample(List<Question> pool) {
        return randomSample(pool, Math.min(10, pool.size()));
    }

    private List<Question> randomSample(List<Question> pool, int requestedCount) {
        List<Question> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled);
        int count = Math.min(requestedCount, shuffled.size());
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
        // Mixed GK Adventure draws 100 random questions from the complete GK bank.
        startRun(randomSample(allQuestions, 100), false);
    }

    private void startRun(List<Question> list, boolean review) {
        quizActive = true;
        runQuestions = list;
        index = 0;
        score = 0;
        selected = -1;
        answered = false;
        reviewMode = review;
        wrongQuestions.clear();
        firstAttemptResults.clear();
        showQuestion();
    }


    private void showBeautifulMathLesson(Question q) {
        // Keep the lesson suitable for a Class 1 child: one tiny explanation,
        // one concrete picture/example, and one simple question. No theory dump.
        String topic = q.topic.replace("Maths • ", "");
        String teacherLine = "Look at this with me!";
        String picture = "";
        String tryLine = "Can you show me with your fingers?";
        switch (topic) {
            case "Multiplication":
                teacherLine = "Two plates. Two apples on each plate.";
                picture = "🍽️  🍎🍎     🍽️  🍎🍎\n\nCount them: 1, 2 ... 3, 4.\n\n2 groups of 2 make 4 apples!";
                tryLine = "Now imagine 2 plates with 3 bananas on each. How many bananas?";
                break;
            case "Addition": case "Addition of Three Numbers":
                teacherLine = "Saryu has 2 apples. I give her 1 more.";
                picture = "🍎🍎  +  🍎  =  🍎🍎🍎\n\nCount all together: 1, 2, 3.\n\nSo, 2 + 1 = 3!";
                tryLine = "You have 3 toys and get 1 more. How many now?";
                break;
            case "Subtraction":
                teacherLine = "You have 5 apples. You give 1 apple away.";
                picture = "🍎🍎🍎🍎🍎  −  🍎\n\nCount what is left: 🍎🍎🍎🍎\n\n5 take away 1 leaves 4!";
                tryLine = "Show 4 fingers. Fold one down. How many are up?";
                break;
            case "Ordinal Numbers":
                teacherLine = "Look at the children standing in a line.";
                picture = "🚶  🚶  🚶\n\n1st       2nd       3rd\n\nThe first child is at the front.";
                tryLine = "Put 3 toys in a line. Which toy is second?";
                break;
            case "Shapes":
                teacherLine = "Look at things in your room.";
                picture = "⚽ Circle   🪟 Rectangle   🧀 Triangle\n\nA ball is round like a circle!";
                tryLine = "Can you find one circle and one rectangle near you?";
                break;
            case "Money":
                teacherLine = "You have one ₹5 coin and one ₹2 coin.";
                picture = "🪙 ₹5  +  🪙 ₹2  =  ₹7\n\nYou have 7 rupees altogether.";
                tryLine = "If you have ₹5 and get ₹1 more, how much do you have?";
                break;
            case "Time":
                teacherLine = "We eat breakfast in the morning.";
                picture = "🌞 Morning     🌤️ Afternoon     🌙 Night\n\nThe clock helps us know when.";
                tryLine = "Do you sleep in the morning or at night?";
                break;
            case "Measurement":
                teacherLine = "Let us compare two things.";
                picture = "📏 Pencil ─────     🖍️ Crayon ───\n\nThe pencil is longer.";
                tryLine = "Find a longer and a shorter object near you.";
                break;
            case "Comparison of Numbers":
                teacherLine = "Which plate has more apples?";
                picture = "🍎🍎🍎       🍎🍎\n\n3 is more than 2.";
                tryLine = "Show 4 fingers on one hand and 2 on the other. Which is more?";
                break;
            case "Ordering of Numbers":
                teacherLine = "Let us put numbers in a little line.";
                picture = "1  →  2  →  3  →  4\n\nWe start with the smallest number.";
                tryLine = "What comes after 3?";
                break;
            case "Numbers Up to 50": case "Numbers Up to 100":
                teacherLine = "Count these little groups with me.";
                picture = "🔟  means ten ones.\n\n10, 11, 12, 13 ...";
                tryLine = "What number comes after 19?";
                break;
            case "Numerals on Abacus":
                teacherLine = "Let us count the beads.";
                picture = "TENS:  ●     ONES:  ●●●\n\n1 ten and 3 ones make 13.";
                tryLine = "If you see 1 ten and 2 ones, what number is it?";
                break;
            case "Data Handling":
                teacherLine = "Let us count favourite fruits.";
                picture = "🍎🍎🍎   and   🍌🍌\n\n3 apples and 2 bananas. Apples are more.";
                tryLine = "Which group has fewer fruits?";
                break;
            default:
                teacherLine = "Let's look at the question together.";
                picture = q.question + "\n\n" + q.explanation;
                tryLine = "Can you tell me the answer?";
                break;
        }

        Dialog dialog = new Dialog(this);
        dialog.setCancelable(true);
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(dp(18), dp(16), dp(18), dp(14));
        outer.setBackground(round(Color.WHITE, 26, 0xFFE8E8F0, 1));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(label("👩‍🏫", 30, ink, true), new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(label("Let's learn together!", 20, ink, true));
        titles.addView(label(topic + " • tiny lesson", 13, 0xFF77758C, false));
        header.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        outer.addView(header);

        LinearLayout lessonCard = new LinearLayout(this);
        lessonCard.setOrientation(LinearLayout.VERTICAL);
        lessonCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        lessonCard.setBackground(round(0xFFFFF4E8, 20, 0x00000000, 0));
        TextView teacher = label(teacherLine, 19, ink, true);
        teacher.setLineSpacing(dp(3), 1.0f);
        lessonCard.addView(teacher);
        TextView example = label(picture, 20, 0xFF29283A, false);
        example.setPadding(0, dp(12), 0, dp(12));
        example.setLineSpacing(dp(5), 1.0f);
        lessonCard.addView(example);
        TextView tryText = label("🧩 YOUR TURN\n" + tryLine, 17, 0xFF246B50, true);
        tryText.setPadding(0, dp(8), 0, 0);
        lessonCard.addView(tryText);
        LinearLayout.LayoutParams lessonParams = new LinearLayout.LayoutParams(-1, -2);
        lessonParams.setMargins(0, dp(16), 0, dp(12));
        outer.addView(lessonCard, lessonParams);

        Button backToQuestion = bigButton("← BACK TO QUESTION", 0xFF5B62C8);
        outer.addView(backToQuestion, new LinearLayout.LayoutParams(-1, dp(48)));
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        Button listen = bigButton("🔊 LISTEN", 0xFF7774C8);
        Button done = bigButton("GOT IT ✓", 0xFF24966B);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1);
        lp.setMargins(0, dp(8), dp(6), 0); actions.addView(listen, lp);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, dp(46), 1);
        rp.setMargins(dp(6), dp(8), 0, 0); actions.addView(done, rp);
        outer.addView(actions);

        backToQuestion.setOnClickListener(v -> { if (speech != null) speech.stop(); dialog.dismiss(); });
        done.setOnClickListener(v -> { if (speech != null) speech.stop(); dialog.dismiss(); });
        // Capture the completed lesson text in final values for the click listener.
        final String listenTeacherLine = teacherLine;
        final String listenPicture = picture;
        final String listenTryLine = tryLine;
        listen.setOnClickListener(v -> {
            if (speech != null) speech.speak(listenTeacherLine + ". "
                            + listenPicture.replace("\n", ". ") + ". " + listenTryLine,
                    TextToSpeech.QUEUE_FLUSH, null, "math_lesson");
        });
        dialog.setOnKeyListener((d, keyCode, event) -> {
            if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                if (speech != null) speech.stop();
                dialog.dismiss();
                return true;
            }
            return false;
        });
        dialog.setContentView(outer);
        dialog.setOnDismissListener(d -> { if (speech != null) speech.stop(); });
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(Math.min(getResources().getDisplayMetrics().widthPixels - dp(28), dp(460)),
                    -2);
        }
    }

    private String mathBigIdea(String topic) {
        String t = topic.replace("Maths • ", "");
        switch (t) {
            case "Addition": case "Addition of Three Numbers": return "Addition means JOINING groups. Put groups together and count how many there are altogether. The plus sign (+) means add.";
            case "Subtraction": return "Subtraction means TAKING AWAY. When things are given away or removed, count what is LEFT. The minus sign (−) means take away.";
            case "Multiplication": return "Multiplication means counting EQUAL GROUPS. It is a quick way to add the same number again and again. The times sign is (×).";
            case "Ordinal Numbers": return "Ordinal numbers tell POSITION in a line: first, second, third. They tell WHERE someone is, not how many people there are.";
            case "Numbers Up to 50": case "Numbers Up to 100": return "Numbers tell HOW MANY. In a two-digit number, the first digit tells tens and the second digit tells ones.";
            case "Numerals on Abacus": return "An abacus shows numbers with beads. The tens column has groups of ten; the ones column has single beads.";
            case "Comparison of Numbers": return "We compare numbers to find which is BIGGER, SMALLER or THE SAME. Count two piles to compare them.";
            case "Ordering of Numbers": return "Ordering means putting numbers in a line, from smallest to biggest or biggest to smallest.";
            case "Shapes": return "Shapes are all around us. We identify them by their sides, corners and curved edges.";
            case "Data Handling": return "Data is information we collect. Picture charts and tally marks help us count and compare things.";
            case "Money": return "Money helps us buy things. Coins and notes have values. Add rupees to find the total cost.";
            case "Time": return "A clock tells us the time. The short hand shows the hour and the long hand shows the minutes.";
            case "Measurement": return "Measurement helps us compare length, height, weight and capacity using tools such as rulers and weighing scales.";
            default: return "Let's understand the idea with a real-life example. Look carefully, use objects you can touch, and count one step at a time.";
        }
    }

    private void addLessonSection(LinearLayout parent, String title, String bodyText, int background) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(round(background, 18, 0x00000000, 0));
        TextView h = label(title, 14, 0xFF45436B, true);
        h.setPadding(0, 0, 0, dp(7));
        TextView body = label(bodyText, 16, 0xFF29283A, false);
        body.setLineSpacing(dp(4), 1.05f);
        body.setGravity(Gravity.START);
        card.addView(h); card.addView(body);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, dp(10));
        parent.addView(card, params);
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

        Button backQuestion = bigButton(index > 0 ? "← PREVIOUS QUESTION" : "← BACK TO LEARNING", ink);
        backQuestion.setTextSize(12);
        content.addView(backQuestion, new LinearLayout.LayoutParams(-1, dp(38)));
        backQuestion.setOnClickListener(v -> {
            if (index > 0) { index--; showQuestion(); }
            else { quizActive = false; showLearningHome(); }
        });
        addGap(content, 8);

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
        addGap(content, 8);
        if (q.topic.startsWith("Maths • ")) {
            Button understand = bigButton("💡 UNDERSTAND", sky);
            understand.setTextSize(13);
            content.addView(understand, new LinearLayout.LayoutParams(-1, dp(42)));
            understand.setOnClickListener(v -> showBeautifulMathLesson(q));
            addGap(content, 10);
        } else addGap(content, 6);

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

        if (!firstAttemptResults.containsKey(index)) {
            firstAttemptResults.put(index, correct);
            if (correct) score++;
            else if (!wrongQuestions.contains(q)) wrongQuestions.add(q);
        }

        if (correct) {
            optionCards[selected].setBackground(round(0xFFE3F8EB, 18, green, 3));
            optionCards[selected].setTextColor(green);
            feedback.setText("🎉 HURRAY! THAT IS CORRECT!\n\n" + q.explanation);
            feedback.setTextColor(green);
        } else {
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
        quizActive = false;
        progressStore.edit().putInt(selectedProfile+"_stars",progressStore.getInt(selectedProfile+"_stars",0)+Math.max(1,score)).apply();
        recordPractice();
        base();
        addHero("You did it, Twinkle! 🏆", "Every question makes you smarter!");
        LinearLayout scoreCard = cardBox(0xFFEFEAFF);
        TextView scoreTitle = label("YOUR SCORE", 15, purple, true);
        scoreTitle.setGravity(Gravity.CENTER);
        scoreCard.addView(scoreTitle);
        TextView scoreValue = label(score + " / " + runQuestions.size(), 42, ink, true);
        scoreValue.setGravity(Gravity.CENTER);
        scoreCard.addView(scoreValue);
        TextView name = label(selectedProfile, 17, ink, true);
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
        home.setOnClickListener(v -> showLearningHome());
    }

    private void addHero(String title, String subtitle) {
        LinearLayout hero = cardBox(0xFFEFEAFF);
        TextView t = label(title, 27, ink, true);
        TextView s = label(subtitle, 15, muted, false);
        hero.addView(t);
        addGap(hero, 7);
        hero.addView(s);
        content.addView(hero, match());
        t.setScaleX(0.92f); t.setScaleY(0.92f); t.setAlpha(0f);
        t.animate().scaleX(1f).scaleY(1f).alpha(1f).setStartDelay(90).setDuration(420).start();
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
        box.setAlpha(0f);
        box.setTranslationY(dp(14));
        box.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                v.animate().alpha(1f).translationY(0f).setDuration(360).start();
                v.removeOnAttachStateChangeListener(this);
            }
            @Override public void onViewDetachedFromWindow(View v) { }
        });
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
        b.setAlpha(0f);
        b.setTranslationY(dp(8));
        b.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                v.animate().alpha(1f).translationY(0f).setDuration(300).start();
                v.removeOnAttachStateChangeListener(this);
            }
            @Override public void onViewDetachedFromWindow(View v) { }
        });
        b.setOnTouchListener((view, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP ||
                       event.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(130).start();
            }
            return false;
        });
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
