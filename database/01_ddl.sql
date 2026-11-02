/* =====================================================================
   StudentSync · 01_ddl.sql · Modelo físico (Guía de laboratorio 1)
   Motor: SQL Server · Ejecutar completo en SSMS.
   Las reglas de negocio se expresan como restricciones (PK, FK, UNIQUE,
   CHECK, DEFAULT), no solo en el código de la aplicación.
   ===================================================================== */

IF DB_ID('StudentSync') IS NULL
    CREATE DATABASE StudentSync;
GO

USE StudentSync;
GO

/* ---------- Usuario: cuenta del estudiante ---------- */
CREATE TABLE Usuario (
    idUsuario      INT IDENTITY(1,1) PRIMARY KEY,
    usuario        VARCHAR(30)   NOT NULL UNIQUE,
    nombres        NVARCHAR(80)  NOT NULL,
    email          VARCHAR(100)  NOT NULL UNIQUE,
    claveHash      VARCHAR(64)   NOT NULL,   -- PBKDF2-HMAC-SHA256 en Base64
    sal            VARCHAR(32)   NOT NULL,   -- 16 bytes aleatorios en Base64
    activo         BIT           NOT NULL DEFAULT 1,
    fechaRegistro  DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT CK_Usuario_Email CHECK (email LIKE '%_@_%._%')
);
GO

/* ---------- VinculoTelegram: une la cuenta con un chat de Telegram ---------- */
CREATE TABLE VinculoTelegram (
    idVinculo      INT IDENTITY(1,1) PRIMARY KEY,
    idUsuario      INT           NOT NULL UNIQUE,          -- un vínculo por usuario
    chatId         BIGINT        NULL,                     -- NULL hasta que se vincula
    codigo         CHAR(6)       NULL,                     -- código de un solo uso
    codigoExpira   DATETIME2(0)  NULL,
    fechaVinculo   DATETIME2(0)  NULL,
    CONSTRAINT FK_Vinculo_Usuario FOREIGN KEY (idUsuario) REFERENCES Usuario(idUsuario),
    CONSTRAINT CK_Vinculo_Codigo CHECK (codigo IS NULL OR codigoExpira IS NOT NULL)
);
GO
-- Un chat solo puede pertenecer a un usuario (UNIQUE que ignora los NULL)
CREATE UNIQUE INDEX UX_Vinculo_ChatId ON VinculoTelegram(chatId) WHERE chatId IS NOT NULL;
CREATE UNIQUE INDEX UX_Vinculo_Codigo ON VinculoTelegram(codigo) WHERE codigo IS NOT NULL;
GO

/* ---------- Categoria: de actividades o de finanzas ---------- */
CREATE TABLE Categoria (
    idCategoria    INT IDENTITY(1,1) PRIMARY KEY,
    idUsuario      INT           NOT NULL,
    nombre         NVARCHAR(40)  NOT NULL,
    ambito         VARCHAR(10)   NOT NULL CHECK (ambito IN ('Actividad','Finanzas')),
    color          CHAR(7)       NOT NULL DEFAULT '#4A6FA5'
                   CHECK (color LIKE '#[0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f]'),
    CONSTRAINT FK_Categoria_Usuario FOREIGN KEY (idUsuario) REFERENCES Usuario(idUsuario),
    CONSTRAINT UQ_Categoria_Nombre UNIQUE (idUsuario, ambito, nombre)
);
GO

/* ---------- Recurrencia: patrón de repetición de una actividad ---------- */
CREATE TABLE Recurrencia (
    idRecurrencia  INT IDENTITY(1,1) PRIMARY KEY,
    frecuencia     VARCHAR(10)   NOT NULL CHECK (frecuencia IN ('Diaria','Semanal','Mensual')),
    intervalo      TINYINT       NOT NULL DEFAULT 1 CHECK (intervalo >= 1),
    diasSemana     TINYINT       NULL CHECK (diasSemana BETWEEN 1 AND 127), -- bits: Lun=1, Mar=2, Mié=4 ... Dom=64
    fechaFin       DATE          NULL,
    CONSTRAINT CK_Recurrencia_Semanal CHECK (frecuencia <> 'Semanal' OR diasSemana IS NOT NULL)
);
GO

/* ---------- Actividad: clase, examen o evento con hora ---------- */
CREATE TABLE Actividad (
    idActividad      INT IDENTITY(1,1) PRIMARY KEY,
    idUsuario        INT           NOT NULL,
    idCategoria      INT           NULL,
    idRecurrencia    INT           NULL,
    tipo             VARCHAR(10)   NOT NULL CHECK (tipo IN ('Clase','Examen','Evento')),
    titulo           NVARCHAR(100) NOT NULL,
    curso            NVARCHAR(100) NULL,      -- Clase / Examen
    lugar            NVARCHAR(100) NULL,      -- aula o lugar
    docente          NVARCHAR(100) NULL,      -- Clase
    pesoPorcentaje   TINYINT       NULL CHECK (pesoPorcentaje BETWEEN 1 AND 100), -- Examen
    inicio           DATETIME2(0)  NOT NULL,
    fin              DATETIME2(0)  NOT NULL,
    recordatorioMin  SMALLINT      NULL CHECK (recordatorioMin BETWEEN 0 AND 10080),
    origen           VARCHAR(6)    NOT NULL DEFAULT 'Manual' CHECK (origen IN ('Manual','Bot')),
    color            CHAR(7)       NULL       -- color en Horarios; NULL = automático por curso
                     CONSTRAINT CK_Actividad_Color
                     CHECK (color LIKE '#[0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f]'),
    fechaRegistro    DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Actividad_Usuario    FOREIGN KEY (idUsuario)     REFERENCES Usuario(idUsuario),
    CONSTRAINT FK_Actividad_Categoria   FOREIGN KEY (idCategoria)   REFERENCES Categoria(idCategoria),
    CONSTRAINT FK_Actividad_Recurrencia FOREIGN KEY (idRecurrencia) REFERENCES Recurrencia(idRecurrencia),
    CONSTRAINT CK_Actividad_Horario     CHECK (fin > inicio)
);
GO

/* ---------- Tarea: pendiente con check ---------- */
CREATE TABLE Tarea (
    idTarea          INT IDENTITY(1,1) PRIMARY KEY,
    idUsuario        INT           NOT NULL,
    idCategoria      INT           NULL,
    titulo           NVARCHAR(150) NOT NULL,
    fechaLimite      DATETIME2(0)  NULL,
    completada       BIT           NOT NULL DEFAULT 0,
    fechaCompletada  DATETIME2(0)  NULL,
    origen           VARCHAR(6)    NOT NULL DEFAULT 'Manual' CHECK (origen IN ('Manual','Bot')),
    CONSTRAINT FK_Tarea_Usuario   FOREIGN KEY (idUsuario)   REFERENCES Usuario(idUsuario),
    CONSTRAINT FK_Tarea_Categoria FOREIGN KEY (idCategoria) REFERENCES Categoria(idCategoria),
    CONSTRAINT CK_Tarea_Completada CHECK (completada = 0 OR fechaCompletada IS NOT NULL)
);
GO

/* ---------- GastoFijo: compromisos que se repiten cada mes ---------- */
CREATE TABLE GastoFijo (
    idGastoFijo    INT IDENTITY(1,1) PRIMARY KEY,
    idUsuario      INT            NOT NULL,
    idCategoria    INT            NULL,
    descripcion    NVARCHAR(100)  NOT NULL,
    monto          DECIMAL(10,2)  NOT NULL CHECK (monto > 0),
    diaPago        TINYINT        NOT NULL CHECK (diaPago BETWEEN 1 AND 31),
    activo         BIT            NOT NULL DEFAULT 1,
    CONSTRAINT FK_GastoFijo_Usuario   FOREIGN KEY (idUsuario)   REFERENCES Usuario(idUsuario),
    CONSTRAINT FK_GastoFijo_Categoria FOREIGN KEY (idCategoria) REFERENCES Categoria(idCategoria)
);
GO

/* ---------- Movimiento: ingresos y gastos ---------- */
CREATE TABLE Movimiento (
    idMovimiento   INT IDENTITY(1,1) PRIMARY KEY,
    idUsuario      INT            NOT NULL,
    idCategoria    INT            NULL,
    idGastoFijo    INT            NULL,       -- si el gasto paga un gasto fijo
    tipo           VARCHAR(7)     NOT NULL CHECK (tipo IN ('Ingreso','Gasto')),
    monto          DECIMAL(10,2)  NOT NULL CHECK (monto > 0),
    fecha          DATE           NOT NULL DEFAULT CAST(SYSDATETIME() AS DATE),
    descripcion    NVARCHAR(150)  NULL,
    metodoPago     VARCHAR(20)    NULL CHECK (metodoPago IN ('Efectivo','Tarjeta','Transferencia','Yape','Plin','Otro')),
    origen         VARCHAR(6)     NOT NULL DEFAULT 'Manual' CHECK (origen IN ('Manual','Bot')),
    fechaRegistro  DATETIME2(0)   NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Movimiento_Usuario   FOREIGN KEY (idUsuario)   REFERENCES Usuario(idUsuario),
    CONSTRAINT FK_Movimiento_Categoria FOREIGN KEY (idCategoria) REFERENCES Categoria(idCategoria),
    CONSTRAINT FK_Movimiento_GastoFijo FOREIGN KEY (idGastoFijo) REFERENCES GastoFijo(idGastoFijo),
    CONSTRAINT CK_Movimiento_MetodoSoloGasto CHECK (tipo = 'Gasto' OR metodoPago IS NULL)
);
GO

/* ---------- Deuda: lo que el usuario debe ---------- */
CREATE TABLE Deuda (
    idDeuda           INT IDENTITY(1,1) PRIMARY KEY,
    idUsuario         INT            NOT NULL,
    acreedor          NVARCHAR(80)   NOT NULL,
    montoTotal        DECIMAL(10,2)  NOT NULL CHECK (montoTotal > 0),
    montoPagado       DECIMAL(10,2)  NOT NULL DEFAULT 0,
    fechaVencimiento  DATE           NULL,
    estado            VARCHAR(9)     NOT NULL DEFAULT 'Pendiente' CHECK (estado IN ('Pendiente','Pagada')),
    CONSTRAINT FK_Deuda_Usuario FOREIGN KEY (idUsuario) REFERENCES Usuario(idUsuario),
    CONSTRAINT CK_Deuda_Pagado CHECK (montoPagado >= 0 AND montoPagado <= montoTotal)
);
GO

/* ---------- Presupuesto: límite mensual por categoría ---------- */
CREATE TABLE Presupuesto (
    idPresupuesto  INT IDENTITY(1,1) PRIMARY KEY,
    idUsuario      INT            NOT NULL,
    idCategoria    INT            NOT NULL,
    anio           SMALLINT       NOT NULL CHECK (anio BETWEEN 2024 AND 2100),
    mes            TINYINT        NOT NULL CHECK (mes BETWEEN 1 AND 12),
    montoLimite    DECIMAL(10,2)  NOT NULL CHECK (montoLimite > 0),
    CONSTRAINT FK_Presupuesto_Usuario   FOREIGN KEY (idUsuario)   REFERENCES Usuario(idUsuario),
    CONSTRAINT FK_Presupuesto_Categoria FOREIGN KEY (idCategoria) REFERENCES Categoria(idCategoria),
    CONSTRAINT UQ_Presupuesto_Mes UNIQUE (idUsuario, idCategoria, anio, mes)
);
GO

/* ---------- CapturaBot: historial de interpretaciones del bot ---------- */
CREATE TABLE CapturaBot (
    idCaptura        INT IDENTITY(1,1) PRIMARY KEY,
    idUsuario        INT            NOT NULL,
    tipoEntrada      VARCHAR(6)     NOT NULL CHECK (tipoEntrada IN ('Texto','Imagen','Voz')),
    archivoUnicoId   VARCHAR(100)   NULL,      -- file_unique_id de Telegram (caché)
    textoUsuario     NVARCHAR(500)  NULL,
    jsonInterpretado NVARCHAR(MAX)  NOT NULL,
    procesadoPor     VARCHAR(5)     NOT NULL CHECK (procesadoPor IN ('Local','IA','Cache')),
    tokensEntrada    INT            NOT NULL DEFAULT 0 CHECK (tokensEntrada >= 0),
    tokensSalida     INT            NOT NULL DEFAULT 0 CHECK (tokensSalida >= 0),
    estado           VARCHAR(10)    NOT NULL DEFAULT 'Pendiente'
                     CHECK (estado IN ('Pendiente','Confirmada','Rechazada','Corregida')),
    fechaCaptura     DATETIME2(0)   NOT NULL DEFAULT SYSDATETIME(),
    fechaResolucion  DATETIME2(0)   NULL,
    CONSTRAINT FK_Captura_Usuario FOREIGN KEY (idUsuario) REFERENCES Usuario(idUsuario),
    CONSTRAINT CK_Captura_Resolucion CHECK (estado = 'Pendiente' OR fechaResolucion IS NOT NULL)
);
GO
CREATE INDEX IX_Captura_Archivo ON CapturaBot(archivoUnicoId) WHERE archivoUnicoId IS NOT NULL;
CREATE INDEX IX_Actividad_UsuarioInicio ON Actividad(idUsuario, inicio);
CREATE INDEX IX_Movimiento_UsuarioFecha ON Movimiento(idUsuario, fecha);
GO

/* ---------- Verificación (Guía 1, paso 5) ---------- */
SELECT name AS tabla FROM sys.tables ORDER BY name;
