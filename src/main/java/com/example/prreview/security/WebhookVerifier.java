package com.example.prreview.security;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;
@Component
public class WebhookVerifier {
 public boolean valid(String body,String header,String secret) {
  if(secret==null||secret.isBlank()||header==null||!header.startsWith("sha256=")) return false;
  try {
   Mac mac=Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
   StringBuilder hex=new StringBuilder(); for(byte b:mac.doFinal(body.getBytes(StandardCharsets.UTF_8))) hex.append(String.format("%02x",b));
   return MessageDigest.isEqual(("sha256="+hex).getBytes(StandardCharsets.UTF_8),header.getBytes(StandardCharsets.UTF_8));
  } catch(Exception e) { return false; }
 }
}