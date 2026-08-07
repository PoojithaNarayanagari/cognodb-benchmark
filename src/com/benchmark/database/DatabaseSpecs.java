package com.benchmark.database;

/**
 * Holds the specifications for each database platform
 * Used for fairness documentation
 */
public class DatabaseSpecs {
    public final String platform;
    public final String tier;
    public final double vCPU;
    public final int memoryMB;
    public final int storageGB;
    public final String region;
    
    public DatabaseSpecs(String platform, String tier, double vCPU, 
                         int memoryMB, int storageGB, String region) {
        this.platform = platform;
        this.tier = tier;
        this.vCPU = vCPU;
        this.memoryMB = memoryMB;
        this.storageGB = storageGB;
        this.region = region;
    }
    
    @Override
    public String toString() {
        return String.format("%s (%s): %.1f vCPU, %d MB RAM, %d GB storage, %s",
            platform, tier, vCPU, memoryMB, storageGB, region);
    }
}