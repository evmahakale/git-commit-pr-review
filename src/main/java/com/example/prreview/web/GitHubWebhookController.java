package com.example.prreview.web;
import com.example.prreview.config.AgentProperties;
import com.example.prreview.model.Models.Event;
import com.example.prreview.review.ReviewEngine;
import com.example.prreview.security.WebhookVerifier;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/webhooks")
public class GitHubWebhookController {
 private final AgentProperties p;private final WebhookVerifier verifier;private final ObjectMapper mapper;private final ReviewEngine engine;
 public GitHubWebhookController(AgentProperties p,WebhookVerifier v,ObjectMapper m,ReviewEngine e){this.p=p;verifier=v;mapper=m;engine=e;}
 @GetMapping("/health") public String health(){return "UP";}
 @PostMapping("/github") public ResponseEntity<String> receive(@RequestHeader(value="X-Hub-Signature-256",required=false)String sig,@RequestHeader(value="X-GitHub-Event",required=false)String event,@RequestBody String body)throws Exception{
  if(!verifier.valid(body,sig,p.github().webhookSecret()))return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
  if(!"pull_request".equals(event))return ResponseEntity.ok("Ignored event");
  Event e=mapper.readValue(body,Event.class);
  if(!java.util.Set.of("opened","reopened","synchronize").contains(e.action()))return ResponseEntity.ok("Ignored action");
  engine.run(e);return ResponseEntity.ok("Review processed");
 }
}