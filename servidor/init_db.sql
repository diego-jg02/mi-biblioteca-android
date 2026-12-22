-- ============================================================
--  Base de datos: Mi Biblioteca
--  Ejecuta este script completo en MySQL Workbench
--  (abre una pestaña SQL, pégalo y presiona el rayo ⚡)
-- ============================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS mibiblioteca;
CREATE DATABASE mibiblioteca CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mibiblioteca;

-- ------------------------------------------------------------
-- Tabla de usuarios (lectores y administradores)
-- ------------------------------------------------------------
CREATE TABLE usuarios (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  nombre      VARCHAR(120) NOT NULL,
  email       VARCHAR(150) NOT NULL UNIQUE,
  password    VARCHAR(255) NOT NULL,
  rol         ENUM('lector','admin') DEFAULT 'lector',
  created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Tabla de libros (cada libro pertenece a un usuario)
-- ------------------------------------------------------------
CREATE TABLE libros (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  usuario_id     INT NOT NULL,
  titulo         VARCHAR(255) NOT NULL,
  autor          VARCHAR(255) NOT NULL,
  editorial      VARCHAR(255),
  anio           INT,
  total_paginas  INT,
  pagina_actual  INT DEFAULT 0,
  isbn           VARCHAR(20),
  categoria      VARCHAR(100),
  estado         ENUM('por_leer','leyendo','leido') DEFAULT 'por_leer',
  favorito       TINYINT(1) DEFAULT 0,
  valoracion     INT DEFAULT 0,
  notas          TEXT,
  sinopsis       TEXT,
  portada_color  VARCHAR(20),
  created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Usuario administrador "semilla" (para entrar al panel admin)
--   correo:    admin@biblioteca.com
--   contraseña: admin123
-- ------------------------------------------------------------
INSERT INTO usuarios (nombre, email, password, rol) VALUES
  ('Administrador', 'admin@biblioteca.com', '$2a$10$UtzrWjdWM.JvOG9/BAggWuL7qhSnE/.ZNLLyn4VrHMdKI3U9wqLUO', 'admin'),
  ('Lector Demo',   'lector@biblioteca.com', '$2a$10$nmQD9zLPu/6Q7gC3MZKJw.mwYPVpftWQmrS/NZRuosZE4veJoKaT.', 'lector');

-- ------------------------------------------------------------
-- Libros de ejemplo (del Lector Demo, usuario_id = 2)
-- ------------------------------------------------------------
INSERT INTO libros
  (usuario_id, titulo, autor, editorial, anio, total_paginas, pagina_actual, isbn, categoria, estado, favorito, valoracion, sinopsis, portada_color) VALUES
  (2, 'Cien años de soledad', 'Gabriel García Márquez', 'Sudamericana', 1967, 471, 145, '9780307474728', 'Novela', 'leyendo', 1, 5, 'La historia de la familia Buendía en el pueblo de Macondo.', 'amber'),
  (2, 'Rayuela', 'Julio Cortázar', 'Sudamericana', 1963, 736, 89, '9788420405537', 'Novela', 'leyendo', 1, 5, 'Una novela experimental que puede leerse de varias formas.', 'teal'),
  (2, 'Don Quijote de la Mancha', 'Miguel de Cervantes', 'Francisco de Robles', 1605, 863, 863, '9788420412146', 'Clásico', 'leido', 1, 4, 'Las aventuras del ingenioso hidalgo.', 'wine'),
  (2, 'La casa de los espíritus', 'Isabel Allende', 'Plaza & Janés', 1982, 433, 0, '9780525433477', 'Novela', 'por_leer', 0, 0, 'La saga de la familia Trueba.', 'purple');

-- ------------------------------------------------------------
-- Consultas de verificación (opcional)
-- ------------------------------------------------------------
SELECT * FROM usuarios;
SELECT * FROM libros;
