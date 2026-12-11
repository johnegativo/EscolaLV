package br.edu.lojavirtual.modelo.entidade;

/** Conta de autenticacao. A senha original nao faz parte da entidade. */
public class Usuario {
    private Integer id;
    private String nomeUsuario;
    private String senhaHash;
    private String email;
    private long versaoSessao;

    public Usuario() {
    }

    public Usuario(Integer id, String nomeUsuario, String senhaHash, String email) {
        this.id = id;
        this.nomeUsuario = nomeUsuario;
        this.senhaHash = senhaHash;
        this.email = email;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public long getVersaoSessao() {
        return versaoSessao;
    }

    public void setVersaoSessao(long versaoSessao) {
        this.versaoSessao = versaoSessao;
    }
}
