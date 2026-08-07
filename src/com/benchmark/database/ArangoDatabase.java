package com.benchmark.database;

import com.arangodb.ArangoDB;
import com.arangodb.ArangoDatabase;
import com.benchmark.config.BenchmarkConfig;
import org.neo4j.driver.Session;

import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * ArangoDB Cloud implementation
 * ArangoDB uses its own driver, not Neo4j's Bolt protocol
 */
public class ArangoDatabase implements GraphDatabase {
    private ArangoDB arangoDB;
    private ArangoDatabase database;
    private final BenchmarkConfig config;
    private String platformName = "ArangoDB Cloud";
    private DatabaseSpecs specs;
    
    public ArangoDatabase(BenchmarkConfig config) {
        this.config = config;
        this.specs = new DatabaseSpecs("ArangoDB", "Free", 0.5, 256, 1, "AWS");
    }
    
    @Override
    public void connect(String uri, String username, String password) {
        // Parse host from URI (remove http:// or https://)
        String host = uri.replace("http://", "").replace("https://", "");
        
        arangoDB = new ArangoDB.Builder()
            .host(host, 8529)
            .user(username)
            .password(password)
            .build();
        
        database = arangoDB.db("_system");
        System.out.println("✅ Connected to ArangoDB: " + uri);
        
        // Create collections if they don't exist
        if (!database.collection("User").exists()) {
            database.createCollection("User");
            System.out.println("  Created collection: User");
        }
        if (!database.collection("Friends").exists()) {
            database.createCollection("Friends");
            System.out.println("  Created collection: Friends");
        }
    }
    
    @Override
    public Session getSession() {
        // ArangoDB doesn't use Neo4j Session
        // This is a placeholder - we'll handle ArangoDB differently
        throw new UnsupportedOperationException("ArangoDB doesn't support Neo4j Session");
    }
    
    @Override
    public void close() {
        if (arangoDB != null) {
            arangoDB.shutdown();
            System.out.println("🔒 Connection closed for: " + platformName);
        }
    }
    
    @Override
    public String getPlatformName() {
        return platformName;
    }
    
    @Override
    public DatabaseSpecs getSpecs() {
        return specs;
    }
    
    @Override
    public void loadData(String dataFile) throws Exception {
        System.out.println("📥 Loading data into ArangoDB from: " + dataFile);
        long startTime = System.currentTimeMillis();
        
        // Check if file exists
        if (!Files.exists(Paths.get(dataFile))) {
            System.err.println("❌ Data file not found: " + dataFile);
            return;
        }
        
        // Count total lines
        long totalRelationships = Files.lines(Paths.get(dataFile)).count();
        System.out.println("  Total relationships to load: " + totalRelationships);
        
        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 2) {
                    try {
                        long sourceId = Long.parseLong(parts[0]);
                        long targetId = Long.parseLong(parts[1]);
                        
                        // Insert source node if doesn't exist
                        String aqlSource = String.format(
                            "UPSERT {_key: '%d'} " +
                            "INSERT {_key: '%d', id: %d} " +
                            "UPDATE {} IN User",
                            sourceId, sourceId, sourceId
                        );
                        database.query(aqlSource, null);
                        
                        // Insert target node if doesn't exist
                        String aqlTarget = String.format(
                            "UPSERT {_key: '%d'} " +
                            "INSERT {_key: '%d', id: %d} " +
                            "UPDATE {} IN User",
                            targetId, targetId, targetId
                        );
                        database.query(aqlTarget, null);
                        
                        // Create edge
                        String aqlEdge = String.format(
                            "INSERT {_from: 'User/%d', _to: 'User/%d'} INTO Friends",
                            sourceId, targetId
                        );
                        database.query(aqlEdge, null);
                        
                        loaded++;
                        if (loaded % 1000 == 0) {
                            System.out.println("  Loaded " + loaded + " relationships");
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid lines
                    }
                }
            }
        }
        
        long endTime = System.currentTimeMillis();
        
        // Verify data was loaded
        var result = database.query("FOR u IN User RETURN COUNT(u)", null);
        long nodeCount = 0;
        if (result.hasNext()) {
            nodeCount = ((Number) result.next().get("COUNT")).longValue();
        }
        
        var relResult = database.query("FOR e IN Friends RETURN COUNT(e)", null);
        long relCount = 0;
        if (relResult.hasNext()) {
            relCount = ((Number) relResult.next().get("COUNT")).longValue();
        }
        
        System.out.println("✅ Data load complete!");
        System.out.println("  Nodes: " + nodeCount + ", Relationships: " + relCount);
        System.out.println("  Time: " + (endTime - startTime) + " ms");
        System.out.println("  Throughput: " + String.format("%.2f", 
            relCount * 1000.0 / (endTime - startTime)) + " rel/sec");
    }
}