package com.example.imobiliaria.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class ApiAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");

        String json = """
                {
                  "timestamp": "%s",
                  "status": 403,
                  "erro": "Acesso negado. Seu perfil não possui permissão para executar esta operação.",
                  "caminho": "%s"
                }
                """.formatted(LocalDateTime.now(), request.getRequestURI());

        response.getWriter().write(json);
    }
}
