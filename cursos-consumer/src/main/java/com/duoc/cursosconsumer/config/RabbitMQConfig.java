package com.duoc.cursosconsumer.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.amqp.RabbitTemplateCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.duoc.cursosconsumer.dto.InscripcionMensaje;

@Configuration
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
	public Jackson2JsonMessageConverter messageConverter() {
		Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();

		DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
		Map<String, Class<?>> mappings = new HashMap<>();
		mappings.put("com.duoc.cursos.dto.InscripcionMensaje", InscripcionMensaje.class);
		typeMapper.setIdClassMapping(mappings);
		converter.setJavaTypeMapper(typeMapper);

		return converter;
	}

	@Bean
	public RabbitTemplateCustomizer rabbitTemplateCustomizer(MessageConverter messageConverter) {
		return template -> template.setMessageConverter(messageConverter);
	}

	public String getQueueName() {
		return queueName;
	}
}
