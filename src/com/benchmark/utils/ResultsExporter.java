package com.benchmark.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.opencsv.CSVWriter;

import java.io.*;
import java.util.*;

public class ResultsExporter {
    private final Map<String, Map<String, Measurement>> results = new HashMap<>();
    private final Map<String, String> specs = new HashMap<>();
    
    public void addResult(String platform, String workload, Measurement measurement) {
        results.computeIfAbsent(platform, k -> new HashMap<>())
               .put(workload, measurement);
    }
    
    public void addSpecs(String platform, String specsString) {
        specs.put(platform, specsString);
    }
    
    public void exportToJSON(String filename) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        Map<String, Object> export = new HashMap<>();
        export.put("specs", specs);
        export.put("results", results);
        mapper.writeValue(new File(filename), export);
        System.out.println("📁 Results exported to: " + filename);
    }
    
    public void exportToCSV(String filename) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filename))) {
            // Header
            String[] header = {"Platform", "Workload", "Samples", "Throughput (ops/sec)", 
                              "p50 (ms)", "p95 (ms)"};
            writer.writeNext(header);
            
            for (String platform : results.keySet()) {
                // Add specs row
                if (specs.containsKey(platform)) {
                    writer.writeNext(new String[]{"", "Specs", specs.get(platform), "", "", ""});
                }
                
                for (String workload : results.get(platform).keySet()) {
                    Measurement m = results.get(platform).get(workload);
                    String[] row = {
                        platform,
                        workload,
                        String.valueOf(m.getSampleCount()),
                        String.format("%.2f", m.getThroughput()),
                        String.format("%.2f", m.getP50()),
                        String.format("%.2f", m.getP95())
                    };
                    writer.writeNext(row);
                }
                writer.writeNext(new String[]{}); // Empty row between platforms
            }
        }
        System.out.println("📁 Results exported to: " + filename);
    }
    
    public void printSummary() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("📊 BENCHMARK RESULTS SUMMARY");
        System.out.println("═".repeat(60));
        
        for (String platform : results.keySet()) {
            System.out.println("\n🔷 " + platform);
            if (specs.containsKey(platform)) {
                System.out.println("   Specs: " + specs.get(platform));
            }
            System.out.println("─".repeat(40));
            
            for (String workload : results.get(platform).keySet()) {
                Measurement m = results.get(platform).get(workload);
                System.out.printf("  %-25s p50: %7.2f ms  p95: %7.2f ms  throughput: %8.2f ops/sec%n",
                    workload, m.getP50(), m.getP95(), m.getThroughput());
            }
        }
        System.out.println("═".repeat(60));
    }
    
    public double getThroughput() {
        // Calculate combined throughput
        return 0;
    }
}