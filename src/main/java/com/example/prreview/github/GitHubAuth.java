package com.example.prreview.github;
import com.example.prreview.config.AgentProperties;
import io.jsonwebtoken.Jwts;
import java.nio.file.*;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
@Service
public class GitHubAuth {
 private final AgentProperties p; private final RestClient c;
 public GitHubAuth(AgentProperties p,RestClient.Builder b){this.p=p;this.c=b.baseUrl(p.github().apiUrl()).build();}
 public String token(long installationId) {
  if(p.github().token()!=null&&!p.github().token().isBlank()) return p.github().token();
  try {
   String pem=Files.readString(Path.of(p.github().privateKeyPath())).replace("-----BEGIN PRIVATE KEY-----","").replace("-----END PRIVATE KEY-----","").replaceAll("\\s","");
   PrivateKey key=KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(pem)));
   Date now=new Date();
   String jwt=Jwts.builder().issuer(p.github().appId()).issuedAt(new Date(now.getTime()-30000)).expiration(new Date(now.getTime()+480000)).signWith(key,Jwts.SIG.RS256).compact();
   Token t=c.post().uri("/app/installations/{id}/access_tokens",installationId).header("Authorization","Bearer "+jwt)
    .header("Accept","application/vnd.github+json").contentType(MediaType.APPLICATION_JSON).body("{}").retrieve().body(Token.class);
   if(t==null||t.token()==null) throw new IllegalStateException("GitHub installation token missing"); return t.token();
  } catch(Exception e){throw new IllegalStateException("Cannot create GitHub App installation token; check App ID and PKCS#8 private key.",e);}
 }
 private record Token(String token,String expires_at) {}
}