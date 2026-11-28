package com.example.prreview.config;
import java.time.Duration;
import org.springframework.context.annotation.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
@Configuration
public class HttpConfig {
 @Bean RestClient.Builder restClientBuilder() {
  var f=new SimpleClientHttpRequestFactory(); f.setConnectTimeout(Duration.ofSeconds(15)); f.setReadTimeout(Duration.ofSeconds(200));
  return RestClient.builder().requestFactory(f);
 }
}