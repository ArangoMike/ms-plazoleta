package com.pragma.plazoleta.foodcourt.infrastructure.configuration;

import com.pragma.plazoleta.foodcourt.domain.api.IAssignOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICancelOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IChangeDishStatusServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateEmployeeServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateRestaurantServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IDeliverOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantDishesServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantOrdersServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantsServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IMarkOrderReadyServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IUpdateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.service.OrderStatusChangeRecorder;
import com.pragma.plazoleta.foodcourt.domain.service.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.INotificationPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ISecurityPinGeneratorPort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;
import com.pragma.plazoleta.foodcourt.domain.usecase.AssignOrderUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.CancelOrderUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.ChangeDishStatusUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.CreateDishUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.CreateEmployeeUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.CreateOrderUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.CreateRestaurantUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.DeliverOrderUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.ListRestaurantDishesUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.ListRestaurantOrdersUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.ListRestaurantsUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.MarkOrderReadyUseCase;
import com.pragma.plazoleta.foodcourt.domain.usecase.UpdateDishUseCase;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter.MessagingRestClientAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter.TraceabilityRestClientAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter.UserRestClientAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter.CategoryJpaAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter.DishJpaAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter.OrderJpaAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter.RestaurantEmployeeJpaAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter.RestaurantJpaAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IDishEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IOrderEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.ICategoryRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IDishRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IOrderRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantEmployeeRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.pin.SecureRandomPinGeneratorAdapter;
import com.pragma.plazoleta.foodcourt.infrastructure.out.security.JwtAuthenticatedUserAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {
    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;
    private final IDishRepository dishRepository;
    private final IDishEntityMapper dishEntityMapper;
    private final ICategoryRepository categoryRepository;
    private final IRestaurantEmployeeRepository restaurantEmployeeRepository;
    private final IOrderRepository orderRepository;
    private final IOrderEntityMapper orderEntityMapper;
    private final RestClient usersRestClient;
    private final RestClient messagingRestClient;
    private final RestClient traceabilityRestClient;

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
    public IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort() {
        return new RestaurantEmployeeJpaAdapter(restaurantEmployeeRepository, restaurantRepository);
    }

    @Bean
    public IOrderPersistencePort orderPersistencePort() {
        return new OrderJpaAdapter(orderRepository, restaurantRepository, dishRepository, orderEntityMapper);
    }

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public IUserClientPort userClientPort() {
        return new UserRestClientAdapter(usersRestClient);
    }

    @Bean
    public IAuthenticatedUserPort authenticatedUserPort() {
        return new JwtAuthenticatedUserAdapter();
    }

    @Bean
    public RestaurantOwnershipValidator restaurantOwnershipValidator() {
        return new RestaurantOwnershipValidator(restaurantPersistencePort(), authenticatedUserPort());
    }

    @Bean
    public ICreateRestaurantServicePort createRestaurantServicePort() {
        return new CreateRestaurantUseCase(restaurantPersistencePort(), userClientPort());
    }

    @Bean
    public IListRestaurantsServicePort listRestaurantsServicePort() {
        return new ListRestaurantsUseCase(restaurantPersistencePort());
    }

    @Bean
    public ICreateDishServicePort createDishServicePort() {
        return new CreateDishUseCase(dishPersistencePort(), categoryPersistencePort(),
                restaurantOwnershipValidator());
    }

    @Bean
    public IUpdateDishServicePort updateDishServicePort() {
        return new UpdateDishUseCase(dishPersistencePort(), restaurantOwnershipValidator());
    }

    @Bean
    public ICreateEmployeeServicePort createEmployeeServicePort() {
        return new CreateEmployeeUseCase(restaurantEmployeePersistencePort(), userClientPort(),
                restaurantOwnershipValidator());
    }

    @Bean
    public IChangeDishStatusServicePort changeDishStatusServicePort() {
        return new ChangeDishStatusUseCase(dishPersistencePort(), restaurantOwnershipValidator());
    }

    @Bean
    public ICreateOrderServicePort createOrderServicePort() {
        return new CreateOrderUseCase(orderPersistencePort(), dishPersistencePort(), restaurantPersistencePort(),
                authenticatedUserPort(), orderStatusChangeRecorder(), clock());
    }

    @Bean
    public IAssignOrderServicePort assignOrderServicePort() {
        return new AssignOrderUseCase(orderPersistencePort(), restaurantEmployeePersistencePort(),
                authenticatedUserPort(), orderStatusChangeRecorder());
    }

    @Bean
    public INotificationPort notificationPort() {
        return new MessagingRestClientAdapter(messagingRestClient);
    }

    @Bean
    public ITraceabilityPort traceabilityPort() {
        return new TraceabilityRestClientAdapter(traceabilityRestClient);
    }

    @Bean
    public OrderStatusChangeRecorder orderStatusChangeRecorder() {
        return new OrderStatusChangeRecorder(traceabilityPort(), restaurantPersistencePort(), clock());
    }

    @Bean
    public ISecurityPinGeneratorPort securityPinGeneratorPort() {
        return new SecureRandomPinGeneratorAdapter();
    }

    @Bean
    public IMarkOrderReadyServicePort markOrderReadyServicePort() {
        return new MarkOrderReadyUseCase(orderPersistencePort(), userClientPort(), notificationPort(),
                securityPinGeneratorPort(), authenticatedUserPort(), orderStatusChangeRecorder());
    }

    @Bean
    public ICancelOrderServicePort cancelOrderServicePort() {
        return new CancelOrderUseCase(orderPersistencePort(), authenticatedUserPort(), orderStatusChangeRecorder());
    }

    @Bean
    public IDeliverOrderServicePort deliverOrderServicePort() {
        return new DeliverOrderUseCase(orderPersistencePort(), restaurantEmployeePersistencePort(),
                authenticatedUserPort(), orderStatusChangeRecorder());
    }

    @Bean
    public IListRestaurantOrdersServicePort listRestaurantOrdersServicePort() {
        return new ListRestaurantOrdersUseCase(orderPersistencePort(), restaurantEmployeePersistencePort(),
                authenticatedUserPort());
    }

    @Bean
    public IListRestaurantDishesServicePort listRestaurantDishesServicePort() {
        return new ListRestaurantDishesUseCase(dishPersistencePort(), restaurantPersistencePort(),
                categoryPersistencePort());
    }
}