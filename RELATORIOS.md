# Relatórios gerenciais da Loja Virtual

O cenário escolhido é a gestão de uma loja virtual. Os relatórios organizam vendas, catálogo, clientes e pós-venda para apoiar decisões de reposição, campanhas, atendimento e controle financeiro.

## Como acessar

Após iniciar a aplicação e entrar com um usuário, abra **Relatórios** no menu. Cada cartão descreve o propósito do relatório e oferece sua exportação.

| Relatório | Abordagem e formato | Decisão apoiada |
|---|---|---|
| Vendas por mês | JasperReports, PDF | Definir metas e reconhecer sazonalidade. |
| Vendas por categoria | JasperReports, PDF | Priorizar compras e campanhas por categoria. |
| Produtos mais vendidos | JasperReports, PDF | Repor e promover itens de maior giro. |
| Estoque crítico | JasperReports, PDF | Evitar ruptura de estoque. |
| Clientes de maior valor | JasperReports, PDF | Direcionar ações de fidelização. |
| Pedidos por status | Apache POI, Excel | Acompanhar pendências e cancelamentos. |
| Receita por pagamento | Apache POI, Excel | Avaliar meios de pagamento e taxas. |
| Avaliações de produtos | Apache POI, Excel | Corrigir problemas de qualidade percebida. |
| Cadastro de fornecedores | Apache POI, Excel | Agilizar cotação e reposição. |
| Reembolsos | Apache POI, Excel | Reduzir perdas e riscos de pós-venda. |

## Implementação

**Abordagem 1 — JasperReports:** os cinco relatórios em PDF usam o modelo `src/main/resources/relatorios/tabela.jrxml`. O controlador compila o JRXML, preenche os dados resultantes de consultas ao MySQL e exporta o `JasperPrint` para PDF.

**Abordagem 3 — Apache POI:** os cinco relatórios em Excel são criados em memória com cabeçalho, filtro, congelamento do cabeçalho e ajuste de colunas. A planilha é enviada diretamente para download como `.xlsx`.

As consultas ficam centralizadas em `DefinicaoRelatorio`, sem SQL vindo da URL. Isso mantém os dados consistentes com o banco e evita que o usuário altere a consulta na exportação.

## Validação

Os relatórios usam as tabelas e views existentes no script do banco. Para validar antes da entrega, confira se o arquivo `database/script.sql` foi importado, entre no sistema, abra cada cartão e confirme que o download contém os mesmos dados vistos no MySQL. O projeto declara o conector MySQL no `pom.xml`; o conector fornecido (`mysql-connector-j-8.2.0.jar`) também pode ser usado pelo ambiente de implantação, se ele exigir bibliotecas adicionadas manualmente.
