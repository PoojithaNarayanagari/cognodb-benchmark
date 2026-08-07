package com.benchmark.workloads;

import com.benchmark.database.GraphDatabase;
import com.benchmark.utils.Measurement;
import org.neo4j.driver.Session;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class LookupWorkload implements Workload {
    private final List<Long> nodeIds = new ArrayList<>();
    private static final int ITERATIONS = 100;
    
    @Override
    public String getName() {
        return "Point Lookup";
    }
    
    @Override
    public String getDescription() {
        return "Looks up nodes by ID";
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
                long id = getRandomNodeId(session);
                session.run("MATCH (n:User {id: " + id + "}) RETURN n").consume();
            }
        }
    }
    
    @Override
    public Measurement runAndMeasure(GraphDatabase db) throws Exception {
        System.out.println("\n🔎 " + getName());
        System.out.println("━".repeat(50));
        
        Measurement measurement = new Measurement();
        
        try (Session session = db.getSession()) {
            // Warmup
            warmup(db);
            
            // Measure
            measurement.start();
            
            for (int i = 0; i < ITERATIONS; i++) {
                long id = getRandomNodeId(session);
                long start = System.currentTimeMillis();
                session.run("MATCH (n:User {id: " + id + "}) RETURN n").consume();
                measurement.addLatency(System.currentTimeMillis() - start);
            }
            
            measurement.stop();
            measurement.printSummary(getName());
        }
        
        return measurement;
    }
    
    private long getRandomNodeId(Session session) {
        if (nodeIds.isEmpty()) {
            var result = session.run("MATCH (n:User) RETURN n.id LIMIT 500");
            while (result.hasNext()) {
                nodeIds.add(result.next().get("n.id").asLong());
            }
        }
        if (nodeIds.isEmpty()) {
            return 1;
        }
        return nodeIds.get(ThreadLocalRandom.current().nextInt(nodeIds.size()));
    }
}