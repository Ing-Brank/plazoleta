package com.plazoleta.plazoleta.domain.model;

/** Datos mínimos de un usuario del microservicio usuarios. */
public record ExternalUser(Long id, String role, String phone) {

    public ExternalUser(Long id, String role) {
        this(id, role, null);
    }
}
