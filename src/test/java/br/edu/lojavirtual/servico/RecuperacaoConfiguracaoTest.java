package br.edu.lojavirtual.servico;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class RecuperacaoConfiguracaoTest {
    @Test
    void limitaEmailMesmoComIpsDiferentesEIpMesmoComEmailsDiferentes() {
        var relogio = Clock.fixed(Instant.parse("2026-10-27T00:00:00Z"), ZoneOffset.UTC);
        var limite = new LimiteRecuperacao(relogio, 2, 3);
        assertTrue(limite.permitir("ip1", "ana@example.test"));
        assertTrue(limite.permitir("ip2", "ana@example.test"));
        assertFalse(limite.permitir("ip3", "ana@example.test"));
        assertTrue(limite.permitir("ip1", "bia@example.test"));
        assertTrue(limite.permitir("ip1", "carla@example.test"));
        assertFalse(limite.permitir("ip1", "dani@example.test"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://loja.example", "https://usuario:senha@loja.example", "https://loja.example?x=1",
            "https://loja.example#fragmento", "//loja.example", "javascript:alert(1)"})
    void rejeitaUrlBaseInsegura(String url) {
        assertThrows(IllegalArgumentException.class, () -> RecuperacaoSenhaServico.validarBaseUrl(url));
    }

    @Test
    void aceitaContextoConfiguradoEHashDoTokenNaoEReversivel() {
        assertEquals("https://loja.example/LojaVirtual", RecuperacaoSenhaServico.validarBaseUrl("https://loja.example/LojaVirtual/"));
        assertEquals("http://localhost:8080/LojaVirtual", RecuperacaoSenhaServico.validarBaseUrl("http://localhost:8080/LojaVirtual"));
        assertEquals(64, RecuperacaoSenhaServico.hashToken("a".repeat(43)).length());
        assertFalse(RecuperacaoSenhaServico.formatoValido("\"><script>"));
    }

    @Test
    void exigeTlsForaDoServidorLocalECredenciaisQuandoAutentica() {
        assertThrows(IllegalArgumentException.class,
                () -> new EmailServico("smtp.gmail.com", 587, "usuario", "senha", "loja@example.test", "nenhuma"));
        assertThrows(IllegalArgumentException.class,
                () -> new EmailServico("smtp.gmail.com", 587, "usuario", "", "loja@example.test", "starttls"));
        assertThrows(jakarta.mail.MessagingException.class,
                () -> new EmailServico("smtp.gmail.com", 587, "usuario", "senha", "a@example.test\r\nBcc: b@example.test", "starttls"));
    }
}
