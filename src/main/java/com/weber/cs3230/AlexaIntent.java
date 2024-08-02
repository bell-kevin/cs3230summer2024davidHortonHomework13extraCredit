package com.weber.cs3230;

import java.util.Arrays;

public enum AlexaIntent {
    HOW_ARE_YOU("HowAreYou"),
    WHAT_IS_YOUR_FAVORITE_COLOR("WhatIsYourFavoriteColor"),
    TELL_ME_A_JOKE("TellMeAJoke"),
    WHATS_THE_WEATHER_LIKE_TODAY("WhatsTheWeatherLikeToday"),
    WHO_IS_YOUR_CREATOR("WhoIsYourCreator"),
    WHAT_IS_YOUR_NAME("WhatIsYourName"),
    CAN_YOU_TELL_ME_A_FACT("CanYouTellMeFact"),
    WHAT_IS_THE_MEANING_OF_LIFE("WhatIsTheMeaningOfLife"),
    DO_YOU_SLEEP("DoYouSleep"),
    CAN_YOU_EAT("CanYouEat");

    private final String intentName;

    AlexaIntent(String intentName) {
        this.intentName = intentName;
    }

    public String getIntentName() {
        return intentName;
    }

    public static AlexaIntent fromString(String intentName) {
        AlexaIntent foundIntent = Arrays.stream(AlexaIntent.values())
                .filter(intent -> intent.getIntentName().equalsIgnoreCase(intentName))
                .findFirst()
                .orElse(null);

        if (foundIntent != null) {
            new MetricsRecorder().recordEvent(foundIntent.getIntentName());
        }

        return foundIntent;
    }
}
