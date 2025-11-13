package com.minamorim.ecommerce_backend.security;

import com.minamorim.ecommerce_backend.model.Usuario;
import io.jsonwebtoken.Claims; // <-- IMPORTE ISTO
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function; // <-- IMPORTE ISTO

@Component
public class JwtUtil {

    private final String SECRET_KEY = "suaChaveSecretaMuitoLongaParaSerSeguraEDificilDeAdivinhar123456";
    
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    // --- O SEU MÉTODO ORIGINAL ---
    public String generateToken(Usuario usuario) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", usuario.getRole());
        claims.put("nome", usuario.getNome());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(usuario.getLogin()) // O 'subject' é o login (email)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // 10 horas
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // --- MÉTODOS QUE FALTAVAM ---

    // Método helper para "abrir" o token e pegar todas as informações
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                   .setSigningKey(getSigningKey())
                   .build()
                   .parseClaimsJws(token)
                   .getBody();
    }

    // Método genérico para extrair qualquer "claim" (informação) do token
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Extrai o login (email) do token (que está no "Subject")
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extrai a data de expiração do token
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Verifica se o token está expirado
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Valida o token
    public Boolean validateToken(String token, Usuario usuario) {
        final String username = extractUsername(token);
        // Verifica se o username no token é o mesmo do usuário
        // E se o token não está expirado
        return (username.equals(usuario.getLogin()) && !isTokenExpired(token));
    }
}