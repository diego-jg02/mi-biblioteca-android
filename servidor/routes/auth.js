// Rutas de autenticación: registro e inicio de sesión
const express = require('express');
const bcrypt = require('bcryptjs');
const router = express.Router();
const db = require('../db');

// ------------------------------------------------------------
// POST /api/auth/register  -> crear una cuenta de LECTOR
// Body: { nombre, email, password }
// ------------------------------------------------------------
router.post('/register', async (req, res) => {
  try {
    const { nombre, email, password } = req.body;

    // Validaciones básicas
    if (!nombre || !email || !password) {
      return res.status(400).json({ error: 'Nombre, email y contraseña son obligatorios' });
    }

    // ¿Ya existe ese email?
    const [existe] = await db.query('SELECT id FROM usuarios WHERE email = ?', [email]);
    if (existe.length > 0) {
      return res.status(409).json({ error: 'Ese correo ya está registrado' });
    }

    // Insertar (siempre como lector)
    const [resultado] = await db.query(
      'INSERT INTO usuarios (nombre, email, password, rol) VALUES (?, ?, ?, "lector")',
      [nombre, email, await bcrypt.hash(password, 10)]
    );

    res.status(201).json({
      id: resultado.insertId,
      nombre,
      email,
      rol: 'lector'
    });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

// ------------------------------------------------------------
// POST /api/auth/login  -> iniciar sesión
// Body: { email, password }
// Devuelve el usuario y su rol (o 401 si es incorrecto)
// ------------------------------------------------------------
router.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body;

    if (!email || !password) {
      return res.status(400).json({ error: 'Email y contraseña son obligatorios' });
    }

    const [usuarios] = await db.query(
      'SELECT id, nombre, email, rol, password FROM usuarios WHERE email = ?',
      [email]
    );

    if (usuarios.length === 0 || !(await bcrypt.compare(password, usuarios[0].password))) {
      return res.status(401).json({ error: 'Correo o contraseña incorrectos' });
    }

    const { id, nombre, rol } = usuarios[0];
    res.json({ id, nombre, email: usuarios[0].email, rol });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error en el servidor' });
  }
});

module.exports = router;
