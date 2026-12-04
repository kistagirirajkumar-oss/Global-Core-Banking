package com.tap.gcbwmp.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
@Service
public class JwtService {
 private final SecretKey key; private final long expiry;
 public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-ms}") long expiry){byte[] b=secret.getBytes(StandardCharsets.UTF_8);if(b.length<32)throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes");this.key=Keys.hmacShaKeyFor(b);this.expiry=expiry;}
 public String issue(String email,Collection<String> roles,long tokenVersion){return Jwts.builder().subject(email).claim("roles",roles).claim("ver",tokenVersion).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+expiry)).signWith(key).compact();}
 public String subject(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();}
 public long tokenVersion(String token){return ((Number)Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().get("ver")).longValue();}
 public long expirySeconds(){return expiry/1000;}
}
