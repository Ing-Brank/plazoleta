package com.plazoleta.plazoleta.infrastructure.output.client;

import com.plazoleta.plazoleta.domain.exception.ExternalServiceException;
import com.plazoleta.plazoleta.domain.spi.INotificationPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class NotificationRestClientAdapter implements INotificationPort {

    private final RestClient restClient;

    public NotificationRestClientAdapter(RestClient.Builder builder,
                                         TokenForwardingInterceptor interceptor,
                                         @Value("${services.mensajeria.url}") String baseUrl) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .requestInterceptor(interceptor)
                .build();
    }

    @Override
    public void sendSms(String phone, String message) {
        try {
            restClient.post()
                    .uri("/api/v1/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new SmsBody(phone, message))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new ExternalServiceException("No fue posible enviar el SMS con el PIN. Intenta de nuevo");
        }
    }

    record SmsBody(String phone, String message) {
    }
}
