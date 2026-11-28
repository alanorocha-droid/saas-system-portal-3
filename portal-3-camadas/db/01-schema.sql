-- =====================================================================
--  Portal 3 Camadas - Script de criação do banco (MySQL 8.x)
--  Camada 1: DADOS
--
--  Este script é executado automaticamente pelo container do MySQL
--  (pasta /docker-entrypoint-initdb.d) na PRIMEIRA vez que ele sobe.
--  Sem Docker:  mysql -u root -p < db/01-schema.sql
-- =====================================================================

-- Garante que os acentos sejam gravados corretamente,
-- independente da configuração do cliente mysql.
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS portal
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE portal;

-- ---------------------------------------------------------------------
-- Usuários do sistema (AUTENTICAÇÃO: quem é você?)
-- A senha NUNCA é guardada em texto puro: guardamos um hash PBKDF2
-- no formato do Tomcat  ->  salt$iteracoes$hash
-- ---------------------------------------------------------------------
CREATE TABLE usuarios (
  id          INT          NOT NULL AUTO_INCREMENT,
  login       VARCHAR(50)  NOT NULL,
  nome        VARCHAR(100) NOT NULL,
  senha_hash  VARCHAR(255) NOT NULL,
  ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
  criado_em   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuarios_login (login)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Papéis (AUTORIZAÇÃO: o que você pode fazer?)
-- ---------------------------------------------------------------------
CREATE TABLE papeis (
  nome       VARCHAR(30)  NOT NULL,
  descricao  VARCHAR(200) NOT NULL,
  PRIMARY KEY (nome)
) ENGINE=InnoDB;

-- Um usuário pode ter um ou mais papéis
CREATE TABLE usuario_papel (
  login  VARCHAR(50) NOT NULL,
  papel  VARCHAR(30) NOT NULL,
  PRIMARY KEY (login, papel),
  CONSTRAINT fk_up_usuario FOREIGN KEY (login) REFERENCES usuarios (login)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_up_papel   FOREIGN KEY (papel) REFERENCES papeis (nome)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Documentos: o "conteúdo" do portal.
--   visibilidade = 'TODOS'  -> qualquer usuário logado vê
--   visibilidade = 'ADMIN'  -> só administradores veem
-- ---------------------------------------------------------------------
CREATE TABLE documentos (
  id            INT          NOT NULL AUTO_INCREMENT,
  titulo        VARCHAR(150) NOT NULL,
  conteudo      TEXT         NOT NULL,
  visibilidade  ENUM('TODOS', 'ADMIN') NOT NULL DEFAULT 'TODOS',
  autor_login   VARCHAR(50)  NOT NULL,
  criado_em     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_documentos_visibilidade (visibilidade),
  CONSTRAINT fk_doc_autor FOREIGN KEY (autor_login) REFERENCES usuarios (login)
    ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Log de acessos (auditoria): logins, logouts e acessos negados
-- ---------------------------------------------------------------------
CREATE TABLE log_acessos (
  id        BIGINT       NOT NULL AUTO_INCREMENT,
  login     VARCHAR(50)  NULL,
  acao      VARCHAR(30)  NOT NULL,          -- LOGIN, LOGOUT, ACESSO_NEGADO...
  detalhe   VARCHAR(255) NULL,
  ip        VARCHAR(45)  NULL,              -- 45 caracteres cabe IPv6
  quando    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_log_quando (quando)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- View usada pelo Tomcat no login: só usuários ATIVOS conseguem entrar.
-- Desativar um usuário = bloquear o acesso sem apagar o histórico.
-- ---------------------------------------------------------------------
CREATE VIEW v_usuarios_ativos AS
  SELECT login, senha_hash
    FROM usuarios
   WHERE ativo = TRUE;

-- =====================================================================
--  Dados iniciais (DEMONSTRAÇÃO)
--  Senhas de exemplo:  admin / Admin@123   e   maria / Maria@123
--  >>> Troque ou desative esses usuários antes de usar de verdade. <<<
--  Para gerar um novo hash:  scripts/gerar-hash-senha.sh 'NovaSenha'
-- =====================================================================
INSERT INTO papeis (nome, descricao) VALUES
  ('usuario', 'Usuário comum: vê documentos públicos'),
  ('admin',   'Administrador: vê tudo e gerencia usuários e documentos');

INSERT INTO usuarios (login, nome, senha_hash) VALUES
  ('admin', 'Administrador',
   '3f96e0f3acb0537759ea48f78529f9f7$210000$0cc7f9c3e91405dc30f5176c7fb84c8c90377dab7b9e9201f07a8e2023086f01'),
  ('maria', 'Maria Silva',
   '1e9391165b73c8477c6422774ff1ab96$210000$0529c0e5fb243710ee70ae9d37dd0434f2ece20caa7ed875e0d6769b99f59567');

INSERT INTO usuario_papel (login, papel) VALUES
  ('admin', 'admin'),
  ('admin', 'usuario'),
  ('maria', 'usuario');

INSERT INTO documentos (titulo, conteudo, visibilidade, autor_login) VALUES
  ('Bem-vindo ao portal',
   'Este é um documento público: qualquer usuário logado consegue ler.',
   'TODOS', 'admin'),
  ('Calendário de feriados',
   'Feriados do próximo semestre. Documento público.',
   'TODOS', 'admin'),
  ('Relatório financeiro (confidencial)',
   'Somente administradores podem ver este documento. Se um usuário comum tentar abrir pela URL, recebe 403.',
   'ADMIN', 'admin'),
  ('Senhas de infraestrutura? Nunca aqui!',
   'Lembrete para admins: segredos ficam em variáveis de ambiente ou num cofre de segredos, nunca no banco ou no código.',
   'ADMIN', 'admin');
