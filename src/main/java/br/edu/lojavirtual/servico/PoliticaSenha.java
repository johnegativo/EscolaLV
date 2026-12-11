package br.edu.lojavirtual.servico;

import java.nio.charset.StandardCharsets;

public final class PoliticaSenha {
    private PoliticaSenha() { }

    public static boolean compativel(String senha) {
        return senha != null && !senha.isBlank() && senha.indexOf('\0') < 0
                && senha.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    public static boolean novaValida(String senha) {
        return compativel(senha) && senha.codePointCount(0, senha.length()) >= 8;
    }
}
