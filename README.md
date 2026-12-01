# StudentSync

Aplicación de escritorio para que un estudiante universitario gestione sus **actividades, horarios y dinero** en un solo lugar,
con un **bot de Telegram** que registra datos a partir de texto, fotos y notas de voz.

Proyecto grupal del curso **Ingeniería de Software (CIB02) – UNI FIEE** · Grupo 02.

> Las condiciones técnicas del curso (versiones, programas y arquitectura) están en [`RESTRICCIONES.md`](RESTRICCIONES.md) y no deben alterarse.

## Funcionalidades

**Aplicación de escritorio (JavaFX)**
- Cuenta de usuario con contraseña protegida (PBKDF2 con sal).
- **Resumen**: balance del mes, gráfico de gasto por categoría, actividades de los próximos 7 días, tareas vencidas y presupuestos excedidos.
- **Horarios**: vista semanal y mensual; clases, exámenes y eventos con repetición semanal, recordatorio y color propio (o automático por curso). Un solo clic sobre una actividad para editarla o eliminarla (o a su serie completa).
- **Tareas** con fecha límite y check de completada.
- **Finanzas**: ingresos y gastos del mes, gastos fijos, deudas con registro de pagos y presupuestos por categoría.
- Tema claro y oscuro.

**Bot de Telegram**
- Registra gastos, ingresos, tareas, clases, exámenes y eventos desde texto, **fotos** (por ejemplo, el horario o un cronograma) y **notas de voz**.
- Siempre muestra lo que entendió y solo registra tras la confirmación del usuario; admite correcciones ("corrige: hora 10:00").
- Consultas instantáneas: `/hoy`, `/manana`, `/tareas`, `/saldo`. Menú completo con `/menu`.
- Recordatorios automáticos de las actividades.
- Ahorro de tokens: un parser local resuelve los mensajes simples sin IA; la IA (Google Gemini) solo se usa para lo complejo, con caché de archivos y cuota diaria.

## Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Java · JDK 21 |
| Interfaz | JavaFX 21 + FXML |
| Arquitectura | MVC + DAO, proyecto Maven multimódulo |
| Base de datos | SQL Server 2025 · JDBC (`mssql-jdbc`) con `PreparedStatement` |
| Bot | API de Telegram Bot (long polling) · API de Google Gemini · Gson |
| Pruebas | JUnit 5 · integración continua con GitHub Actions |
| IDE | IntelliJ IDEA 2025.3.6.1 |

## Estructura

```
StudentSync/
├── core/        edu.uni.studentsync.{modelo, datos, seguridad, config}   ← compartido por la app y el bot
├── desktop/     edu.uni.studentsync.desktop.{controlador} + resources/.../vista/*.fxml
├── bot/         edu.uni.studentsync.bot.{telegram, ia, interpretacion}
├── database/    scripts T-SQL
├── db-backup/   E1 · backup StudentSync.bak de la base de datos
├── docs/        E3 · documento de sustentación (.docx y .pdf)
│   └── diagramas/   E4 · StudentSync.vpp (Visual Paradigm) y exportados/*.png
├── config.example.properties   ← plantilla de configuración
├── RESTRICCIONES.md            ← condiciones técnicas del curso
└── CHANGELOG.md                ← historial de cambios por sprint
```

| Módulo | Contenido |
|---|---|
| `core` | Modelo de dominio (herencia: `Actividad` → `Clase` / `Examen` / `Evento`; `Movimiento` → `Ingreso` / `Gasto`), DAO con JDBC, `ConexionBD` (Singleton, transacciones), seguridad y configuración |
| `desktop` | Vistas FXML, controladores y hojas de estilo (claro y oscuro) |
| `bot` | Conversación con Telegram, parser local, cliente de Gemini, registro de lo confirmado y recordatorios |

| Script | Uso |
|---|---|
| `database/01_ddl.sql` | Crea la base de datos `StudentSync` con sus 11 tablas y restricciones |
| `database/02_datos.sql` | Datos de prueba |
| `database/03_consultas.sql` | Consultas de ejemplo (JOIN, GROUP BY, métricas del bot) |
| `database/04_datos_carga.sql` | Datos de carga (1 000 movimientos, 500 actividades) para medir el rendimiento |
| `database/05_color_actividad.sql` | Migración: agrega `Actividad.color` a una base creada antes del Sprint 4 |

## Puesta en marcha

**Requisitos:** JDK 21, IntelliJ IDEA 2025.3.6.1, SQL Server 2025 + SSMS y Git. Maven viene incluido (`mvnw`).

1. **Clonar**
   ```bash
   git clone https://github.com/Grupo02CIB02N/StudentSync.git
   ```
2. **Base de datos:** en SSMS ejecute `database/01_ddl.sql`, `database/02_datos.sql` y `database/03_consultas.sql` (este último cierra las deudas ya pagadas). O restaure directamente `db-backup/StudentSync.bak`.
   Si su base es anterior al Sprint 4, ejecute además `database/05_color_actividad.sql` (se puede ejecutar más de una vez).
3. **Configuración:** copie `config.example.properties` como `config.properties` y complete la clave de la base de datos,
   el token del bot (creado con @BotFather) y la API key de Gemini (Google AI Studio).
   `config.properties` está en `.gitignore`: **nunca** lo suba.
4. **Aplicación:** en IntelliJ ejecute `edu.uni.studentsync.desktop.Launcher`.
   Usuario de prueba: `demo` · contraseña `demo2026`.
5. **Bot:** ejecute `edu.uni.studentsync.bot.BotMain`. En la app, *Cuenta → Vincular Telegram* genera el código para enviar al bot con `/vincular CODIGO`.

Desde la consola:
```bash
mvnw install -DskipTests      # una vez: compila e instala el módulo core
mvnw -pl desktop javafx:run   # aplicación de escritorio
mvnw -pl bot exec:java        # bot de Telegram
```

### Configuración (`config.properties`)

| Clave | Descripción |
|---|---|
| `db.url`, `db.usuario`, `db.clave` | Conexión a SQL Server |
| `telegram.token` | Token del bot |
| `bot.maxLadoFotoPx`, `bot.maxSegundosVoz`, `bot.cuotaDiariaIA` | Límites de fotos, notas de voz y consultas diarias a la IA |
| `gemini.apiKey` | API key de Gemini |
| `gemini.modelo`, `gemini.modeloArchivos` | Modelo para texto y para fotos o audios |
| `gemini.maxTokensSalida`, `gemini.maxTokensSalidaArchivos`, `gemini.thinkingBudget`, `gemini.mediaResolution` | Control del consumo de tokens |

## Ejecutable (.jar)

El empaquetado sigue la Guía de laboratorio 11 (`maven-shade-plugin`): cada `.jar` incluye todas sus dependencias.
```bash
mvnw clean package -DskipTests
```
| Archivo generado | Contenido |
|---|---|
| `desktop/target/StudentSync.jar` | Aplicación de escritorio (JavaFX) |
| `bot/target/StudentSyncBot.jar` | Bot de Telegram |

**Instalación en otro equipo (Windows):** JDK 21 instalado, base de datos restaurada desde `db-backup/StudentSync.bak`
y una carpeta con el `.jar` y su `config.properties` al lado:
```bash
java -jar StudentSync.jar
java -jar StudentSyncBot.jar
```
El `config.properties` también puede estar en otra ruta indicándola en la variable de entorno `STUDENTSYNC_CONFIG`.

## Pruebas

```bash
mvnw test
```

129 pruebas automáticas (JUnit 5): unitarias del modelo, del bot y de la interfaz, e integración de los DAO.
Las de integración necesitan SQL Server con los scripts ejecutados; sin base de datos (por ejemplo, en la integración continua) se omiten solas.
Cada prueba de BD se ejecuta dentro de una transacción que se deshace al terminar, así que no deja datos.

## Backup de la base de datos

El backup completo está en la carpeta [`db-backup/`](db-backup/), archivo **`StudentSync.bak`** (SQL Server 2025, base `StudentSync`).
Si el archivo supera el límite de GitHub, en su lugar habrá un `db-backup/RUTA.txt` con el enlace de descarga.

**Generarlo** (SSMS: clic derecho en `StudentSync` → *Tasks → Back Up… → Full*), o con T-SQL:
```sql
BACKUP DATABASE StudentSync TO DISK = 'C:\ruta\StudentSync\db-backup\StudentSync.bak'
WITH FORMAT, INIT, NAME = 'StudentSync - Backup completo';
```

**Restaurarlo** (SSMS: *Databases → Restore Database… → Device* → `StudentSync.bak` → *Files* → *Relocate all files to folder*), o con T-SQL ajustando las rutas:
```sql
RESTORE FILELISTONLY FROM DISK = 'C:\ruta\StudentSync.bak';   -- muestra los nombres lógicos
RESTORE DATABASE StudentSync FROM DISK = 'C:\ruta\StudentSync.bak'
WITH MOVE 'StudentSync'     TO 'C:\SQLData\StudentSync.mdf',
     MOVE 'StudentSync_log' TO 'C:\SQLData\StudentSync_log.ldf',
     REPLACE;
```
El backup se restaura en SQL Server 2025 o superior. Las credenciales incluidas son solo de prueba.

## Versión de IntelliJ IDEA

Desarrollado con **IntelliJ IDEA 2025.3.6.1** y **JDK 21.0.12**.

## Equipo

| ID | Integrante | Rol Scrum | Parte del sistema |
|---|---|---|---|
| I1 | Kevin Huaripata (coordinador) | Product Owner | Núcleo, integración y repositorio |
| I2 | Sebastian Patilla | Scrum Master | Bot de Telegram |
| I3 | Luis Inocente | Desarrollador | Base de datos y DAO |
| I4 | Adrian Mayta | Desarrollador | JavaFX: Login, Registro y Horarios |
| I5 | Juan Lara | Desarrollador | JavaFX: Finanzas y Resumen, IA (Gemini) |

## Documentación

| Documento | Contenido |
|---|---|
| [`docs/`](docs/) | Documento de sustentación (E3) y diagramas UML en Visual Paradigm con sus exportaciones (E4) |
| [`RESTRICCIONES.md`](RESTRICCIONES.md) | Condiciones técnicas del curso y reglas del código |
| [`CHANGELOG.md`](CHANGELOG.md) | Cambios por sprint |
