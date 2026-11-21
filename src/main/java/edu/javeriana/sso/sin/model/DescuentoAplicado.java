package edu.javeriana.sso.sin.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;

/** Registro por compra: da idempotencia (una compra se descuenta una sola vez). */
@Entity
public class DescuentoAplicado {
    @Id
    private String numeroCompra;
    private String estado;      // OK | ERROR
    private String detalle;
    private Instant fecha;

    protected DescuentoAplicado() {}

    public DescuentoAplicado(String numeroCompra, String estado, String detalle, Instant fecha) {
        this.numeroCompra = numeroCompra;
        this.estado = estado;
        this.detalle = detalle;
        this.fecha = fecha;
    }

    public String getNumeroCompra() { return numeroCompra; }
    public String getEstado() { return estado; }
    public String getDetalle() { return detalle; }
    public Instant getFecha() { return fecha; }
}
