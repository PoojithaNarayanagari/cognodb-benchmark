package com.benchmark.workloads;

import com.benchmark.database.GraphDatabase;
import com.benchmark.utils.Measurement;
import org.neo4j.driver.Session;

public class AggregationWorkload implements Workload {
    private static final int ITERATIONS = 100;
    
    @Override
    public String getName() {
        return "Aggregation";
    }
    
    @Override
    public String getDescription() {
        return "Counts friendships by user";
    }
    
    @Override
    public int getIterations() {
        return ITERATIONS;
    }
    
    @Override
    public void warmup(GraphDatabase db) throws Exception {
        System.out.println("  Warming up for " + getName() + "...");
        try (Session session = db.getSession()) {
            for (int i = 0; i < 10; i++) {
                session.run("MATCH (n:User)-[:FRIENDS]->(m:User) " +
                           "RETURN n.id, count(m) LIMIT 100").consume();
            }
        }
    }
    
    @Override
    public Measurement runAndMeasure(GraphDatabase db) throws Exception {
        System.out.println("\n📊 " + getName());
        System.out.println("━".repeat(50));
        
        Measurement measurement = new Measurement();
        
        try (Session session = db.getSession()) {
            // Warmup
            warmup(db);
            
            // Measure
            measurement.start();
            
            for (int i = 0; i < ITERATIONS; i++) {
                long start = System.currentTimeMillis();
                session.run("MATCH (n:User)-[:FRIENDS]->(m:User) " +
                           "RETURN n.id, count(m) ORDER BY count(m) DESC LIMIT 100").consume();
                measurement.addLatency(System.currentTimeMillis() - start);
            }
            
            measurement.stop();
            measurement.printSummary(getName());
        }
        
        return measurement;
    }
}