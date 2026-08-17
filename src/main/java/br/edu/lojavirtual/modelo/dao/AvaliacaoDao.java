package br.edu.lojavirtual.modelo.dao;

import br.edu.lojavirtual.modelo.entidade.Avaliacao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AvaliacaoDao extends GenericoDAO<Avaliacao> {

    /**
     * INSERT - Insere nova avaliação
     * ATENÇÃO: depois deste INSERT, a trigger tri_nota_media_produto
     * recalcula automaticamente o campo nota_media da tabela produtos,
     * usando a média de TODAS as avaliações daquele produto.
     */
    public void salvar(Avaliacao avaliacao) {
        String sql = "INSERT INTO avaliacoes(nota, comentario, data, clientes_id_cliente, produtos_id_produto) "
                + "VALUES(?, ?, ?, ?, ?)";
        save(sql, avaliacao.getNota(), avaliacao.getComentario(), avaliacao.getData(),
                avaliacao.getClientesIdCliente(), avaliacao.getProdutosIdProduto());
    }

    /**
     * UPDATE - Atualiza avaliação existente
     * ATENÇÃO: este projeto usa apenas trigger AFTER INSERT para nota_media.
     * Se você alterar a nota de uma avaliação já existente, a nota_media
     * do produto NÃO será recalculada automaticamente (a trigger não
     * existe para UPDATE neste banco). Isso é uma limitação conhecida.
     */
    public void alterar(Avaliacao avaliacao) {
        String sql = "UPDATE avaliacoes SET nota=?, comentario=?, data=?, "
                + "clientes_id_cliente=?, produtos_id_produto=? WHERE id_avaliacao=?";
        save(sql, avaliacao.getNota(), avaliacao.getComentario(), avaliacao.getData(),
                avaliacao.getClientesIdCliente(), avaliacao.getProdutosIdProduto(),
                avaliacao.getIdAvaliacao());
    }

    /**
     * DELETE - Remove avaliação
     * ATENÇÃO: pelo mesmo motivo do alterar(), excluir uma avaliação também
     * não recalcula a nota_media automaticamente (sem trigger AFTER DELETE)
     */
    public boolean excluir(Avaliacao avaliacao) {
        String sql = "DELETE FROM avaliacoes WHERE id_avaliacao=?";
        try {
            save(sql, avaliacao.getIdAvaliacao());
            return true;
        } catch (Exception e) {
            System.err.println("ERRO ao excluir avaliacao: " + e.getMessage());
            return false;
        }
    }

    /**
     * RowMapper - converte cada linha do ResultSet em um objeto Avaliacao
     * Mapeia também nome_cliente e nome_produto, vindos do JOIN
     */
    private static class AvaliacaoRowMapper implements RowMapper<Avaliacao> {

        @Override
        public Avaliacao mapRow(ResultSet rs) throws SQLException {
            Avaliacao avaliacao = new Avaliacao();

            avaliacao.setIdAvaliacao(rs.getInt("id_avaliacao"));
            avaliacao.setNota(rs.getInt("nota"));
            avaliacao.setComentario(rs.getString("comentario"));
            avaliacao.setData(rs.getString("data"));
            avaliacao.setClientesIdCliente(rs.getInt("clientes_id_cliente"));
            avaliacao.setProdutosIdProduto(rs.getInt("produtos_id_produto"));

            // Campos vindos do JOIN
            avaliacao.setNomeCliente(rs.getString("nome_cliente"));
            avaliacao.setNomeProduto(rs.getString("nome_produto"));

            System.out.println("Mapeando avaliacao: " + avaliacao.toString());

            return avaliacao;
        }
    }

    /**
     * SELECT ALL com JOIN duplo - busca todas as avaliações trazendo
     * o nome do cliente e o nome do produto avaliado
     */
    public List<Avaliacao> buscarTodasAvaliacoes() {
        String sql = "SELECT a.*, c.nome AS nome_cliente, p.nome AS nome_produto "
                + "FROM avaliacoes a "
                + "JOIN clientes c ON a.clientes_id_cliente = c.id_cliente "
                + "JOIN produtos p ON a.produtos_id_produto = p.id_produto "
                + "ORDER BY a.data DESC";
        return buscarTodos(sql, new AvaliacaoRowMapper());
    }

    /**
     * SELECT BY ID com JOIN duplo
     */
    public Avaliacao buscarAvaliacaoPorId(int id) {
        String sql = "SELECT a.*, c.nome AS nome_cliente, p.nome AS nome_produto "
                + "FROM avaliacoes a "
                + "JOIN clientes c ON a.clientes_id_cliente = c.id_cliente "
                + "JOIN produtos p ON a.produtos_id_produto = p.id_produto "
                + "WHERE a.id_avaliacao = ?";
        return buscarPorId(sql, new AvaliacaoRowMapper(), id);
    }
}