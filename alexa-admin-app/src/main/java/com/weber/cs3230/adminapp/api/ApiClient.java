package com.weber.cs3230.adminapp.api;

import com.google.gson.Gson;
import com.weber.cs3230.adminapp.api.MetricDetailList;

public class ApiClient {

    private final HttpCommunicator httpCommunicator = new HttpCommunicator();
    private final String baseUrl = "https://cs3230-student-4-5c0302076aeb.herokuapp.com";
    //private final String baseUrl = "http://localhost:8080";

    public boolean validateCreds(String username, String password) {
        try {
            Credentials credentials = new Credentials();
            credentials.setUsername(username);
            credentials.setPassword(password);
            String response = httpCommunicator.communicate("POST", baseUrl + "/credentials", new Gson().toJson(credentials), String.class);
            System.out.println("valid creds response: " + response);
            return true;
        } catch (Exception e) {
            System.err.println("Failed to validate creds");
            e.printStackTrace();
            return false;
        }
    }

    public IntentDetailList getIntents() {
        return httpCommunicator.communicate("GET", baseUrl + "/intents", IntentDetailList.class);
    }

    public IntentDetail saveNewIntent(String name) {
        IntentDetail intent = new IntentDetail();
        intent.setName(name);
        return httpCommunicator.communicate("POST", baseUrl + "/intents", new Gson().toJson(intent), IntentDetail.class);
    }

    public IntentDetail updateIntent(long intentID, String name) {
        IntentDetail intent = new IntentDetail();
        intent.setIntentID(intentID);
        intent.setName(name);
        return httpCommunicator.communicate("PUT", baseUrl + "/intents/" + intentID, new Gson().toJson(intent), IntentDetail.class);
    }

    public void deleteIntent(long intentID) {
        httpCommunicator.communicate("DELETE", baseUrl + "/intents/" + intentID, String.class);
    }

    public IntentAnswerList getAnswers(long intentID) {
        return httpCommunicator.communicate("GET", baseUrl + "/intents/" + intentID + "/answers", IntentAnswerList.class);
    }

    public IntentAnswer saveNewAnswer(long intentID, String text) {
        IntentAnswer answer = new IntentAnswer();
        answer.setText(text);
        answer.setIntentID(intentID);
        return httpCommunicator.communicate("POST", baseUrl + "/intents/" + intentID + "/answers", new Gson().toJson(answer), IntentAnswer.class);
    }

    public IntentAnswer updateAnswer(long intentID, long answerID, String text) {
        IntentAnswer answer = new IntentAnswer();
        answer.setText(text);
        answer.setIntentID(intentID);
        answer.setAnswerID(answerID);
        return httpCommunicator.communicate("PUT", baseUrl + "/intents/" + intentID + "/answers/" + answerID, new Gson().toJson(answer), IntentAnswer.class);
    }

    public void deleteAnswer(long intentID, long answerID) {
        try {
            httpCommunicator.communicate("DELETE", baseUrl + "/intents/" + intentID + "/answers/" + answerID, String.class);
        } catch (RuntimeException e) {
            // Handle the exception, e.g., log the error or notify the user
            System.err.println("Error deleting answer: " + e.getMessage());
        }
    }

    public MetricDetailList getMetrics() {
        return httpCommunicator.communicate("GET", baseUrl + "/metrics", MetricDetailList.class);
    }
}