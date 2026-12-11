package br.edu.lojavirtual.servico;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

/** Limite local por IP e hash de email, independente da existencia da conta. */
public class LimiteRecuperacao {
    private final Map<String, Janela> janelas = new HashMap<>();
    private final Clock relogio;
    private final int porEmail;
    private final int porIp;

    public LimiteRecuperacao() { this(Clock.systemUTC(), 5, 20); }
    public LimiteRecuperacao(Clock relogio, int porEmail, int porIp) {
        this.relogio = relogio;
        this.porEmail = porEmail;
        this.porIp = porIp;
    }

    public synchronized boolean permitir(String ip, String email) {
        long agora = relogio.millis();
        janelas.entrySet().removeIf(e -> e.getValue().expira <= agora);
        String chaveEmail = "email:" + RecuperacaoSenhaServico.hashToken(email);
        String chaveIp = "ip:" + ip;
        if (janelas.size() >= 10000 || cheio(chaveEmail, porEmail) || cheio(chaveIp, porIp)) return false;
        contar(chaveEmail, agora);
        contar(chaveIp, agora);
        return true;
    }

    private boolean cheio(String chave, int limite) {
        return janelas.containsKey(chave) && janelas.get(chave).quantidade >= limite;
    }

    private void contar(String chave, long agora) {
        janelas.computeIfAbsent(chave, k -> new Janela(agora + 600000)).quantidade++;
    }

    private static class Janela {
        final long expira;
        int quantidade;
        Janela(long expira) { this.expira = expira; }
    }
}
