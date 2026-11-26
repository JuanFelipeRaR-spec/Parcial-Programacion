CREATE TABLE IF NOT EXISTS envios (
    numero_guia TEXT PRIMARY KEY,
    tipo_servicio TEXT NOT NULL CHECK (tipo_servicio IN ('ESTANDAR', 'EXPRESS', 'INTERNACIONAL')),
    remitente TEXT NOT NULL,
    destinatario TEXT NOT NULL,
    destino TEXT NOT NULL,
    peso_real REAL NOT NULL CHECK (peso_real > 0),
    largo REAL NOT NULL CHECK (largo > 0),
    ancho REAL NOT NULL CHECK (ancho > 0),
    alto REAL NOT NULL CHECK (alto > 0),
    valor_declarado REAL NOT NULL CHECK (valor_declarado >= 0),
    estado_actual TEXT NOT NULL CHECK (estado_actual IN ('Registrado', 'EnRuta', 'Entregado', 'Devuelto'))
);

CREATE TABLE IF NOT EXISTS historial_estados (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numero_guia TEXT NOT NULL,
    estado TEXT NOT NULL CHECK (estado IN ('Registrado', 'EnRuta', 'Entregado', 'Devuelto')),
    fecha_hora TEXT NOT NULL,
    FOREIGN KEY (numero_guia) REFERENCES envios(numero_guia) ON DELETE CASCADE
);