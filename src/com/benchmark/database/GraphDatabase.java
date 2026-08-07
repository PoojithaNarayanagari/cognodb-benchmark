package com.benchmark.database;

import org.neo4j.driver.Session;

/**
 * Interface for all graph database implementations
 * This ensures all databases have the same methods
 */
public interface GraphDatabase extends AutoCloseable {
    /**
     * Connect to the database
     */
    void connect(String uri, String username, String password);
    
    /**
     * Get a session for executing queries
     */
    Session getSession();
    
    /**
     * Close the connection
     */
    void close();
    
    /**
     * Get the platform name (e.g., "CognoDB", "Neo4j Aura")
     */
    String getPlatformName();
    
    /**
     * Get database specifications (vCPU, RAM, storage)
     */
    DatabaseSpecs getSpecs();
    
    /**
     * Load data from a file
     */
    void loadData(String dataFile) throws Exception;
}