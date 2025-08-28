package com.klef.jfsd.springboot.security.jwt;

import java.security.Key;
import java.util.Date;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.klef.jfsd.springboot.service.UserDetailsImpl;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class JwtUtils{
	@Value("${jwt.secret}")
	private String jwtSecret;
	@Value("${jwt.expiration}")
	private int jwtExpirationMs;
	
	//Authorization -> Bearer <TOKEN>
	public String getJwtFromHeader(HttpServletRequest request) {
		String bearerToken = request.getHeader("Authorization");
		if(bearerToken!= null && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7);
		}
		return null;
	}

	public String generateToken(UserDetailsImpl userDetails) {
		String username = userDetails.getUsername();
		String roles = userDetails.getAuthorities().stream()
				       .map(authority->authority.getAuthority())
				       .collect(Collectors.joining(","));
		return Jwts.builder().subject(username)
				.claim("roles", roles)
				.issuedAt(new Date())
				.expiration(new Date(new Date().getTime() + jwtExpirationMs))
		        .signWith(key())
		        .compact();
	}
	public String getUserNameFromJwtToken(String token) {
		return Jwts.parser()
				.verifyWith((SecretKey) key())
				.build().parseSignedClaims(token)
				.getPayload().getSubject();
	}
	private Key key() {
		return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
		
	}
	public boolean validateToken(String authToken) {
	    try {
	        Jwts.parser()
	            .verifyWith((SecretKey) key())
	            .build()
	            .parseSignedClaims(authToken);
	        return true;
	    } catch (io.jsonwebtoken.ExpiredJwtException e) {
	        System.err.println("JWT expired at: " + e.getClaims().getExpiration());
	        throw new RuntimeException("Token expired", e);  // You can also define a custom exception.
	    } catch (io.jsonwebtoken.MalformedJwtException e) {
	        System.err.println("Invalid JWT format: " + e.getMessage());
	        throw new RuntimeException("Invalid token", e);
	    } catch (io.jsonwebtoken.SignatureException e) {
	        System.err.println("Invalid signature: " + e.getMessage());
	        throw new RuntimeException("Invalid token signature", e);
	    } catch (IllegalArgumentException e) {
	        System.err.println("Token is null or empty");
	        throw new RuntimeException("Token is empty", e);
	    }
	}

}
