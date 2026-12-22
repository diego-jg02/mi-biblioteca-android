// CRUD de usuarios (panel de administrador)
const express = require('express');
const bcrypt = require('bcryptjs');
const router = express.Router();
const db = require('../db');

// GET /api/usuarios  -> listar todos los usuarios
router.get('/', async (req, res) => {
  try {
    const [usuarios] = await db.query(
      'SELECT id, nombre, email, rol, created_at FROM usuarios ORDER BY id DESC'
    );
    res.json(usuarios);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

// GET /api/usuarios/:id  -> un usuario
router.get('/:id', async (req, res) => {
  try {
    const [usuarios] = await db.query(
      'SELECT id, nombre, email, rol FROM usuarios WHERE id = ?',
      [req.params.id]
    );
    if (usuarios.length === 0) {
      return res.status(404).json({ error: 'Usuario no encontrado' });
    }
    res.json(usuarios[0]);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

// POST /api/usuarios  -> crear usuario (el admin puede elegir el rol)
router.post('/', async (req, res) => {
  try {
    const { nombre, email, password, rol } = req.body;

    if (!nombre || !email || !password) {
      return res.status(400).json({ error: 'Nombre, email y contraseña son obligatorios' });
    }

    const [existe] = await db.query('SELECT id FROM usuarios WHERE email = ?', [email]);
    if (existe.length > 0) {
      return res.status(409).json({ error: 'Ese correo ya está registrado' });
    }

    const rolFinal = rol === 'admin' ? 'admin' : 'lector';
    const [resultado] = await db.query(
      'INSERT INTO usuarios (nombre, email, password, rol) VALUES (?, ?, ?, ?)',
      [nombre, email, await bcrypt.hash(password, 10), rolFinal]
    );

    res.status(201).json({ id: resultado.insertId, nombre, email, rol: rolFinal });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

// PUT /api/usuarios/:id  -> modificar usuario
router.put('/:id', async (req, res) => {
  try {
    const { nombre, email, rol } = req.body;

    if (!nombre || !email) {
      return res.status(400).json({ error: 'Nombre y email son obligatorios' });
    }

    const [resultado] = await db.query(
      'UPDATE usuarios SET nombre = ?, email = ?, rol = ? WHERE id = ?',
      [nombre, email, rol === 'admin' ? 'admin' : 'lector', req.params.id]
    );

    if (resultado.affectedRows === 0) {
      return res.status(404).json({ error: 'Usuario no encontrado' });
    }
    res.json({ id: Number(req.params.id), nombre, email, rol });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

// DELETE /api/usuarios/:id  -> eliminar usuario
router.delete('/:id', async (req, res) => {
  try {
    const [resultado] = await db.query('DELETE FROM usuarios WHERE id = ?', [req.params.id]);
    if (resultado.affectedRows === 0) {
      return res.status(404).json({ error: 'Usuario no encontrado' });
    }
    res.json({ ok: true });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

module.exports = router;
