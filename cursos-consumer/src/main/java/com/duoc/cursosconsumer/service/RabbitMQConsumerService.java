package com.duoc.cursosconsumer.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.duoc.cursosconsumer.config.RabbitMQConfig;
import com.duoc.cursosconsumer.dto.ConsumeMessageResponseDto;
import com.duoc.cursosconsumer.dto.InscripcionMensaje;
import com.duoc.cursosconsumer.entity.ResumenCompra;
import com.duoc.cursosconsumer.repository.ResumenCompraRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.GetResponse;

@Service
public class RabbitMQConsumerService {

	private final RabbitTemplate rabbitTemplate;
	private final RabbitMQConfig rabbitMQConfig;
	private final ResumenCompraRepository resumenCompraRepository;
	private final EfsStorageService efsStorageService;
	private final AwsService awsService;
	private final ObjectMapper objectMapper;

	@Value("${cloud.aws.s3.bucket-name:}")
	private String bucketName;

	public RabbitMQConsumerService(
			RabbitTemplate rabbitTemplate,
			RabbitMQConfig rabbitMQConfig,
			ResumenCompraRepository resumenCompraRepository,
			EfsStorageService efsStorageService,
			AwsService awsService,
			ObjectMapper objectMapper) {
		this.rabbitTemplate = rabbitTemplate;
		this.rabbitMQConfig = rabbitMQConfig;
		this.resumenCompraRepository = resumenCompraRepository;
		this.efsStorageService = efsStorageService;
		this.awsService = awsService;
		this.objectMapper = objectMapper;
	}

	public ConsumeMessageResponseDto consumeAndSave() {
		ConsumeMessageResponseDto result = rabbitTemplate.execute(channel -> {
			/*
			 * autoAck = false.
			 * El mensaje no se elimina hasta enviar ACK o NACK.
			 */
			GetResponse response = channel.basicGet(rabbitMQConfig.getQueueName(), false);

			if (response == null) {
				return ConsumeMessageResponseDto.queueEmpty();
			}

			long deliveryTag = response.getEnvelope().getDeliveryTag();

			try {
				String json = new String(response.getBody(), StandardCharsets.UTF_8);
				InscripcionMensaje mensaje = objectMapper.readValue(json, InscripcionMensaje.class);

				validateMessage(mensaje);
				validateBucketConfigured();

				/*
				 * Error controlado para demostrar la DLQ.
				 * El nombre del estudiante debe ser exactamente "error".
				 */
				if (mensaje.getNombreEstudiante() != null
						&& mensaje.getNombreEstudiante().trim().equalsIgnoreCase("error")) {
					throw new RuntimeException("Error forzado para probar la DLQ");
				}

				if (!efsStorageService.fileExists(mensaje.getEfsPath())) {
					throw new RuntimeException("Archivo no encontrado en EFS: " + mensaje.getEfsPath());
				}

				byte[] content = efsStorageService.readFile(mensaje.getEfsPath());

				awsService.uploadFile(
						bucketName,
						mensaje.getS3Key(),
						content,
						resolveContentType(mensaje.getFileName())
				);

				ResumenCompra savedSummary = resumenCompraRepository.save(buildResumen(mensaje));

				/*
				 * Procesamiento correcto.
				 * Se confirma el mensaje y RabbitMQ lo elimina.
				 */
				channel.basicAck(deliveryTag, false);

				System.out.println(
						"ACK enviado. Inscripción procesada correctamente. ID: "
								+ mensaje.getInscripcionId()
				);

				return ConsumeMessageResponseDto.processed(savedSummary);

			} catch (Exception exception) {
				try {
					channel.basicNack(deliveryTag, false, false);

					System.err.println(
							"NACK enviado. Mensaje dirigido a la DLQ. Causa: "
									+ exception.getMessage()
					);

					return ConsumeMessageResponseDto.sentToDlq(exception.getMessage());

				} catch (Exception nackException) {
					throw new IllegalStateException(
							"Falló el procesamiento y tampoco fue posible "
									+ "enviar el mensaje a la DLQ.",
							nackException
					);
				}
			}
		});

		return result != null ? result : ConsumeMessageResponseDto.queueEmpty();
	}

	private ResumenCompra buildResumen(InscripcionMensaje mensaje) {
		String detalle = mensaje.getCursos() == null ? "" : mensaje.getCursos().stream()
				.map(c -> c.getNombreCurso() + " ($" + c.getCosto() + ")")
				.collect(Collectors.joining("; "));

		if (resumenCompraRepository.existsByNumeroResumen(mensaje.getNumeroResumen())) {
			ResumenCompra existente = resumenCompraRepository
					.findByNumeroResumen(mensaje.getNumeroResumen())
					.orElseThrow();
			existente.setS3Key(mensaje.getS3Key());
			existente.setDetalleCursos(detalle);
			existente.setEstado("PROCESADO");
			existente.setFechaProcesado(LocalDateTime.now());
			return existente;
		}

		return ResumenCompra.builder()
				.numeroResumen(mensaje.getNumeroResumen())
				.inscripcionId(mensaje.getInscripcionId())
				.nombreEstudiante(mensaje.getNombreEstudiante())
				.emailEstudiante(mensaje.getEmailEstudiante())
				.totalPagar(mensaje.getTotalPagar())
				.detalleCursos(detalle)
				.fechaProcesado(LocalDateTime.now())
				.estado("PROCESADO")
				.s3Key(mensaje.getS3Key())
				.build();
	}

	private void validateMessage(InscripcionMensaje mensaje) {
		if (mensaje == null) {
			throw new IllegalArgumentException("El mensaje recibido es nulo.");
		}
		if (mensaje.getInscripcionId() == null) {
			throw new IllegalArgumentException("El mensaje no contiene inscripcionId.");
		}
		if (mensaje.getNumeroResumen() == null) {
			throw new IllegalArgumentException("El mensaje no contiene numeroResumen.");
		}
		if (mensaje.getEfsPath() == null || mensaje.getEfsPath().isBlank()) {
			throw new IllegalArgumentException("El mensaje no contiene efsPath.");
		}
		if (mensaje.getS3Key() == null || mensaje.getS3Key().isBlank()) {
			throw new IllegalArgumentException("El mensaje no contiene s3Key.");
		}
	}

	private void validateBucketConfigured() {
		if (bucketName == null || bucketName.isBlank()) {
			throw new IllegalStateException("El bucket S3 no está configurado.");
		}
	}

	private String resolveContentType(String fileName) {
		if (fileName != null && fileName.toLowerCase().endsWith(".txt")) {
			return "text/plain";
		}
		if (fileName != null && fileName.toLowerCase().endsWith(".pdf")) {
			return "application/pdf";
		}
		return "application/octet-stream";
	}
}
