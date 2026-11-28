package com.example.prreview.github;
import com.example.prreview.config.AgentProperties;
import com.example.prreview.model.Models.ChangedFile;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
@Service
public class GitHubApi {
 private final GitHubAuth auth; private final RestClient c; private final ObjectMapper mapper;
 public GitHubApi(AgentProperties p,GitHubAuth a,RestClient.Builder b,ObjectMapper m){auth=a;mapper=m;c=b.baseUrl(p.github().apiUrl()).build();}
 public List<ChangedFile> files(String owner,String repo,int pr,long install) {
  String raw=c.get().uri("/repos/{o}/{r}/pulls/{p}/files?per_page=100",owner,repo,pr).headers(h->headers(h,auth.token(install))).retrieve().body(String.class);
  try{return mapper.readValue(raw,new TypeReference<List<ChangedFile>>(){});}catch(Exception e){throw new IllegalStateException("Cannot parse changed files",e);}
 }
 public void review(String owner,String repo,int pr,long install,String sha,String summary,List<Map<String,Object>> comments) {
  Map<String,Object> body=new HashMap<>(); body.put("commit_id",sha);body.put("body",summary);body.put("event","COMMENT");body.put("comments",comments);
  c.post().uri("/repos/{o}/{r}/pulls/{p}/reviews",owner,repo,pr).headers(h->headers(h,auth.token(install)))
   .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().toBodilessEntity();
 }
 private void headers(org.springframework.http.HttpHeaders h,String token){h.setBearerAuth(token);h.set("Accept","application/vnd.github+json");h.set("X-GitHub-Api-Version","2022-11-28");}
}