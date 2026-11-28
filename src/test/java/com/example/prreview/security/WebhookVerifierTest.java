package com.example.prreview.security;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;import javax.crypto.Mac;import javax.crypto.spec.SecretKeySpec;import org.junit.jupiter.api.Test;
class WebhookVerifierTest {
 @Test void verifiesHmac()throws Exception{String b="{\"x\":1}",s="secret";Mac m=Mac.getInstance("HmacSHA256");m.init(new SecretKeySpec(s.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));StringBuilder h=new StringBuilder();for(byte x:m.doFinal(b.getBytes(StandardCharsets.UTF_8)))h.append(String.format("%02x",x));assertTrue(new WebhookVerifier().valid(b,"sha256="+h,s));assertFalse(new WebhookVerifier().valid(b,"sha256=bad",s));}
}