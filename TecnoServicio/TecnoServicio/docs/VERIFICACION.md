# Verificación de entrega

## Comprobado en el entorno de generación

- JDK 21 disponible. Los 17 archivos Java se analizaron con el parser del compilador (`JavacTask.parse`), sin errores sintácticos. Esto no equivale a una compilación Maven con dependencias.
- 8 documentos XML (pom, Hibernate, 5 FXML, JRXML) bien formados. Se cotejaron los `fx:id` y los manejadores `onAction` con los controladores. No se ha validado el JRXML contra el esquema de JasperReports ni cargado los FXML con JavaFX.
- Validacion.java compilado con javac y 10 comprobaciones reales superadas: códigos, teléfonos, dinero y fechas.
- Datos de prueba generados: 10 equipos, 10 técnicos, 50 órdenes; estados 25/12/10/3 y tipos 20/30. Estimado C$60,175.00; definitivo C$30,777.00. Cada orden referencia códigos de catálogo válidos; el décimo equipo y técnico no están asociados.
- Diagrama ER generado en PNG y PDF; guía de defensa en PDF.

## Pendiente de comprobar localmente

No están disponibles Maven ni PostgreSQL en el entorno de generación; Maven Central tampoco es accesible. No se afirma que la compilación completa, los CRUD reales, el reporte ni los controles visuales hayan pasado pruebas. La prueba de integración incluida crea registros temporales y los elimina; ejecutar únicamente en la base académica.

1. Preparar PostgreSQL con Preparar.ps1; verificar los conteos y totales.
2. Ejecutar Ejecutar.ps1 -Modo Pruebas. Revisar el resultado de Maven/Surefire; el PDF de integración debe aparecer en docs/reporte_mantenimiento.pdf.
3. Ejecutar Ejecutar.ps1 y demostrar confirmación/cancelación, integridad, filtros y CRUD en los tres módulos. Ajustar presentación visual si el tamaño de ventana lo requiere.
4. Abrir y guardar el JRXML con Jaspersoft Studio 6.x. Exportar el PDF real desde JavaFX.
5. Publicar el repositorio y verificar acceso del docente. No incluir contraseñas.

## Decisiones

Sin inicio de sesión, auditoría ni tablas adicionales: no son parte de la rúbrica. Java 21, Maven y versiones fijadas de dependencias; compatibilidad integral por comprobar en la instalación del estudiante. El reporte recibe registros vía Hibernate, no realiza una segunda conexión SQL. El catálogo de equipos y el de técnicos no usan eliminación en cascada. Se usa PostgreSQL local y contraseña por variable de entorno.
