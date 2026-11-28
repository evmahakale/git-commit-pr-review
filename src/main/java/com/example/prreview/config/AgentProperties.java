package com.example.prreview.config;
import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix="agent")
public record AgentProperties(Github github, Ollama ollama, Review review) {
 public record Github(String apiUrl,String appId,String privateKeyPath,String webhookSecret,String token) {}
 public record Ollama(String baseUrl,String model) {}
 public record Review(int maxFiles,int maxPatchChars,double confidenceThreshold,boolean enabled) {}
}