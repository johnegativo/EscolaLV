package br.edu.lojavirtual.servico;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Protege os formularios de autenticacao contra envios originados em outro site. */
public final class CsrfToken {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ATRIBUTO = "csrfToken";

    private CsrfToken() {
    }

    public static String obter(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute(ATRIBUTO);
            if (token == null) {
                byte[] bytes = new byte[32];
                RANDOM.nextBytes(bytes);
                token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                session.setAttribute(ATRIBUTO, token);
            }
            return token;
        }
    }

    public static boolean valido(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String recebido = request.getParameter(ATRIBUTO);
        if (session == null || recebido == null || recebido.length() != 43) {
            return false;
        }
        Object esperado = session.getAttribute(ATRIBUTO);
        return esperado instanceof String token && MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8), recebido.getBytes(StandardCharsets.UTF_8));
    }

    public static void renovar(HttpSession session) {
        synchronized (session) {
            session.removeAttribute(ATRIBUTO);
            obter(session);
        }
    }
}
