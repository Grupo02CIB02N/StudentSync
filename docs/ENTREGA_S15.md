# StudentSync — Plan de la entrega final (Semana 15)

> Basado en *Especificaciones_Entrega_Semana15_CIB02V2.pdf* (docente: Ing. Homar Dávila Padilla).
> Complementa a [`PROYECTO.md`](PROYECTO.md): allí está la ruta técnica por sprints; aquí, **quién entrega qué** para la evaluación final.

---

## 1. Lo que exige el docente (resumen)

| # | Entregable | Formato | Dónde va | Condición clave |
|---|---|---|---|---|
| **E1** | Backup de la base de datos | `.bak` nativo de SQL Server | Carpeta `/db-backup` del repo (o `RUTA.txt` con el enlace si pesa demasiado) | Debe restaurarse **sin errores** con SSMS o `RESTORE DATABASE`, y corresponder a la versión final |
| **E2** | Repositorio GitHub | URL | — | **Público**, con historial **real** de commits del equipo. El README tiene la sección **"Backup de la base de datos"** y la versión de IntelliJ |
| **E3** | Documento de sustentación | `.docx` **y** `.pdf` | Aula virtual + copia en `/docs` | Sigue **exactamente** el índice de la sección 3 de este plan. Nombre: `GrupoN_ApellidosIntegrantes_ProyectoSoftware.docx` |
| **E4** | Diagramas UML | Proyecto **Visual Paradigm `.vpp`** + exportación de cada diagrama (imagen o PDF) | `/docs` del repo | Los **7 diagramas** de la sección 3.1, más una **ficha textual por cada caso de uso** |
| **A10** | Avance parcial | `.docx` + `.pdf` | Aula virtual | **Semana 10**: puntos 1 a 7 del documento. **Obligatorio y evaluado** |
| **SO** | Sustentación oral | Presentación + demo | Semana 15 | Según el cronograma del docente |

⚠️ **Si falta cualquiera de E1 a E4, el proyecto no se evalúa.** Un documento que no siga la plantilla se devuelve sin nota.

**Requisitos técnicos del código** (sección 2.5 del PDF): Java · JDK 21 · **aplicación de escritorio** · JavaFX · MVC · IntelliJ IDEA (versión indicada en el README) · SQL Server con JDBC (`mssql-jdbc`) y `PreparedStatement` · compilando sin errores.

### Novedades que cambian nuestro plan
1. **Visual Paradigm** (Prácticas 9 y 10): se instala y se aprende. Hay que entregar el archivo `.vpp`; las capturas solas no bastan.
2. **Pruebas de transacciones:** el sistema debe tener al menos una operación con `commit`/`rollback` (Práctica 7). Propuesta: **confirmar una captura del bot con varios ítems** y **registrar el pago de una deuda** (además, crear una actividad con recurrencia); en todos los casos se guarda todo o nada.
3. **Despliegue:** empaquetar un `.jar` ejecutable e instalarlo en **una PC distinta** a la de desarrollo, documentando el paso a paso.
4. **Mantenimiento:** una bitácora de cambios (`CHANGELOG.md`) y el manejo de incidencias con *GitHub Issues*.
5. **Repo público:** el `config.properties` con contraseñas y tokens nunca debe subirse; antes de publicar hay que revisar el historial.
6. **Posicionamiento del bot:** el PDF exige "aplicación de escritorio". Nuestro producto **es la app JavaFX**; el bot de Telegram es un **canal de entrada complementario** que usa el mismo `core` (MVC y DAO). Todo lo que hace el bot también debe poder hacerse desde la app. *Conviene mencionárselo al docente en el avance de la Semana 10.*

---

## 2. Estructura del repositorio para la entrega

La Figura 1 del PDF es una *estructura sugerida*. Nosotros la cumplimos así:

```
StudentSync/                     ← raíz del repositorio (público)
├── core/ desktop/ bot/          ← código fuente Java (equivale a src/; proyecto Maven multimódulo)
├── database/                    ← scripts .sql (DDL, datos, consultas)
├── db-backup/                   ← E1: StudentSync.bak  (o RUTA.txt con el enlace)
├── docs/
│   ├── GrupoN_..._ProyectoSoftware.docx   ← E3
│   ├── GrupoN_..._ProyectoSoftware.pdf    ← E3
│   ├── diagramas/
│   │   ├── StudentSync.vpp                ← E4 (archivo maestro)
│   │   └── exportados/*.png               ← un PNG por diagrama
│   ├── PROYECTO.md · INSTALACION.md · ENTREGA_S15.md
├── CHANGELOG.md                 ← bitácora de cambios (fase de mantenimiento)
├── RESTRICCIONES.md             ← condiciones técnicas del curso
└── README.md                    ← secciones "Backup de la base de datos" y "Versión de IntelliJ IDEA"
```

---

## 3. Plantilla del documento (índice obligatorio) y responsables

**Integrantes** (reemplazar por nombres reales): **I1 Kevin** (coordinador, PO) · **I2** (Scrum Master, bot) · **I3** (BD y DAO) · **I4** (JavaFX Horarios, casos de uso) · **I5** (JavaFX Finanzas/Resumen, IA, requisitos y pruebas).

Cada sección tiene un **responsable** (redacta) y un **revisor** (otro integrante que la revisa antes de cerrarla). Así nadie queda sin una parte visible ni sin revisión.

| # | Sección | Contenido mínimo exigido | Responsable | Revisor | Para |
|---|---|---|---|---|---|
| 1 | Carátula | Logos UNI y FIEE, universidad, facultad, curso CIB02, título, integrantes con su código, docente, fecha | **I1** | I2 | S10 |
| 2 | Índice | Generado automáticamente desde los títulos, con páginas | **I1** | I2 | S10 |
| 3 | Índice de figuras | Automático: diagramas, capturas y gráficos con número y página | **I1** | I2 | S10 |
| 4 | Objetivo | Un párrafo: qué se construyó y para quién, de forma verificable | **I1** | I5 | S10 |
| 5 | Detalle del software | Módulos, alcance, usuarios; tecnologías; **capturas de pantalla** | **I4** (redacción + capturas) | I1 | S10 (y se actualiza al final) |
| 6 | Necesidad que soluciona | Problema real y cómo lo resuelve el software. Recomendado: **mini-encuesta a 10 o más estudiantes** como evidencia | **I5** | I4 | S10 |
| 7 | Metodología y justificación | Scrum + RUP; por qué se ajusta al equipo, al alcance y al tiempo; **relación con los criterios de la Semana 13** | **I2** | I1 | S10 |
| 8.1 | Planificación | **Diagrama de Gantt**: actividades, **responsables** y fechas por semana del ciclo | **I2** | I1 | S15 |
| 8.2 | Requerimientos | RF y RNF **numerados y trazables** al software final + matriz de trazabilidad | **I5** | I3 | S15 |
| 8.3 | Diseño | 7 diagramas UML con su descripción + **fichas de casos de uso** (ver 3.1) | **I4** (custodio del `.vpp`) + todos | I1 | S15 |
| 8.4 | Desarrollo | Implementación por capas (Modelo, Vista, Controlador, DAO), fragmentos de código y decisiones técnicas | **I1** | I3 | S15 |
| 8.5 | Pruebas | Casos de prueba **funcionales, de transacciones y de validaciones**, con su resultado | **I5** | I2 | S15 |
| 8.6 | Despliegue | Empaquetado `.jar` + instalación y ejecución **en otra PC**, incluida la restauración del `.bak` | **I3** | I4 | S15 |
| 8.7 | Mantenimiento | Control de versiones, manejo de incidencias, bitácora y mejoras futuras | **I2** | I5 | S15 |
| 9 | Conclusiones | Mínimo 3: objetivos, dificultades técnicas superadas, aprendizajes | **Todos** (1 o 2 cada uno) → consolida **I1** | — | S15 |
| 10 | Bibliografía | IEEE o APA, **un solo formato** en todo el documento | **Todos** aportan → normaliza **I1** | — | S15 |

### 3.1 Los 7 diagramas UML (E4) y las fichas de casos de uso

Cada integrante modela la parte del sistema que construye. I4 es el **custodio** del archivo maestro `.vpp`.

| Diagrama | Qué modelará en StudentSync | Responsable |
|---|---|---|
| Paquetes | `core` (modelo, datos, seguridad, config), `desktop` (vista, controlador), `bot` (telegram, ia, interpretación) y sus dependencias | **I1** |
| Componentes | App JavaFX, Bot, Core/DAO, SQL Server, API de Telegram, API de Gemini y sus interfaces | **I1** |
| Caso de uso de **negocio** | El proceso real del estudiante: organizar su semana, controlar su dinero, cumplir sus evaluaciones (actores de negocio: Estudiante, Universidad, Fuentes de ingreso) | **I4** |
| Caso de uso del **sistema** | Actores Estudiante, Bot de Telegram y Servicio de IA; frontera; al menos un `include` y un `extend` | **I4** |
| Secuencia | *Registrar exámenes desde una foto*: Estudiante → Bot → Gemini → CapturaBot → confirmación → DAO → BD | **I2** |
| Estados | Ciclo de vida de una **CapturaBot** (Pendiente → Confirmada / Rechazada / Corregida) | **I2** |
| Actividades | *Registrar un gasto*: validación, categoría, presupuesto excedido → alerta | **I3** |

**Fichas de casos de uso** (formato de la Sesión 05: ID y nombre, actor, precondición, flujo básico, flujos alternativos, postcondición, criterio de aceptación). **Cada integrante escribe las fichas de los casos de uso que implementa**, e I4 las unifica:

| Casos de uso (tentativo) | Autor de la ficha |
|---|---|
| CU-01 Iniciar sesión · CU-02 Registrar cuenta | I1 |
| CU-03 Vincular Telegram · CU-04 Registrar por mensaje al bot · CU-05 Confirmar captura | I2 |
| CU-06 Registrar gasto/ingreso · CU-07 Gestionar gastos fijos y deudas | I3 |
| CU-08 Registrar actividad · CU-09 Gestionar tareas · CU-10 Ver horario semanal | I4 |
| CU-11 Ver resumen y balance · CU-12 Definir presupuesto · CU-13 Interpretar foto o voz (IA) | I5 |

### 3.2 Entregables técnicos (E1, E2) y otros

| Tarea | Responsable | Revisor |
|---|---|---|
| E1: `.bak` final + sección "Backup de la base de datos" del README + **prueba de restauración en otra PC** | **I3** | I5 |
| E2: repo público, README final (backup, versión de IntelliJ, cómo ejecutar), revisar que no haya secretos en el historial | **I1** | I2 |
| Transacciones (`commit`/`rollback`) en confirmar captura y en pagar gasto fijo | **I3** (DAO) + **I2** (bot) | I1 |
| `.jar` ejecutable (plugin *maven-shade* con `Launcher`) | **I3** | I4 |
| `CHANGELOG.md` + uso de *Issues* durante el desarrollo | **I2** | — |
| Diapositivas de la sustentación + video de demo de respaldo | **I4** (diseño) + todos | I1 |

---

## 4. Cómo trabajar sin pisarnos

### Documento (.docx)
- Se redacta en **un solo documento compartido en Word Online** (OneDrive o Teams, con cuenta institucional), creado por I1 con la plantilla **ya formateada**:
  - Títulos con los estilos **Título 1 / Título 2** de Word: así el **índice se genera solo**.
  - Cada figura o tabla con **Referencias → Insertar título** ("Figura N."): así el **índice de figuras se genera solo**.
  - Fuente, márgenes y numeración definidos una sola vez por I1.
- Cada integrante escribe **solo en sus secciones** y deja comentarios en las ajenas, sin editarlas.
- En cada hito (S10 y S15), I1 descarga el `.docx`, exporta el PDF, lo renombra y lo sube a `/docs` con un commit.

### Diagramas (.vpp)
El `.vpp` es binario: **si dos personas lo editan a la vez, se pierde trabajo**.
- Cada integrante modela sus diagramas en **su propio archivo** (`docs/diagramas/borradores/<nombre>.vpp`) y lo sube en su rama.
- **I4 integra** los borradores en el maestro `StudentSync.vpp` (*Project → Import → Visual Paradigm Project*) y exporta los PNG. *Probar este flujo de importación apenas se instale Visual Paradigm; si falla, se pasa a turnos con un Issue "🔒 .vpp tomado por …".*
- Nadie más hace commit del maestro.

### Commits (evidencia del historial real)
- **Todos** hacen commits desde **su propia cuenta**: código, scripts `.sql`, borradores `.vpp`, PNG exportados, casos de prueba y `CHANGELOG.md`. El docente revisará que el historial sea real y repartido.
- Se usan ramas `feature/…` y *pull requests* con revisión (sección 12 de `PROYECTO.md`).

### Sustentación oral
Cada integrante expone **lo que construyó y documentó**, así el tiempo y la evidencia de participación quedan parejos:

| Bloque | Expone |
|---|---|
| Problema, objetivo, necesidad (secciones 4 a 6) | I5 |
| Metodología, Gantt, mantenimiento (7, 8.1, 8.7) | I2 |
| Requerimientos y diseño UML (8.2, 8.3) | I4 |
| Arquitectura MVC y desarrollo (8.4) + **demo de la app** | I1 |
| Base de datos, transacciones, pruebas y despliegue (8.5, 8.6) + restauración del `.bak` | I3 |

---

## 5. Cronograma de la documentación (integrado a los sprints)

| Momento | Documento | Diagramas y técnico |
|---|---|---|
| **Ahora → Semana 10** | **Avance A10: secciones 1 a 7** en Word + PDF (I1, I4, I5, I2) | Instalar Visual Paradigm; probar la importación de `.vpp` (I4) |
| Sprint 2 | 8.2 Requerimientos (versión final) · 8.1 Gantt v1 | Casos de uso de negocio y sistema + fichas · Paquetes · Componentes |
| Sprint 3 | 8.4 Desarrollo · 8.5 Pruebas (en curso) | Secuencia · Estados · Actividades · Transacciones implementadas |
| Sprint 4 | 8.5 (resultados) · 8.6 · 8.7 · 9 · 10 · Gantt final | `.jar` + instalación en otra PC · `.bak` final · repo público · ensayo de la sustentación |
| **48 h antes de la entrega** | Revisión cruzada completa + checklist (sección 6) | Restaurar el `.bak` y ejecutar el `.jar` en una PC limpia |

---

## 6. Checklist final (del PDF, sección 3.2)

- [ ] Backup `.bak` restaurable, correspondiente a la versión final — **I3**
- [ ] Repositorio GitHub público, con historial real de commits del equipo — **I1**
- [ ] Carpeta `/db-backup` referenciada en el README, en la sección "Backup de la base de datos" — **I3 / I1**
- [ ] Código en Java, JavaFX, JDK 21, MVC, compilando sin errores (`mvnw clean package`) — **I1**
- [ ] README con la versión de IntelliJ IDEA (2025.3.6.1) — **I1**
- [ ] `.vpp` con los 7 diagramas UML en `/docs` + PNG exportados — **I4**
- [ ] Ficha textual de **cada** caso de uso (formato de la Sesión 05) — **I4 + todos**
- [ ] Documento con la plantilla íntegra, en `.docx` y `.pdf`, con el nombre `GrupoN_ApellidosIntegrantes_ProyectoSoftware` — **I1**
- [ ] Copia del documento en `/docs` del repo — **I1**
- [ ] Casos de prueba funcionales, de transacciones y de validaciones, con resultados — **I5**
- [ ] `.jar` probado en una PC distinta — **I3**
- [ ] Ningún secreto (`config.properties`, tokens, API keys) en el repo ni en su historial — **I1**
