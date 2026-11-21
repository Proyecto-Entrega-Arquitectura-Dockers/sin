package edu.javeriana.sso.sin.messaging;

import edu.javeriana.sso.sin.messaging.Mensajes.RespuestaIntegracion;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Publica la confirmación en RabbitMQ_RespuestaSIN (la consume GestionCompras.ListenerSIN). */
@Component
public class Template_DescuentoSIN {

    private final RabbitTemplate rabbit;
    private final String colaRespuesta;

    public Template_DescuentoSIN(RabbitTemplate rabbit, @Value("${sin.cola.respuesta}") String colaRespuesta) {
        this.rabbit = rabbit;
        this.colaRespuesta = colaRespuesta;
    }

    public void publicar(RespuestaIntegracion respuesta) {
        rabbit.convertAndSend(colaRespuesta, Json.aTexto(respuesta));
    }
}
