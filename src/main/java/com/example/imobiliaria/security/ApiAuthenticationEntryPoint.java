package com.example.imobiliaria.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class ApiAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        String json = """
                {
                  "timestamp": "%s",
                  "status": 401,
                  "erro": "Falha na autenticação. Informe credenciais válidas via HTTP Basic.",
                  "caminho": "%s"
                }
                """.formatted(LocalDateTime.now(), request.getRequestURI());

        response.getWriter().write(json);
    }
}
