package com.duoc.gateway.config;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

/**
 * API Manager entry point basado en Spring Cloud Gateway.
 * <p>
 * Este Gateway concentra el acceso a los microservicios de cursos
 * (producer y consumer), aplica CORS/global filters y expone rutas
 * unificadas hacia el frontend BFF y clientes externos.
 * <p>
 * RequestRateLimiter se omite intencionalmente porque requiere Redis;
 * en su lugar se registra un filtro de logging de path como control mínimo.
 */
@Configuration
public class GatewayApiManagerConfig {

	private static final Logger log = LoggerFactory.getLogger(GatewayApiManagerConfig.class);

	@Bean
	public GlobalFilter requestPathLoggingFilter() {
		return (exchange, chain) -> {
			log.info("API Manager request path: {}", exchange.getRequest().getURI().getPath());
			return chain.filter(exchange);
		};
	}

	@Bean
	public RouteLocator apiManagerRouteLocator(
			RouteLocatorBuilder builder,
			@Value("${PRODUCER_URI:http://cursos-producer:8080}") String producerUri) {
		return builder.routes()
				.route("api-manager-pass-through-example", r -> r
						.path("/api/gateway/forward-example/**")
						.filters(f -> f
								.filter((exchange, chain) -> {
									log.info("API Manager request path: {}",
											exchange.getRequest().getURI().getPath());
									return chain.filter(exchange);
								})
								.rewritePath(
										"/api/gateway/forward-example/(?<segment>.*)",
										"/${segment}"
								))
						.uri(producerUri))
				.build();
	}

	@Bean
	public RouterFunction<ServerResponse> gatewayInfo() {
		return route(GET("/api/gateway/info"), req -> ServerResponse.ok().bodyValue(Map.of(
				"name", "cursos-api-manager",
				"role", "API Manager / Spring Cloud Gateway",
				"routes", List.of(
						"/api/auth/** → producer",
						"/api/cursos/** → producer",
						"/api/inscripciones/** → producer",
						"/api/examenes/** → producer",
						"/api/calificaciones/** → producer",
						"/api/resumenes/** → producer",
						"/api/resumen-compra/** → producer",
						"/api/bff/** → producer",
						"/swagger-ui/**,/v3/api-docs/** → producer",
						"/api/mensajes/** → consumer"
				)
		)));
	}
}
