# TecnoServicio

Aplicación de escritorio para gestión de órdenes de mantenimiento. Java 21, JavaFX 21, Hibernate ORM 6.6, PostgreSQL y JasperReports 6.21.3. Proyecto de convocatoria.

## Preparación en Windows

Requisitos: JDK 21, Maven 3.9+, PostgreSQL 17/18 en ejecución, IntelliJ IDEA y Jaspersoft Studio compatible con JasperReports 6.x. La primera compilación necesita internet para Maven. No hay credenciales guardadas en el código.

Desde PowerShell, en la carpeta que contiene `pom.xml`:

```powershell
java -version
mvn -version
powershell -NoProfile -ExecutionPolicy Bypass -File .\Preparar.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File .\Ejecutar.ps1 -Modo Pruebas
powershell -NoProfile -ExecutionPolicy Bypass -File .\Ejecutar.ps1
```

Cada script solicita la contraseña de PostgreSQL sin escribirla en el proyecto. Por defecto usa localhost, puerto 5432, usuario postgres y PostgreSQL 18. Si usas 17, agrega `-PgBin "C:\Program Files\PostgreSQL\17\bin"` a Preparar; si tu puerto es 5433 agrega `-Port 5433` a ambos scripts. No repitas Preparar sobre un esquema ya existente: el script se detiene sin modificarlo. Si la base está creada pero sin schema, puede prepararse. Para desarrollo local se usa el usuario postgres; en producción se debería usar un rol de privilegios mínimos.

Alternativa manual: ejecutar `sql/00_crear_base.sql` en la base postgres con psql (`\gexec` es una instrucción de psql); después, en bd_mantenimiento, ejecutar 01 y 02 en orden, y verificar con 03. En IntelliJ abrir el pom.xml como proyecto Maven, seleccionar SDK 21 e importar dependencias. Configurar variables de entorno `DB_URL`, `DB_USER`, `DB_PASSWORD` en una configuración Maven local (`javafx:run`) o usar Ejecutar.ps1. No subir configuraciones que contengan contraseñas.

## Datos iniciales esperados

10 equipos, 10 técnicos y 50 órdenes: 25 Finalizada, 12 En proceso, 10 Pendiente, 3 Cancelada; 20 Preventivo, 30 Correctivo. Costos estimados: C$ 60,175.00; costos definitivos: C$ 30,777.00. Estos totales se calcularon a partir del conjunto de datos del script; confirmar con 03_verificar.sql. EQ-010 y TEC-010 no tienen órdenes, de modo que pueden eliminarse si se desea demostrar esa regla (usar preferiblemente registros temporales para conservar los 70 datos iniciales).

## Arquitectura

- `model`: tres entidades con anotaciones Jakarta Persistence y relaciones `@ManyToOne`.
- `controller`: eventos FXML, confirmaciones, formularios y TableView.
- `service`: validaciones y construcción de filtros HQL parametrizados.
- `repository`: operaciones persist/merge/remove y ejecución de consultas.
- `config`: SessionFactory, transacciones, rollback y cierre.
- `resources`: FXML, CSS, Hibernate y JRXML.

## Reporte

Abrir `src/main/resources/reports/mantenimiento.jrxml` en Jaspersoft Studio 6.x para revisar el diseño y guardarlo desde Studio. El JRXML se creó por código; no se ha abierto aún en Studio. La aplicación obtiene datos reales mediante Hibernate y los pasa a JasperReports como `JRMapCollectionDataSource` (no necesita una segunda conexión SQL). El preview de Studio puede usar un adaptador de datos de prueba, pero la salida válida es la generada desde JavaFX. Desde Reportes, seleccionar Generar y visualizar o Exportar PDF. Guardar el PDF real en `docs/reporte_mantenimiento.pdf`. El test de integración también lo genera si finaliza correctamente. No se incluye un PDF de ejemplo disfrazado de salida real.

## Pruebas y entrega

`mvn test` sin TECNOSERVICIO_IT ejecuta pruebas unitarias y omite las de integración. `Ejecutar.ps1 -Modo Pruebas` habilita la integración con la base local: CRUD temporal, filtros, FK, rollback, generación PDF. La prueba requiere la carga inicial y limpia los datos temporales; ejecutar en la base académica, no en una base de producción.

Verificar además a mano los botones JavaFX, la cancelación de Alert, los tamaños de la interfaz y el reporte. Leer `docs/guia_defensa.pdf`. Subir el proyecto a GitHub después de comprobarlo, incluir el PDF real generado y verificar acceso del profesor. No publicar credenciales.

## Estado de verificación

El código se entregó generado, con revisión de estructura y archivos XML. El entorno de generación no dispone de Maven ni PostgreSQL ni acceso a Maven Central; no se ha compilado con las dependencias reales ni ejecutado la interfaz, Hibernate, JasperReports o Jaspersoft Studio. Completar la validación local antes de presentar. Ver `docs/VERIFICACION.md`.
