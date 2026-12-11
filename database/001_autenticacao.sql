-- Executar no banco projetolojavirtual ja existente.
-- Este script acrescenta as tabelas; nao apaga bancos, tabelas ou registros.
-- IF NOT EXISTS permite reaplicar o script, mas nao corrige tabelas preexistentes.

CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nomeusuario VARCHAR(255) NOT NULL,
    senhahash VARCHAR(60) NOT NULL,
    email VARCHAR(255) NOT NULL,
    versao_sessao BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_usuario_nome UNIQUE (nomeusuario),
    CONSTRAINT uk_usuario_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Reserva a estrutura para a futura recuperacao de senha.
-- token_hash: SHA-256 em hexadecimal do token aleatorio, nunca o token original.
-- As datas devem ser gravadas e comparadas em UTC pela futura implementacao.
CREATE TABLE IF NOT EXISTS recuperacao_senha (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    token_hash CHAR(64) NOT NULL,
    expira_em DATETIME NOT NULL,
    utilizado_em DATETIME NULL,
    CONSTRAINT uk_recuperacao_token UNIQUE (token_hash),
    CONSTRAINT fk_recuperacao_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
