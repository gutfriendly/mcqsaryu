package com.gkchampion.class1;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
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
        progressStore = getSharedPreferences("learning_progress", MODE_PRIVATE);
        soundEnabled = progressStore.getBoolean("sound_enabled", true);
        speech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) speech.setLanguage(Locale.UK);
        });
        loadQuestions();
        runQuestions = new ArrayList<>(allQuestions);
        showHome();
    }

    @Override public void onDestroy() {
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
            if (h) addNumberNamesCard();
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

    private void addNumberNamesCard() {
        LinearLayout box = cardBox(0xFFEAF4FF);
        box.addView(label("🔢 Number names 1–100 • Tap and listen", 18, ink, true));
        addGap(box, 4);
        box.addView(label("Tap each digit to hear it. Then hear all digits followed by the complete number name.", 14, muted, false));
        content.addView(box, match()); addGap(content, 9);
        box.setOnClickListener(v -> showNumberNames(1));
    }

    private String[] numberParts(int n) {
        String[] digits = {"zero","one","two","three","four","five","six","seven","eight","nine"};
        String value = String.valueOf(n);
        String[] parts = new String[value.length()];
        for (int i = 0; i < value.length(); i++) {
            parts[i] = digits[value.charAt(i) - '0'];
        }
        return parts;
    }

    private String numberName(int n) {
        String[] ones = {"zero","one","two","three","four","five","six","seven","eight","nine"};
        String[] teens = {"ten","eleven","twelve","thirteen","fourteen","fifteen","sixteen","seventeen","eighteen","nineteen"};
        String[] tens = {"","","twenty","thirty","forty","fifty","sixty","seventy","eighty","ninety"};
        if(n<10) return ones[n];
        if(n<20) return teens[n-10];
        if(n==100) return "one hundred";
        return tens[n/10] + (n%10==0 ? "" : " " + ones[n%10]);
    }

    private void showNumberNames(int number) {
        final int n=Math.max(1,Math.min(100,number));
        base();
        addHero("🔢 Number " + n, "Tap each digit to hear it. The final button speaks each digit, then the complete number name!");
        addText(""+n, 64, purple, true, Gravity.CENTER);
        String[] parts=numberParts(n);
        LinearLayout partsRow=new LinearLayout(this);
        partsRow.setGravity(Gravity.CENTER);
        partsRow.setOrientation(LinearLayout.HORIZONTAL);
        for(int i=0;i<parts.length;i++){
            final String part=parts[i];
            Button partButton=bigButton("🔊 " + part, sky);
            LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(0,dp(64),1);
            pp.setMargins(dp(4),dp(4),dp(4),dp(4));
            partsRow.addView(partButton,pp);
            partButton.setOnClickListener(v->speak(part));
            if(i<parts.length-1){
                TextView plus=label("+",24,ink,true);
                partsRow.addView(plus,new LinearLayout.LayoutParams(dp(28),dp(64)));
            }
        }
        content.addView(partsRow,match());
        addGap(content,12);
        Button full=bigButton("🌟 " + numberName(n), purple);
        content.addView(full,match());
        full.setOnClickListener(v->speakNumberSequence(parts, numberName(n)));
        addText("Say the parts first. Now say them together: " + numberName(n) + ".",16,muted,false,Gravity.CENTER);
        addGap(content,12);
        LinearLayout nav=new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL);
        Button previous=bigButton("← PREVIOUS",ink);
        Button next=bigButton(n==100?"START AGAIN":"NEXT →",green);
        nav.addView(previous,new LinearLayout.LayoutParams(0,dp(58),1));
        nav.addView(next,new LinearLayout.LayoutParams(0,dp(58),1));
        content.addView(nav,match());
        previous.setEnabled(n>1);
        previous.setOnClickListener(v->showNumberNames(n-1));
        next.setOnClickListener(v->showNumberNames(n==100?1:n+1));
        Button back=bigButton("← BACK TO MATHS",ink);
        content.addView(back,match());
        back.setOnClickListener(v->openModule("Maths"));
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

    private void speakNumberSequence(String[] parts, String completeName) {
        if (!soundEnabled || speech == null) return;
        speech.setLanguage(Locale.UK);
        speech.stop();
        for (String part : parts) {
            speech.speak(part, TextToSpeech.QUEUE_ADD, null, "number-part");
        }
        speech.speak(completeName, TextToSpeech.QUEUE_ADD, null, "number-complete");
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
            addHero("GK Explorer 🧭", "Each topic has 30 questions; play 10 random questions per round.");
            topicCard("🪔 Festivals of India", "Festival questions", "Festivals of India", 0xFFFFF3E8);
            topicCard("💖 My Body", "Learn about our body", "My Body", 0xFFFFEFF5);
            topicCard("🐣 Animal Baby Names", "Discover animal families", "Animal Baby Names", 0xFFEFFFF7);
            addHero("🏆 LEVEL 3 • 22 DECEMBER 2026", "9 topics • 30 questions each • 270-question bank!");
            topicCard("📅 Important Days and Dates", "National and world days", "Important Days and Dates", 0xFFEAF4FF);
            topicCard("🇮🇳 National Symbols", "Know India's national symbols", "National Symbols", 0xFFFFF6E5);
            topicCard("🌱 Plants", "Parts of plants and nature", "Plants", 0xFFEFFFF0);
            topicCard("🏛️ Monuments of India", "Famous places and monuments", "Monuments of India", 0xFFF3EEFF);
            topicCard("🏠 Our Houses", "Different kinds of homes", "Our Houses", 0xFFFFF0F2);
            topicCard("🔷 Shapes", "2D and 3D shapes", "Shapes", 0xFFEAFBFA);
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
        // Mixed GK Adventure draws 100 random questions from the full 270-question bank.
        startRun(randomSample(allQuestions, 100), false);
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
