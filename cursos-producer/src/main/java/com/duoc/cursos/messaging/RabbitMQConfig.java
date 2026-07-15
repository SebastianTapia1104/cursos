package com.duoc.cursos.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.amqp.RabbitTemplateCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@ConditionalOnBean(ConnectionFactory.class)
public class RabbitMQConfig {

    @Value("${app.messaging.inscripcion-queue}")
    private String queueName;

    @Value("${app.messaging.inscripcion-exchange}")
    private String exchangeName;

    @Value("${app.messaging.inscripcion-routing-key}")
    private String routingKey;

    @Value("${app.messaging.inscripcion-dlq}")
    private String dlqName;

    @Value("${app.messaging.inscripcion-dlx}")
    private String dlxName;

    @Value("${app.messaging.inscripcion-dlq-routing-key}")
    private String dlqRoutingKey;

    @Bean
    public DirectExchange inscripcionExchange() {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(dlxName, true, false);
    }

    @Bean
    public Queue inscripcionQueue() {
        return new Queue(
                queueName,
                true,
                false,
                false,
                Map.of(
                        "x-dead-letter-exchange", dlxName,
                        "x-dead-letter-routing-key", dlqRoutingKey
                )
        );
    }

    @Bean
    public Queue deadLetterQueue() {
        return new Queue(dlqName, true, false, false);
    }

    @Bean
    public Binding inscripcionBinding(Queue inscripcionQueue, DirectExchange inscripcionExchange) {
        return BindingBuilder.bind(inscripcionQueue).to(inscripcionExchange).with(routingKey);
    }

    @Bean
    public Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(dlqRoutingKey);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplateCustomizer rabbitTemplateCustomizer(MessageConverter jacksonMessageConverter) {
        return template -> template.setMessageConverter(jacksonMessageConverter);
    }
}
