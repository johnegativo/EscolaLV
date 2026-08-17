package br.edu.lojavirtual.modelo.entidade;

/**
 * Classe que representa a tabela avaliacoes do banco de dados
 */
public class Avaliacao {

    // Atributos correspondem às colunas da tabela avaliacoes
    private Integer idAvaliacao;
    private Integer nota;
    private String comentario;
    private String data;

    // Chaves estrangeiras (FK)
    private Integer clientesIdCliente;
    private Integer produtosIdProduto;

    // Campos "extras" - NÃO existem na tabela avaliacoes!
    // Vêm do JOIN com clientes e produtos, usados só para exibição na tela
    private String nomeCliente;
    private String nomeProduto;

    // Construtor vazio (OBRIGATÓRIO)
    public Avaliacao() {
    }

    // Construtor com os campos próprios da tabela (sem os campos de JOIN)
    public Avaliacao(Integer idAvaliacao, Integer nota, String comentario, String data,
            Integer clientesIdCliente, Integer produtosIdProduto) {
        this.idAvaliacao = idAvaliacao;
        this.nota = nota;
        this.comentario = comentario;
        this.data = data;
        this.clientesIdCliente = clientesIdCliente;
        this.produtosIdProduto = produtosIdProduto;
    }

    public Integer getIdAvaliacao() {
        return idAvaliacao;
    }

    public void setIdAvaliacao(Integer idAvaliacao) {
        this.idAvaliacao = idAvaliacao;
    }

    public Integer getNota() {
        return nota;
    }

    public void setNota(Integer nota) {
        this.nota = nota;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public Integer getClientesIdCliente() {
        return clientesIdCliente;
    }

    public void setClientesIdCliente(Integer clientesIdCliente) {
        this.clientesIdCliente = clientesIdCliente;
    }

    public Integer getProdutosIdProduto() {
        return produtosIdProduto;
    }

    public void setProdutosIdProduto(Integer produtosIdProduto) {
        this.produtosIdProduto = produtosIdProduto;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public void setNomeProduto(String nomeProduto) {
        this.nomeProduto = nomeProduto;
    }

    @Override
    public String toString() {
        return "Avaliacao{" +
                "idAvaliacao=" + idAvaliacao +
                ", nota=" + nota +
                ", comentario='" + comentario + '\'' +
                ", data='" + data + '\'' +
                ", clientesIdCliente=" + clientesIdCliente +
                ", produtosIdProduto=" + produtosIdProduto +
                '}';
    }
}