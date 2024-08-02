package com.weber.cs3230.adminapp.api;

import java.util.ArrayList;
import java.util.List;



public class MetricDetailList {
    private List<MetricDetail> metrics = new ArrayList<>();

    public List<MetricDetail> getMetrics() {
        return metrics;
    }

    public void setMetrics(List<MetricDetail> metrics) {
        this.metrics = metrics;
    }
}

