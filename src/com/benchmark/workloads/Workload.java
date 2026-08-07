package com.benchmark.workloads;

import com.benchmark.database.GraphDatabase;
import com.benchmark.utils.Measurement;

public interface Workload {
    Measurement runAndMeasure(GraphDatabase db) throws Exception;
    String getName();
    String getDescription();
    int getIterations();
    void warmup(GraphDatabase db) throws Exception;
}
