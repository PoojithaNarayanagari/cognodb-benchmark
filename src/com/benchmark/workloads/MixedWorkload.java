package com.benchmark.workloads;

import com.benchmark.database.GraphDatabase;
import com.benchmark.utils.Measurement;
import org.neo4j.driver.Session;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ThreadLocalRandom;

public class MixedWorkload implements Workload {
    private final int clientCount;
    private static final int DURATION_SECONDS = 30;
    
    public MixedWorkload(int clientCount) {
        this.clientCount = clientCount;
    }
    
    @Override
    public String getName() {
        return "Mixed Workload (" + clientCount + " clients)";
    }
    
    @Override
    public String getDescription() {
        return "Read/write mix with " + clientCount + " concurrent clients";
    }
    
    @Override
    public int getIterations() {
        return 1;
    }
    
    @Override
    public void warmup(GraphDatabase db) throws Exception {
        System.out.println("  Warming up for " + getName() + "...");
        try (Session session = db.getSession()) {
            long endWarmup = System.currentTimeMillis() + 5000;
            while (System.currentTimeMillis() < endWarmup) {
                session.run("MATCH (n:User)-[:FRIENDS]->(m:User) RETURN m.id LIMIT 10").consume();
            }
        }
    }
    
    @Override
    public Measurement runAndMeasure(GraphDatabase db) throws Exception {
        System.out.println("\n⚡ " + getName());
        System.out.println("━".repeat(50));
        
        Measurement measurement = new Measurement();
        measurement.start();
        
        ExecutorService executor = Executors.newFixedThreadPool(clientCount);
        AtomicLong operations = new AtomicLong(0);
        
        long endTime = System.currentTimeMillis() + DURATION_SECONDS * 1000;
        
        // Warmup
        warmup(db);
        
        // Run clients
        for (int i = 0; i < clientCount; i++) {
            executor.submit(() -> {
                try (Session session = db.getSession()) {
                    while (System.currentTimeMillis() < endTime) {
                        long start = System.currentTimeMillis();
                        
                        if (Math.random() < 0.7) {
                            // Read
                            session.run("MATCH (n:User)-[:FRIENDS]->(m:User) " +
                                       "RETURN m.id LIMIT 10").consume();
                        } else {
                            // Write
                            long id1 = ThreadLocalRandom.current().nextLong(1, 1000000);
                            long id2 = ThreadLocalRandom.current().nextLong(1, 1000000);
                            session.run(String.format(
                                "MERGE (a:User {id: %d}) " +
                                "MERGE (b:User {id: %d}) " +
                                "CREATE (a)-[:FRIENDS]->(b)",
                                id1, id2
                            )).consume();
                        }
                        
                        measurement.addLatency(System.currentTimeMillis() - start);
                        operations.incrementAndGet();
                    }
                } catch (Exception e) {
                    System.err.println("Client error: " + e.getMessage());
                }
            });
        }
        
        executor.shutdown();
        executor.awaitTermination(DURATION_SECONDS + 5, TimeUnit.SECONDS);
        
        measurement.stop();
        measurement.printSummary(getName());
        System.out.println("  Total operations: " + operations.get());
        
        return measurement;
    }
}