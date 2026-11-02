# Equipo StudentSync — cómo empezar

| ID | Integrante | Rol Scrum | Parte del código | Ficha |
|---|---|---|---|---|
| **I1** | Kevin Huaripata (coordinador) | Product Owner | Núcleo, integración, repositorio, CI | [I1.md](I1.md) |
| **I2** | *(nombre)* | Scrum Master | Bot de Telegram | [I2.md](I2.md) |
| **I3** | *(nombre)* | Desarrollador | Base de datos y DAO | [I3.md](I3.md) |
| **I4** | *(nombre)* | Desarrollador | JavaFX: estructura, Login/Registro y Horarios | [I4.md](I4.md) |
| **I5** | *(nombre)* | Desarrollador | JavaFX: Finanzas y Resumen + IA (Gemini) | [I5.md](I5.md) |

> Reemplazar *(nombre)* por los nombres reales en el primer commit de cada uno: es una buena primera tarea.

## Pasos del primer día
1. Instalar el entorno: [`docs/INSTALACION.md`](../INSTALACION.md).
2. Aceptar la invitación al repositorio de GitHub y clonarlo: `git clone https://github.com/kevinjunhc/StudentSync.git`.
3. Ejecutar `database/01_ddl.sql` y `database/02_datos.sql`, y crear `config.properties`.
4. Comprobar que `mvnw test` pasa y que la app abre.
5. Crear tu rama desde `develop`: `git checkout develop && git checkout -b feature/I3-mi-tarea` (con tu ID).
6. Leer **tu ficha** y empezar por la primera tarea del sprint actual.

## Cómo pedirle ayuda a tu agente de IA
El repositorio incluye [`AGENTS.md`](../../AGENTS.md), y también `CLAUDE.md` y `GEMINI.md`, que lo apuntan. Así el agente conoce las reglas del curso, la arquitectura y quién es dueño de qué. Abre el agente **en la carpeta raíz del repositorio** y empieza así:

```
Soy I3 del equipo StudentSync. Lee AGENTS.md, docs/equipo/I3.md y docs/equipo/CONTRATOS.md.
Vamos a hacer la tarea "ActividadDAO" del Sprint 1. Antes de escribir código,
explícame el plan y qué archivos vas a tocar.
```

Consejos:
- Pide **una tarea a la vez** y revisa el plan antes de aceptarlo.
- Pídele que corra `mvnw test` antes de hacer commit.
- Al terminar, pídele que agregue la entrada en `docs/equipo/notas/<tu ID>.md`.
- **Entiende lo que se sube**: en la sustentación cada uno explicará su parte.

## Archivos de esta carpeta
- `I1.md` … `I5.md`: tareas de cada integrante, sprint por sprint, con criterios de aceptación.
- `CONTRATOS.md`: firmas de los métodos compartidos (quién los hace, quién los usa).
- `notas/`: bitácora técnica de cada integrante (insumo del documento final).
