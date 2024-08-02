package com.weber.cs3230;

import com.weber.cs3230.data.AlexaDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DBAnswerGenerator extends AnswerGenerator {
    private final AlexaDAO alexaDAO;

    @Autowired
    public DBAnswerGenerator(AlexaDAO alexaDAO) {
        this.alexaDAO = alexaDAO;
    }

    @Override
    public List<String> getAnswers(AlexaIntent intent) {
        return alexaDAO.getAnswersForIntent(intent.getIntentName());
    }
}
