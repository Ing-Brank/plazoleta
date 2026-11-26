package com.plazoleta.plazoleta.infrastructure.output.jpa.adapter;

import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;
import com.plazoleta.plazoleta.infrastructure.output.jpa.entity.RestaurantEntity;
import com.plazoleta.plazoleta.infrastructure.output.jpa.repository.IRestaurantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RestaurantJpaAdapter implements IRestaurantPersistencePort {

    private final IRestaurantRepository repository;

    public RestaurantJpaAdapter(IRestaurantRepository repository) {
        this.repository = repository;
    }

    @Override
    public Restaurant save(Restaurant restaurant) {
        return toDomain(repository.save(toEntity(restaurant)));
    }

    @Override
    public Optional<Restaurant> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsByNit(String nit) {
        return repository.existsByNit(nit);
    }

    @Override
    public PageResult<Restaurant> findAll(int page, int size) {
        Page<RestaurantEntity> result = repository.findAll(PageRequest.of(page, size, Sort.by("name")));
        return new PageResult<>(result.getContent().stream().map(this::toDomain).toList(),
                page, size, result.getTotalElements());
    }

    private RestaurantEntity toEntity(Restaurant r) {
        RestaurantEntity e = new RestaurantEntity();
        e.setId(r.id());
        e.setName(r.name());
        e.setNit(r.nit());
        e.setAddress(r.address());
        e.setPhone(r.phone());
        e.setLogoUrl(r.logoUrl());
        e.setOwnerId(r.ownerId());
        return e;
    }

    private Restaurant toDomain(RestaurantEntity e) {
        return new Restaurant(e.getId(), e.getName(), e.getNit(), e.getAddress(),
                e.getPhone(), e.getLogoUrl(), e.getOwnerId());
    }
}
