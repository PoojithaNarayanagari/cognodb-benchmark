package com.benchmark.database;

import com.benchmark.config.BenchmarkConfig;

/**
 * Memgraph Cloud implementation
 * Memgraph uses the same Bolt protocol as Neo4j!
 * So we can reuse Neo4jDatabase
 */
public class MemgraphDatabase extends Neo4jDatabase {
    
    public MemgraphDatabase(BenchmarkConfig config) {
        super(config);
        // Override platform name
        setPlatformName("Memgraph Cloud");
        // Update specs for Memgraph free tier
        // You should verify these specs
    }
    
    @Override
    public DatabaseSpecs getSpecs() {
        return new DatabaseSpecs("Memgraph", "Free", 0.5, 256, 1, "AWS");
    }
}