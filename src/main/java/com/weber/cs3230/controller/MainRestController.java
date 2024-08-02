package com.weber.cs3230.controller;

import com.weber.cs3230.data.AlexaDAO;
import com.weber.cs3230.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class MainRestController {

    private final AlexaDAO alexaDAO;

    @Autowired
    public MainRestController(AlexaDAO alexaDAO) {
        this.alexaDAO = alexaDAO;
    }

    @RequestMapping(value = "/health", method = RequestMethod.GET)
    public String healthCheck() {
        //log.info("health check request");
        return "up and running";
    }

    @PostMapping("/credentials")
    public ResponseEntity<Boolean> validateCreds(@RequestBody Credentials credentials) {
        boolean isValid = alexaDAO.validateCreds(credentials);
        return ResponseEntity.ok(isValid);
    }

    @GetMapping("/intents")
    public ResponseEntity<IntentDetailList> getIntents() {
        IntentDetailList intentList = alexaDAO.getIntentList();
        return ResponseEntity.ok(intentList);
    }

    @GetMapping("/intents/{intentID}/answers")
    public ResponseEntity<IntentAnswerList> getAnswers(@PathVariable long intentID) {
        IntentAnswerList answerList = alexaDAO.getAnswerList(intentID);
        return ResponseEntity.ok(answerList);
    }

    @PostMapping("/intents")
    public ResponseEntity<IntentDetail> addNewIntent(@RequestBody IntentDetail intentDetail) {
        IntentDetail newIntent = alexaDAO.saveNewIntent(intentDetail);
        return ResponseEntity.ok(newIntent);
    }

    @PutMapping("/intents/{intentID}")
    public ResponseEntity<IntentDetail> updateIntent(@PathVariable long intentID, @RequestBody IntentDetail intentDetail) {
        intentDetail.setIntentID(intentID);
        IntentDetail updatedIntent = alexaDAO.saveExistingIntent(intentDetail);
        return ResponseEntity.ok(updatedIntent);
    }

    @DeleteMapping("/intents/{intentID}")
    public ResponseEntity<Void> deleteIntent(@PathVariable long intentID) {
        alexaDAO.deleteIntent(intentID);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/intents/{intentID}/answers")
    public ResponseEntity<IntentAnswer> addNewAnswer(@PathVariable long intentID, @RequestBody IntentAnswer intentAnswer) {
        IntentAnswer newAnswer = alexaDAO.saveNewAnswer(intentAnswer, intentID);
        return ResponseEntity.ok(newAnswer);
    }

    @PutMapping("/intents/{intentID}/answers/{answerID}")
    public ResponseEntity<IntentAnswer> updateAnswer(@PathVariable long intentID, @PathVariable long answerID, @RequestBody IntentAnswer intentAnswer) {
        intentAnswer.setAnswerID(answerID);
        IntentAnswer updatedAnswer = alexaDAO.saveExistingAnswer(intentAnswer, intentID);
        return ResponseEntity.ok(updatedAnswer);
    }

    @DeleteMapping("/intents/{intentID}/answers/{answerID}")
    public ResponseEntity<Void> deleteAnswer(@PathVariable long intentID, @PathVariable long answerID) {
        alexaDAO.deleteAnswer(intentID, answerID);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/metrics")
    public MetricDetailList getMetrics() {
        return alexaDAO.getMetrics();
    }

}
