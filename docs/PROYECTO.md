# StudentSync — Documento base del proyecto

> Curso: Ingeniería de Software (CIB02) · UNI-FIEE · Docente: Ing. M.I.A. Homar Dávila Padilla
> Equipo: 5 integrantes · Coordinador: Kevin Huaripata
> Versión 0.1 · 28/10/2026 · Documento vivo: se actualiza al cierre de cada sprint.

Este documento es la **fuente única de verdad** del equipo: qué construimos, con qué tecnologías (las que exige el curso), qué conceptos aplicamos, cómo trabajamos y quién hace qué en cada sprint. Antes de empezar cualquier tarea, léelo completo una vez.

---

## Índice
1. [Visión y problema](#1-visión-y-problema)
2. [Alcance del producto](#2-alcance-del-producto)
3. [Tecnologías obligatorias del curso](#3-tecnologías-obligatorias-del-curso)
4. [Conceptos de Ingeniería de Software que aplicamos](#4-conceptos-de-ingeniería-de-software-que-aplicamos)
5. [Arquitectura](#5-arquitectura)
6. [El bot de Telegram y la optimización de tokens](#6-el-bot-de-telegram-y-la-optimización-de-tokens)
7. [Modelo de datos](#7-modelo-de-datos)
8. [Requisitos y backlog inicial](#8-requisitos-y-backlog-inicial)
9. [Equipo, roles y responsabilidades](#9-equipo-roles-y-responsabilidades)
10. [Ruta de ejecución por sprints](#10-ruta-de-ejecución-por-sprints)
11. [Entregables del curso (checklist)](#11-entregables-del-curso-checklist)
12. [Forma de trabajo: Git, guía de estilo y definición de terminado](#12-forma-de-trabajo-git-guía-de-estilo-y-definición-de-terminado)
13. [Preparación del entorno](#13-preparación-del-entorno)
14. [Riesgos](#14-riesgos)

---

## 1. Visión y problema

**Visión.** StudentSync centraliza en una sola aplicación las actividades, horarios y finanzas personales del estudiante universitario. Reduce el registro manual con un asistente de Telegram que entiende texto, fotos y notas de voz, y que siempre pide confirmación antes de guardar.

**Problema.** Hoy un estudiante reparte su organización entre varias apps (calendario, lista de tareas, notas sueltas para gastos). Por eso:
- la información está dispersa y no hay una vista conjunta de "mi semana" y "mi dinero";
- registrar actividades repetitivas (clases semanales, cronogramas de exámenes) es tedioso y se abandona;
- nadie analiza los gastos: no se sabe en qué se va el dinero ni cuál es el balance real.

**Usuario objetivo.** Estudiante universitario (perfil UNI) que usa Telegram a diario y una PC para estudiar.

**Propuesta de valor.**
1. Una sola app de escritorio con tres secciones: **Resumen**, **Horarios** y **Finanzas**.
2. Registro asistido por IA desde Telegram: *"te envío la foto del rol de exámenes y te digo cuáles son mis cursos"* → el bot muestra lo que entendió → el usuario confirma → se guarda.
3. Análisis automático: balance del mes, gasto por categoría, presupuesto excedido y próximas actividades.

---

## 2. Alcance del producto

| Incluido en el MVP (fin de semestre) | Fuera del alcance (iteraciones futuras) |
|---|---|
| Registro e inicio de sesión de usuarios (contraseña con hash y sal) | App móvil nativa o versión web |
| Actividades con hora (clase, examen, evento), categorías y recurrencia semanal | Sincronización con Google/Microsoft Calendar |
| Tareas con check (pendiente / completada) y fecha límite | Conexión con bancos, Yape o Plin |
| Ingresos y gastos con categorías, gastos fijos y deudas | Consejos financieros generados por IA |
| Presupuesto mensual por categoría con alerta | Calendarios compartidos entre usuarios |
| Resumen: balance, gasto por categoría, próximas actividades | Exportación a Excel o PDF |
| Bot de Telegram: texto, foto y voz con confirmación obligatoria | Varios idiomas |
| Recordatorios de actividades por Telegram | |

> Regla del curso (semana 3): todo lo que no está declarado **fuera** se asume **dentro**. Cualquier idea nueva entra primero al backlog y el Product Owner decide si va o no; no se agrega "porque sí" a mitad de un sprint.

---

## 3. Tecnologías obligatorias del curso

Todas las tecnologías que usa el docente en clase y en las guías están en el proyecto. **No se cambia ninguna** sin aprobación del equipo y del docente.

| Tecnología | Dónde se ve en el curso | Uso en StudentSync |
|---|---|---|
| **Java 21 (JDK 21)** | Guía 3, Práctica 03A | Lenguaje de toda la solución: app, núcleo y bot |
| **IntelliJ IDEA** | Práctica 03A | IDE del equipo (misma versión para todos) |
| **Maven** | Guía 4 | Proyecto multimódulo (`core`, `desktop`, `bot`) y dependencias |
| **POO: clases, herencia, abstracción** | Guía 3 | `Actividad` → `Clase`, `Examen`, `Evento`; `Movimiento` → `Ingreso`, `Gasto` |
| **JavaFX 21 + FXML** | Guía 4 | Interfaz de escritorio: Login, Principal, Resumen, Horarios, Finanzas |
| **Patrón MVC** | Guía 5 | Paquetes `modelo`, `vista`, `controlador`, `datos` |
| **Patrón DAO** | Guía 5 | Todo el SQL vive en clases `*DAO`; los controladores nunca escriben SQL |
| **Singleton** | Guía 5 | `ConexionBD`: punto único de conexión a la base de datos |
| **SQL Server + SSMS** | Guías 1 y 2 | Base de datos `StudentSync` |
| **T-SQL DDL** (PK, FK, UNIQUE, CHECK, DEFAULT) | Guía 1 | `database/01_ddl.sql`: las reglas de negocio expresadas como restricciones |
| **T-SQL DML** (INSERT, UPDATE, JOIN, GROUP BY) | Guía 2 | `02_datos.sql` y `03_consultas.sql`; consultas del Resumen |
| **JDBC (mssql-jdbc) + PreparedStatement** | Guía 5 | Acceso a datos parametrizado (sin inyección SQL) |
| **Git + GitHub** | Guía 3, semana 9 | Repositorio del equipo, ramas, *pull requests*, commits descriptivos |
| **`.gitignore` + archivo de configuración** | Guía 5, semana 9 | `config.properties` con claves y contraseñas **nunca** se sube |
| **OWASP Secure Coding Practices** | Semana 12 | Validación de entradas, contraseñas con hash y sal, errores genéricos, secretos fuera del código |
| **Scrum (SBOK)** | Semana 6 | Gestión del proyecto: roles, sprints, backlog, Definición de Terminado |
| **RUP: casos de uso y fases** | Semana 5 | Diagrama de casos de uso, especificaciones y plan de fases con hitos |
| **Estándares de codificación** | Semana 7 | Guía de estilo del equipo (sección 12.2) |
| **GANTT / PERT** | Semana 14 | Cronograma del proyecto (sección 10) |

**Tecnologías añadidas** (justificadas por el bot, sin reemplazar a ninguna del curso):

| Tecnología | Por qué |
|---|---|
| API de Telegram Bot (HTTP) | Canal de entrada rápido desde el celular. Se usa *long polling*, que no necesita servidor público |
| API de Google Gemini (HTTP) | Interpreta fotos, voz y texto. Tiene un plan gratuito y el modelo es configurable |
| Gson | Lee y escribe el JSON de ambas APIs |
| `java.net.http.HttpClient` (incluido en el JDK) | Cliente HTTP sin librerías extra |

---

## 4. Conceptos de Ingeniería de Software que aplicamos

Esta sección es el glosario del equipo y prepara la sustentación. Cada concepto indica **qué es** y **cómo se aplica en StudentSync**.

### 4.1 Proceso, proyecto y ciclo de vida
- **Proceso:** conjunto de actividades repetibles para producir software. Para nosotros es Scrum más las prácticas de la sección 12.
- **Proyecto:** esfuerzo temporal con inicio y fin. StudentSync termina en la semana 15 con la sustentación.
- **Ciclo de vida del software** (ISO/IEC/IEEE 12207, 7 fases): planificación y análisis → definición de requisitos → diseño de arquitectura → desarrollo → prueba → despliegue → mantenimiento. Las recorremos **en cada sprint** sobre una porción del producto.
- **Costo de un defecto:** corregir un error de requisitos en producción cuesta unas 100 veces más que hacerlo en la fase de requisitos. Por eso revisamos los requisitos y criterios de aceptación **antes** de programar.

### 4.2 Requisitos (semana 3, IEEE 830 / ISO/IEC/IEEE 29148)
- **Funcional (RF):** qué hace el sistema. **No funcional (RNF):** con qué calidad (rendimiento, seguridad, usabilidad…).
- **Requisito verificable:** tiene magnitud, condición y umbral. ❌ "El bot debe ser rápido". ✅ "El bot responde la interpretación de un texto en menos de 5 s en el 90 % de los casos".
- **Trazabilidad:** cada requisito se enlaza con una historia, un caso de prueba y el código. No debe quedar ningún requisito sin prueba (huérfano) ni ninguna prueba sin requisito.
- **Verificación** ("¿lo construimos bien?", contra la especificación) frente a **validación** ("¿construimos lo correcto?", contra el usuario real).

### 4.3 Modelo de desarrollo (semana 4)
Elegimos un modelo **iterativo e incremental gestionado con Scrum**:
- *Incremental*: en cada sprint se entrega una porción utilizable (primero el login y la BD, luego Horarios, luego Finanzas, luego el bot).
- *Iterativo*: cada porción se refina con lo aprendido (por ejemplo, los *prompts* del bot).
- **Justificación por condiciones:** los requisitos del bot y de la IA son inciertos y se aprenden probando (riesgo técnico alto). El equipo es pequeño y está en el mismo lugar, y hay una fecha fija (semana 15).
- **Límites que aceptamos:** hay menos documentación inicial que en cascada y el alcance puede recortarse para cumplir la fecha. La fecha no se mueve: se recorta el alcance.

### 4.4 RUP (semana 5): lo que tomamos
- **Casos de uso** con notación UML: actores (Estudiante, Bot de Telegram, Servicio de IA), frontera del sistema y relaciones `include`/`extend`. Ejemplo: *Registrar actividad por foto* `include` *Confirmar captura*; *Registrar gasto* `extend` *Alertar presupuesto excedido*.
- **Fases e hitos**, mapeados a nuestros sprints:

| Fase RUP | Sprint | Hito / evidencia que la cierra |
|---|---|---|
| Inicio | Sprint 0 | Visión, alcance, backlog priorizado y repositorio creado |
| Elaboración | Sprint 1 | Arquitectura ejecutable: login contra SQL Server y bot que responde en Telegram |
| Construcción | Sprints 2 y 3 | Horarios, Finanzas, Resumen y bot con IA funcionando de extremo a extremo |
| Transición | Sprint 4 | Pruebas de aceptación con usuarios reales, manual y sustentación |

### 4.5 Scrum (semana 6, guía SBOK)
- **Roles primarios:** Product Owner (decide qué y en qué orden), Scrum Master (facilita y quita impedimentos; no es jefe) y Equipo de desarrollo (decide cómo y cuánto).
- **Roles secundarios:** usuarios (estudiantes que prueban la app), interesados (el docente) y gerencia (la facultad).
- **Artefactos y su compromiso:** Product Backlog → objetivo del producto · Sprint Backlog → objetivo del sprint · Incremento → Definición de Terminado.
- **Eventos:** Planificación del sprint, Scrum diario (15 min), Revisión (se muestra el producto funcionando a los interesados) y Retrospectiva (se mejora el proceso).
- **Estimación:** en puntos de historia (escala 1, 2, 3, 5, 8, 13) con *Planning Poker*. **Estima quien construye, no el coordinador.**
- **Objetivo de sprint:** se redacta como un resultado de valor, nunca como una lista de tareas.

### 4.6 Diseño y arquitectura
- **Monolito por capas** (semana 3): presentación (JavaFX), lógica, y datos (DAO + SQL Server) en un mismo sistema. Ofrece simplicidad y consistencia; a cambio, no escala por partes. Es suficiente para el problema.
- **MVC:** el *modelo* no sabe nada de la interfaz; la *vista* (FXML) solo muestra; el *controlador* traduce eventos en operaciones.
- **DAO:** aísla el SQL. Si cambia el motor de base de datos, solo cambian los DAO.
- **Singleton:** una sola clase sabe cómo conectarse (`ConexionBD`).
- **Bajo acoplamiento / alta cohesión:** el bot y la app comparten el módulo `core` (modelo + DAO) en vez de duplicar código.

### 4.7 Calidad y pruebas
- **Niveles:** unitarias (cada autor prueba su código con JUnit 5), integración (DAO contra la BD real), sistema (flujos completos) y aceptación (usuarios reales en el Sprint 4).
- **Revisión por pares:** ningún cambio entra a `develop` sin que otro integrante lo revise en un *pull request*.

### 4.8 Seguridad (semana 12, OWASP)
| Práctica OWASP | Aplicación |
|---|---|
| Validación de entradas | Toda entrada (formulario o bot) se valida en el controlador antes de llegar al DAO; los montos deben ser > 0, las fechas coherentes, etc. |
| Autenticación y contraseñas | PBKDF2-HMAC-SHA256 con sal aleatoria y 120 000 iteraciones (clase `Seguridad`). Nunca texto plano |
| Mensajes de error | Mensaje genérico en pantalla ("Usuario o contraseña incorrectos"); el detalle técnico va a la consola o al log |
| Seguridad de BD | Solo `PreparedStatement`; restricciones CHECK/FK como segunda barrera |
| Configuración del sistema | Token del bot, API key y contraseña de la BD en `config.properties` (excluido por `.gitignore`) |
| Control de acceso | Cada consulta filtra por `idUsuario`: nadie ve los datos de otro. El bot solo atiende chats vinculados |
| Protección de datos | La IA solo recibe lo mínimo necesario. Consentimiento informado (Ley 29733 de protección de datos personales) |

---

## 5. Arquitectura

```
 ┌──────────────────────────┐        ┌───────────────────────────────┐
 │  desktop (JavaFX)        │        │  bot (Telegram)               │
 │  vista: *.fxml           │        │  telegram: long polling       │
 │  controlador: *Controller│        │  interpretacion: ParserLocal  │
 └────────────┬─────────────┘        │  ia: GeminiClient             │
              │                      └──────┬───────────────┬────────┘
              │      usan                   │               │ HTTPS
              ▼                             ▼               ▼
 ┌─────────────────────────────────────────────┐   ┌───────────────────┐
 │  core                                       │   │ API Telegram      │
 │  modelo: Usuario, Actividad, Movimiento...  │   │ API Gemini        │
 │  datos: ConexionBD (Singleton), *DAO        │   └───────────────────┘
 │  seguridad / config                         │
 └────────────────────┬────────────────────────┘
                      │ JDBC (PreparedStatement)
                      ▼
              ┌──────────────────┐
              │ SQL Server        │
              │ BD: StudentSync   │
              └──────────────────┘
```

### 5.1 Estructura del repositorio
```
StudentSync/
├── pom.xml                      ← POM padre (versiones centralizadas)
├── config.example.properties    ← plantilla; copiar a config.properties (NO se sube)
├── database/
│   ├── 01_ddl.sql               ← tablas y restricciones (Guía 1)
│   ├── 02_datos.sql             ← datos de prueba (Guía 2)
│   └── 03_consultas.sql         ← JOIN, GROUP BY, UPDATE con regla de negocio (Guía 2)
├── docs/PROYECTO.md             ← este documento
├── docs/equipo/                 ← fichas I1–I5, contratos y bitácoras técnicas
├── RESTRICCIONES.md             ← condiciones técnicas del curso (versiones, programas, reglas)
├── core/     edu.uni.studentsync.{modelo, datos, seguridad, config}
├── desktop/  edu.uni.studentsync.desktop.{controlador} + resources/.../vista/*.fxml
└── bot/      edu.uni.studentsync.bot.{telegram, ia, interpretacion}
```

### 5.2 Flujo de una captura por el bot
```
Usuario envía foto/voz/texto
   → ¿chat vinculado? no → "Vincula tu cuenta con /vincular CODIGO"
   → ParserLocal intenta entenderlo (0 tokens)
        sí → Interpretación
        no → ¿mismo archivo ya procesado? sí → reutiliza la captura (0 tokens)
             no → GeminiClient (prompt mínimo + JSON estructurado) → Interpretación
   → se guarda CapturaBot (estado Pendiente, tokens usados)
   → el bot muestra el resumen: "Entendí: Examen Cálculo · 05/11 08:00–10:00. ¿Confirmas? (sí/no)"
   → "sí"  → se registra con los DAO del core → estado Confirmada
     "no"  → estado Rechazada
     "corrige: hora 10:00" → se ajusta localmente o con una llamada mínima → estado Corregida
```

---

## 6. El bot de Telegram y la optimización de tokens

El costo de la API de Gemini depende de los **tokens de entrada** (prompt, imagen y audio) y los **tokens de salida** (respuesta). Estas son las decisiones de diseño para gastar lo mínimo. Todas son medibles, porque cada captura guarda los tokens usados.

| # | Estrategia | Ahorro | Dónde se implementa |
|---|---|---|---|
| 1 | **Parser local primero.** Mensajes con formato simple (`gasto 12.50 almuerzo`, `ingreso 200 propina`, `tarea leer cap 3 viernes`) se interpretan con expresiones regulares, sin llamar a la IA | 100 % en los casos más frecuentes | `ParserLocal` |
| 2 | **Confirmación local.** "sí", "no", "ok" y "cancelar" nunca van a la IA | 100 % en el paso de confirmación | `BotMain` |
| 3 | **Sin historial de chat.** Cada llamada es independiente y no se reenvía la conversación | Evita que el prompt crezca con cada mensaje | `GeminiClient` |
| 4 | **Prompt de sistema corto y fijo**, en pocas líneas, más un esquema JSON con nombres de campo breves | Menos tokens de entrada en cada llamada | `PromptsIA` |
| 5 | **Salida estructurada** (`responseMimeType: application/json` + `responseSchema`): la IA solo devuelve datos, sin texto de cortesía | Menos tokens de salida y no hace falta "limpiar" la respuesta | `GeminiClient` |
| 6 | **Límite de salida** (`maxOutputTokens`, configurable, por defecto 512) | Pone un techo al costo por llamada | `config.properties` |
| 7 | **Razonamiento desactivado** (`thinkingBudget: 0`) para modelos que lo soportan: extraer datos no requiere "pensar" | Evita los tokens de razonamiento, que se cobran como salida | `config.properties` |
| 8 | **Modelo ligero configurable** (familia *Flash-Lite*); el modelo se cambia sin recompilar | Es el modelo más barato que sirve para extraer datos | `config.properties` |
| 9 | **Imágenes en tamaño reducido.** De las resoluciones que da Telegram se elige la menor que siga siendo legible (≤ 1280 px), y se pide resolución de medios baja | Menos tokens por imagen | `TelegramApi` / `GeminiClient` |
| 10 | **Límite de audio** (por defecto 60 s). El audio se cobra por segundo; las notas más largas se rechazan con un mensaje | Evita audios largos y caros | `BotMain` |
| 11 | **Contexto mínimo:** solo se envía la fecha actual y los nombres de las categorías del usuario, nunca sus datos financieros | Menos tokens y más privacidad | `PromptsIA` |
| 12 | **Caché por archivo:** si el mismo archivo (`file_unique_id` de Telegram) ya fue interpretado, se reutiliza el resultado | 100 % en los reenvíos | Tabla `CapturaBot` |
| 13 | **Cuota diaria por usuario** (por defecto 30 llamadas a la IA por día) | Protege el plan gratuito de abusos | `config.properties` + `CapturaBot` |

**Requisito no funcional asociado (verificable):**
- *RNF-04:* el consumo promedio por captura procesada con IA es menor de 1 500 tokens totales, medido sobre las capturas de una semana de prueba (tabla `CapturaBot`).
- *RNF-05:* al menos el 40 % de los mensajes de texto se resuelven con el parser local, sin llamar a la IA.

---

## 7. Modelo de datos

Script completo: [`database/01_ddl.sql`](../database/01_ddl.sql). Las **reglas de negocio** se expresan como restricciones de la base de datos y no solo en el código (criterio de la Guía 1).

| Tabla | Propósito | Reglas de negocio como restricción |
|---|---|---|
| `Usuario` | Cuenta del estudiante | `usuario` y `email` son UNIQUE; se guarda el hash y la sal de la contraseña, nunca la contraseña |
| `VinculoTelegram` | Une un usuario con su chat de Telegram | Un usuario tiene un solo vínculo (UNIQUE); un `chatId` solo puede pertenecer a un usuario (índice UNIQUE filtrado) |
| `Categoria` | Categorías de actividades o de finanzas | UNIQUE (usuario, ámbito, nombre); `ambito` IN ('Actividad','Finanzas'); color en formato `#RRGGBB` |
| `Recurrencia` | Patrón de repetición | `frecuencia` IN ('Diaria','Semanal','Mensual'); días como máscara de bits 1–127 |
| `Actividad` | Clases, exámenes y eventos con hora | `tipo` IN ('Clase','Examen','Evento'); CHECK `fin > inicio`; `origen` IN ('Manual','Bot') |
| `Tarea` | Pendientes con check | Si `completada` = 1, debe tener `fechaCompletada` |
| `Movimiento` | Ingresos y gastos | `tipo` IN ('Ingreso','Gasto'); CHECK `monto > 0` |
| `GastoFijo` | Gastos que se repiten cada mes | `diaPago` entre 1 y 31; `monto > 0` |
| `Deuda` | Lo que el usuario debe | `0 ≤ montoPagado ≤ montoTotal` |
| `Presupuesto` | Límite mensual por categoría | UNIQUE (usuario, categoría, año, mes); `mes` entre 1 y 12 |
| `CapturaBot` | Historial de cada interpretación del bot | `estado` IN ('Pendiente','Confirmada','Rechazada','Corregida'); tokens ≥ 0 |

**Herencia en Java (Guía 3).** Las tablas usan una columna `tipo`; en Java se modela con herencia:
- `Actividad` (abstracta) → `Clase` (aula, docente), `Examen` (curso, peso en la nota), `Evento` (lugar).
- `Movimiento` (abstracta) → `Ingreso` (fuente), `Gasto` (método de pago).

---

## 8. Requisitos y backlog inicial

### 8.1 Requisitos verificables (entregable de la semana 3)

| ID | Tipo | Requisito | Criterio de aceptación |
|---|---|---|---|
| RF-01 | Funcional | El sistema permite al estudiante registrar una actividad indicando tipo, título, inicio, fin y categoría | Al guardar una actividad válida, aparece en Horarios en el día correspondiente. Si `fin ≤ inicio`, se rechaza con un mensaje |
| RF-02 | Funcional | El sistema permite registrar ingresos y gastos con monto, fecha y categoría | Un gasto de S/ 15.00 aparece en Finanzas y reduce el balance del mes en S/ 15.00. Un monto ≤ 0 se rechaza |
| RF-03 | Funcional | El bot interpreta una foto de un cronograma y, tras la confirmación del usuario, registra los exámenes indicados | Con una foto de prueba de 4 exámenes, el bot lista los 4 con fecha y hora. Al responder "sí", aparecen 4 actividades tipo Examen con origen Bot |
| RNF-01 | Seguridad | Las contraseñas se almacenan con PBKDF2-HMAC-SHA256, sal de 16 bytes y 120 000 iteraciones o más | Inspeccionando la tabla `Usuario`, ninguna fila contiene la contraseña en claro y dos usuarios con la misma contraseña tienen hashes distintos |
| RNF-02 | Rendimiento | La pantalla de Resumen carga en menos de 2 s con 1 000 movimientos y 500 actividades registradas | Se mide con cronómetro en código (log) sobre la BD con datos de carga |
| RNF-03 | Usabilidad | Un usuario nuevo registra su primer gasto en la app en menos de 60 s sin ayuda | Prueba con 3 estudiantes externos al equipo; al menos 2 de 3 lo logran |
| RNF-04 | Costo | Consumo promedio menor de 1 500 tokens por captura con IA | Promedio de `tokensEntrada + tokensSalida` en `CapturaBot` durante una semana de prueba |

**Matriz de trazabilidad (se completa durante los sprints):**

| Requisito | Historia | Caso de prueba | Componente / clase |
|---|---|---|---|
| RF-01 | HU-03 | CP-01: registrar válida · CP-02: rechazar fin ≤ inicio | `ActividadDAO`, `HorariosController` |
| RF-02 | HU-06 | CP-03: registrar gasto · CP-04: rechazar monto ≤ 0 | `MovimientoDAO`, `FinanzasController` |
| RF-03 | HU-10 | CP-05: foto de cronograma de prueba | `GeminiClient`, `BotMain` |
| RNF-01 | HU-01 | CP-06: inspección de la tabla `Usuario` | `Seguridad`, `UsuarioDAO` |
| … | … | … | … |

### 8.2 Product Backlog inicial (entregable de la semana 2)
Ordenado por el Product Owner. **Los puntos los estima el equipo en la planificación con *Planning Poker*.** La columna queda vacía a propósito.

| Prioridad | ID | Historia de usuario | Pts |
|---|---|---|---|
| 1 | HU-01 | Como estudiante quiero crear una cuenta e iniciar sesión para que mis datos sean privados | |
| 2 | HU-02 | Como estudiante quiero ver un menú con Resumen, Horarios y Finanzas para moverme por la app | |
| 3 | HU-03 | Como estudiante quiero registrar actividades con hora y categoría para organizar mi semana | |
| 4 | HU-04 | Como estudiante quiero que mis clases se repitan cada semana para no registrarlas una por una | |
| 5 | HU-05 | Como estudiante quiero una lista de tareas que pueda marcar como hechas para no olvidar pendientes | |
| 6 | HU-06 | Como estudiante quiero registrar ingresos y gastos por categoría para saber en qué uso mi dinero | |
| 7 | HU-07 | Como estudiante quiero ver mi balance del mes y el gasto por categoría para controlar mis finanzas | |
| 8 | HU-08 | Como estudiante quiero vincular mi Telegram con mi cuenta para registrar desde el celular | |
| 9 | HU-09 | Como estudiante quiero escribirle al bot "gasto 12 almuerzo" y que lo registre tras confirmar | |
| 10 | HU-10 | Como estudiante quiero enviar la foto de mi cronograma de exámenes y que el bot los registre | |
| 11 | HU-11 | Como estudiante quiero enviar una nota de voz con una actividad y que el bot la registre | |
| 12 | HU-12 | Como estudiante quiero recibir recordatorios por Telegram antes de mis actividades | |
| 13 | HU-13 | Como estudiante quiero registrar gastos fijos y deudas para conocer mis compromisos del mes | |
| 14 | HU-14 | Como estudiante quiero fijar un presupuesto por categoría y recibir una alerta al superarlo | |

---

## 9. Equipo, roles y responsabilidades

> Reemplazar "Integrante N" por los nombres reales.

| Integrante | Rol Scrum | Rol de grupo del curso | Componente técnico principal | Documento a cargo |
|---|---|---|---|---|
| **I1 – Kevin** (coordinador) | **Product Owner** + desarrollador | — | Integración, módulo `core` (modelo, `ConexionBD`, `Seguridad`), revisión de PRs | Visión, backlog, plan de fases, este documento |
| **I2** | **Scrum Master** + desarrollador | Supervisor de tiempo | Bot: `TelegramApi`, conversación, vinculación, recordatorios | Sprint backlogs, *burndown*, actas de dailies y retros |
| **I3** | Desarrollador | Encargado del material | Base de datos: DDL, DML, consultas, todos los `*DAO` | Diagrama de BD, scripts `.sql` |
| **I4** | Desarrollador | Relator / comunicador | JavaFX: Login, Principal, Horarios (calendario y tareas) | Casos de uso (diagrama y especificaciones), envíos al aula virtual |
| **I5** | Desarrollador | — | JavaFX: Finanzas y Resumen (gráficos) + `GeminiClient` y *prompts* | Requisitos, matriz de trazabilidad, plan de pruebas |

Reglas:
- Cada producto de trabajo tiene **un responsable asignable** (semana 3), pero cualquiera puede ayudar.
- El Scrum Master **no asigna tareas**: el equipo las toma en la planificación.
- Todos programan y todos tienen al menos un PR revisado por otro integrante en cada sprint (queda como evidencia en GitHub).

---

## 10. Ruta de ejecución por sprints

> **Fuente actualizada de tareas:** las fichas por integrante en [`docs/equipo/`](equipo/) (tareas, archivos propios y criterios de aceptación) y las firmas compartidas en [`CONTRATOS.md`](equipo/CONTRATOS.md). Si esta sección y una ficha difieren, manda la ficha.

Sprints de **2 semanas** (el Sprint 0 dura 1 semana). Las fechas son una propuesta desde el 28/10/2026 y se **ajustan al calendario real del ciclo** para que el Sprint 4 termine antes de la sustentación (semana 15).

```
Sprint 0  ▇            Inicio (setup)
Sprint 1   ▇▇          Elaboración: base ejecutable
Sprint 2     ▇▇        Construcción: Horarios + bot texto
Sprint 3       ▇▇      Construcción: Finanzas + Resumen + IA
Sprint 4         ▇▇    Transición: recordatorios, pruebas, sustentación
```

### Sprint 0 — Inicio (1 semana)
**Objetivo:** que los 5 integrantes puedan ejecutar el proyecto base en su PC y trabajar sobre un mismo repositorio.

| Integrante | Tareas |
|---|---|
| I1 Kevin | Crear el repo en GitHub (`main` + `develop`, proteger `main`), subir esta base e invitar al equipo. Redactar la visión y priorizar el backlog |
| I2 | Crear el bot con @BotFather (cada dev tiene **su propio bot de prueba**). Tablero del sprint (GitHub Projects) |
| I3 | Instalar SQL Server + SSMS; ejecutar `01_ddl.sql` y `02_datos.sql`; validar con `sys.tables`; diagrama de BD |
| I4 | Instalar JDK 21 + IntelliJ; abrir el proyecto y ejecutar el Login base. Primer borrador de casos de uso |
| I5 | Obtener una API key de Gemini (Google AI Studio); redactar los 3 RF + 3 RNF y la matriz de trazabilidad |
| **Todos** | Entorno instalado (sección 13); `config.properties` local; primer commit propio en una rama `feature/` |

**Hito:** captura de pantalla del Login funcionando en las 5 PCs + repositorio con commits de todos.

### Sprint 1 — Elaboración: arquitectura ejecutable
**Objetivo:** que un estudiante pueda crear su cuenta, entrar a la app y que el bot de Telegram le responda.
- I1: `Seguridad` + `UsuarioDAO.registrar`, revisión de la arquitectura, DoD aplicada a cada PR.
- I2: bot con *long polling* funcionando, comando `/start`, `/vincular CODIGO` (HU-08).
- I3: `CategoriaDAO`, `ActividadDAO` (CRUD), pruebas de integración con JUnit.
- I4: pantalla de Registro, Principal con navegación entre las 3 secciones (HU-01, HU-02).
- I5: `GeminiClient` probado de forma aislada con texto e imagen; medición de tokens base.

**Hito:** demo en vivo (Login → Principal; Telegram `/start`).

### Sprint 2 — Construcción I: Horarios y bot por texto
**Objetivo:** que el estudiante organice su semana desde la app o escribiéndole al bot.
- I1: integración bot ↔ `core` (registrar lo confirmado), tabla `CapturaBot`.
- I2: flujo de confirmación sí/no/corrige; `ParserLocal` (HU-09).
- I3: `TareaDAO`, `MovimientoDAO`, recurrencias (expandir las ocurrencias de la semana).
- I4: Horarios: vista semanal, formulario de actividad, tareas con check (HU-03, HU-04, HU-05).
- I5: *prompts* y esquema JSON para actividades; casos de prueba CP-01..CP-04.

**Hito:** clase semanal registrada desde la app + gasto registrado por texto desde Telegram.

### Sprint 3 — Construcción II: Finanzas, Resumen e IA multimodal
**Objetivo:** que el estudiante sepa cuánto gana y gasta, y registre su cronograma con una foto o una nota de voz.
- I1: caché por `file_unique_id`, cuota diaria, revisión de seguridad (OWASP).
- I2: recepción de foto y voz (descarga de archivo, límites de tamaño y duración).
- I3: consultas del Resumen (balance, gasto por categoría con GROUP BY), `GastoFijo`, `Deuda`, `Presupuesto`.
- I4: Resumen: próximas actividades, tareas vencidas.
- I5: Finanzas (tabla + formulario + gráfico de torta por categoría); IA con foto y voz (HU-10, HU-11).

**Hito:** foto de un cronograma real → exámenes registrados y visibles en Horarios.

### Sprint 4 — Transición
**Objetivo:** que StudentSync esté listo para usarse a diario y para ser sustentado.
- Recordatorios por Telegram (HU-12) y presupuesto con alerta (HU-14).
- Pruebas de aceptación con 3 o más estudiantes externos (RNF-03); medición de RNF-02 y RNF-04.
- Corrección de defectos, manual de usuario corto, video de demo de respaldo.
- Diapositivas de sustentación: problema → solución → proceso (Scrum/RUP) → arquitectura → demo → métricas → lecciones aprendidas.
- Retrospectiva del proyecto completo.

**Hito:** sustentación (semana 15).

### Dependencias críticas (PERT simplificado)
```
BD (01_ddl) ──► DAO ──► Controladores JavaFX ──► Resumen
     │            └───► Bot: registrar confirmado ──► Recordatorios
     └─► Usuario/Seguridad ──► Login ──► Vinculación Telegram
GeminiClient (aislado) ──► Bot: foto/voz
```
La **ruta crítica** es BD → DAO → integración del bot. I3 (BD/DAO) debe ir siempre medio paso adelante: en cada sprint publica primero las firmas de los DAO para que los demás puedan avanzar.

---

## 11. Entregables del curso (checklist)

| Entregable | Semana / guía | Responsable | Estado |
|---|---|---|---|
| Product backlog con 8 o más historias priorizadas | S2 | I1 | ☐ (borrador en 8.2) |
| 3 RF + 3 RNF verificables + matriz de trazabilidad | S3 | I5 | ☐ (borrador en 8.1) |
| Justificación del modelo SDLC y sus límites | S4 | I1 | ☐ (borrador en 4.3) |
| Diagrama de casos de uso (con include y extend) + 2 especificaciones | S5 | I4 | ☐ |
| Plan de las 4 fases RUP con hitos | S5 | I1 | ☐ (borrador en 4.4) |
| Roles Scrum + sprint backlog del Sprint 1 + DoD (5 o más criterios) | S6 | I2 | ☐ (DoD en 12.3) |
| Guía de estilo (10 o más reglas con justificación y herramienta) | S7 | Todos | ☐ (borrador en 12.2) |
| Guía 1: DDL con 3 o más tablas, FK, CHECK y UNIQUE + `sys.tables` + diagrama | Lab 1 | I3 | ☐ (`01_ddl.sql`) |
| Guía 2: 5 o más filas por tabla, UPDATE con regla de negocio, JOIN, GROUP BY | Lab 2 | I3 | ☐ (`02`, `03`) |
| Guía 3: herencia del dominio + Main de demostración + 3 o más commits | Lab 3 | I4 | ☐ |
| Guía 4: Login + Principal con 3 o más módulos | Lab 4 | I4 | ☐ (base hecha) |
| Guía 5: capas MVC + DAO + PreparedStatement + errores genéricos | Lab 5 | I1 | ☐ (base hecha) |
| Estimación, GANTT y PERT | S14 | I2 | ☐ |
| **Avance del documento: secciones 1 a 7 (Word + PDF)** | **S10** | I1, I2, I4, I5 | ☐ |
| **E1 Backup `.bak` · E2 Repo público · E3 Documento · E4 `.vpp` con 7 diagramas** | S15 | ver plan | ☐ |
| Sustentación del proyecto | S15 | Todos | ☐ |

> Reparto detallado de la entrega final (documento, diagramas, backup, despliegue, sustentación): [`ENTREGA_S15.md`](ENTREGA_S15.md).

---

## 12. Forma de trabajo: Git, guía de estilo y definición de terminado

### 12.1 Flujo de Git
- `main`: solo versiones entregadas (al cierre de cada sprint). Protegida.
- `develop`: integración del sprint.
- `feature/HU-XX-descripcion-corta`: una rama por historia. Se integra a `develop` con un *pull request* revisado por **otro** integrante.
- Mensajes de commit en español, en imperativo y con prefijo: `feat: registrar gasto desde el bot (HU-09)`, `fix: …`, `docs: …`, `test: …`, `refactor: …`.
- Nunca se hace *commit* de `config.properties`, `target/` ni `.idea/workspace.xml`.

### 12.2 Guía de estilo (borrador; entregable de la semana 7)
| # | Regla | Problema que evita | Cómo se verifica |
|---|---|---|---|
| 1 | Clases en `PascalCase`, métodos y variables en `camelCase`, constantes en `MAYUSCULAS_CON_GUION` | Código inconsistente y difícil de leer entre 5 autores | Inspecciones de nombres de IntelliJ + revisión en PR |
| 2 | Nombres en español y descriptivos (`montoTotal`, no `mt`) | Ambigüedad, sobre todo en el dominio financiero | Revisión en PR |
| 3 | Todo SQL va en una clase `*DAO`, nunca en un controlador | Acoplamiento entre la interfaz y la BD (rompe MVC) | Búsqueda de `"SELECT"` fuera del paquete `datos` |
| 4 | Solo `PreparedStatement` con `?`; prohibido concatenar entradas en SQL | Inyección SQL (OWASP) | Revisión en PR + inspección *SQL injection* de IntelliJ |
| 5 | Recursos JDBC dentro de `try-with-resources` | Fugas de conexiones y cursores | Inspección de IntelliJ "AutoCloseable used without try-with-resources" |
| 6 | Montos de dinero con `BigDecimal` en Java y `DECIMAL(10,2)` en SQL, nunca `double` | Errores de redondeo en el balance | Revisión en PR + búsqueda de `double monto` |
| 7 | Al usuario se le muestran mensajes genéricos; el detalle técnico va al log | Fuga de información interna (OWASP) | Revisión en PR + prueba con la BD apagada |
| 8 | Ningún secreto en el código: todo va en `config.properties` | Exposición del token del bot o la API key en GitHub | `.gitignore` + escaneo de secretos de GitHub |
| 9 | Métodos de 40 líneas como máximo y una responsabilidad por clase | Código difícil de probar y modificar | Métrica de IntelliJ / revisión en PR |
| 10 | Cada método público de `core` tiene Javadoc breve | El resto del equipo no sabe cómo usar el DAO | Inspección de Javadoc faltante en IntelliJ |
| 11 | Validar entradas en el controlador antes de llamar al DAO | Datos inválidos que llegan a la BD | Pruebas unitarias del controlador o servicio |
| 12 | Formato automático de IntelliJ (`Ctrl+Alt+L`) antes de cada commit | *Diffs* ruidosos que dificultan la revisión | Opción "Reformat code" activada en el diálogo de commit |

### 12.3 Definición de Terminado (DoD)
Una historia está **terminada** solo si cumple **todos** estos puntos:
1. Cumple todos sus criterios de aceptación, demostrados en ejecución.
2. El código compila sin errores (`mvnw clean package`) en la rama `develop`.
3. Tiene al menos una prueba (unitaria o de integración) que pasa, ligada a su caso de prueba en la matriz de trazabilidad.
4. Fue revisada y aprobada en un PR por un integrante distinto al autor.
5. Respeta la guía de estilo (sección 12.2) y no contiene secretos.
6. Si cambia la BD, el script `.sql` correspondiente está actualizado en `database/`.
7. Quedó documentada: Javadoc de sus métodos públicos y la matriz de trazabilidad actualizada.

---

## 13. Preparación del entorno

Todos deben usar **las mismas versiones**:

| Herramienta | Versión | Nota |
|---|---|---|
| JDK | **21.0.12** | Desde IntelliJ: *Project Structure → SDKs → Download JDK* + `JAVA_HOME` |
| IntelliJ IDEA | **2025.3.6.1** (vía JetBrains Toolbox) | Licencia del Student Pack (Práctica 03A) |
| Gluon Scene Builder | Última (compatible con JavaFX 21) | Ruta configurada en *Settings → Languages & Frameworks → JavaFX* |
| Maven | Wrapper incluido (`mvnw`) | No hace falta instalarlo aparte |
| SQL Server | **2025 Developer Edition** | Modo mixto, TCP/IP habilitado, puerto 1433 (el `.bak` del docente es de 2025) |
| SSMS | 20.x o superior (la más reciente) | Para ejecutar los scripts |
| Git | **2.4x o superior** | `git config --global user.name/email` con la cuenta de GitHub |

Paso a paso completo, con verificación y problemas frecuentes: [`INSTALACION.md`](INSTALACION.md).

**Pasos:**
1. Clonar el repositorio y abrir la carpeta `StudentSync` en IntelliJ (detecta el `pom.xml` padre).
2. En SSMS, ejecutar `database/01_ddl.sql` y luego `database/02_datos.sql`.
3. Copiar `config.example.properties` como `config.properties` (en la raíz del proyecto) y completar `db.clave`. Para el bot, completar también `telegram.token` y `gemini.apiKey`.
4. Ejecutar la app: clase `edu.uni.studentsync.desktop.Launcher`, o en consola `mvnw install -DskipTests` y luego `mvnw -pl desktop javafx:run`. El usuario de prueba está en `02_datos.sql`.
5. Ejecutar el bot: clase `edu.uni.studentsync.bot.BotMain`.

---

## 14. Riesgos

| Riesgo | Prob. | Impacto | Mitigación |
|---|---|---|---|
| La IA interpreta mal una foto o un audio | Alta | Medio | Confirmación obligatoria + estado `Corregida` + pruebas con imágenes reales |
| Se agota el plan gratuito de Gemini | Media | Alto | Estrategias de la sección 6, cuota diaria y modelo configurable |
| Datos personales y financieros enviados a un tercero | Media | Alto | Contexto mínimo, aviso y consentimiento (Ley 29733), sin montos históricos en los *prompts* |
| Diferencias de entorno entre las 5 PCs | Alta | Medio | Sprint 0 dedicado a la instalación, versiones fijas y `mvnw` |
| Secretos subidos a GitHub por error | Media | Alto | `.gitignore`, `config.example.properties` y regla 8 de la guía de estilo |
| Ruta crítica en BD/DAO bloquea a los demás | Media | Alto | Publicar primero las firmas de los DAO; I3 va medio paso adelante |
| Integrante con baja disponibilidad | Media | Medio | Scrum diario corto (puede ser asíncrono por chat), tareas pequeñas y PRs frecuentes |
| Alcance que crece ("ya que estamos…") | Alta | Medio | Sección 2: todo pasa por el backlog y el PO decide |
