// CRUD de libros (cada libro pertenece a un usuario)
const express = require('express');
const router = express.Router();
const db = require('../db');

// ------------------------------------------------------------
// GET /api/libros?usuario_id=&estado=&favorito=
//   Lista los libros. Filtros opcionales:
//   - usuario_id : solo los libros de ese usuario
//   - estado     : por_leer | leyendo | leido
//   - favorito   : 1 (solo favoritos)
// ------------------------------------------------------------
router.get('/', async (req, res) => {
  try {
    const { usuario_id, estado, favorito } = req.query;

    let sql = 'SELECT * FROM libros WHERE 1=1';
    const params = [];

    if (usuario_id) { sql += ' AND usuario_id = ?'; params.push(usuario_id); }
    if (estado)     { sql += ' AND estado = ?';     params.push(estado); }
    if (favorito)   { sql += ' AND favorito = 1'; }

    sql += ' ORDER BY id DESC';

    const [libros] = await db.query(sql, params);
    // MySQL representa BOOLEAN como 0/1; la API lo expone como boolean real.
    res.json(libros.map(libro => ({ ...libro, favorito: Boolean(libro.favorito) })));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

// GET /api/libros/:id  -> un libro
router.get('/:id', async (req, res) => {
  try {
    const [libros] = await db.query('SELECT * FROM libros WHERE id = ?', [req.params.id]);
    if (libros.length === 0) {
      return res.status(404).json({ error: 'Libro no encontrado' });
    }
    res.json({ ...libros[0], favorito: Boolean(libros[0].favorito) });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

// POST /api/libros  -> crear libro
router.post('/', async (req, res) => {
  try {
    const {
      usuario_id, titulo, autor, editorial, anio, total_paginas, pagina_actual,
      isbn, categoria, estado, favorito, valoracion, notas, sinopsis, portada_color
    } = req.body;

    // Validaciones obligatorias
    if (!usuario_id || !titulo || !autor) {
      return res.status(400).json({ error: 'usuario_id, título y autor son obligatorios' });
    }

    const [resultado] = await db.query(
      `INSERT INTO libros
        (usuario_id, titulo, autor, editorial, anio, total_paginas, pagina_actual,
         isbn, categoria, estado, favorito, valoracion, notas, sinopsis, portada_color)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      [
        usuario_id, titulo, autor, editorial || null, anio || null,
        total_paginas || null, pagina_actual || 0, isbn || null, categoria || null,
        estado || 'por_leer', favorito ? 1 : 0, valoracion || 0,
        notas || null, sinopsis || null, portada_color || null
      ]
    );

    res.status(201).json({ id: resultado.insertId, ...req.body });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

// PUT /api/libros/:id  -> modificar libro
router.put('/:id', async (req, res) => {
  try {
    const {
      titulo, autor, editorial, anio, total_paginas, pagina_actual,
      isbn, categoria, estado, favorito, valoracion, notas, sinopsis, portada_color
    } = req.body;

    if (!titulo || !autor) {
      return res.status(400).json({ error: 'Título y autor son obligatorios' });
    }

    const [resultado] = await db.query(
      `UPDATE libros SET
        titulo = ?, autor = ?, editorial = ?, anio = ?, total_paginas = ?, pagina_actual = ?,
        isbn = ?, categoria = ?, estado = ?, favorito = ?, valoracion = ?, notas = ?,
        sinopsis = ?, portada_color = ?
       WHERE id = ?`,
      [
        titulo, autor, editorial || null, anio || null, total_paginas || null,
        pagina_actual || 0, isbn || null, categoria || null, estado || 'por_leer',
        favorito ? 1 : 0, valoracion || 0, notas || null, sinopsis || null,
        portada_color || null, req.params.id
      ]
    );

    if (resultado.affectedRows === 0) {
      return res.status(404).json({ error: 'Libro no encontrado' });
    }
    res.json({ id: Number(req.params.id), ...req.body });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

// DELETE /api/libros/:id  -> eliminar libro
router.delete('/:id', async (req, res) => {
  try {
    const [resultado] = await db.query('DELETE FROM libros WHERE id = ?', [req.params.id]);
    if (resultado.affectedRows === 0) {
      return res.status(404).json({ error: 'Libro no encontrado' });
    }
    res.json({ ok: true });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

module.exports = router;
