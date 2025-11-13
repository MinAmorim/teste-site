package com.minamorim.ecommerce_backend.security;

import com.minamorim.ecommerce_backend.model.Usuario;
import com.minamorim.ecommerce_backend.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

// Este @Component transforma a classe em um Bean gerenciado pelo Spring
@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil; // Nosso utilitário para mexer com o token

    @Autowired
    private UsuarioRepository usuarioRepository; // Nosso repositório para buscar o usuário

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Pega o cabeçalho "Authorization" da requisição
        final String authHeader = request.getHeader("Authorization");
        String login = null;
        String jwt = null;

        // 2. Verifica se o cabeçalho existe e se começa com "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7); // Remove o "Bearer " para pegar só o token
            try {
                login = jwtUtil.extractUsername(jwt); // Extrai o login (email) de dentro do token
            } catch (Exception e) {
                // Token pode estar expirado ou inválido
                System.out.println("Erro ao extrair username do token: " + e.getMessage());
            }
        }

        // 3. Se temos o login e o usuário ainda não está autenticado no contexto de segurança
        if (login != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // 4. Busca o usuário no banco de dados
            // (Nota: O ideal seria usar UserDetailsService, mas vamos usar o repositório 
            //  direto para manter a simplicidade, já que seu AuthService não implementa essa interface)
            Usuario usuario = this.usuarioRepository.findByLogin(login).orElse(null);

            // 5. Se o usuário existe e o token é válido
            if (usuario != null && jwtUtil.validateToken(jwt, usuario)) {
                
                // 6. Cria um token de autenticação e o coloca no contexto de segurança do Spring
                // (O "null" é para as credenciais (senha), que não são necessárias aqui)
                // (O "new ArrayList<>()" é para as "authorities" ou "papéis", que não estamos usando)
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        usuario, null, new ArrayList<>());
                
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        // 7. Continua a cadeia de filtros
        filterChain.doFilter(request, response);
    }
}