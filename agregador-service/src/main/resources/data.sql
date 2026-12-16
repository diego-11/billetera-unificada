-- =====================================================================
-- Datos iniciales del agregador (INSERT IGNORE: no se duplican al reiniciar)
-- Los movimientos NO se insertan aquí: se importan desde los bancos
-- simulados la primera vez que se sincroniza.
-- =====================================================================

-- TABLA B: bancos ficticios (cada uno es un contenedor distinto con su propia API)
INSERT IGNORE INTO banco (id, codigo, nombre, url_api, formato, activo) VALUES
(1, 'ANDINO',   'Banco Andino',   'http://banco-andino:8083',   'A', 1),
(2, 'PACIFICO', 'Banco Pacífico', 'http://banco-pacifico:8083', 'B', 1),
(3, 'COOPERA',  'CooperaCafé',    'http://banco-coopera:8083',  'C', 1);

-- TABLA A: titulares de los usuarios demo (usuario_id = id en usuarios-service)
INSERT IGNORE INTO titular (id, usuario_id, nombre, documento, email) VALUES
(1, 1, 'Usuario Demo', '1116000000', 'demo@billetera.com'),
(2, 2, 'Ana Gómez',    '1116000001', 'ana@billetera.com');

-- TABLA C: cuentas vinculadas (FK titular + FK banco)
INSERT IGNORE INTO cuenta_vinculada (id, titular_id, banco_id, numero_cuenta, tipo_cuenta, alias, saldo,
                                     consentimiento, fecha_vinculacion, ultima_sincronizacion) VALUES
(1, 1, 1, '4001234567', 'AHORROS',   'Cuenta nómina',     0, 1, NOW(), NULL),
(2, 1, 2, '7009876543', 'CORRIENTE', 'Gastos diarios',    0, 1, NOW(), NULL),
(3, 1, 3, '2005551234', 'AHORROS',   'Ahorro programado', 0, 1, NOW(), NULL),
(4, 2, 2, '7001122334', 'AHORROS',   'Cuenta principal',  0, 1, NOW(), NULL),
(5, 2, 3, '2009988776', 'AHORROS',   'Ahorro',            0, 1, NOW(), NULL);

-- TABLA D: presupuestos del MES ACTUAL (sin id fijo: cada mes nuevo se crean los suyos)
INSERT IGNORE INTO presupuesto (titular_id, categoria, mes, monto_limite) VALUES
(1, 'Alimentación',    DATE_FORMAT(CURDATE(), '%Y-%m'), 900000),
(1, 'Transporte',      DATE_FORMAT(CURDATE(), '%Y-%m'), 300000),
(1, 'Entretenimiento', DATE_FORMAT(CURDATE(), '%Y-%m'), 60000),
(1, 'Servicios',       DATE_FORMAT(CURDATE(), '%Y-%m'), 400000),
(2, 'Alimentación',    DATE_FORMAT(CURDATE(), '%Y-%m'), 700000),
(2, 'Transporte',      DATE_FORMAT(CURDATE(), '%Y-%m'), 250000);
