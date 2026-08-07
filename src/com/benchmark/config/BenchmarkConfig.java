package com.benchmark.config;

public class BenchmarkConfig {
    public final String uri;
    public final String username;
    public final String password;

    public BenchmarkConfig(String prefix) {
        this.uri = System.getenv(prefix + "_URI");
        this.username = System.getenv(prefix + "_USER");
        this.password = System.getenv(prefix + "_PASSWORD");
        
        if (this.uri == null || this.username == null || this.password == null) {
            throw new RuntimeException("Missing env vars for prefix: " + prefix);
        }
        System.out.println("Loaded config for: " + prefix);
    }
}