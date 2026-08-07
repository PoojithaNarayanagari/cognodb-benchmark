package com.benchmark.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Measurement {
    private final List<Long> latencies = new ArrayList<>();
    private long startTime;
    private long endTime;
    private int totalOperations = 0;

    public void start() {
        startTime = System.currentTimeMillis();
    }

    public void stop() {
        endTime = System.currentTimeMillis();
    }

    public long getTotalTimeMs() {
        return endTime - startTime;
    }

    public void addLatency(long latencyMs) {
        latencies.add(latencyMs);
        totalOperations++;
    }
    
    public void incrementOperations() {
        totalOperations++;
    }

    public double getP50() {
        return getPercentile(50);
    }

    public double getP95() {
        return getPercentile(95);
    }

    private double getPercentile(int percentile) {
        if (latencies.isEmpty()) return 0;
        List<Long> sorted = new ArrayList<>(latencies);
        Collections.sort(sorted);
        int index = (int) Math.ceil((percentile / 100.0) * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(index, sorted.size() - 1)));
    }

    public int getSampleCount() {
        return latencies.size();
    }
    
    public double getThroughput() {
        long totalTime = getTotalTimeMs();
        if (totalTime == 0) return 0;
        return (totalOperations * 1000.0) / totalTime;
    }

    public void printSummary(String workloadName) {
        System.out.println("\n📊 " + workloadName);
        System.out.println("━".repeat(40));
        System.out.println("Samples: " + getSampleCount());
        System.out.println("Total Time: " + getTotalTimeMs() + " ms");
        System.out.println("p50 Latency: " + String.format("%.2f", getP50()) + " ms");
        System.out.println("p95 Latency: " + String.format("%.2f", getP95()) + " ms");
        System.out.println("Throughput: " + String.format("%.2f", getThroughput()) + " ops/sec");
    }
}