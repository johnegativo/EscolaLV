package br.edu.lojavirtual.relatorio;

import java.util.List;

/** Catálogo dos relatórios gerenciais da loja e de suas consultas seguras. */
public enum DefinicaoRelatorio {
    VENDAS_MENSAIS("Vendas por mês", "Evolução da receita e dos pedidos aprovados; apoia metas e sazonalidade.", Metodo.JASPER,
            "SELECT DATE_FORMAT(data, '%Y-%m') AS periodo, COUNT(*) AS pedidos, ROUND(SUM(valor_total),2) AS receita, ROUND(AVG(valor_total),2) AS ticket_medio FROM pedidos WHERE status = 'Aprovado' GROUP BY DATE_FORMAT(data, '%Y-%m') ORDER BY periodo DESC",
            List.of("Período", "Pedidos", "Receita (R$)", "Ticket médio (R$)")),
    VENDAS_CATEGORIA("Vendas por categoria", "Mostra quais categorias sustentam o faturamento; orienta compras e campanhas.", Metodo.JASPER,
            "SELECT c.nome AS categoria, SUM(i.quantidade) AS unidades, ROUND(SUM(i.quantidade*i.preco_unitario),2) AS receita, COUNT(DISTINCT i.pedidos_id_pedidos) AS pedidos FROM itens_pedido i JOIN produtos p ON p.id_produto=i.produtos_id_produto JOIN categorias c ON c.id_categoria=p.categorias_id_categoria JOIN pedidos pe ON pe.id_pedidos=i.pedidos_id_pedidos WHERE pe.status='Aprovado' GROUP BY c.nome ORDER BY receita DESC",
            List.of("Categoria", "Unidades", "Receita (R$)", "Pedidos")),
    PRODUTOS_RANKING("Produtos mais vendidos", "Ranking de giro e receita; evidencia itens para reposição e promoção.", Metodo.JASPER,
            "SELECT nome, total_vendido, receita_gerada, nota_media FROM vw_ranking_produtos ORDER BY total_vendido DESC",
            List.of("Produto", "Unidades", "Receita (R$)", "Nota média")),
    ESTOQUE_CRITICO("Estoque crítico", "Lista produtos com menos de 10 unidades; evita ruptura de estoque.", Metodo.JASPER,
            "SELECT nome, categoria, marca, estoque FROM vw_produtos_estoque_baixo ORDER BY estoque, nome",
            List.of("Produto", "Categoria", "Marca", "Estoque")),
    CLIENTES_VALOR("Clientes de maior valor", "Identifica clientes prioritários; apoia fidelização e relacionamento.", Metodo.JASPER,
            "SELECT nome, total_pedidos, total_gasto, ticket_medio FROM vw_clientes_com_pedidos ORDER BY total_gasto DESC",
            List.of("Cliente", "Pedidos", "Total gasto (R$)", "Ticket médio (R$)")),
    PEDIDOS_STATUS("Pedidos por status", "Distribuição operacional dos pedidos; permite acompanhar pendências e cancelamentos.", Metodo.POI,
            "SELECT status, COUNT(*) AS pedidos, ROUND(SUM(valor_total),2) AS valor_total FROM pedidos GROUP BY status ORDER BY pedidos DESC",
            List.of("Status", "Pedidos", "Valor total (R$)")),
    RECEITA_PAGAMENTO("Receita por pagamento", "Compara meios de pagamento; orienta negociação de taxas e oferta de opções.", Metodo.POI,
            "SELECT metodo, total_transacoes, receita_total, ticket_medio FROM vw_receita_por_metodo_pagamento ORDER BY receita_total DESC",
            List.of("Método", "Transações", "Receita (R$)", "Ticket médio (R$)")),
    AVALIACOES("Avaliações de produtos", "Consolida satisfação por produto; aponta qualidade percebida e necessidade de ação.", Metodo.POI,
            "SELECT p.nome AS produto, COUNT(a.id_avaliacao) AS avaliacoes, ROUND(AVG(a.nota),2) AS nota_media, MIN(a.data) AS primeira_avaliacao FROM avaliacoes a JOIN produtos p ON p.id_produto=a.produtos_id_produto GROUP BY p.nome ORDER BY nota_media, avaliacoes DESC",
            List.of("Produto", "Avaliações", "Nota média", "Primeira avaliação")),
    FORNECEDORES("Cadastro de fornecedores", "Apresenta contatos de fornecedores; agiliza cotações e reposições.", Metodo.POI,
            "SELECT nome, cnpj, contato, COALESCE(endereco,'Não informado') AS endereco FROM fornecedores ORDER BY nome",
            List.of("Fornecedor", "CNPJ", "Contato", "Endereço")),
    REEMBOLSOS("Reembolsos", "Acompanha valores e situação de reembolsos; ajuda a reduzir perdas e riscos.", Metodo.POI,
            "SELECT id_reembolso, pedidos_id_pedidos AS pedido, motivo, status, ROUND(valor,2) AS valor FROM reembolsos ORDER BY id_reembolso DESC",
            List.of("Reembolso", "Pedido", "Motivo", "Status", "Valor (R$)"));

    public enum Metodo { JASPER, POI }
    private final String titulo, decisao, sql;
    private final Metodo metodo;
    private final List<String> colunas;
    DefinicaoRelatorio(String titulo, String decisao, Metodo metodo, String sql, List<String> colunas) { this.titulo=titulo; this.decisao=decisao; this.metodo=metodo; this.sql=sql; this.colunas=colunas; }
    public String getTitulo() { return titulo; }
    public String getCodigo() { return name(); }
    public String getDecisao() { return decisao; }
    public Metodo getMetodo() { return metodo; }
    public String getSql() { return sql; }
    public List<String> getColunas() { return colunas; }
}
