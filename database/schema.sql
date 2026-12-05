-- StudyFlow — script de criação do banco (MySQL 8+)
-- Para recriar do zero (apaga os dados!), descomente a linha abaixo:
-- DROP DATABASE IF EXISTS studyflow;

CREATE DATABASE IF NOT EXISTS studyflow CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE studyflow;

CREATE TABLE IF NOT EXISTS usuario (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  nome        VARCHAR(100) NOT NULL,
  email       VARCHAR(150) NOT NULL UNIQUE,
  senha_hash  VARCHAR(100) NOT NULL,
  perfil      VARCHAR(20)  NOT NULL DEFAULT 'ESTUDANTE',   -- Sprint 03: controle de perfis
  criado_em   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('ESTUDANTE', 'ADMIN'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS disciplina (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id  BIGINT NOT NULL,
  nome        VARCHAR(100) NOT NULL,
  dificuldade INT NOT NULL,
  desempenho  DOUBLE NOT NULL,
  CONSTRAINT fk_disciplina_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
  CONSTRAINT ck_disciplina_dificuldade CHECK (dificuldade BETWEEN 1 AND 5),
  CONSTRAINT ck_disciplina_desempenho CHECK (desempenho BETWEEN 0 AND 10),
  INDEX idx_disciplina_usuario (usuario_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS atividade (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  disciplina_id      BIGINT NOT NULL,
  titulo             VARCHAR(150) NOT NULL,
  tipo               VARCHAR(20)  NOT NULL,                 -- PROVA, TRABALHO, TAREFA, OUTRO
  descricao          VARCHAR(1000) NULL,
  prazo              DATE NOT NULL,
  tempo_estimado_min INT NOT NULL,
  dificuldade        INT NOT NULL,
  concluida          TINYINT(1) NOT NULL DEFAULT 0,
  CONSTRAINT fk_atividade_disciplina FOREIGN KEY (disciplina_id) REFERENCES disciplina (id) ON DELETE CASCADE,
  CONSTRAINT ck_atividade_tipo CHECK (tipo IN ('PROVA', 'TRABALHO', 'TAREFA', 'OUTRO')),
  CONSTRAINT ck_atividade_tempo CHECK (tempo_estimado_min > 0),
  CONSTRAINT ck_atividade_dificuldade CHECK (dificuldade BETWEEN 1 AND 5),
  INDEX idx_atividade_disciplina (disciplina_id),
  INDEX idx_atividade_prazo (prazo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sessao_estudo (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  atividade_id       BIGINT NOT NULL,
  data_estudo        DATE NOT NULL,
  minutos_planejados INT NOT NULL,
  minutos_realizados INT NOT NULL DEFAULT 0,
  concluida          TINYINT(1) NOT NULL DEFAULT 0,
  CONSTRAINT fk_sessao_atividade FOREIGN KEY (atividade_id) REFERENCES atividade (id) ON DELETE CASCADE,
  CONSTRAINT ck_sessao_minutos CHECK (minutos_planejados > 0 AND minutos_realizados >= 0),
  INDEX idx_sessao_data (data_estudo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS disponibilidade (
  id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id          BIGINT NOT NULL,
  dia_semana          INT NOT NULL,                          -- 1 = segunda ... 7 = domingo
  minutos_disponiveis INT NOT NULL,
  CONSTRAINT fk_disp_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
  CONSTRAINT ck_disp_dia CHECK (dia_semana BETWEEN 1 AND 7),
  CONSTRAINT ck_disp_minutos CHECK (minutos_disponiveis BETWEEN 0 AND 1440),
  CONSTRAINT uq_disp_usuario_dia UNIQUE (usuario_id, dia_semana)
) ENGINE=InnoDB;

-- Sprint 06: histórico das operações (não depende dos registros alterados,
-- para que uma exclusão não apague a trilha de auditoria).
CREATE TABLE IF NOT EXISTS registro_operacao (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id  BIGINT NOT NULL,
  acao        VARCHAR(40) NOT NULL,
  entidade    VARCHAR(40) NOT NULL,
  registro_id BIGINT NULL,
  descricao   VARCHAR(300) NOT NULL,
  criado_em   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_log_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
  INDEX idx_log_usuario_data (usuario_id, criado_em)
) ENGINE=InnoDB;
