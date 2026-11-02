# StudentSync

Gestor de actividades, horarios y dinero para estudiantes, con un asistente de Telegram que entiende texto, fotos y notas de voz.
Proyecto grupal del curso **Ingeniería de Software (CIB02) – UNI FIEE**.

📘 **Documento base del proyecto:** [`docs/PROYECTO.md`](docs/PROYECTO.md) (visión, tecnologías, conceptos, arquitectura, roles y ruta de sprints).

## Estructura
| Módulo | Contenido |
|---|---|
| `core` | Modelo (POO con herencia), DAO con JDBC/PreparedStatement, `ConexionBD` (Singleton), `Seguridad` (PBKDF2) |
| `desktop` | App JavaFX + FXML (MVC): Login, Principal, Resumen, Horarios, Finanzas |
| `bot` | Bot de Telegram (long polling) + cliente de Gemini optimizado en tokens |
| `database` | Scripts T-SQL: `01_ddl.sql` (esquema), `02_datos.sql` (datos de prueba), `03_consultas.sql`, `04_datos_carga.sql` (carga para medir el RNF-02), `05_color_actividad.sql` (migración) |

## Puesta en marcha
1. **BD:** en SSMS ejecute `database/01_ddl.sql` y luego `database/02_datos.sql`.
   Si su BD es **anterior al Sprint 4**, ejecute además `database/05_color_actividad.sql` (agrega `Actividad.color`; se puede ejecutar más de una vez).
2. **Configuración:** copie `config.example.properties` como `config.properties` y complete sus valores (clave de la BD, token del bot y API key de Gemini). `config.properties` está en `.gitignore`: **nunca** lo suba.
3. **App de escritorio:** en IntelliJ ejecute `edu.uni.studentsync.desktop.Launcher`.
   En consola: `mvnw install -DskipTests` (una vez) y luego `mvnw -pl desktop javafx:run`.
   Las credenciales de prueba están en `02_datos.sql`.
4. **Bot:** ejecute `edu.uni.studentsync.bot.BotMain`, o en consola `mvnw -pl bot exec:java` (después del `install`).
5. **Pruebas:** `mvnw test`.

Requisitos: JDK 21.0.12, IntelliJ IDEA, SQL Server 2025 + SSMS, Git. Maven viene incluido (`mvnw`). Guía completa: [`docs/INSTALACION.md`](docs/INSTALACION.md).

## Versión de IntelliJ IDEA
Desarrollado con **IntelliJ IDEA 2025.3.6.1** y **JDK 21.0.12**.

## Backup de la base de datos
El backup completo de SQL Server está en la carpeta [`db-backup/`](db-backup/): archivo **`StudentSync.bak`**. Si el archivo supera el límite de GitHub, `db-backup/README.md` tiene el enlace de descarga. Instrucciones de restauración en ese mismo archivo.

## Equipo y reparto del trabajo
Cada integrante tiene su ficha con tareas y archivos propios en [`docs/equipo/`](docs/equipo/README.md). Si usas un agente de IA (Claude Code, Codex, Copilot, Cursor, Gemini…), ábrelo en esta carpeta: [`AGENTS.md`](AGENTS.md) le da todo el contexto y las reglas del proyecto.

## Entrega final
Plan de la entrega de la Semana 15 y reparto entre los integrantes: [`docs/ENTREGA_S15.md`](docs/ENTREGA_S15.md).
