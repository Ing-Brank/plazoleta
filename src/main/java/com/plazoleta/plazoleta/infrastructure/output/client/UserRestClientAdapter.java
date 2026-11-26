package com.plazoleta.plazoleta.infrastructure.output.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.plazoleta.plazoleta.domain.exception.ConflictException;
import com.plazoleta.plazoleta.domain.exception.DomainException;
import com.plazoleta.plazoleta.domain.exception.ExternalServiceException;
import com.plazoleta.plazoleta.domain.model.ExternalUser;
import com.plazoleta.plazoleta.domain.model.NewEmployee;
import com.plazoleta.plazoleta.domain.spi.IUserClientPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;

@Component
public class UserRestClientAdapter implements IUserClientPort {

    private final RestClient restClient;

    public UserRestClientAdapter(RestClient.Builder builder,
                                 TokenForwardingInterceptor interceptor,
                                 @Value("${services.usuarios.url}") String baseUrl) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .requestInterceptor(interceptor)
                .build();
    }

    @Override
    public Optional<ExternalUser> findById(Long id) {
        try {
            UserDto dto = restClient.get()
                    .uri("/api/v1/users/{id}", id)
                    .retrieve()
                    .body(UserDto.class);
            return Optional.ofNullable(dto).map(u -> new ExternalUser(u.id(), u.role(), u.phone()));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new ExternalServiceException("No fue posible consultar el servicio de usuarios");
        }
    }

    @Override
    public ExternalUser createEmployee(NewEmployee employee) {
        CreateUserBody body = new CreateUserBody(employee.name(), employee.lastName(), employee.document(),
                employee.phone(), employee.birthDate().toString(), employee.email(), employee.password());
        try {
            UserDto dto = restClient.post()
                    .uri("/api/v1/users/employees")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(UserDto.class);
            if (dto == null) {
                throw new ExternalServiceException("El servicio de usuarios no devolvió el empleado creado");
            }
            return new ExternalUser(dto.id(), dto.role(), dto.phone());
        } catch (HttpClientErrorException e) {
            int status = e.getStatusCode().value();
            String message = extractMessage(e, "No fue posible crear el empleado");
            if (status == 409) {
                throw new ConflictException(message);
            }
            if (status == 400) {
                throw new DomainException(message);
            }
            throw new ExternalServiceException("No fue posible crear el empleado en el servicio de usuarios");
        } catch (RestClientException e) {
            throw new ExternalServiceException("No fue posible crear el empleado en el servicio de usuarios");
        }
    }

    private String extractMessage(HttpClientErrorException e, String fallback) {
        try {
            ErrorBody body = e.getResponseBodyAs(ErrorBody.class);
            if (body == null || body.message() == null) {
                return fallback;
            }
            if (body.details() == null || body.details().isEmpty()) {
                return body.message();
            }
            return body.message() + ": " + String.join("; ", body.details());
        } catch (Exception ex) {
            return fallback;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record UserDto(Long id, String role, String phone) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ErrorBody(String message, List<String> details) {
    }

    record CreateUserBody(String name, String lastName, String document, String phone,
                          String birthDate, String email, String password) {
    }
}
