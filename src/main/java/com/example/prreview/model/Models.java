package com.example.prreview.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
public class Models {
 @JsonIgnoreProperties(ignoreUnknown=true)
 public record Event(String action,Repo repository,PullRequest pull_request,Installation installation) {}
 @JsonIgnoreProperties(ignoreUnknown=true) public record Repo(String name,Owner owner) {}
 @JsonIgnoreProperties(ignoreUnknown=true) public record Owner(String login) {}
 @JsonIgnoreProperties(ignoreUnknown=true) public record Installation(long id) {}
 @JsonIgnoreProperties(ignoreUnknown=true) public record PullRequest(int number,String title,String body,Head head) {}
 @JsonIgnoreProperties(ignoreUnknown=true) public record Head(String sha) {}
 @JsonIgnoreProperties(ignoreUnknown=true) public record ChangedFile(String filename,String status,String patch) {}
 @JsonIgnoreProperties(ignoreUnknown=true) public record Finding(String path,Integer line,String severity,String category,Double confidence,String title,String body,String suggestion) {}
 @JsonIgnoreProperties(ignoreUnknown=true) public record AiResult(String summary,List<Finding> findings) {}
}