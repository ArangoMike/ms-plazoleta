package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;

public interface IListRestaurantsServicePort {

    PageResult<Restaurant> listRestaurants(Pagination pagination);
}
