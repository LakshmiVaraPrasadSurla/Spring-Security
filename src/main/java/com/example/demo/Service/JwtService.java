package com.example.demo.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

  final static String secret="ThisIsASecretKeyThisIsASecretKeyThisIsASecretKey";

  public Key getKey()
  {
    byte[] keyBytes=Decoders.BASE64.decode(secret);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public String generateToken(String username)
  {

    Map<String,Object> claims=new HashMap<>();
    
     return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+1000*60*60))
                .signWith(getKey(),SignatureAlgorithm.HS256)
                .compact();
  }

  public Claims extractAllClaims(String token)
  {
   return Jwts.parser().setSigningKey(getKey()).parseClaimsJws(token).getBody();
  }

  public String extractUsername(String token)
  {
    return extractAllClaims(token).getSubject();
  }

  public Date extractExpiration(String token)
  {
    return extractAllClaims(token).getExpiration();
  }

  public boolean isTokenExpired(String token)
  {
    return extractExpiration(token).before(new Date());
  }

  public boolean validateToken(String token,UserDetails userDetails)
  {
     String username=extractUsername(token);
     return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
  }



}
