# Banco de Ranoa

## Conexión a MySQL

Ejecuta `src/main/java/com/proyecto/Sistema_Bancario_DB.sql` en MySQL para crear la base `Sistema_Bancario3` y sus tablas.

La aplicación usa estos valores predeterminados:

- URL: `jdbc:mysql://localhost:3306/Sistema_Bancario3`
- Usuario: `root`
- Contraseña: vacía

Configura `DB_URL`, `DB_USER` y `DB_PASSWORD` en el entorno si tu instalación usa otros datos. También puedes usar las propiedades JVM `db.url`, `db.user` y `db.password`.

Los códigos de administrador (`Orsted`, `Badigadi`, `Laplace`, `Randolph`, `Gal Farion` y `Kalman III`) se insertan como valores únicos. La aplicación los muestra como solo lectura y marca cada uno como utilizado al asignarlo a un administrador.

Inicia la aplicación con `mvn javafx:run`.
