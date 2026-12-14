package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.exception.DishNameAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.DishEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IDishEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.ICategoryRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IDishRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

@RequiredArgsConstructor
public class DishJpaAdapter implements IDishPersistencePort {

    private static final String UK_DISHES_RESTAURANT_NAME = "uk_dishes_restaurant_name";

    private final IDishRepository dishRepository;
    private final IRestaurantRepository restaurantRepository;
    private final ICategoryRepository categoryRepository;
    private final IDishEntityMapper dishEntityMapper;

    @Override
    public Dish saveDish(Dish dish) {
        DishEntity entity = dishEntityMapper.toEntity(dish);
        entity.setRestaurant(restaurantRepository.getReferenceById(dish.getRestaurantId()));
        entity.setCategory(categoryRepository.getReferenceById(dish.getCategoryId()));
        try {
            return dishEntityMapper.toDish(dishRepository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException ex) {
            if (isViolationOf(ex)) {
                throw new DishNameAlreadyExistsException();
            }
            throw ex;
        }
    }

    @Override
    public boolean existsByRestaurantIdAndName(Long restaurantId, String name) {
        return dishRepository.existsByRestaurantIdAndNameIgnoreCase(restaurantId, name);
    }

    @Override
    public Optional<Dish> findById(Long dishId) {
        return dishRepository.findById(dishId)
                .map(dishEntityMapper::toDish);
    }

    private boolean isViolationOf(DataIntegrityViolationException ex) {
        return ex.getCause() instanceof ConstraintViolationException violation
                && DishJpaAdapter.UK_DISHES_RESTAURANT_NAME.equalsIgnoreCase(violation.getConstraintName());
    }
}