package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.exception.DomainException;

final class PaginationRules {

    private static final int MAX_SIZE = 50;

    private PaginationRules() {
    }

    static void validate(int page, int size) {
        if (page < 0) {
            throw new DomainException("La página debe ser mayor o igual a 0");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new DomainException("El tamaño de página debe estar entre 1 y " + MAX_SIZE);
        }
    }
}
