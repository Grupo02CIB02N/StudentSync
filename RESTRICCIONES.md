# Restricciones del proyecto

Condiciones técnicas fijadas por el docente del curso **Ingeniería de Software (CIB02) – UNI FIEE**.
Son obligatorias: **no se cambian versiones, programas ni arquitectura** sin la aprobación del docente,
porque incumplirlas afecta la evaluación. Toda contribución al repositorio debe respetarlas.
Si trabajas con un asistente de IA, este documento tiene prioridad sobre sus sugerencias (ver [`AGENTS.md`](AGENTS.md)).

## 1. Tecnologías y versiones

| Aspecto | Obligatorio | No permitido |
|---|---|---|
| Lenguaje | **Java**, **JDK 21** (21.0.12) | Kotlin, Scala u otro JDK |
| Tipo de aplicación | **Escritorio** con **JavaFX 21** y vistas **FXML** | Web, Spring, Swing, aplicaciones móviles |
| Arquitectura | **MVC + DAO**: paquetes `modelo`, `vista` (FXML), `controlador` y `datos` | Lógica de base de datos en los controladores |
| Base de datos | **Microsoft SQL Server 2025** + **SSMS** | Otros motores (MySQL, PostgreSQL, SQLite…) |
| Acceso a datos | **JDBC** con el driver oficial `mssql-jdbc` y **`PreparedStatement`** | ORM (Hibernate, JPA), concatenar texto del usuario en SQL |
| Construcción | **Maven** con el wrapper incluido (`mvnw`), proyecto multimódulo `core`, `desktop`, `bot` | Gradle, `module-info.java` |
| IDE | **IntelliJ IDEA 2025.3.6.1** | — |
| Control de versiones | **Git** + repositorio **público** en GitHub | — |

### Dependencias permitidas
Solo las declaradas en el `pom.xml` raíz, con sus versiones centralizadas allí:

| Dependencia | Versión | Uso |
|---|---|---|
| JavaFX (`javafx-controls`, `javafx-fxml`) | 21.0.6 | Interfaz de escritorio |
| `mssql-jdbc` | 12.6.2.jre11 | Conexión a SQL Server |
| Gson | 2.11.0 | JSON del bot (Telegram y Gemini) |
| JUnit 5 (`junit-jupiter`) | 5.12.1 | Pruebas |

Plugin de empaquetado: `maven-shade-plugin` **3.6.0** (el de la Guía de laboratorio 11), para generar el `.jar` ejecutable.

Agregar otra librería (Lombok, Spring, Apache Commons, etc.) requiere la aprobación del equipo y del docente.
Los módulos declaran sus dependencias **sin versión**: la versión se cambia en un solo lugar, el `pom.xml` raíz.

## 2. Reglas de código

1. Nombres y comentarios **en español**: clases en `PascalCase`, métodos y variables en `camelCase`, constantes en `MAYUSCULAS`.
2. Todo el SQL vive en una clase `*DAO` del paquete `edu.uni.studentsync.datos`. Controladores y bot llaman al DAO.
3. Solo `PreparedStatement` con parámetros `?`.
4. `ConexionBD.obtener()` devuelve una conexión compartida (Singleton): los DAO no la cierran; solo cierran `PreparedStatement` y `ResultSet` con *try-with-resources*.
5. Dinero: `BigDecimal` en Java y `DECIMAL(10,2)` en SQL. Nunca `double` para montos guardados.
6. Operaciones de varios pasos en **transacción** (`ConexionBD.enTransaccion`): todo o nada.
7. Cada consulta filtra por `idUsuario`: un usuario nunca ve datos de otro.
8. Al usuario se le muestran **mensajes genéricos**; el detalle técnico del error va a la consola.
9. Las contraseñas se guardan con hash **PBKDF2** y sal; nunca en texto plano.
10. Las reglas de negocio de la BD se expresan también como restricciones (PK, FK, UNIQUE, CHECK, DEFAULT).
11. Un cambio de esquema se hace en `database/` (DDL actualizado y, si la BD ya existe, un script de migración).

## 3. Seguridad de la configuración

- La configuración real (`config.properties`: clave de la BD, token del bot, API key de Gemini) **nunca se sube** al repositorio; está en `.gitignore`.
- La plantilla versionada es `config.example.properties`, sin valores reales.
- El bot no envía a la IA datos financieros ni personales: solo la fecha y los nombres de las categorías.

## 4. Flujo de trabajo con Git

- `main` contiene versiones entregables; `develop` integra el trabajo del sprint.
- Cada tarea se hace en una rama `feature/<integrante>-<descripcion>` creada desde `develop` y se integra por *pull request* revisado por otro integrante.
- Commits pequeños, en español, con prefijo: `feat:`, `fix:`, `test:`, `docs:`, `refactor:`, `style:`, `chore:`.
- Cada commit lleva la identidad Git de quien hizo el trabajo: la evaluación revisa el historial real.
- No se reescribe el historial de ramas compartidas (`push --force`).

## 5. Definición de terminado

Una tarea está terminada cuando:
1. cumple sus criterios de aceptación;
2. `mvnw test` pasa sin errores (y la integración continua de GitHub está en verde);
3. tiene al menos una prueba automática o un caso de prueba manual documentado;
4. respeta este documento y no incluye secretos;
5. si cambió la base de datos, los scripts de `database/` están actualizados.

## 6. Entregables obligatorios

Si falta cualquiera de ellos, el proyecto no se evalúa:

| # | Entregable | Ubicación |
|---|---|---|
| E1 | Backup `.bak` nativo de SQL Server, restaurable sin errores | `db-backup/` |
| E2 | Repositorio público con historial real y README con las secciones *Backup de la base de datos* y *Versión de IntelliJ IDEA* | GitHub |
| E3 | Documento de sustentación (`.docx` y `.pdf`) con el índice de la plantilla | Aula virtual + copia en `docs/` |
| E4 | Diagramas UML en Visual Paradigm (`.vpp`) y su exportación en imagen | `docs/diagramas/` |
