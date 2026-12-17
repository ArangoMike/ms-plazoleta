package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper;

import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderDishEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IOrderEntityMapper {

    @Mapping(target = "restaurant", ignore = true)
    @Mapping(target = "dishes", ignore = true)
    OrderEntity toEntity(Order order);

    @Mapping(target = "restaurantId", source = "restaurant.id")
    Order toOrder(OrderEntity entity);

    @Mapping(target = "dishId", source = "dish.id")
    OrderDish toOrderDish(OrderDishEntity entity);
}
