# AGENTS.md — Instrucciones para agentes de IA (Claude Code, Codex, Copilot, Cursor, Gemini…)

Este archivo le da a cualquier agente de IA el contexto necesario para trabajar en **StudentSync** sin romper las reglas del curso ni pisar el trabajo de otro integrante. **Léelo completo antes de tocar código.**

## 0. Primer paso obligatorio: ¿con qué integrante trabajas?

El equipo tiene 5 integrantes y **cada uno es dueño de una parte del código**. Antes de cualquier cambio:
1. Pregunta al usuario qué integrante es (**I1, I2, I3, I4 o I5**), si no lo dijo.
2. Lee su ficha: [`docs/equipo/I1.md`](docs/equipo/I1.md) … [`docs/equipo/I5.md`](docs/equipo/I5.md).
3. Lee los contratos entre módulos: [`docs/equipo/CONTRATOS.md`](docs/equipo/CONTRATOS.md).
4. Trabaja **solo** en los archivos que la ficha marca como suyos. Si una tarea necesita cambiar un archivo de otro integrante, **detente y díselo al usuario**: se coordina con un Issue o con el dueño, no se edita directamente.

Contexto ampliado (léelo cuando haga falta): [`docs/PROYECTO.md`](docs/PROYECTO.md) (visión, arquitectura, requisitos, sprints) · [`docs/ENTREGA_S15.md`](docs/ENTREGA_S15.md) (qué evalúa el docente) · [`docs/INSTALACION.md`](docs/INSTALACION.md) (entorno).

## 1. Qué es StudentSync

Aplicación de **escritorio** (JavaFX) para que un estudiante universitario gestione **actividades, horarios y dinero** en un solo lugar. Tiene además un **bot de Telegram** como canal de entrada complementario: interpreta texto, fotos y voz (con la API de Gemini), muestra lo que entendió y registra solo tras la confirmación del usuario. Es el proyecto grupal del curso **Ingeniería de Software (CIB02), UNI-FIEE**.

## 2. Reglas NO negociables (las impone el docente; incumplirlas baja la nota)

| Aspecto | Obligatorio | Prohibido |
|---|---|---|
| Lenguaje | Java, **JDK 21** (21.0.12) | Kotlin, otro JDK |
| Tipo de app | **Escritorio** con **JavaFX 21 + FXML** | Web, Spring, Swing, móvil |
| Arquitectura | **MVC + DAO**: paquetes `modelo`, `vista` (FXML), `controlador`, `datos` | Lógica de BD en controladores |
| Base de datos | **SQL Server** vía **JDBC (`mssql-jdbc`) + `PreparedStatement`** | ORM (Hibernate/JPA), concatenar SQL |
| Build | **Maven** (`mvnw`), multimódulo `core`, `desktop`, `bot` | Gradle, `module-info.java` |
| IDE | IntelliJ IDEA 2025.3.6.1 | — |
| Dependencias | Solo las del `pom.xml` padre (JavaFX, mssql-jdbc, Gson, JUnit 5) | Agregar librerías sin aprobación del equipo (Lombok, Spring, etc.) |

## 3. Estructura y responsabilidades

```
core/     edu.uni.studentsync.{modelo, datos, seguridad, config}   ← compartido por app y bot
desktop/  edu.uni.studentsync.desktop.{controlador} + resources/edu/uni/studentsync/desktop/vista/*.fxml
bot/      edu.uni.studentsync.bot.{telegram, ia, interpretacion}
database/ 01_ddl.sql · 02_datos.sql · 03_consultas.sql
db-backup/  backup .bak de la entrega final
docs/     documentación; docs/equipo/ = fichas por integrante, contratos y notas
```

- `desktop` y `bot` **dependen** de `core`; `core` no depende de nadie.
- Para ejecutar: `edu.uni.studentsync.desktop.Launcher` (app) y `edu.uni.studentsync.bot.BotMain` (bot).
- Configuración (BD, token del bot, API key): `config.properties` en la raíz. **Nunca** se versiona: la plantilla es `config.example.properties`.

## 4. Convenciones de código (guía de estilo del equipo)

1. Nombres y comentarios **en español**: clases `PascalCase`, métodos y variables `camelCase`, constantes `MAYUSCULAS`.
2. **Todo SQL vive en una clase `*DAO`** del paquete `edu.uni.studentsync.datos`. Los controladores y el bot llaman al DAO.
3. Solo `PreparedStatement` con `?`. **Nunca** se concatena texto del usuario en SQL.
4. `ConexionBD.obtener()` devuelve una **conexión compartida (Singleton)**: **no la cierres** en el DAO. Cierra solo `PreparedStatement` y `ResultSet` con *try-with-resources* (ver `MovimientoDAO` como ejemplo de referencia).
5. Dinero: `BigDecimal` en Java y `DECIMAL(10,2)` en SQL. **Nunca** `double` para montos guardados.
6. Errores: al usuario, **mensaje genérico** ("No se pudo conectar…"); el detalle va a la consola (`ex.printStackTrace()`).
7. Valida las entradas en el controlador o el modelo **antes** de llamar al DAO. El modelo ya valida reglas básicas (fin > inicio, monto > 0).
8. Cada consulta filtra por `idUsuario`: un usuario nunca ve datos de otro.
9. Métodos públicos de `core` con **Javadoc breve**. Métodos de 40 líneas como máximo.
10. Operaciones de varios pasos (por ejemplo, confirmar varios ítems o pagar un gasto fijo) usan **transacción**: `con.setAutoCommit(false)` → `commit()` / `rollback()` en `catch` → `setAutoCommit(true)` en `finally`.
11. Las vistas se cargan con `FXMLLoader` desde `MainApp.RUTA_VISTAS`; la vista central se cambia con `PrincipalController.mostrar(...)`.
12. Si cambia la BD, la modificación va en `database/` y la hace **I3** (dueño del esquema).

### Bot: reglas de ahorro de tokens (no romperlas)
- Primero el `ParserLocal` (0 tokens); la IA solo si el parser no entiende.
- La confirmación sí/no se resuelve localmente: **nunca** va a la IA.
- **Sin historial**: cada llamada a Gemini es independiente.
- Prompt de sistema corto (`PromptsIA.SISTEMA`) y salida JSON con `responseSchema` y nombres de campo cortos.
- No enviar a la IA datos financieros ni personales del usuario: solo la fecha y los nombres de las categorías.

## 5. Comandos

```bash
./mvnw test                         # compila y ejecuta las pruebas (Windows: mvnw.cmd test)
./mvnw install -DskipTests          # instala core para poder ejecutar módulos por separado
./mvnw -pl desktop javafx:run       # ejecuta la app (después del install)
./mvnw -pl bot exec:java            # ejecuta el bot (después del install)
```
Las pruebas unitarias **no necesitan BD**. Las de DAO (integración) requieren SQL Server con los scripts de `database/` ejecutados.

## 6. Flujo de Git (la evaluación revisa el historial de commits)

- **Nunca** hagas commit en `main`. Trabaja en `feature/<Ix>-<descripcion-corta>` (por ejemplo `feature/I3-actividad-dao`) creada desde `develop`.
- Commits pequeños, **en español**, con prefijo: `feat:`, `fix:`, `test:`, `docs:`, `refactor:`. Ejemplo: `feat: CRUD de actividades en ActividadDAO (HU-03)`.
- Los commits deben quedar con la identidad Git **del integrante** (su `user.name` y `user.email`), no de otra persona.
- **Nunca** hagas commit de `config.properties`, `target/`, tokens ni API keys. Antes de cada commit revisa `git status`.
- Se integra a `develop` por *pull request* (llenar la plantilla) con revisión de otro integrante. No hagas *push --force* en ramas compartidas.
- No hagas push ni abras PR sin que el usuario lo pida.

## 7. Definición de Terminado (antes de dar una tarea por hecha)

1. Cumple los criterios de aceptación de la ficha del integrante.
2. `./mvnw test` pasa sin errores.
3. Tiene al menos una prueba nueva (unitaria o de integración) o un caso de prueba manual documentado.
4. Respeta las secciones 2 y 4 de este archivo y no contiene secretos.
5. Si cambió la BD, el script de `database/` está actualizado.
6. **Registro para la documentación final**: agrega una entrada en `docs/equipo/notas/<Ix>.md` (decisión técnica, fragmento de código relevante, caso de prueba con resultado). Esto alimenta las secciones 8.4 y 8.5 del documento de sustentación.

## 8. Lo que un agente NO debe hacer

- Cambiar versiones, tecnologías o la arquitectura de la sección 2.
- Editar archivos de otro integrante o "arreglar de paso" código ajeno: repórtalo al usuario.
- Borrar o reescribir pruebas para que "pasen".
- Inventar métodos de DAO que no estén en `CONTRATOS.md`: si falta uno, propónlo al usuario para coordinarlo con su dueño.
- Mostrar al usuario final trazas de excepciones o mensajes técnicos.
