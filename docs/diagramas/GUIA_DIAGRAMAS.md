# Guía para modelar los diagramas UML de StudentSync en Visual Paradigm (E4)

Archivo maestro: **`docs/diagramas/StudentSync.vpp`** · Exportaciones: **`docs/diagramas/exportados/NN_nombre.png`**.

La especificación de la Semana 15 pide, como mínimo: paquetes, caso de uso de negocio, casos de uso, secuencia,
actividades, clases, dominio (E/R) y despliegue. La tabla de la Figura 2 menciona además **estados** y **componentes**.
Para no arriesgar la nota se modelan **los 10**. Todos describen el software tal como está en `main` (v1.0.0).

Cada diagrama trae: qué debe mostrar, la lista de elementos y relaciones, y un bloque **PlantUML** de referencia.
El PlantUML sirve como plano exacto para dibujarlo en Visual Paradigm (y como respaldo, se puede renderizar en
<https://www.plantuml.com/plantuml> o con el plugin PlantUML de IntelliJ). **Lo que se entrega es el `.vpp`.**

| # | Diagrama | Archivo exportado | Cómo hacerlo más rápido en Visual Paradigm |
|---|---|---|---|
| 1 | Paquetes | `01_paquetes.png` | Dibujar (9 paquetes) |
| 2 | Caso de uso de negocio | `02_cu_negocio.png` | Dibujar (estereotipo *business*) |
| 3 | Casos de uso del sistema | `03_cu_sistema.png` | Dibujar + fichas en `FICHAS_CASOS_DE_USO.md` |
| 4 | Secuencia (3) | `04a_seq_login.png`, `04b_seq_foto_bot.png`, `04c_seq_pago_deuda.png` | Dibujar |
| 5 | Actividades (2) | `05a_act_registrar_gasto.png`, `05b_act_mensaje_bot.png` | Dibujar |
| 6 | Clases | `06_clases.png` | **Tools → Code → Instant Reverse → Java** sobre `core/src/main/java` y luego arrastrar las clases del paquete `modelo` + `datos` al diagrama |
| 7 | Dominio (E/R) | `07_er.png` | **Tools → DB → Reverse Database** (SQL Server, base `StudentSync`) — si la edición no lo permite, dibujar con la tabla de abajo |
| 8 | Despliegue | `08_despliegue.png` | Dibujar |
| 9 | Estados | `09_estados_captura.png` | Dibujar |
| 10 | Componentes | `10_componentes.png` | Dibujar |

Exportar: *Project → Export → Diagrams as Image* (PNG, 150–200 dpi) a `docs/diagramas/exportados/`.

---

## 1. Diagrama de paquetes

Tres módulos Maven; `desktop` y `bot` dependen de `core`; dentro de `core`, `datos` depende de `modelo`, `config`.

```plantuml
@startuml
package "core" {
  package "edu.uni.studentsync.modelo" as modelo
  package "edu.uni.studentsync.datos" as datos
  package "edu.uni.studentsync.seguridad" as seguridad
  package "edu.uni.studentsync.config" as config
}
package "desktop" {
  package "edu.uni.studentsync.desktop.controlador" as controlador
  package "vista (FXML + CSS)" as vista
}
package "bot" {
  package "edu.uni.studentsync.bot.telegram" as telegram
  package "edu.uni.studentsync.bot.interpretacion" as interpretacion
  package "edu.uni.studentsync.bot.ia" as ia
}
datos ..> modelo
datos ..> config
vista ..> controlador
controlador ..> modelo
controlador ..> datos
controlador ..> seguridad
interpretacion ..> modelo
ia ..> interpretacion
ia ..> config
telegram ..> config
telegram ..> datos : RegistradorBot / BotMain
@enduml
```

## 2. Caso de uso de negocio

Muestra el **proceso real** del estudiante, sin el software. Actores de negocio y casos de uso de negocio
(en Visual Paradigm: *Business Use Case* / *Business Actor*).

| Actor de negocio | Caso de uso de negocio |
|---|---|
| Estudiante universitario | Organizar la semana académica · Cumplir evaluaciones y entregas · Controlar el dinero personal · Pagar compromisos (gastos fijos y deudas) |
| Universidad (FIEE-UNI) | Publica horarios y cronogramas de evaluación (→ Organizar la semana, Cumplir evaluaciones) |
| Fuente de ingresos (familia, trabajo, becas) | Entrega ingresos (→ Controlar el dinero) |
| Acreedor / proveedor de servicios | Cobra deudas y servicios (→ Pagar compromisos) |

```plantuml
@startuml
left to right direction
actor "Estudiante universitario" as E <<business>>
actor "Universidad (FIEE-UNI)" as U <<business>>
actor "Fuente de ingresos" as F <<business>>
actor "Acreedor / proveedor" as A <<business>>
rectangle "Vida académica y financiera del estudiante" {
  usecase "Organizar la semana académica" as N1 <<business>>
  usecase "Cumplir evaluaciones y entregas" as N2 <<business>>
  usecase "Controlar el dinero personal" as N3 <<business>>
  usecase "Pagar compromisos\n(gastos fijos y deudas)" as N4 <<business>>
}
E --> N1
E --> N2
E --> N3
E --> N4
U --> N1
U --> N2
F --> N3
A --> N4
N4 .> N3 : <<include>>
@enduml
```

## 3. Casos de uso del sistema

Actor principal: **Estudiante**. Actores secundarios: **Servicio de IA (Google Gemini)** y **Temporizador** (reloj del
bot que dispara los recordatorios). Frontera: «StudentSync». Las fichas de cada CU están en
[`FICHAS_CASOS_DE_USO.md`](FICHAS_CASOS_DE_USO.md) y deben ir en la sección 8.3 del documento.

```plantuml
@startuml
left to right direction
actor Estudiante
actor "Servicio de IA\n(Google Gemini)" as IA
actor Temporizador
rectangle StudentSync {
  usecase "CU-01 Registrar cuenta" as CU01
  usecase "CU-02 Iniciar sesión" as CU02
  usecase "CU-03 Consultar resumen del mes" as CU03
  usecase "CU-04 Gestionar actividades" as CU04
  usecase "CU-05 Definir repetición semanal" as CU05
  usecase "CU-06 Consultar horario\n(semanal y mensual)" as CU06
  usecase "CU-07 Gestionar tareas" as CU07
  usecase "CU-08 Registrar y editar movimientos" as CU08
  usecase "CU-09 Gestionar gastos fijos" as CU09
  usecase "CU-10 Gestionar deudas y registrar pagos" as CU10
  usecase "CU-11 Definir presupuestos" as CU11
  usecase "CU-12 Vincular Telegram" as CU12
  usecase "CU-13 Registrar por mensaje al bot\n(texto, foto o voz)" as CU13
  usecase "CU-14 Confirmar o corregir captura" as CU14
  usecase "CU-15 Interpretar con IA" as CU15
  usecase "CU-16 Consultar agenda y saldo\ndesde el bot" as CU16
  usecase "CU-17 Enviar recordatorios" as CU17
}
Estudiante --> CU01
Estudiante --> CU02
Estudiante --> CU03
Estudiante --> CU04
Estudiante --> CU06
Estudiante --> CU07
Estudiante --> CU08
Estudiante --> CU09
Estudiante --> CU10
Estudiante --> CU11
Estudiante --> CU12
Estudiante --> CU13
Estudiante --> CU16
CU05 .> CU04 : <<extend>>
CU13 .> CU14 : <<include>>
CU15 .> CU13 : <<extend>>
CU15 --> IA
Temporizador --> CU17
@enduml
```

> `<<include>>`: toda captura del bot pasa obligatoriamente por la confirmación (CU-14).
> `<<extend>>`: la IA (CU-15) solo interviene cuando el parser local no entiende el mensaje o es foto/voz;
> la repetición semanal (CU-05) solo cuando el usuario marca «Repetir».

## 4. Diagramas de secuencia

### 4a. Iniciar sesión (MVC + DAO)

```plantuml
@startuml
actor Estudiante
boundary "Login.fxml" as V
control LoginController as C
entity UsuarioDAO as D
participant Seguridad as S
database "SQL Server" as BD
Estudiante -> V : usuario y contraseña
V -> C : onIngresar()
C -> C : validar campos vacíos
C -> D : autenticar(usuario, clave)
D -> BD : SELECT ... WHERE usuario = ? (PreparedStatement)
BD --> D : claveHash, sal
D -> S : verificarClave(clave, sal, claveHash)
S --> D : true / false
alt credenciales válidas
  D --> C : Usuario
  C -> C : Sesion.iniciar(usuario)
  C -> V : abrir Principal.fxml (Resumen)
else inválidas
  D --> C : null
  C -> V : "Usuario o contraseña incorrectos" (mensaje genérico)
end
@enduml
```

### 4b. Registrar exámenes desde una foto (bot + IA + confirmación)

```plantuml
@startuml
actor Estudiante
participant "App Telegram" as T
participant BotMain as B
participant CapturaBotDAO as CD
participant GeminiClient as G
participant "Google Gemini" as IA
participant RegistradorBot as R
participant ConexionBD as CX
database "SQL Server" as BD
Estudiante -> T : envía foto del cronograma
T -> B : getUpdates (long polling)
B -> CD : buscarPorArchivo(file_unique_id)
alt ya procesada (caché)
  CD --> B : captura previa (0 tokens)
else nueva
  B -> CD : contarLlamadasIAHoy(idUsuario)
  B -> G : interpretar(contexto, foto)
  G -> IA : generateContent (JSON schema)
  IA --> G : JSON con exámenes + tokens
  G --> B : Interpretacion
end
B -> CD : registrar(captura Pendiente)
B -> T : "Entendí: 4 exámenes ... ¿Confirmas?"
Estudiante -> T : "sí"
T -> B : mensaje
B -> R : registrar(interpretacion, idUsuario)
R -> CX : enTransaccion(...)
CX -> BD : INSERT Actividad x4 (origen = Bot)
alt todo correcto
  CX -> BD : COMMIT
else algún error
  CX -> BD : ROLLBACK (no queda ninguno)
end
B -> CD : resolver(idCaptura, Confirmada)
B -> T : "Listo: 4 registros guardados"
@enduml
```

### 4c. Registrar el pago de una deuda (transacción)

```plantuml
@startuml
actor Estudiante
boundary "Deudas.fxml" as V
control DeudasController as C
entity DeudaDAO as D
participant ConexionBD as CX
database "SQL Server" as BD
Estudiante -> V : monto del pago
V -> C : onRegistrarPago()
C -> D : registrarPago(idUsuario, idDeuda, monto, fecha, metodo)
D -> CX : enTransaccion
CX -> BD : SELECT deuda (bloqueo de fila)
D -> D : deuda.validarPago(monto)  (> 0 y ≤ saldo)
CX -> BD : UPDATE Deuda SET montoPagado += ?, estado
CX -> BD : INSERT Movimiento (Gasto "Pago de deuda")
alt ambos correctos
  CX -> BD : COMMIT
  D --> C : Estado (Pendiente / Pagada)
  C -> V : refrescar tabla y barra de avance
else error
  CX -> BD : ROLLBACK
  C -> V : "No se pudo registrar el pago" (genérico)
end
@enduml
```

## 5. Diagramas de actividades

### 5a. Registrar un gasto en la aplicación

```plantuml
@startuml
start
:Abrir Finanzas y pulsar "+ Gasto";
:Ingresar monto, fecha, descripción, categoría y método de pago;
if (¿Monto válido y > 0?) then (no)
  :Mostrar "Ingrese un monto válido";
  stop
else (sí)
endif
if (¿Edición de un movimiento existente?) then (sí)
  :MovimientoDAO.actualizar();
else (no)
  :MovimientoDAO.registrar();
endif
:Recalcular totales y balance del mes;
if (¿La categoría supera su presupuesto?) then (sí)
  :Mostrar el presupuesto como excedido en Resumen;
endif
stop
@enduml
```

### 5b. Procesar un mensaje en el bot (ahorro de tokens)

```plantuml
@startuml
start
:Recibir mensaje de Telegram;
if (¿Chat vinculado?) then (no)
  :Pedir /vincular CODIGO;
  stop
endif
if (¿Es comando /hoy, /manana, /semana, /tareas, /saldo, /menu?) then (sí)
  :Responder al instante (0 tokens);
  stop
endif
if (¿Texto simple que entiende el ParserLocal?) then (sí)
  :Interpretar localmente (0 tokens);
else (no)
  if (¿Foto o voz ya procesada (caché)?) then (sí)
    :Reutilizar interpretación (0 tokens);
  else (no)
    if (¿Cuota diaria de IA agotada?) then (sí)
      :Avisar que la cuota se agotó;
      stop
    endif
    :Consultar Gemini (JSON estructurado);
  endif
endif
:Guardar CapturaBot (Pendiente);
:Mostrar lo que entendió y pedir confirmación;
switch (Respuesta del usuario)
case (sí)
  :Registrar todo en una transacción;
  :Captura Confirmada / Corregida;
case (no)
  :Captura Rechazada;
case (corrige: ...)
  :Aplicar corrección y volver a mostrar;
endswitch
stop
@enduml
```

## 6. Diagrama de clases

Incluir el paquete `modelo` completo (con la herencia), `ConexionBD` y los DAO principales. Atributos y métodos
reales del código (Instant Reverse los trae; ocultar los *getters/setters* para que se lea).

```plantuml
@startuml
abstract class Actividad {
  -idActividad: int
  -idUsuario: int
  -titulo: String
  -inicio: LocalDateTime
  -fin: LocalDateTime
  -idCategoria: Integer
  -idRecurrencia: Integer
  -recordatorioMin: Integer
  -origen: Origen
  -color: String
}
class Clase { -curso: String; -aula: String; -docente: String }
class Examen { -curso: String; -pesoPorcentaje: Integer; -lugar: String }
class Evento { -lugar: String }
Actividad <|-- Clase
Actividad <|-- Examen
Actividad <|-- Evento

abstract class Movimiento {
  -idMovimiento: int
  -idUsuario: int
  -monto: BigDecimal
  -fecha: LocalDate
  -descripcion: String
  -idCategoria: Integer
  -origen: Origen
}
class Ingreso
class Gasto { -metodoPago: String }
Movimiento <|-- Ingreso
Movimiento <|-- Gasto

class Usuario { -idUsuario: int; -usuario: String; -nombres: String; -email: String }
class Categoria { -idCategoria: int; -nombre: String; -ambito: Ambito; -color: String }
class Recurrencia { -frecuencia: Frecuencia; -intervalo: int; -diasSemana: Integer; -fechaFin: LocalDate }
class Tarea { -titulo: String; -fechaLimite: LocalDateTime; -completada: boolean; -origen: Origen }
class GastoFijo { -descripcion: String; -monto: BigDecimal; -diaPago: int }
class Deuda { -acreedor: String; -montoTotal: BigDecimal; -montoPagado: BigDecimal; -fechaVencimiento: LocalDate; -estado: Estado }
class Presupuesto { -mes: YearMonth; -montoLimite: BigDecimal; -gastado: BigDecimal }
class CapturaBot { -tipoEntrada: TipoEntrada; -procesadoPor: Procesador; -tokensEntrada: int; -tokensSalida: int; -estado: Estado }
enum Origen { Manual; Bot }

Usuario "1" -- "*" Actividad
Usuario "1" -- "*" Movimiento
Usuario "1" -- "*" Tarea
Usuario "1" -- "*" Categoria
Usuario "1" -- "*" GastoFijo
Usuario "1" -- "*" Deuda
Usuario "1" -- "*" Presupuesto
Usuario "1" -- "*" CapturaBot
Actividad "*" --> "0..1" Recurrencia
Actividad "*" --> "0..1" Categoria
Movimiento "*" --> "0..1" Categoria
Presupuesto "*" --> "1" Categoria

class ConexionBD <<Singleton>> {
  +{static} obtener(): Connection
  +{static} enTransaccion(op): T
}
class UsuarioDAO { +autenticar(); +registrar(); +existe() }
class ActividadDAO { +registrar(); +registrarConRecurrencia(); +actualizar(); +eliminar(); +listarEntre() }
class MovimientoDAO { +registrar(); +actualizar(); +listarDelMes(); +balanceDelMes(); +gastoPorCategoria() }
class DeudaDAO { +registrar(); +registrarPago(); +actualizarDatos() }
UsuarioDAO ..> ConexionBD
ActividadDAO ..> ConexionBD
MovimientoDAO ..> ConexionBD
DeudaDAO ..> ConexionBD
UsuarioDAO ..> Usuario
ActividadDAO ..> Actividad
MovimientoDAO ..> Movimiento
DeudaDAO ..> Deuda
@enduml
```

## 7. Diagrama de dominio (E/R)

11 tablas de `database/01_ddl.sql`. Claves foráneas reales (todas con su restricción en la BD):

| Tabla hija | Columna | Tabla padre |
|---|---|---|
| Actividad | idUsuario · idCategoria · idRecurrencia | Usuario · Categoria · Recurrencia |
| Tarea | idUsuario · idCategoria | Usuario · Categoria |
| Movimiento | idUsuario · idCategoria · idGastoFijo | Usuario · Categoria · GastoFijo |
| GastoFijo | idUsuario · idCategoria | Usuario · Categoria |
| Presupuesto | idUsuario · idCategoria | Usuario · Categoria |
| Categoria | idUsuario | Usuario |
| Deuda | idUsuario | Usuario |
| CapturaBot | idUsuario | Usuario |
| VinculoTelegram | idUsuario (UNIQUE) | Usuario |

```plantuml
@startuml
hide circle
entity Usuario { *idUsuario : INT <<PK>> -- usuario : VARCHAR(30) <<UQ>> ; email <<UQ>> ; claveHash ; sal ; activo ; fechaRegistro }
entity VinculoTelegram { *idVinculo <<PK>> -- idUsuario <<FK,UQ>> ; chatId BIGINT ; codigo ; codigoExpira ; fechaVinculo }
entity Categoria { *idCategoria <<PK>> -- idUsuario <<FK>> ; nombre ; ambito (Actividad|Finanzas) ; color }
entity Recurrencia { *idRecurrencia <<PK>> -- frecuencia ; intervalo ; diasSemana ; fechaFin }
entity Actividad { *idActividad <<PK>> -- idUsuario <<FK>> ; idCategoria <<FK>> ; idRecurrencia <<FK>> ; tipo (Clase|Examen|Evento) ; titulo ; inicio ; fin ; origen ; color }
entity Tarea { *idTarea <<PK>> -- idUsuario <<FK>> ; idCategoria <<FK>> ; titulo ; fechaLimite ; completada ; fechaCompletada }
entity Movimiento { *idMovimiento <<PK>> -- idUsuario <<FK>> ; idCategoria <<FK>> ; idGastoFijo <<FK>> ; tipo (Ingreso|Gasto) ; monto DECIMAL(10,2) ; fecha }
entity GastoFijo { *idGastoFijo <<PK>> -- idUsuario <<FK>> ; idCategoria <<FK>> ; descripcion ; monto ; diaPago (1-31) }
entity Deuda { *idDeuda <<PK>> -- idUsuario <<FK>> ; acreedor ; montoTotal ; montoPagado ; fechaVencimiento ; estado }
entity Presupuesto { *idPresupuesto <<PK>> -- idUsuario <<FK>> ; idCategoria <<FK>> ; anio ; mes ; montoLimite }
entity CapturaBot { *idCaptura <<PK>> -- idUsuario <<FK>> ; tipoEntrada ; procesadoPor ; tokensEntrada ; tokensSalida ; estado }
Usuario ||--o| VinculoTelegram
Usuario ||--o{ Categoria
Usuario ||--o{ Actividad
Usuario ||--o{ Tarea
Usuario ||--o{ Movimiento
Usuario ||--o{ GastoFijo
Usuario ||--o{ Deuda
Usuario ||--o{ Presupuesto
Usuario ||--o{ CapturaBot
Recurrencia |o--o{ Actividad
Categoria |o--o{ Actividad
Categoria |o--o{ Tarea
Categoria |o--o{ Movimiento
Categoria |o--o{ GastoFijo
Categoria ||--o{ Presupuesto
GastoFijo |o--o{ Movimiento
@enduml
```

## 8. Diagrama de despliegue

```plantuml
@startuml
node "PC del estudiante\n(Windows 10/11)" as PC {
  node "JDK 21" {
    artifact "StudentSync.jar\n(JavaFX + core)" as JAR
  }
  artifact "config.properties" as CFG
}
node "Servidor de base de datos\n(misma PC o servidor del grupo)" as SRV {
  database "SQL Server 2025\nBD StudentSync" as BD
}
node "Equipo que ejecuta el bot\n(PC o servidor siempre encendido)" as BOTPC {
  node "JDK 21 " {
    artifact "StudentSyncBot.jar" as BOT
  }
}
node "Celular del estudiante" as CEL {
  artifact "App Telegram" as TG
}
cloud "API de Telegram\napi.telegram.org" as TAPI
cloud "API de Google Gemini\ngenerativelanguage.googleapis.com" as GAPI
JAR --> BD : JDBC (mssql-jdbc)\nTCP 1433
BOT --> BD : JDBC TCP 1433
BOT --> TAPI : HTTPS (long polling)
BOT --> GAPI : HTTPS (JSON)
TG --> TAPI : HTTPS
JAR ..> CFG : lee
@enduml
```

## 9. Diagrama de estados — CapturaBot

```plantuml
@startuml
[*] --> Pendiente : el bot interpreta un mensaje\n(parser local, caché o IA)
Pendiente --> Confirmada : usuario responde "sí"\n/ registrar en transacción
Pendiente --> Rechazada : usuario responde "no"\no envía otro mensaje
Pendiente --> Pendiente : "corrige: ..."\n/ se aplica y se vuelve a mostrar
Pendiente --> Corregida : "sí" tras una corrección
Confirmada --> [*]
Corregida --> [*]
Rechazada --> [*]
@enduml
```

(Opcional, mismo diagrama o uno adicional: `Deuda` Pendiente → Pagada cuando `montoPagado = montoTotal`.)

## 10. Diagrama de componentes

```plantuml
@startuml
component "Aplicación de escritorio\n(desktop: vistas FXML + controladores)" as APP
component "Bot de Telegram\n(bot: telegram, interpretacion, ia)" as BOT
component "Núcleo\n(core: modelo, datos/DAO, seguridad, config)" as CORE
database "SQL Server\nStudentSync" as BD
cloud "API Telegram" as TAPI
cloud "API Gemini" as GAPI
interface "DAO" as IDAO
interface "JDBC" as IJDBC
CORE - IDAO
APP ..> IDAO
BOT ..> IDAO
CORE ..> IJDBC
IJDBC - BD
BOT ..> TAPI : HTTPS
BOT ..> GAPI : HTTPS
@enduml
```
