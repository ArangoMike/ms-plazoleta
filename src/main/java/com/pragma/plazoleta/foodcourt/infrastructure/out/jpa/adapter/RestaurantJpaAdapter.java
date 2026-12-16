package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.exception.NitAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.RestaurantEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Optional;

@RequiredArgsConstructor
public class RestaurantJpaAdapter implements IRestaurantPersistencePort {

    private static final String UK_RESTAURANTS_NIT = "uk_restaurants_nit";
    private static final Sort BY_NAME = Sort.by(
            Sort.Order.asc("name").ignoreCase(),
            Sort.Order.asc("id"));

    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;

    @Override
    public Restaurant saveRestaurant(Restaurant restaurant) {
        RestaurantEntity entity = restaurantEntityMapper.toEntity(restaurant);
        try {
            return restaurantEntityMapper.toRestaurant(restaurantRepository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException ex) {
            if (isViolationOf(ex)) {
                throw new NitAlreadyExistsException();
            }
            throw ex;
        }
    }

    @Override
    public boolean existsByNit(String nit) {
        return restaurantRepository.existsByNit(nit);
    }

    @Override
    public Optional<Restaurant> findById(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .map(restaurantEntityMapper::toRestaurant);
    }

    @Override
    public boolean existsById(Long restaurantId) {
        return restaurantRepository.existsById(restaurantId);
    }

    @Override
    public PageResult<Restaurant> findAllOrderedByName(Pagination pagination) {
        Page<RestaurantEntity> page = restaurantRepository.findAll(
                PageRequest.of(pagination.page(), pagination.size(), BY_NAME));
        return new PageResult<>(
                page.getContent().stream().map(restaurantEntityMapper::toRestaurant).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private boolean isViolationOf(DataIntegrityViolationException ex) {
        return ex.getCause() instanceof ConstraintViolationException violation
                && RestaurantJpaAdapter.UK_RESTAURANTS_NIT.equalsIgnoreCase(violation.getConstraintName());
    }
}