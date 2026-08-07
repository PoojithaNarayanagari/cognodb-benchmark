package com.benchmark;

import com.benchmark.config.BenchmarkConfig;
import com.benchmark.database.*;
import com.benchmark.utils.ResultsExporter;
import com.benchmark.workloads.*;
import java.util.*;

public class Main {
    private static final ResultsExporter exporter = new ResultsExporter();
    
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java -jar cognodb-benchmark.jar [COGNO|NEO4J|MEMGRAPH|ARANGO|ALL]");
            System.out.println("Example: java -jar cognodb-benchmark.jar COGNO");
            System.out.println("Example: java -jar cognodb-benchmark.jar ALL");
            System.exit(1);
        }
        
        String target = args[0].toUpperCase();
        List<String> platforms = getPlatforms(target);
        
        for (String platform : platforms) {
            System.out.println("\n🚀 Running benchmarks for: " + platform);
            System.out.println("═".repeat(50));
            runPlatform(platform);
        }
        
        try {
            exporter.exportToJSON("results.json");
            exporter.exportToCSV("results.csv");
            exporter.printSummary();
        } catch (Exception e) {
            System.err.println("Failed to export results: " + e.getMessage());
        }
        
        System.out.println("\n✅ All benchmarks completed!");
    }
    
    private static List<String> getPlatforms(String target) {
        if ("ALL".equals(target)) {
            return Arrays.asList("COGNO", "NEO4J", "MEMGRAPH", "ARANGO");
        }
        return Arrays.asList(target);
    }
    
    private static void runPlatform(String prefix) {
        try {
            BenchmarkConfig config = new BenchmarkConfig(prefix);
            GraphDatabase db = createDatabase(prefix, config);
            
            try {
                db.connect(config.uri, config.username, config.password);
                System.out.println("📋 Platform specs: " + db.getSpecs());
                
                // Check if data exists
                if (!dataExists(db)) {
                    System.out.println("📥 Loading data...");
                    DataLoadWorkload dataLoad = new DataLoadWorkload();
                    exporter.addResult(db.getPlatformName(), "Data Loading", 
                        dataLoad.runAndMeasure(db));
                } else {
                    System.out.println("✅ Data already exists, skipping load");
                }
                
                // Run all workloads
                runWorkload(db, new TraversalWorkload(1));
                runWorkload(db, new TraversalWorkload(2));
                runWorkload(db, new TraversalWorkload(3));
                runWorkload(db, new LookupWorkload());
                runWorkload(db, new AggregationWorkload());
                runWorkload(db, new MixedWorkload(5));
                runWorkload(db, new MixedWorkload(10));
                runWorkload(db, new MixedWorkload(20));
                
            } finally {
                db.close();
            }
        } catch (Exception e) {
            System.err.println("❌ Failed to run benchmarks for " + prefix + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static GraphDatabase createDatabase(String prefix, BenchmarkConfig config) {
        switch (prefix) {
            case "COGNO":
                Neo4jDatabase cognoDb = new Neo4jDatabase(config);
                cognoDb.setPlatformName("CognoDB Cloud");
                return cognoDb;
            case "NEO4J":
                return new Neo4jDatabase(config);
            case "MEMGRAPH":
                return new MemgraphDatabase(config);
            case "ARANGO":
                return new ArangoDatabase(config);
            default:
                throw new IllegalArgumentException("Unknown platform: " + prefix);
        }
    }
    
    private static boolean dataExists(GraphDatabase db) {
        try (var session = db.getSession()) {
            var result = session.run("MATCH (n:User) RETURN count(n) as count");
            if (result.hasNext()) {
                long count = result.next().get("count").asLong();
                System.out.println("📊 Found " + count + " user nodes");
                return count > 0;
            }
        } catch (Exception e) {
            System.err.println("Error checking data: " + e.getMessage());
        }
        return false;
    }
    
    private static void runWorkload(GraphDatabase db, Workload workload) {
        try {
            System.out.println("\n📊 Running: " + workload.getName());
            var measurement = workload.runAndMeasure(db);
            exporter.addResult(db.getPlatformName(), workload.getName(), measurement);
            exporter.addSpecs(db.getPlatformName(), db.getSpecs().toString());
        } catch (Exception e) {
            System.err.println("❌ Workload failed: " + workload.getName());
            e.printStackTrace();
        }
    }
}