package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.RestaurantEmployeeEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantEmployeeRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class RestaurantEmployeeJpaAdapter implements IRestaurantEmployeePersistencePort {

    private final IRestaurantEmployeeRepository restaurantEmployeeRepository;
    private final IRestaurantRepository restaurantRepository;

    @Override
    public void assignEmployeeToRestaurant(Long employeeId, Long restaurantId) {
        RestaurantEmployeeEntity entity = new RestaurantEmployeeEntity(
                null, employeeId, restaurantRepository.getReferenceById(restaurantId));
        restaurantEmployeeRepository.saveAndFlush(entity);
    }

    @Override
    public Optional<Long> findRestaurantIdByEmployeeId(Long employeeId) {
        return restaurantEmployeeRepository.findByEmployeeId(employeeId)
                .map(assignment -> assignment.getRestaurant().getId());
    }
}
