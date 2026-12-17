SELECT 'equipos' AS tabla, count(*) AS registros FROM mantenimiento.equipos
UNION ALL SELECT 'tecnicos', count(*) FROM mantenimiento.tecnicos
UNION ALL SELECT 'ordenes', count(*) FROM mantenimiento.ordenes_mantenimiento;
SELECT estado, count(*) FROM mantenimiento.ordenes_mantenimiento GROUP BY estado ORDER BY estado;
SELECT tipo_mantenimiento, count(*) FROM mantenimiento.ordenes_mantenimiento GROUP BY tipo_mantenimiento;
SELECT sum(costo_estimado) AS estimado, sum(costo_definitivo) AS definitivo FROM mantenimiento.ordenes_mantenimiento;
SELECT t.codigo_tecnico,t.nombre,count(o.id_orden) AS carga FROM mantenimiento.tecnicos t LEFT JOIN mantenimiento.ordenes_mantenimiento o USING(id_tecnico) GROUP BY t.id_tecnico ORDER BY t.codigo_tecnico;
