package com.weber.cs3230.alexa;

import com.amazon.speech.json.SpeechletRequestEnvelope;
import com.amazon.speech.speechlet.*;
import com.amazon.speech.slu.Intent;
import com.weber.cs3230.AlexaIntentHandler;
import com.weber.cs3230.NoAvailableAnswerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class HandlerSpeechlet implements SpeechletV2 {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final AlexaIntentHandler alexaIntentHandler;
    private final AlexaUtils alexaUtils;

    @Autowired
    public HandlerSpeechlet(AlexaIntentHandler alexaIntentHandler) {
        this.alexaIntentHandler = alexaIntentHandler;
        this.alexaUtils = new AlexaUtils("Could you please repeat that?");
    }

    @Override
    public void onSessionStarted(SpeechletRequestEnvelope<SessionStartedRequest> requestEnvelope) {
        log.info("Session started");
        // No implementation needed
    }

    @Override
    public SpeechletResponse onLaunch(SpeechletRequestEnvelope<LaunchRequest> requestEnvelope) {
        log.info("Launching...");
        Session session = requestEnvelope.getSession();
        return alexaUtils.getOnLaunchResponse(session, "Hello", "Launching...");
    }

    @Override
    public SpeechletResponse onIntent(SpeechletRequestEnvelope<IntentRequest> requestEnvelope) {
        Session session = requestEnvelope.getSession();
        Intent intent = requestEnvelope.getRequest().getIntent();
        String intentName = intent.getName();

        try {
            log.info("Handling intent: " + intentName);
            String response = alexaIntentHandler.handleIntent(intentName);

            if (response == null) {
                log.warn("Unrecognized intent: " + intentName);
                return alexaUtils.getUnrecognizedResponse(session, "Unrecognized Intent", "Sorry, I didn't understand that.");
            } else {
                return alexaUtils.getNormalResponse(session, "Intent Response", response);
            }
        } catch (NoAvailableAnswerException e) {
            log.error("No available answer for intent", e);
            return alexaUtils.getUnrecognizedResponse(session, "No Available Answer", "I have no answer for you there");
        } catch (Exception e) {
            log.error("Error occurred", e);
            return alexaUtils.getUnrecognizedResponse(session, "Unknown Error", "An unknown error occurred, try again");
        }
    }

    @Override
    public void onSessionEnded(SpeechletRequestEnvelope<SessionEndedRequest> requestEnvelope) {
        log.info("Session ended");
        // No implementation needed
    }
}