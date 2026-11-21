package edu.javeriana.sso.sin.service;

import edu.javeriana.sso.sin.messaging.Mensajes.CompraPagada;
import edu.javeriana.sso.sin.messaging.Mensajes.ItemCompra;
import edu.javeriana.sso.sin.messaging.Mensajes.RespuestaIntegracion;
import edu.javeriana.sso.sin.model.DescuentoAplicado;
import edu.javeriana.sso.sin.model.ItemInventario;
import edu.javeriana.sso.sin.repo.RepoDescuentos;
import edu.javeriana.sso.sin.repo.RepoInventarioSIN;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SrvDescuento {

    private static final String SISTEMA = "SIN";

    private final RepoInventarioSIN repoInventario;
    private final RepoDescuentos repoDescuentos;
    private final int stockInicial;

    public SrvDescuento(RepoInventarioSIN repoInventario, RepoDescuentos repoDescuentos,
                        @Value("${sin.stock-inicial}") int stockInicial) {
        this.repoInventario = repoInventario;
        this.repoDescuentos = repoDescuentos;
        this.stockInicial = stockInicial;
    }

    /** Descuenta el inventario de una compra pagada. Idempotente por numeroCompra. */
    @Transactional
    public RespuestaIntegracion descontar(CompraPagada compra) {
        Optional<DescuentoAplicado> previo = repoDescuentos.findById(compra.numeroCompra());
        if (previo.isPresent()) {
            DescuentoAplicado d = previo.get();
            return new RespuestaIntegracion(compra.numeroCompra(), SISTEMA, d.getEstado(), d.getDetalle());
        }

        // Se agrupa por bien y se valida todo antes de tocar el stock (todo o nada).
        Map<String, Integer> pedido = new HashMap<>();
        for (ItemCompra it : compra.items()) {
            pedido.merge(it.idBien(), it.cantidad(), Integer::sum);
        }
        Map<String, ItemInventario> items = new HashMap<>();
        for (String idBien : pedido.keySet()) {
            // Un bien nuevo entra al inventario con el stock inicial configurado
            items.put(idBien, repoInventario.findById(idBien)
                    .orElseGet(() -> new ItemInventario(idBien, stockInicial)));
        }

        String estado = "OK";
        String detalle = "Inventario descontado";
        for (Map.Entry<String, Integer> e : pedido.entrySet()) {
            if (items.get(e.getKey()).getStock() < e.getValue()) {
                estado = "ERROR";
                detalle = "Stock insuficiente para el bien " + e.getKey();
                break;
            }
        }
        if ("OK".equals(estado)) {
            for (Map.Entry<String, Integer> e : pedido.entrySet()) {
                ItemInventario inv = items.get(e.getKey());
                inv.setStock(inv.getStock() - e.getValue());
                repoInventario.save(inv);
            }
        }
        repoDescuentos.save(new DescuentoAplicado(compra.numeroCompra(), estado, detalle, Instant.now()));
        return new RespuestaIntegracion(compra.numeroCompra(), SISTEMA, estado, detalle);
    }
}
