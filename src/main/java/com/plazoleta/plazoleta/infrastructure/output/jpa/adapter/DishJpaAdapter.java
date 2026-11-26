package com.plazoleta.plazoleta.infrastructure.output.jpa.adapter;

import com.plazoleta.plazoleta.domain.model.Dish;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.spi.IDishPersistencePort;
import com.plazoleta.plazoleta.infrastructure.output.jpa.entity.DishEntity;
import com.plazoleta.plazoleta.infrastructure.output.jpa.repository.IDishRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DishJpaAdapter implements IDishPersistencePort {

    private final IDishRepository repository;

    public DishJpaAdapter(IDishRepository repository) {
        this.repository = repository;
    }

    @Override
    public Dish save(Dish dish) {
        return toDomain(repository.save(toEntity(dish)));
    }

    @Override
    public Optional<Dish> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public PageResult<Dish> findActiveByRestaurant(Long restaurantId, String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<DishEntity> result = (category == null || category.isBlank())
                ? repository.findByRestaurantIdAndActiveTrue(restaurantId, pageable)
                : repository.findByRestaurantIdAndCategoryIgnoreCaseAndActiveTrue(
                        restaurantId, category.trim(), pageable);
        return new PageResult<>(result.getContent().stream().map(this::toDomain).toList(),
                page, size, result.getTotalElements());
    }

    private DishEntity toEntity(Dish d) {
        DishEntity e = new DishEntity();
        e.setId(d.id());
        e.setName(d.name());
        e.setPrice(d.price());
        e.setDescription(d.description());
        e.setImageUrl(d.imageUrl());
        e.setCategory(d.category());
        e.setActive(d.active());
        e.setRestaurantId(d.restaurantId());
        return e;
    }

    private Dish toDomain(DishEntity e) {
        return new Dish(e.getId(), e.getName(), e.getPrice(), e.getDescription(),
                e.getImageUrl(), e.getCategory(), e.isActive(), e.getRestaurantId());
    }
}
