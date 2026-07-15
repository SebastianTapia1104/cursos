package com.duoc.cursos.messaging;

import com.duoc.cursos.dto.InscripcionMensaje;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnBean(RabbitTemplate.class)
public class RabbitInscripcionPublisher implements InscripcionMessagePublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public RabbitInscripcionPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${app.messaging.inscripcion-exchange}") String exchange,
            @Value("${app.messaging.inscripcion-routing-key}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Override
    public void publish(InscripcionMensaje mensaje) {
        rabbitTemplate.convertAndSend(exchange, routingKey, mensaje);
    }
}
