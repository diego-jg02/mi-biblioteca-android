// ============================================================
//  Servidor principal de la API "Mi Biblioteca"
//  Para arrancarlo:  node server.js   (o  npm start)
// ============================================================
const express = require('express');
const cors = require('cors');
require('dotenv').config();

const app = express();

// Middlewares
app.use(cors());            // permite que la app Android se conecte
app.use(express.json());    // permite leer JSON del cuerpo de las peticiones

// Ruta de prueba (para verificar que la API está viva)
app.get('/', (req, res) => {
  res.json({ mensaje: 'API de Mi Biblioteca funcionando ✅' });
});

// Rutas de la aplicación
app.use('/api/auth', require('./routes/auth'));
app.use('/api/usuarios', require('./routes/usuarios'));
app.use('/api/libros', require('./routes/libros'));

// Arrancar el servidor
const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`Servidor corriendo en http://localhost:${PORT}`);
  console.log(`(Desde el emulador Android usa http://10.0.2.2:${PORT})`);
});
