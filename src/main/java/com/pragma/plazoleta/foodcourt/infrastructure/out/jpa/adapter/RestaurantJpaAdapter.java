package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.exception.NitAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.RestaurantEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;

@RequiredArgsConstructor
public class RestaurantJpaAdapter implements IRestaurantPersistencePort {

    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;

    @Override
    public Restaurant saveRestaurant(Restaurant restaurant) {
        RestaurantEntity entity = restaurantEntityMapper.toEntity(restaurant);
        try {
            return restaurantEntityMapper.toRestaurant(restaurantRepository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException ex) {
            throw new NitAlreadyExistsException();
        }
    }

    @Override
    public boolean existsByNit(String nit) {
        return restaurantRepository.existsByNit(nit);
    }
}