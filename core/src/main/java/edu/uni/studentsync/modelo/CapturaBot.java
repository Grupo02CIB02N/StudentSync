package edu.uni.studentsync.modelo;

import java.time.LocalDateTime;

/**
 * Registro de una interpretación del bot (tabla CapturaBot): qué envió el usuario,
 * quién lo interpretó y cuántos tokens costó. Alimenta las métricas RNF-04 y RNF-05.
 */
public class CapturaBot {

    /** Tipo de mensaje recibido (CHECK tipoEntrada). */
    public enum TipoEntrada { Texto, Imagen, Voz }

    /** Quién interpretó el mensaje (CHECK procesadoPor). Cache = reutilizado, 0 tokens. */
    public enum Procesador { Local, IA, Cache }

    /** Estado de la captura (CHECK estado). Solo Pendiente no tiene fechaResolucion. */
    public enum Estado { Pendiente, Confirmada, Rechazada, Corregida }

    /** Largo de la columna textoUsuario: el texto más largo se recorta. */
    public static final int MAX_TEXTO = 500;

    private int idCaptura;
    private final int idUsuario;
    private final TipoEntrada tipoEntrada;
    private final String archivoUnicoId;
    private final String textoUsuario;
    private final String jsonInterpretado;
    private final Procesador procesadoPor;
    private final int tokensEntrada;
    private final int tokensSalida;
    private Estado estado = Estado.Pendiente;
    private LocalDateTime fechaCaptura;
    private LocalDateTime fechaResolucion;

    public CapturaBot(int idUsuario, TipoEntrada tipoEntrada, String archivoUnicoId, String textoUsuario,
                      String jsonInterpretado, Procesador procesadoPor, int tokensEntrada, int tokensSalida) {
        if (tipoEntrada == null || procesadoPor == null) {
            throw new IllegalArgumentException("El tipo de entrada y el procesador son obligatorios.");
        }
        if (jsonInterpretado == null || jsonInterpretado.isBlank()) {
            throw new IllegalArgumentException("La interpretación es obligatoria.");
        }
        if (tokensEntrada < 0 || tokensSalida < 0) {
            throw new IllegalArgumentException("Los tokens no pueden ser negativos.");
        }
        this.idUsuario = idUsuario;
        this.tipoEntrada = tipoEntrada;
        this.archivoUnicoId = archivoUnicoId;
        this.textoUsuario = (textoUsuario != null && textoUsuario.length() > MAX_TEXTO)
                ? textoUsuario.substring(0, MAX_TEXTO) : textoUsuario;
        this.jsonInterpretado = jsonInterpretado;
        this.procesadoPor = procesadoPor;
        this.tokensEntrada = tokensEntrada;
        this.tokensSalida = tokensSalida;
    }

    public int getIdCaptura() { return idCaptura; }
    public void setIdCaptura(int idCaptura) { this.idCaptura = idCaptura; }
    public int getIdUsuario() { return idUsuario; }
    public TipoEntrada getTipoEntrada() { return tipoEntrada; }
    public String getArchivoUnicoId() { return archivoUnicoId; }
    public String getTextoUsuario() { return textoUsuario; }
    public String getJsonInterpretado() { return jsonInterpretado; }
    public Procesador getProcesadoPor() { return procesadoPor; }
    public int getTokensEntrada() { return tokensEntrada; }
    public int getTokensSalida() { return tokensSalida; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public LocalDateTime getFechaCaptura() { return fechaCaptura; }
    public void setFechaCaptura(LocalDateTime fechaCaptura) { this.fechaCaptura = fechaCaptura; }
    public LocalDateTime getFechaResolucion() { return fechaResolucion; }
    public void setFechaResolucion(LocalDateTime fechaResolucion) { this.fechaResolucion = fechaResolucion; }
}
