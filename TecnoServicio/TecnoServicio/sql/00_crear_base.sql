-- Ejecutar en postgres con psql. No elimina ni reemplaza bases existentes.
SELECT 'CREATE DATABASE bd_mantenimiento' WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'bd_mantenimiento') \gexec
