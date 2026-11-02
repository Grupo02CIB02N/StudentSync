# Contratos entre módulos

Firmas **acordadas** de las clases compartidas. Sirven para que cada integrante programe contra ellas **antes** de que estén implementadas, sin esperar al dueño.

**Reglas**
- Solo el **dueño** implementa y cambia la clase. Para cambiar una firma: Issue → acuerdo con quien la usa → el dueño actualiza este archivo **en el mismo PR** que el código.
- Si una firma todavía no existe en el código, quien la necesita puede usar un *stub* temporal **en su propia rama**, nunca en `develop`.
- ✅ = ya existe en el código base · ⏳ = pendiente (sprint indicado).
- Todos los métodos de DAO lanzan `SQLException` y filtran por `idUsuario` cuando corresponde.

---

## 1. Núcleo — dueño **I1**

### `edu.uni.studentsync.datos.ConexionBD`
| Firma | Estado | Usado por |
|---|---|---|
| `static Connection obtener()` | ✅ | todos los DAO |
| `static void cerrar()` | ✅ | `MainApp.stop()` |
| `static <T> T enTransaccion(OperacionSQL<T> operacion)`: ejecuta la operación con `autoCommit=false`; hace `commit` si termina bien y `rollback` + relanza si falla. Si ya hay una transacción abierta, se une a ella | ✅ | I2 (confirmar varios ítems), I3 (pago de deuda, actividad con recurrencia) |
| `@FunctionalInterface interface OperacionSQL<T> { T ejecutar(Connection con) throws SQLException; }` (archivo propio en `datos`) | ✅ | ídem |

### `UsuarioDAO`
| Firma | Estado | Usado por |
|---|---|---|
| `Usuario autenticar(String usuario, char[] clave)` → `null` si no coincide | ✅ | I4 (Login) |
| `int registrar(String usuario, String nombres, String email, char[] clave)` | ✅ | I4 (Registro) |
| `boolean existe(String usuario, String email)` | ✅ | I4 (Registro) |

### `VinculoTelegramDAO`
| Firma | Estado | Usado por |
|---|---|---|
| `String generarCodigo(int idUsuario)` | ✅ | I4 (menú Cuenta) |
| `boolean vincular(String codigo, long chatId)` | ✅ | I2 |
| `Integer buscarUsuarioPorChat(long chatId)` | ✅ | I2 |
| `Long buscarChatPorUsuario(int idUsuario)` → `null` si no está vinculado | ✅ | I2 (recordatorios) |

### `CapturaBotDAO` + modelo `CapturaBot`
Modelo: `new CapturaBot(idUsuario, TipoEntrada, archivoUnicoId, textoUsuario, jsonInterpretado, Procesador, tokensEntrada, tokensSalida)` con los enums `CapturaBot.TipoEntrada` (`Texto`, `Imagen`, `Voz`), `CapturaBot.Procesador` (`Local`, `IA`, `Cache`) y `CapturaBot.Estado`. El texto de más de 500 caracteres se recorta.

| Firma | Estado | Usado por |
|---|---|---|
| `int registrar(CapturaBot c)`: guarda tipo de entrada, `archivoUnicoId`, texto, JSON, `procesadoPor`, tokens; estado `Pendiente` | ✅ | I2 |
| `void resolver(int idCaptura, String estado)`: `Confirmada`, `Rechazada` o `Corregida` + `fechaResolucion`. Solo cambia capturas `Pendiente`; otro estado → `IllegalArgumentException` | ✅ | I2 |
| `CapturaBot buscarPorArchivo(int idUsuario, String archivoUnicoId)` (caché, 0 tokens): la más reciente no `Rechazada`; `null` si el archivo es nuevo | ✅ | I2 |
| `int contarLlamadasIAHoy(int idUsuario)` (cuota diaria): solo `procesadoPor = 'IA'` | ✅ | I2 |

### Modelo (`edu.uni.studentsync.modelo`)
Las clases existentes (`Usuario`, `Categoria`, `Actividad` → `Clase`/`Examen`/`Evento`, `Movimiento` → `Ingreso`/`Gasto`, `Origen`) son de **I1**. Las clases nuevas las crea el dueño del DAO correspondiente. Para cambiar una clase existente, avisar a I1.

---

## 2. Datos del dominio — dueño **I3** (también dueño de `database/`)

### `CategoriaDAO`
| Firma | Estado | Usado por |
|---|---|---|
| `List<Categoria> listar(int idUsuario, Categoria.Ambito ambito)` | ✅ | I4, I5 (combos) |
| `int registrar(Categoria c)`: color `null` → `#4A6FA5` | ✅ | I4, I5 |
| `List<String> nombres(int idUsuario)` | ✅ | I5 (contexto de la IA) |
| `Integer buscarIdPorNombre(int idUsuario, Categoria.Ambito ambito, String nombre)` → `null` si no existe (sin distinguir mayúsculas) | ✅ | I2 (bot) |

### `ActividadDAO`
Lee `tipo` y crea la subclase correcta (`Clase`, `Examen`, `Evento`). Columnas por subclase: `Clase` → `curso` (`setCurso`), `lugar` (aula), `docente`; `Examen` → `curso`, `lugar` (`setLugar`), `pesoPorcentaje`; `Evento` → `lugar`. Todas: `recordatorioMin`, `idRecurrencia` y `color` (`#RRGGBB` o `null` = automático por curso; `setColor` valida el formato) en `Actividad`.

| Firma | Estado | Usado por |
|---|---|---|
| `int registrar(Actividad a)` | ✅ | I4, I2 |
| `void actualizar(Actividad a)` | ✅ | I4 |
| `void eliminar(int idUsuario, int idActividad)`: en transacción, borra también la `Recurrencia` si ya no se usa | ✅ | I4 |
| `Actividad buscar(int idUsuario, int idActividad)`: la fila guardada (para una serie, la primera ocurrencia) o `null` | ✅ | I4 (editar) |
| `void actualizarConRecurrencia(Actividad a, Recurrencia r)`: edita la serie en transacción (`r = null` quita la repetición) | ✅ | I4 (editar) |
| `List<Actividad> listarEntre(int idUsuario, LocalDateTime desde, LocalDateTime hasta)`, **incluye las ocurrencias de las recurrentes** | ✅ (cada ocurrencia conserva el id de la serie) | I4 (Horarios), I5 (Resumen) |
| `int registrarConRecurrencia(Actividad a, Recurrencia r)`, en **transacción** | ✅ | I4, I2 |
| `List<Actividad> conRecordatorioEntre(LocalDateTime desde, LocalDateTime hasta)` (todos los usuarios): ocurrencias cuyo aviso (`inicio − recordatorioMin`) cae en el rango | ✅ | I2 (recordatorios) |

### `TareaDAO` + modelo `Tarea`
Modelo: `new Tarea(idUsuario, titulo, fechaLimite)` (`fechaLimite` puede ser `null`), `estaVencida(ahora)`. Recurrencia: `Recurrencia.semanal(Set<DayOfWeek>, fechaFin)` o `new Recurrencia(Frecuencia, intervalo, diasSemana, fechaFin)`; `fechasEntre(inicioSerie, desde, hasta)`. `RecurrenciaDAO.buscarPorActividad(idUsuario, idActividad)` para el formulario de edición.

| Firma | Estado | Usado por |
|---|---|---|
| `int registrar(Tarea t)` | ✅ | I4, I2 |
| `List<Tarea> listarPendientes(int idUsuario)`: con fecha primero, la más próxima arriba | ✅ | I4 |
| `void marcarCompletada(int idUsuario, int idTarea, boolean completada)` | ✅ | I4 |
| `void eliminar(int idUsuario, int idTarea)` | ✅ | I4 |
| `List<Tarea> listarVencidas(int idUsuario)` | ✅ | I5 (Resumen) |

### `MovimientoDAO`
| Firma | Estado | Usado por |
|---|---|---|
| `int registrar(Movimiento m)` | ✅ | I2, I5 |
| `BigDecimal balanceDelMes(int idUsuario, YearMonth mes)` | ✅ | I5 |
| `List<Movimiento> listarDelMes(int idUsuario, YearMonth mes)`: del más reciente al más antiguo | ✅ | I5 |
| `void eliminar(int idUsuario, int idMovimiento)` | ✅ | I5 |
| `Map<String, BigDecimal> gastoPorCategoria(int idUsuario, YearMonth mes)`: de mayor a menor; "Sin categoría" para los gastos sin una | ✅ | I5 (gráfico) |

### `GastoFijoDAO`, `DeudaDAO`, `PresupuestoDAO` + modelos
| Firma | Estado | Usado por |
|---|---|---|
| `GastoFijoDAO`: `listar(int idUsuario)`, `registrar(GastoFijo g)`, `desactivar(int idUsuario, int id)` | ✅ | I5 |
| `DeudaDAO`: `listar(int idUsuario)`, `registrar(Deuda d)` | ✅ | I5 |
| `DeudaDAO.registrarPago(int idUsuario, int idDeuda, BigDecimal monto, LocalDate fecha)`, en **transacción**: suma a `montoPagado`, inserta un `Gasto` y, si se completa, pasa a `Pagada`. Devuelve el `Deuda.Estado` final; sobrecarga con `metodoPago` | ✅ | I5 |
| `PresupuestoDAO`: `guardar(Presupuesto p)` (inserta o actualiza), `List<Presupuesto> listarExcedidos(int idUsuario, YearMonth mes)`, `listar(idUsuario, mes)` y `eliminar(idUsuario, id)`; cada presupuesto trae `nombreCategoria` y `gastado` | ✅ | I5, I2 (alerta) |

---

## 3. Bot — dueño **I2** (interpretación) e **I5** (IA)

| Clase | Firma | Dueño | Estado |
|---|---|---|---|
| `ParserLocal` | `Optional<Interpretacion> interpretar(String texto, LocalDate hoy)` | I2 | ✅ |
| `Interpretacion` / `Interpretacion.Item` | campos JSON cortos: `t, ti, m, f, hi, hf, c, cat, rep` y `d` | I2 + I5 (cambiarlos obliga a cambiar `PromptsIA.esquema()`) | ✅ |
| `GeminiClient` | `Resultado interpretar(String contexto, String textoUsuario, byte[] archivo, String mimeType)` | I5 | ✅ |
| `PromptsIA` | `String contexto(LocalDate hoy, List<String> categorias)`, `JsonObject esquema()` | I5 | ✅ |
| `TelegramApi` | `obtenerActualizaciones`, `enviarMensaje`, `descargarArchivo`, `elegirFoto` | I2 | ✅ |

## 4. Escritorio — dueños **I4** (estructura y Horarios) e **I5** (Finanzas y Resumen)

| Elemento | Contrato | Dueño |
|---|---|---|
| `Sesion.getUsuario()` | usuario logueado (lanza excepción si no hay sesión) | I4 |
| `PrincipalController` | menú y método `mostrar("Vista.fxml")` para cargar una vista en el centro. Agregar una opción de menú → pedirlo a I4 | I4 |
| `MainApp.RUTA_VISTAS` | carpeta de los FXML | I4 |
| `estilos.css` ✅ | hoja de estilos común, aplicada por `MainApp` a toda escena; clases: `titulo`, `subtitulo`, `tarjeta`, `boton-primario`, `mensaje-error`, `monto-positivo`, `monto-negativo`, `texto-suave` | I4 |
| `MainApp.abrirDialogo(ventana, vista, titulo, preparar)` ✅ | abre un FXML como ventana modal y devuelve su controlador | I4 |
| `Resumen.fxml` / `ResumenController`, `Finanzas.fxml` / `FinanzasController` | — | I5 |
