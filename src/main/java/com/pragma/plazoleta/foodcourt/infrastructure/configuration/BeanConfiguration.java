package com.pragma.plazoleta.foodcourt.infrastructure.configuration;

import com.pragma.plazoleta.foodcourt.domain.api.ICreateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateRestaurantServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IUpdateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;
import com.pragma.plazoleta.foodcourt.domain.usecase.CreateDishUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.CreateRestaurantUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.UpdateDishUseCase;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter.UserRestClientAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter.CategoryJpaAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter.DishJpaAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter.RestaurantJpaAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IDishEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.ICategoryRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IDishRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.security.HeaderAuthenticatedUserAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {
    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;
    private final IDishRepository dishRepository;
    private final IDishEntityMapper dishEntityMapper;
    private final ICategoryRepository categoryRepository;
    private final RestClient usersRestClient;

    @Bean
    public IRestaurantPersistencePort restaurantPersistencePort() {
        return new RestaurantJpaAdapter(restaurantRepository, restaurantEntityMapper);
    }

    @Bean
    public IDishPersistencePort dishPersistencePort() {
        return new DishJpaAdapter(dishRepository, restaurantRepository, categoryRepository, dishEntityMapper);
    }

    @Bean
    public ICategoryPersistencePort categoryPersistencePort() {
        return new CategoryJpaAdapter(categoryRepository);
    }

    @Bean
    public IUserClientPort userClientPort() {
        return new UserRestClientAdapter(usersRestClient);
    }

    @Bean
    public IAuthenticatedUserPort authenticatedUserPort() {
        return new HeaderAuthenticatedUserAdapter();
    }

    @Bean
    public ICreateRestaurantServicePort createRestaurantServicePort() {
        return new CreateRestaurantUseCase(restaurantPersistencePort(), userClientPort());
    }

    @Bean
    public ICreateDishServicePort createDishServicePort() {
        return new CreateDishUseCase(dishPersistencePort(), restaurantPersistencePort(),
                categoryPersistencePort(), authenticatedUserPort());
    }

    @Bean
    public IUpdateDishServicePort updateDishServicePort() {
        return new UpdateDishUseCase(dishPersistencePort(), restaurantPersistencePort(),
                authenticatedUserPort());
    }
}