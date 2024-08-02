package com.weber.cs3230;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class AlexaIntentHandler {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private MetricsRecorder metricsRecorder;
    private DBAnswerGenerator dbAnswerGenerator;

    @Autowired
    public AlexaIntentHandler(MetricsRecorder metricsRecorder, DBAnswerGenerator dbAnswerGenerator) {
        this.metricsRecorder = metricsRecorder;
        this.dbAnswerGenerator = dbAnswerGenerator;
    }

    public String handleIntent(String intentName) throws NoAvailableAnswerException {
        log.info("Received intent: " + intentName);
        AlexaIntent intent = AlexaIntent.fromString(intentName);
        if (intent == null) {
            log.warn("Could not find matching enum for intent: " + intentName);
            return null;
        }

        log.info("Found matching enum for intent: " + intent);
        metricsRecorder.recordEvent(intentName);

        List<String> answers = dbAnswerGenerator.getAnswers(intent);
        if (answers.isEmpty()) {
            throw new NoAvailableAnswerException(intent);
        }
        String answer = answers.get(new Random().nextInt(answers.size()));

        return answer;
    }
}
