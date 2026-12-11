-- Para bancos criados antes das etapas 7 a 9. Executar uma unica vez.
-- Nao e necessario se 001_autenticacao.sql ja criou versao_sessao.
ALTER TABLE usuario ADD COLUMN versao_sessao BIGINT NOT NULL DEFAULT 0;
