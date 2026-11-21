package edu.javeriana.sso.sin.messaging;

import edu.javeriana.sso.sin.messaging.Mensajes.CompraPagada;
import edu.javeriana.sso.sin.messaging.Mensajes.RespuestaIntegracion;
import edu.javeriana.sso.sin.service.SrvDescuento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consume RabbitMQ_SIN, descuenta inventario y confirma. */
@Component
public class ListenerDescuento {

    private static final Logger log = LoggerFactory.getLogger(ListenerDescuento.class);

    private final SrvDescuento srv;
    private final Template_DescuentoSIN template;

    public ListenerDescuento(SrvDescuento srv, Template_DescuentoSIN template) {
        this.srv = srv;
        this.template = template;
    }

    @RabbitListener(queues = "${sin.cola.entrada}")
    public void recibir(String cuerpo) {
        CompraPagada compra;
        try {
            compra = Json.deTexto(cuerpo, CompraPagada.class);
        } catch (RuntimeException e) {
            // Mensaje ilegible: no reencolar (evita el bucle infinito de reentrega)
            log.error("Mensaje inválido en RabbitMQ_SIN: {}", cuerpo, e);
            throw new AmqpRejectAndDontRequeueException("JSON inválido", e);
        }
        log.info("Compra pagada recibida: {}", compra.numeroCompra());
        RespuestaIntegracion respuesta = srv.descontar(compra);
        template.publicar(respuesta);
        log.info("Respuesta SIN publicada: {} -> {}", respuesta.numeroCompra(), respuesta.estado());
    }
}
