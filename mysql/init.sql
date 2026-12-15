-- Se ejecuta una sola vez, cuando el contenedor de MySQL arranca por primera vez.
-- Cada microservicio tiene SU PROPIA base de datos (patrón "Database per Service").
CREATE DATABASE IF NOT EXISTS db_usuarios  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS db_agregador CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS db_analisis  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
