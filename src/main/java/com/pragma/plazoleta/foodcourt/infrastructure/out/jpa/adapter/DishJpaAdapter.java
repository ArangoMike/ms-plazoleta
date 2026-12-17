package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.exception.DishNameAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.MenuDish;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.DishEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IDishEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.ICategoryRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IDishRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class DishJpaAdapter implements IDishPersistencePort {

    private static final String UK_DISHES_RESTAURANT_NAME = "uk_dishes_restaurant_name";
    private static final Sort MENU_ORDER = Sort.by(
            Sort.Order.asc("category.name").ignoreCase(),
            Sort.Order.asc("name").ignoreCase(),
            Sort.Order.asc("id"));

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

    @Override
    public List<Dish> findAllByIds(Collection<Long> dishIds) {
        return dishRepository.findAllById(dishIds).stream()
                .map(dishEntityMapper::toDish)
                .toList();
    }

    @Override
    public PageResult<MenuDish> findActiveByRestaurant(Long restaurantId, Long categoryId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.page(), pagination.size(), MENU_ORDER);
        Page<DishEntity> page = categoryId == null
                ? dishRepository.findByRestaurantIdAndActiveTrue(restaurantId, pageable)
                : dishRepository.findByRestaurantIdAndCategoryIdAndActiveTrue(restaurantId, categoryId, pageable);
        return new PageResult<>(
                page.getContent().stream().map(dishEntityMapper::toMenuDish).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private boolean isViolationOf(DataIntegrityViolationException ex) {
        return ex.getCause() instanceof ConstraintViolationException violation
                && DishJpaAdapter.UK_DISHES_RESTAURANT_NAME.equalsIgnoreCase(violation.getConstraintName());
    }
}