-- Usuarios de demostración (la contraseña se guarda como hash BCrypt, nunca en texto plano):
--   demo@billetera.com / demo123  -> ADMIN, ve el menú de administración (Bancos y Usuarios)
--   ana@billetera.com  / ana123   -> USUARIO normal, con sus propias cuentas (sirve para probar el 403)
INSERT IGNORE INTO usuario (id, nombre, email, password_hash, rol, fecha_registro) VALUES
(1, 'Usuario Demo', 'demo@billetera.com', '$2a$10$2r7aMOFcSuafgLNeVOK5beTafRqfvOvoATw1T.iLF4xXPDsTzDdMq', 'ADMIN', NOW()),
(2, 'Ana Gómez',    'ana@billetera.com',  '$2a$10$8YS4WuDGUqihVBUBKFJ.m.vDQIiZ/srHpwAgeU898a.KHhQ0gifvO', 'USUARIO', NOW());
