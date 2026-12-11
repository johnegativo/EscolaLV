package br.edu.lojavirtual.servico;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import java.util.Set;

/** Gmail por STARTTLS; credenciais somente no ambiente/propriedades do servidor. */
public class EmailServico {
    private final Session session;
    private final InternetAddress remetente;

    public EmailServico(String host, int porta, String usuario, String senha,
            String de, String seguranca) throws MessagingException {
        if (host == null || host.isBlank() || porta < 1 || porta > 65535
                || !Set.of("starttls", "ssl", "nenhuma").contains(seguranca)) {
            throw new IllegalArgumentException("Configuração SMTP inválida");
        }
        if ("nenhuma".equals(seguranca) && !Set.of("localhost", "127.0.0.1", "::1").contains(host)) {
            throw new IllegalArgumentException("SMTP sem TLS permitido apenas em testes locais");
        }
        remetente = endereco(de);
        Properties props = new Properties();
        props.setProperty("mail.from", de);
        // Evita depender de resolucao DNS do nome da maquina para Message-ID/EHLO.
        props.setProperty("mail.smtp.localhost", "localhost");
        props.setProperty("mail.smtp.host", host);
        props.setProperty("mail.smtp.port", Integer.toString(porta));
        props.setProperty("mail.smtp.connectiontimeout", "5000");
        props.setProperty("mail.smtp.timeout", "10000");
        props.setProperty("mail.smtp.writetimeout", "10000");
        props.setProperty("mail.smtp.ssl.checkserveridentity", "true");
        props.setProperty("mail.smtp.starttls.enable", Boolean.toString("starttls".equals(seguranca)));
        props.setProperty("mail.smtp.starttls.required", Boolean.toString("starttls".equals(seguranca)));
        props.setProperty("mail.smtp.ssl.enable", Boolean.toString("ssl".equals(seguranca)));
        boolean autenticar = usuario != null && !usuario.isBlank();
        props.setProperty("mail.smtp.auth", Boolean.toString(autenticar));
        if (autenticar && (senha == null || senha.isBlank())) throw new IllegalArgumentException("Senha SMTP ausente");
        session = Session.getInstance(props, autenticar ? new Authenticator() {
            @Override protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(usuario, senha);
            }
        } : null);
        session.setDebug(false);
    }

    public static EmailServico doAmbiente() throws MessagingException {
        String usuario = obrigatorio("LOJA_SMTP_USUARIO");
        return new EmailServico(config("LOJA_SMTP_HOST", "smtp.gmail.com"),
                Integer.parseInt(config("LOJA_SMTP_PORTA", "587")), usuario,
                obrigatorio("LOJA_SMTP_SENHA"), config("LOJA_SMTP_REMETENTE", usuario),
                config("LOJA_SMTP_SEGURANCA", "starttls"));
    }

    public void enviarRecuperacao(String destinatario, String link) throws MessagingException {
        MimeMessage mensagem = new MimeMessage(session);
        mensagem.setFrom(remetente);
        mensagem.setRecipient(Message.RecipientType.TO, endereco(destinatario));
        mensagem.setSubject("Redefina sua senha · Loja Virtual", "UTF-8");
        mensagem.setText("Recebemos uma solicitação para redefinir a senha da sua conta na Loja Virtual.\n\n"
                + "Acesse o link abaixo para escolher uma nova senha:\n" + link
                + "\n\nO link é válido por 30 minutos e pode ser usado uma única vez."
                + "\nSe você não fez esta solicitação, ignore este e-mail. Sua senha permanece a mesma.\n", "UTF-8");
        Transport.send(mensagem);
    }

    private static InternetAddress endereco(String valor) throws MessagingException {
        if (valor == null || valor.contains("\r") || valor.contains("\n")) throw new MessagingException("E-mail inválido");
        InternetAddress endereco = new InternetAddress(valor, true);
        endereco.validate();
        return endereco;
    }

    public static String obrigatorio(String nome) {
        String valor = config(nome, "");
        if (valor.isBlank()) throw new IllegalStateException("Configuração ausente: " + nome);
        return valor;
    }

    private static String config(String nome, String padrao) {
        return System.getProperty(nome, System.getenv().getOrDefault(nome, padrao));
    }
}
