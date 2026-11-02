# StudentSync — Guía de instalación del entorno

> Versiones tomadas de la **Práctica 03A**, las **Guías 1, 3, 4 y 5** y el respaldo `CB02N.bak` del docente.
> Los 5 integrantes deben usar **exactamente las mismas versiones**. Tiempo estimado: 2 a 3 horas.

## 0. Resumen de versiones

| # | Herramienta | Versión exigida | Fuente |
|---|---|---|---|
| 1 | JetBrains Toolbox App | Última | Práctica 03A |
| 2 | IntelliJ IDEA | **2025.3.6.1** (instalada con Toolbox) | Práctica 03A, Guía 3 |
| 3 | JDK | **21.0.12** (Java 21 LTS) | Práctica 03A, Guía 3 |
| 4 | Gluon Scene Builder | Última de gluonhq.com (compatible con JavaFX 21) | Práctica 03A |
| 5 | Git | **2.4x o superior** | Guía 3 |
| 6 | SQL Server | **2025, Developer Edition** | Guía 1 + respaldo `CB02N.bak` (creado en SQL Server 2025) |
| 7 | SQL Server Management Studio (SSMS) | **20.x o superior**; para SQL Server 2025 use la versión más reciente | Guía 1 |
| 8 | Visual Paradigm | La indicada en las Prácticas 9 y 10 (si no hay indicación: **Community Edition**, gratuita) | Especificaciones de la Semana 15 (entregable `.vpp`) |
| 9 | Microsoft Word / Word Online | Cuenta institucional (Office 365) | Especificaciones de la Semana 15 (`.docx` + `.pdf`) |
| — | JavaFX | **21** (`21.0.6` en el `pom.xml`, no se instala aparte) | Guía 4, demo del docente |
| — | Controlador JDBC | `mssql-jdbc 12.6.2.jre11` (en el `pom.xml`, no se instala aparte) | Guía 5 |
| — | Maven | Incluido en IntelliJ + `mvnw` del proyecto (no se instala aparte) | Guía 4 |

**Cuentas necesarias:** GitHub (con el correo de la universidad), JetBrains Student Pack, Telegram y Google (para la API key de Gemini).

---

## 1. Antes de empezar
- [ ] Windows 10/11 de 64 bits, al menos 8 GB de RAM y unos 15 GB libres en disco.
- [ ] Permisos de administrador en la PC.
- [ ] Desinstalar cualquier otra versión de IntelliJ IDEA (Community o Ultimate) para evitar conflictos (Práctica 03A, paso 1).
- [ ] Tener a mano el **correo institucional UNI**.

## 2. JetBrains Toolbox e IntelliJ IDEA 2025.3.6.1
1. [ ] Descargar e instalar **JetBrains Toolbox App** desde https://www.jetbrains.com/toolbox-app/ con las opciones por defecto.
2. [ ] Abrir Toolbox y configurar idioma y región.
3. [ ] En Toolbox, buscar **IntelliJ IDEA**, abrir el menú de versiones (⋮ → *Other versions*), elegir **2025.3.6.1** e instalar.
4. [ ] En Toolbox, desactivar la actualización automática de IntelliJ para que la versión no cambie a mitad del ciclo.

## 3. Licencia de estudiante de JetBrains
5. [ ] Solicitar el Student Pack con el correo institucional en https://www.jetbrains.com/es-es/academy/student-pack/ (registrar el correo personal como cuenta secundaria si lo pide).
6. [ ] Confirmar el correo y vincular la licencia educativa a la cuenta de JetBrains.
7. [ ] Abrir IntelliJ IDEA → *Activate* → iniciar sesión con esa cuenta.

## 4. JDK 21.0.12
8. [ ] En IntelliJ: *File → Project Structure → SDKs → + → Download JDK*.
   - Versión: **21**. Proveedor: *Eclipse Temurin* (u *Oracle OpenJDK*), eligiendo la **21.0.12**.
   - Ubicación por defecto: `C:\Users\<usuario>\.jdks\temurin-21.0.12`.
9. [ ] **Variables de entorno**, necesarias para usar `mvnw` desde la terminal: buscar "Editar las variables de entorno del sistema" en Windows.
   - Nueva variable de usuario `JAVA_HOME` = ruta del paso 8.
   - Agregar `%JAVA_HOME%\bin` al `Path`.
10. [ ] Verificar en una terminal **nueva**:
   ```
   java -version
   ```
   Debe decir `21.0.12`.

## 5. Gluon Scene Builder
11. [ ] Descargar el instalador para Windows desde https://gluonhq.com/products/scene-builder/ e instalarlo con las opciones por defecto.
12. [ ] En IntelliJ: *Settings → Languages & Frameworks → JavaFX* y poner la ruta de `SceneBuilder.exe` (por defecto en `C:\Users\<usuario>\AppData\Local\SceneBuilder\SceneBuilder.exe`).

## 6. Git 2.4x o superior
13. [ ] Descargar e instalar desde https://git-scm.com/install/ dejando todas las opciones por defecto.
14. [ ] Configurar la identidad (con el mismo correo de GitHub):
   ```
   git config --global user.name "Nombre Apellido"
   git config --global user.email "correo@uni.pe"
   git config --global init.defaultBranch main
   ```
15. [ ] Verificar con `git --version` (2.4x o superior).

## 7. Cuenta de GitHub y token
16. [ ] Crear una cuenta en https://github.com/ con el correo institucional (da acceso al GitHub Student Developer Pack).
17. [ ] *Settings → Developer settings → Personal access tokens* → crear un token con la expiración más larga disponible y el alcance `repo`.
18. [ ] Guardarlo en un gestor de contraseñas: GitHub lo muestra **una sola vez** y **nunca** se sube al repositorio.
19. [ ] Enviar el usuario de GitHub a Kevin para que lo invite como colaborador del repositorio.

## 8. SQL Server 2025 Developer Edition
20. [ ] Descargar el instalador gratuito desde https://www.microsoft.com/sql-server/sql-server-downloads → *Developer*.
    ⚠️ Si el instalador dice **"Evaluation Edition"**, es la versión de prueba de 180 días: no es la que pide la guía. Se corrige en el paso 21.
21. [ ] Elegir **Custom** (personalizada) para controlar las opciones:
    - **Edición** (pantalla *Edition / Product Key*): elegir en la lista una edición gratuita **Developer**, de preferencia **Enterprise Developer**. **No** dejar *Evaluation* ni elegir *Express*.
    - **Características:** *Database Engine Services*.
    - **Instancia:** *Default instance* (`MSSQLSERVER`), lo más simple para la conexión JDBC.
      El docente usa una instancia con nombre (`DBSQLSERVER`); si alguien prefiere esa, ver el paso 28.
    - **Configuración del motor:** **Modo mixto** (autenticación de Windows + SQL Server), definir la contraseña de `sa` y agregar el usuario actual como administrador.
22. [ ] **Habilitar TCP/IP**, que viene desactivado en la edición Developer y sin el cual JDBC no conecta:
    - Abrir *SQL Server 2025 Configuration Manager* → *Configuración de red de SQL Server* → *Protocolos de MSSQLSERVER* → **TCP/IP → Habilitar**.
    - En TCP/IP → *Direcciones* → *IPAll*: dejar *Puertos TCP dinámicos* vacío y poner **Puerto TCP = 1433**.
    - *Servicios de SQL Server* → reiniciar **SQL Server (MSSQLSERVER)**.

## 9. SSMS
23. [ ] Descargar la versión más reciente de **SQL Server Management Studio** desde https://learn.microsoft.com/sql/ssms/install/install (debe ser 20.x o superior).
24. [ ] Conectarse a `localhost` con *Autenticación de SQL Server*, usuario `sa` y la contraseña del paso 21. Marcar *Trust server certificate*.
25. [ ] (Opcional, como práctica) Restaurar `CB02N.bak`: clic derecho en *Databases → Restore Database → Device* → elegir el archivo → *Files* → marcar *Relocate all files to folder*.

## 10. Proyecto StudentSync
26. [ ] Clonar el repositorio (después de que Kevin lo cree y te invite):
   ```
   git clone https://github.com/<usuario-kevin>/StudentSync.git
   ```
27. [ ] En SSMS, abrir y ejecutar `database/01_ddl.sql` y luego `database/02_datos.sql`. Verificar que `sys.tables` muestre las 11 tablas.
28. [ ] Copiar `config.example.properties` como `config.properties` y completar `db.clave`.
    - Si usas una instancia con nombre, cambia la URL a `jdbc:sqlserver://localhost;instanceName=DBSQLSERVER;databaseName=StudentSync;encrypt=true;trustServerCertificate=true;` y activa el servicio *SQL Server Browser*, o fija un puerto como en el paso 22.
29. [ ] Abrir la carpeta `StudentSync` en IntelliJ (*File → Open*) y aceptar *Trust project*. Esperar a que Maven descargue las dependencias (JavaFX 21, mssql-jdbc, Gson y JUnit). La primera vez requiere internet.
30. [ ] *Project Structure → Project → SDK = 21.0.12* y *Language level = 21*.
31. [ ] Ejecutar las pruebas: panel Maven → *studentsync → Lifecycle → test*, o en la terminal `mvnw test`. Todas deben pasar.
32. [ ] Ejecutar `edu.uni.studentsync.desktop.Launcher` e iniciar sesión con el usuario de prueba de `02_datos.sql`.

## 11. Bot (I2 e I5 desde el Sprint 0; el resto cuando lo necesite)
33. [ ] En Telegram, hablar con **@BotFather** → `/newbot` → crear **tu propio bot de pruebas** (por ejemplo `studentsync_kevin_bot`) → copiar el token en `telegram.token`.
34. [ ] Crear una API key en **Google AI Studio** (https://aistudio.google.com/apikey) y copiarla en `gemini.apiKey`. Revisar los modelos vigentes y los límites del plan gratuito.
35. [ ] Ejecutar `edu.uni.studentsync.bot.BotMain` y enviar `/start` a tu bot.

## 12. Verificación final (evidencia para el Sprint 0)
Cada integrante envía al grupo una captura con:
- [ ] `java -version` → 21.0.12 · `git --version` → 2.4x o superior
- [ ] IntelliJ → *Help → About* → 2025.3.6.1
- [ ] SSMS conectado mostrando la BD `StudentSync` con sus 11 tablas
- [ ] La ventana de Login/Principal de StudentSync funcionando
- [ ] Su primer commit en una rama `feature/` subido a GitHub

## Problemas frecuentes
| Síntoma | Causa | Solución |
|---|---|---|
| `The TCP/IP connection to the host localhost, port 1433 has failed` | TCP/IP desactivado o servicio detenido | Paso 22 y reiniciar el servicio |
| `Login failed for user 'sa'` | Modo mixto no activado o `sa` deshabilitado | SSMS → propiedades del servidor → *Security* → *SQL Server and Windows Authentication*; habilitar `sa` en *Logins*; reiniciar el servicio |
| `JavaFX runtime components are missing` | Se ejecutó `MainApp` directamente | Ejecutar `Launcher` |
| `No se encontró config.properties` | Falta el archivo o está en otra carpeta | Copiarlo en la raíz de `StudentSync` (paso 28) |
| `'java' no se reconoce como comando` | Falta `JAVA_HOME` o el `Path` | Paso 9 y abrir una terminal nueva |
| `Authentication failed` al hacer `git push` | Se usó la contraseña de GitHub | Usar el token del paso 17 |
| La BD del docente no se restaura (versión) | El `.bak` es de SQL Server 2025 | Instalar SQL Server **2025** (paso 20) |
