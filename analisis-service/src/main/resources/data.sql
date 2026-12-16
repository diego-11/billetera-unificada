-- Metas de ahorro de ejemplo (titular_id = id del titular en agregador-service).
-- INSERT IGNORE con id fijo: no se duplican al reiniciar el contenedor.
INSERT IGNORE INTO meta_ahorro (id, titular_id, nombre, monto_objetivo, monto_ahorrado, fecha_limite, fecha_creacion) VALUES
(1, 1, 'Fondo de emergencia',   3000000, 1200000, DATE_ADD(CURDATE(), INTERVAL 6 MONTH), NOW()),
(2, 1, 'Viaje de vacaciones',   2000000,  350000, DATE_ADD(CURDATE(), INTERVAL 4 MONTH), NOW()),
(3, 1, 'Computador nuevo',      2500000, 2500000, NULL,                                  NOW()),
(4, 2, 'Matrícula del semestre', 1800000,  600000, DATE_ADD(CURDATE(), INTERVAL 3 MONTH), NOW());
