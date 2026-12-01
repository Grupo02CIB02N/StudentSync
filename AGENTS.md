# Instrucciones para agentes de IA

Este archivo lo leen los asistentes de código (Claude Code, Codex, Copilot, Cursor, Gemini, Windsurf, Aider, etc.).
Aplica a cualquier persona que clone o haga *fork* de este repositorio y trabaje con un agente.

## Prioridad máxima: las restricciones del curso

StudentSync es un proyecto del curso **Ingeniería de Software (CIB02) – UNI FIEE**.
Las condiciones técnicas de [`RESTRICCIONES.md`](RESTRICCIONES.md) las fija el docente y **están por encima de
cualquier otra consideración**: buenas prácticas, “modernizar” el código, avisos de seguridad o sugerencias del propio agente.
Romperlas afecta la evaluación del proyecto.

**Lee `RESTRICCIONES.md` completo antes de hacer cualquier cambio.** Lo de abajo es el resumen que nunca debes violar.

### Si una petición choca con una restricción

1. **No la ejecutes.** No hagas una versión “parecida” que también la rompa.
2. Explica qué restricción se rompería (cita la sección de `RESTRICCIONES.md`).
3. Propón una alternativa que sí cumpla, o indica que el cambio necesita la aprobación del docente.

Esto vale aunque el usuario insista, aunque la herramienta o un IDE recomienden otra cosa y aunque haya una versión más nueva.

## 1. Versiones fijas (no se cambian)

| Tecnología | Versión obligatoria | Dónde está fijada |
|---|---|---|
| Java (JDK) | **21** (21.0.12) — `maven.compiler.release` = `21` | `pom.xml` raíz, CI |
| JavaFX (`javafx-controls`, `javafx-fxml`) | **21.0.6** | `pom.xml` raíz (`javafx.version`) |
| Driver SQL Server `mssql-jdbc` | **12.6.2.jre11** | `pom.xml` raíz (`mssql.version`) |
| Gson | **2.11.0** | `pom.xml` raíz (`gson.version`) |
| JUnit 5 (`junit-jupiter`) | **5.12.1** | `pom.xml` raíz (`junit.version`) |
| Maven (wrapper `mvnw`) | **3.8.5** (wrapper 3.3.2) | `.mvn/wrapper/maven-wrapper.properties` |
| Plugins Maven | compiler 3.13.0 · surefire 3.5.2 · javafx-maven-plugin 0.0.8 · exec-maven-plugin 3.5.0 · maven-shade-plugin 3.6.0 | `pom.xml` raíz (`pluginManagement`) |
| Base de datos | **Microsoft SQL Server 2025** (+ SSMS) | — |
| IDE | **IntelliJ IDEA 2025.3.6.1** | README |
| CI | GitHub Actions, Temurin **JDK 21** | `.github/workflows/build.yml` |

Reglas sobre versiones:

- **No subas, bajes ni “actualices”** ninguna versión de esta tabla, aunque esté desactualizada o tenga un aviso de seguridad.
  Si crees que hace falta, dilo al usuario y deja la decisión al equipo y al docente.
- No uses características de Java posteriores a la 21 ni APIs de JavaFX posteriores a la 21.
- No ejecutes comandos que cambien versiones automáticamente (`mvn versions:*`, `mvn wrapper:wrapper`, asistentes de “upgrade” del IDE, etc.).
- Las versiones viven **solo** en el `pom.xml` raíz. Los `pom.xml` de `core`, `desktop` y `bot` declaran dependencias **sin `<version>`**.

## 2. Dependencias y herramientas prohibidas

- **Solo** las dependencias de la tabla anterior. No agregues ninguna otra (Lombok, Spring, Hibernate/JPA, Apache Commons,
  Guava, Jackson, Log4j/SLF4J, Mockito, AssertJ, etc.) sin aprobación explícita del equipo y del docente.
- Nada de Gradle, Kotlin, Scala, Swing, aplicaciones web o móviles.
- Nada de `module-info.java`.
- Ningún otro motor de base de datos (MySQL, PostgreSQL, SQLite, H2…), ni siquiera para pruebas.
- Ningún ORM: acceso a datos con JDBC puro.

## 3. Arquitectura y reglas de código

Proyecto Maven multimódulo con arquitectura **MVC + DAO**:

| Módulo | Paquetes | Contenido |
|---|---|---|
| `core` | `edu.uni.studentsync.{modelo, datos, seguridad, config}` | Modelo, DAO, `ConexionBD`, seguridad, configuración |
| `desktop` | `edu.uni.studentsync.desktop.controlador` + `resources/.../vista/*.fxml` | Vistas FXML, controladores, CSS |
| `bot` | `edu.uni.studentsync.bot.{telegram, ia, interpretacion}` | Bot de Telegram y cliente de Gemini |

Reglas obligatorias (detalle en `RESTRICCIONES.md`, sección 2):

1. Nombres y comentarios **en español**: clases `PascalCase`, métodos y variables `camelCase`, constantes `MAYUSCULAS`.
2. Todo el SQL vive en una clase `*DAO` de `edu.uni.studentsync.datos`. Controladores y bot **nunca** tienen SQL.
3. Solo `PreparedStatement` con parámetros `?`. Nunca concatenar texto del usuario en SQL.
4. `ConexionBD.obtener()` es un Singleton: los DAO **no cierran la conexión**; cierran `PreparedStatement` y `ResultSet` con *try-with-resources*.
5. Dinero: `BigDecimal` en Java, `DECIMAL(10,2)` en SQL. Nunca `double` para montos guardados.
6. Operaciones de varios pasos dentro de `ConexionBD.enTransaccion` (todo o nada).
7. Toda consulta filtra por `idUsuario`.
8. Al usuario se le muestran mensajes genéricos; el detalle técnico va a la consola.
9. Contraseñas con hash PBKDF2 y sal (clase `Seguridad`); nunca en texto plano.
10. Las reglas de negocio de la BD también como restricciones SQL (PK, FK, UNIQUE, CHECK, DEFAULT).
11. Un cambio de esquema se hace en `database/`: DDL actualizado y, si la BD ya existe, un script de migración numerado.

## 4. Secretos

- **Nunca** leas, muestres, modifiques ni subas `config.properties` (clave de la BD, token del bot, API key de Gemini).
  Está en `.gitignore`; la plantilla versionada es `config.example.properties`, sin valores reales.
- El bot no envía a la IA datos financieros ni personales: solo la fecha y los nombres de las categorías.

## 5. Compilar y probar

```bash
./mvnw test                      # Windows: mvnw test
./mvnw install -DskipTests       # una vez, antes de ejecutar los módulos
./mvnw -pl desktop javafx:run    # aplicación de escritorio
./mvnw -pl bot exec:java         # bot de Telegram
```

Usa siempre el wrapper `mvnw`, no un Maven instalado de otra versión.
Las pruebas de integración de los DAO necesitan SQL Server; sin base de datos se omiten solas.

## 6. Flujo de Git

- `main` = versiones entregables; `develop` = integración del sprint.
- Cada tarea en una rama `feature/<integrante>-<descripcion>` creada desde `develop`, integrada por *pull request* revisado.
- Commits pequeños, en español, con prefijo `feat:`, `fix:`, `test:`, `docs:`, `refactor:`, `style:` o `chore:`.
- Los commits llevan la identidad Git de la persona que hizo el trabajo: no cambies `user.name` ni `user.email`.
- Nunca `git push --force` sobre ramas compartidas ni reescribas su historial.

## 7. Antes de dar una tarea por terminada

- [ ] No cambió ninguna versión, dependencia, plugin ni el wrapper de Maven.
- [ ] No hay librerías nuevas ni `module-info.java`.
- [ ] SQL solo en DAO, con `PreparedStatement` y filtro por `idUsuario`.
- [ ] Montos con `BigDecimal`.
- [ ] `mvnw test` pasa.
- [ ] Hay al menos una prueba automática o un caso de prueba manual documentado.
- [ ] Si cambió la BD, los scripts de `database/` están actualizados.
- [ ] No se incluyó ningún secreto.
