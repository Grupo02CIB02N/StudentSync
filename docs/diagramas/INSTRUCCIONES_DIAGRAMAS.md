# Tarea: diagramas UML de StudentSync en Visual Paradigm (Entregable 4)

> Para: el integrante encargado de los diagramas · Coordinador: Kevin (I1)
> **Sin este archivo `.vpp` el proyecto no se evalúa** (especificación de la Semana 15, sección 2.4).

## 1. Qué hay que entregar

| # | Qué | Dónde (dentro del repositorio) |
|---|---|---|
| 1 | Proyecto de Visual Paradigm con **todos** los diagramas | `docs/diagramas/StudentSync.vpp` |
| 2 | Un PNG por diagrama (para insertarlos en el documento) | `docs/diagramas/exportados/` con los nombres de la tabla de abajo |

No hace falta que redactes las fichas de casos de uso ni las descripciones: ya están en
[`FICHAS_CASOS_DE_USO.md`](FICHAS_CASOS_DE_USO.md) y Kevin las pone en el documento.
**El contenido exacto de cada diagrama** (elementos, relaciones y un código PlantUML de referencia) está en
[`GUIA_DIAGRAMAS.md`](GUIA_DIAGRAMAS.md). Tu trabajo es **dibujarlos en Visual Paradigm** fieles a esa guía.

| # | Diagrama | Nombre del PNG | Tiempo aprox. |
|---|---|---|---|
| 1 | Paquetes | `01_paquetes.png` | 10 min |
| 2 | Caso de uso de negocio | `02_cu_negocio.png` | 10 min |
| 3 | Casos de uso del sistema (17 CU, con `<<include>>` y `<<extend>>`) | `03_cu_sistema.png` | 20 min |
| 4a | Secuencia: Iniciar sesión | `04a_seq_login.png` | 15 min |
| 4b | Secuencia: Registrar exámenes desde una foto (bot) | `04b_seq_foto_bot.png` | 20 min |
| 4c | Secuencia: Registrar pago de una deuda | `04c_seq_pago_deuda.png` | 15 min |
| 5a | Actividades: Registrar un gasto | `05a_act_registrar_gasto.png` | 10 min |
| 5b | Actividades: Procesar un mensaje en el bot | `05b_act_mensaje_bot.png` | 15 min |
| 6 | Clases | `06_clases.png` | 15 min (automático) |
| 7 | Dominio E/R | `07_er.png` | 10 min (automático) |
| 8 | Despliegue | `08_despliegue.png` | 10 min |
| 9 | Estados (CapturaBot) | `09_estados_captura.png` | 5 min |
| 10 | Componentes | `10_componentes.png` | 10 min |

Los nombres de clases, tablas, actores y CU deben ser **exactamente** los de la guía: el docente los compara con el
código y con el documento.

## 2. Preparación (una vez)

```powershell
git clone https://github.com/Grupo02CIB02N/StudentSync.git
cd StudentSync
git checkout -b feature/diagramas-uml
```
Si ya lo tienes clonado: `git checkout main`, `git pull` y luego crea la rama.

En Visual Paradigm: **Project → New**, nombre `StudentSync`, y **Save as** en `docs/diagramas/StudentSync.vpp`.
Crea un diagrama por cada fila de la tabla, con el **mismo nombre** (por ejemplo «03 Casos de uso del sistema»).

## 3. Atajos para ir rápido

### Diagramas que se generan solos (6 y 7)
- **Clases:** *Tools → Code → Instant Reverse…* → lenguaje **Java** → agrega la carpeta `core/src/main/java`.
  Luego crea un diagrama de clases y arrastra desde el *Model Explorer* las clases del paquete `modelo`, más
  `ConexionBD`, `UsuarioDAO`, `ActividadDAO`, `MovimientoDAO` y `DeudaDAO`. Oculta *getters/setters* para que se lea.
- **E/R:** restaura la base desde `db-backup/StudentSync.bak` (instrucciones en el README) y usa
  *Tools → DB → Reverse Database…* → SQL Server → base `StudentSync`. Si tu edición no tiene esa opción, dibújalo con la
  tabla de claves foráneas de la guía (11 tablas).

Los nombres de los menús pueden variar un poco según la versión; si no los encuentras, busca «Instant Reverse» o
«Reverse Database» en la ayuda de Visual Paradigm.

### Usar IA para el resto (opcional)
- **IA dentro de Visual Paradigm:** *Tools → AI Diagram Generation* (o *Tools → Chatbot*). Genera diagramas nativos
  y editables a partir de texto. Puedes pegarle la sección del diagrama de `GUIA_DIAGRAMAS.md`.
  **Requisitos:** según Visual Paradigm, necesita la **edición Professional o superior** (sirve la **prueba gratuita de
  30 días**) y **conexión a internet**. La *Community Edition* probablemente no la incluye.
- **Importar el PlantUML de la guía:** algunas guías de Visual Paradigm mencionan *Tools → Import → PlantUML*. No está
  confirmado para todas las versiones: pruébalo con un diagrama; si no aparece, dibújalo a mano.
- **Revisa todo lo que genere la IA** contra la guía: nombres, multiplicidades, `<<include>>`/`<<extend>>`. Un diagrama
  que no coincide con el código es peor que no tenerlo.

## 4. Exportar las imágenes

*Project → Export → Diagrams as Image…* → formato **PNG** → carpeta `docs/diagramas/exportados/`. Renombra cada archivo
como en la tabla. Revisa que se lean bien (texto legible al 100 %, sin elementos cortados).

## 5. Subir tu trabajo (con tu propia cuenta de GitHub)

```powershell
git add docs/diagramas/StudentSync.vpp docs/diagramas/exportados
git commit -m "docs: diagramas UML en Visual Paradigm y exportaciones (E4)"
git push -u origin feature/diagramas-uml
```
Luego abre un *pull request* hacia `main` en GitHub y avisa a Kevin para revisarlo. No subas archivos `*.vpp.bak_*`
ni `*.vpp.lck` (ya están en `.gitignore`).

## 6. Lista de verificación antes de avisar

- [ ] `docs/diagramas/StudentSync.vpp` abre sin errores y contiene los 13 diagramas de la tabla.
- [ ] Hay 13 PNG en `docs/diagramas/exportados/` con los nombres indicados.
- [ ] El de casos de uso tiene los 17 CU (CU-01 a CU-17), el actor **Estudiante** y los actores **Servicio de IA** y **Temporizador**, con sus `<<include>>` y `<<extend>>`.
- [ ] Los nombres coinciden con la guía y con el código.
- [ ] El commit está hecho con **tu** cuenta y el *pull request* está abierto.
