package com.benchmark.workloads;

import com.benchmark.database.GraphDatabase;
import com.benchmark.utils.Measurement;
import org.neo4j.driver.Session;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class TraversalWorkload implements Workload {
    private final int hopDepth;
    private final List<Long> startNodes = new ArrayList<>();
    private static final int ITERATIONS = 100;
    
    public TraversalWorkload(int hopDepth) {
        this.hopDepth = hopDepth;
    }
    
    @Override
    public String getName() {
        return hopDepth + "-Hop Traversal";
    }
    
    @Override
    public String getDescription() {
        return "Finds nodes " + hopDepth + " hops away";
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
                long id = getRandomStartNode(session);
                session.run(String.format(
                    "MATCH (start:User {id: %d})-[*1..%d]-(friend) RETURN friend.id LIMIT 100",
                    id, hopDepth
                )).consume();
            }
        }
    }
    
    @Override
    public Measurement runAndMeasure(GraphDatabase db) throws Exception {
        System.out.println("\n🔍 " + getName());
        System.out.println("━".repeat(50));
        
        Measurement measurement = new Measurement();
        
        try (Session session = db.getSession()) {
            // Warmup
            warmup(db);
            
            // Measure
            measurement.start();
            
            for (int i = 0; i < ITERATIONS; i++) {
                long id = getRandomStartNode(session);
                long start = System.currentTimeMillis();
                session.run(String.format(
                    "MATCH (start:User {id: %d})-[*1..%d]-(friend) RETURN friend.id LIMIT 100",
                    id, hopDepth
                )).consume();
                measurement.addLatency(System.currentTimeMillis() - start);
            }
            
            measurement.stop();
            measurement.printSummary(getName());
        }
        
        return measurement;
    }
    
    private long getRandomStartNode(Session session) {
        if (startNodes.isEmpty()) {
            var result = session.run("MATCH (n:User) RETURN n.id LIMIT 500");
            while (result.hasNext()) {
                startNodes.add(result.next().get("n.id").asLong());
            }
        }
        if (startNodes.isEmpty()) {
            return 1;
        }
        return startNodes.get(ThreadLocalRandom.current().nextInt(startNodes.size()));
    }
}