package com.benchmark.database;

import org.neo4j.driver.*;
import com.benchmark.config.BenchmarkConfig;
import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Neo4j / CognoDB implementation using Bolt protocol
 * Both use the same driver and protocol
 */
public class Neo4jDatabase implements GraphDatabase {
    private Driver driver;
    private Session session;
    private final BenchmarkConfig config;
    private String platformName = "Neo4j/CognoDB";
    private DatabaseSpecs specs;
    
    public Neo4jDatabase(BenchmarkConfig config) {
        this.config = config;
        this.specs = new DatabaseSpecs("Neo4j Aura/CognoDB", "Free", 0.5, 256, 1, "AWS");
    }
    
    @Override
    public void connect(String uri, String username, String password) {
        this.driver = GraphDatabase.driver(uri, AuthTokens.basic(username, password));
        
        String databaseName = System.getenv("NEO4J_DATABASE");
        if (databaseName == null || databaseName.isEmpty()) {
            databaseName = "neo4j";
        }
        
        this.session = driver.session(SessionConfig.builder()
            .withDatabase(databaseName)
            .build());
            
        System.out.println("✅ Connected to: " + uri);
        System.out.println("📚 Using database: " + databaseName);
    }
    
    @Override
    public Session getSession() {
        return session;
    }
    
    @Override
    public void close() {
        if (session != null && session.isOpen()) {
            session.close();
        }
        if (driver != null) {
            driver.close();
        }
        System.out.println("🔒 Connection closed for: " + platformName);
    }
    
    @Override
    public String getPlatformName() {
        return platformName;
    }
    
    public void setPlatformName(String name) {
        this.platformName = name;
    }
    
    @Override
    public DatabaseSpecs getSpecs() {
        return specs;
    }
    
    @Override
    public void loadData(String dataFile) throws Exception {
        System.out.println("📥 Loading data from: " + dataFile);
        long startTime = System.currentTimeMillis();
        
        // Check if file exists
        if (!Files.exists(Paths.get(dataFile))) {
            System.err.println("❌ Data file not found: " + dataFile);
            return;
        }
        
        // Create uniqueness constraint
        System.out.println("  Creating uniqueness constraint...");
        session.run("CREATE CONSTRAINT IF NOT EXISTS FOR (n:User) REQUIRE n.id IS UNIQUE");
        
        // Count total lines
        long totalRelationships = Files.lines(Paths.get(dataFile)).count();
        System.out.println("  Total relationships to load: " + totalRelationships);
        
        // Load in batches
        int batchSize = 5000;
        int loaded = 0;
        StringBuilder batch = new StringBuilder();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 2) {
                    try {
                        long sourceId = Long.parseLong(parts[0]);
                        long targetId = Long.parseLong(parts[1]);
                        
                        String cypher = String.format(
                            "MERGE (a:User {id: %d}) " +
                            "MERGE (b:User {id: %d}) " +
                            "CREATE (a)-[:FRIENDS]->(b); ",
                            sourceId, targetId
                        );
                        batch.append(cypher);
                        loaded++;
                        
                        if (loaded % batchSize == 0) {
                            session.run(batch.toString());
                            batch.setLength(0);
                            System.out.println("  Loaded " + loaded + " relationships");
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid lines
                    }
                }
            }
            
            // Execute remaining
            if (batch.length() > 0) {
                session.run(batch.toString());
                System.out.println("  Loaded " + loaded + " relationships (final batch)");
            }
        }
        
        long endTime = System.currentTimeMillis();
        
        // Verify data was loaded
        var result = session.run("MATCH (n:User) RETURN count(n) as count");
        long nodeCount = result.next().get("count").asLong();
        
        var relResult = session.run("MATCH ()-[:FRIENDS]->() RETURN count(*) as count");
        long relCount = relResult.next().get("count").asLong();
        
        System.out.println("✅ Data load complete!");
        System.out.println("  Nodes: " + nodeCount + ", Relationships: " + relCount);
        System.out.println("  Time: " + (endTime - startTime) + " ms");
        System.out.println("  Throughput: " + String.format("%.2f", 
            relCount * 1000.0 / (endTime - startTime)) + " rel/sec");
    }
}