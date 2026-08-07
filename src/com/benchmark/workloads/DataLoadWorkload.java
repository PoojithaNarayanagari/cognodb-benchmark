package com.benchmark.workloads;

import com.benchmark.database.GraphDatabase;
import com.benchmark.utils.Measurement;

public class DataLoadWorkload implements Workload {
    private static final String DATA_FILE = "data/pokec-100k.txt";
    
    @Override
    public String getName() {
        return "Data Loading";
    }
    
    @Override
    public String getDescription() {
        return "Loads dataset into database";
    }
    
    @Override
    public int getIterations() {
        return 1;
    }
    
    @Override
    public void warmup(GraphDatabase db) throws Exception {
        // No warmup needed for data load
    }
    
    @Override
    public Measurement runAndMeasure(GraphDatabase db) throws Exception {
        System.out.println("\n📥 " + getName());
        System.out.println("━".repeat(50));
        
        Measurement measurement = new Measurement();
        measurement.start();
        
        try {
            db.loadData(DATA_FILE);
        } catch (Exception e) {
            System.err.println("Error loading data: " + e.getMessage());
            throw e;
        }
        
        measurement.stop();
        measurement.printSummary(getName());
        return measurement;
    }
}