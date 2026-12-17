package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.RestaurantEmployeeEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.RestaurantEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantEmployeeRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantEmployeeJpaAdapterTest {

    @Mock
    private IRestaurantEmployeeRepository restaurantEmployeeRepository;
    @Mock
    private IRestaurantRepository restaurantRepository;
    @InjectMocks
    private RestaurantEmployeeJpaAdapter restaurantEmployeeJpaAdapter;

    @Test
    void assignEmployeeToRestaurant_savesTheAssociation() {
        RestaurantEntity restaurant = new RestaurantEntity();
        when(restaurantRepository.getReferenceById(10L)).thenReturn(restaurant);

        restaurantEmployeeJpaAdapter.assignEmployeeToRestaurant(15L, 10L);

        ArgumentCaptor<RestaurantEmployeeEntity> captor = ArgumentCaptor.forClass(RestaurantEmployeeEntity.class);
        verify(restaurantEmployeeRepository).saveAndFlush(captor.capture());
        assertEquals(15L, captor.getValue().getEmployeeId());
        assertSame(restaurant, captor.getValue().getRestaurant());
    }

    @Test
    void findRestaurantIdByEmployeeId_whenAssigned_returnsRestaurantId() {
        RestaurantEntity restaurant = new RestaurantEntity();
        restaurant.setId(10L);
        when(restaurantEmployeeRepository.findByEmployeeId(15L))
                .thenReturn(Optional.of(new RestaurantEmployeeEntity(1L, 15L, restaurant)));

        assertEquals(Optional.of(10L), restaurantEmployeeJpaAdapter.findRestaurantIdByEmployeeId(15L));
    }

    @Test
    void findRestaurantIdByEmployeeId_whenNotAssigned_returnsEmpty() {
        when(restaurantEmployeeRepository.findByEmployeeId(15L)).thenReturn(Optional.empty());

        assertTrue(restaurantEmployeeJpaAdapter.findRestaurantIdByEmployeeId(15L).isEmpty());
    }
}
