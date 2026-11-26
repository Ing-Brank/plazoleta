package com.plazoleta.plazoleta.infrastructure.output.client;

import com.plazoleta.plazoleta.domain.model.TraceEvent;
import com.plazoleta.plazoleta.domain.spi.ITraceabilityPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * La trazabilidad no debe bloquear el flujo del pedido: si el microservicio
 * no responde, se registra una advertencia y el pedido continúa.
 */
@Component
public class TraceabilityRestClientAdapter implements ITraceabilityPort {

    private static final Logger log = LoggerFactory.getLogger(TraceabilityRestClientAdapter.class);

    private final RestClient restClient;

    public TraceabilityRestClientAdapter(RestClient.Builder builder,
                                         TokenForwardingInterceptor interceptor,
                                         @Value("${services.trazabilidad.url}") String baseUrl) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .requestInterceptor(interceptor)
                .build();
    }

    @Override
    public void record(TraceEvent event) {
        try {
            restClient.post()
                    .uri("/api/v1/traces")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(event)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("No se pudo registrar la trazabilidad del pedido {} ({}): {}",
                    event.orderId(), event.newStatus(), e.getMessage());
        }
    }
}
