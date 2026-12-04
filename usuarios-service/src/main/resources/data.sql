-- Usuario de demostración: demo@billetera.com / demo123
-- (la contraseña se guarda como hash BCrypt, nunca en texto plano)
INSERT IGNORE INTO usuario (id, nombre, email, password_hash, rol, fecha_registro) VALUES
(1, 'Usuario Demo', 'demo@billetera.com', '$2a$10$2r7aMOFcSuafgLNeVOK5beTafRqfvOvoATw1T.iLF4xXPDsTzDdMq', 'ADMIN', NOW());
