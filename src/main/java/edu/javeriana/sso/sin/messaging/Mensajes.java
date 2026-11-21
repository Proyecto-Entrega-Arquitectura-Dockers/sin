package edu.javeriana.sso.sin.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;

/** Contratos de mensajes (ver CONTRATOS.md). */
public final class Mensajes {
    private Mensajes() {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ItemCompra(String idBien, int cantidad) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CompraPagada(String numeroCompra, String cedula, List<ItemCompra> items,
                               BigDecimal valorPagado, String direccionEnvio) {}

    public record RespuestaIntegracion(String numeroCompra, String sistema, String estado, String detalle) {}
}
