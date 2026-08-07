package com.benchmark.utils;

import java.io.*;
import java.util.Random;

/**
 * Utility class to generate a sample dataset for benchmarking
 * Creates a file with 100,000 relationships in the data folder
 */
public class GenerateData {
    
    private static final int NUM_RELATIONSHIPS = 100000;
    private static final int MAX_NODES = 50000;
    private static final String OUTPUT_FILE = "data/pokec-100k.txt";
    
    public static void main(String[] args) {
        generateDataset();
    }
    
    /**
     * Generates a dataset with random relationships
     * Format: sourceId targetId (space separated)
     */
    public static void generateDataset() {
        System.out.println("📊 Generating dataset with " + NUM_RELATIONSHIPS + " relationships...");
        System.out.println("   Max nodes: " + MAX_NODES);
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Create data directory if it doesn't exist
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                if (dataDir.mkdirs()) {
                    System.out.println("   Created data directory");
                } else {
                    System.err.println("   Failed to create data directory");
                    return;
                }
            }
            
            // Generate the dataset
            try (PrintWriter writer = new PrintWriter(new FileWriter(OUTPUT_FILE))) {
                Random random = new Random();
                
                for (int i = 0; i < NUM_RELATIONSHIPS; i++) {
                    int source = random.nextInt(MAX_NODES) + 1;
                    int target = random.nextInt(MAX_NODES) + 1;
                    
                    // Avoid self-loops
                    while (source == target) {
                        target = random.nextInt(MAX_NODES) + 1;
                    }
                    
                    writer.println(source + " " + target);
                    
                    // Progress indicator
                    if ((i + 1) % 10000 == 0) {
                        System.out.println("   Generated " + (i + 1) + " relationships");
                    }
                }
            }
            
            long endTime = System.currentTimeMillis();
            
            // Verify the file was created
            File outputFile = new File(OUTPUT_FILE);
            if (outputFile.exists()) {
                long fileSize = outputFile.length();
                long lines = countLines(OUTPUT_FILE);
                
                System.out.println("✅ Dataset created successfully!");
                System.out.println("   File: " + OUTPUT_FILE);
                System.out.println("   Relationships: " + lines);
                System.out.println("   File size: " + (fileSize / 1024) + " KB");
                System.out.println("   Time taken: " + (endTime - startTime) + " ms");
            } else {
                System.err.println("❌ Failed to create dataset file");
            }
            
        } catch (IOException e) {
            System.err.println("❌ Error generating dataset: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Counts the number of lines in a file
     */
    private static long countLines(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            long lines = 0;
            while (reader.readLine() != null) {
                lines++;
            }
            return lines;
        }
    }
}