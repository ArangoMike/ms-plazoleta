package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.Dish;

public interface IChangeDishStatusServicePort {

    Dish changeDishStatus(Long dishId, boolean active);
}
