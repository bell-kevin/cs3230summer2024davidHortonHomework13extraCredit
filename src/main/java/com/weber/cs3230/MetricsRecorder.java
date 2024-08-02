package com.weber.cs3230;

import com.google.gson.Gson;
import com.weber.cs3230.dto.Metric;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class MetricsRecorder {
    private static final String APP_NAME = "cs3230-student-4-5c0302076aeb";
    private static final String URL_STRING = "https://alexa-ghost.herokuapp.com/metric";

    private final HttpCommunicator<Metric> httpCommunicator;
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final static ExecutorService executorService = Executors.newCachedThreadPool();

    public MetricsRecorder() {
        this.httpCommunicator = new HttpCommunicator<>();
    }

    public void recordEvent(String eventName) {
        executorService.submit(() -> {
            try {
                Metric metric = createMetric(eventName);
                String json = new Gson().toJson(metric);
                Metric responseMetric = httpCommunicator.communicate(HttpMethod.POST, URL_STRING, json, Metric.class);
                log.info("Response Metric ID: {}", responseMetric.getMetricID());
            } catch (Exception e) {
                log.error("Error occurred", e);
            }
        });
    }

    private Metric createMetric(String eventName) {
        Metric metric = new Metric();
        metric.setAppName(APP_NAME);
        metric.setEventName(eventName);
        return metric;
    }
}
