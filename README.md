# TecnoFix – Servicio técnico (Arquitectura MVC + DAO/Repository + MySQL)

Aplicación de escritorio en Java 21 y JavaFX para registrar y controlar los equipos (`Smartphone`, `Notebook` y `Consola`) que ingresan a un servicio técnico. Implementa arquitectura MVC, jerarquía POO con herencia, polimorfismo y sobrecarga, interfaz `Respaldable`, patrón **DAO + Repository** sobre MySQL con `PreparedStatement`, y Modelo Entidad-Relación normalizado (`docs/MER_TecnoFix.md`).

## Estructura de paquetes
- `cl.duoc.tecnofix`: `Launcher.java` (entrada) y `App.java` (arma los repositorios inyectándoles las implementaciones DAO y carga `main-view.fxml`).
- `cl.duoc.tecnofix.model`: `Equipo` (abstracta con sobrecarga en `calcularCostoReparacion`), `Smartphone`, `Notebook`, `Consola`, `Respaldable` (interfaz), `Cliente` (con colección tipada `List<Equipo>`) y `ReglaNegocioException`.
- `cl.duoc.tecnofix.dao`: interfaces `EquipoDAO` y `ClienteDAO` junto a sus implementaciones JDBC concretas `EquipoDAOImpl` y `ClienteDAOImpl`.
- `cl.duoc.tecnofix.repository`: `EquipoRepository` y `ClienteRepository`, que reciben el DAO por constructor (solo conocen la interfaz) y centralizan el acceso para los controladores. `EquipoRepository` también aplica las reglas de negocio R2 (máximo 2 equipos por cliente), R3 (capacidad por tipo sin contar entregados) y serie única.
- `cl.duoc.tecnofix.controller`: `MainController` y `FormularioController`.
- `cl.duoc.tecnofix.conexion`: `ConexionBD` (parámetros centralizados, `getConnection()`, `cerrar(Connection)` y `probarConexion()`).
- `scripts/tecnofix_mysql.sql`: script DDL/DML en 3FN.
- `docs/MER_TecnoFix.png`: diagrama del Modelo Entidad-Relación, coherente con el script SQL (descripción en `docs/MER_TecnoFix.md`).

## Uso de la aplicación
- La tabla principal muestra serie, tipo, cliente, estado, si el equipo requiere respaldo de datos (`Respaldable`) y el costo estimado.
- Al seleccionar un equipo se muestra cuántos equipos tiene su cliente (de un máximo de 2) y el costo total de esos equipos.
- El campo "Cotizar con descuento (%)" usa la sobrecarga `calcularCostoReparacion(double)` sobre el equipo seleccionado.
- Las operaciones de escritura verifican las filas afectadas y la interfaz informa si no se guardó ningún cambio.
- El selector "Tipo" (Todos, Smartphone, Notebook, Consola) se combina con la búsqueda en tiempo real.
- Cada fila de la tabla tiene un color distinto según su estado (Ingresado, En diagnóstico, Reparado, Entregado).
- Un panel superior muestra siempre la cantidad de equipos registrados y la suma de su costo estimado.

## Ejecución
1. Ejecutar `scripts/tecnofix_mysql.sql` en MySQL (crea la base `tecnofix`, las tablas y los catálogos).
2. Ajustar usuario y clave en `conexion/ConexionBD.java` si son distintos de los configurados (MySQL 8.0.16 o superior, por las restricciones `CHECK`).
3. Ejecutar `mvn javafx:run`.



COMMIT 1## Requisitos previos

* **Java Development Kit (JDK):** Versión 21 o superior instalada y configurada en el `PATH`.
* **Apache Maven:** Versión 3.8+ para gestionar dependencias y ejecutar JavaFX.
* **Base de datos:** MySQL Server 8.0.16 o superior (requerido para soportar las restricciones `CHECK` del script SQL).
* **IDE recomendado:** IntelliJ IDEA, Eclipse o NetBeans con soporte para Maven.


COMMIT 2## Reglas de negocio

* **R1 – Serie única:** No se permite registrar dos equipos con el mismo número de serie en el sistema.
* **R2 – Límite por cliente:** Un cliente puede tener un máximo de 2 equipos activos simultáneamente en servicio técnico.
* **R3 – Capacidad por tipo:** El taller controla un cupo máximo de atención por categoría (`Smartphone`, `Notebook`, `Consola`), excluyendo los equipos que ya figuran en estado `Entregado`.
* **R4 – Respaldo de datos:** Solo los equipos que implementan la interfaz `Respaldable` permiten marcar la solicitud de respaldo previo a la reparación.


COMMIT 3## Tecnologías utilizadas

| Capa / Componente | Tecnología |
| :--- | :--- |
| Lenguaje | Java 21 |
| Interfaz gráfica | JavaFX (`FXML` + Controladores) |
| Persistencia | JDBC con `PreparedStatement` (Patrón DAO + Repository) |
| Base de datos | MySQL 8.0 |
| Gestión de dependencias | Maven (`pom.xml`) |


COMMIT 4## Solución de problemas frecuentes

* **Error de conexión a MySQL:** Verifica que el servicio de MySQL esté iniciado y que las credenciales en `cl.duoc.tecnofix.conexion.ConexionBD` coincidan con tu usuario y contraseña locales.
* **Error al ejecutar `mvn javafx:run`:** Asegúrate de tener configurada la variable de entorno `JAVA_HOME` apuntando a tu instalación de JDK 21.
* **Excepción `ReglaNegocioException`:** Es un comportamiento esperado cuando se intenta superar el límite de 2 equipos por cliente o ingresar un número de serie duplicado.


COMMIT5 ## Autores

* **Integrante 1:** Desarrollo de arquitectura MVC, modelos POO, capa DAO/Repository y base de datos.
* **Integrante 2:** Documentación técnica, validación de reglas de negocio y control de versiones en GitHub.


