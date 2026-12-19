package com.pragma.plazoleta.foodcourt.infrastructure.exceptionhandler;

import com.pragma.plazoleta.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.CustomerHasOrderInProgressException;
import com.pragma.plazoleta.foodcourt.domain.exception.CustomerNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.DishNameAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.EmployeeNotAssignedToRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.EmptyDishUpdateException;
import com.pragma.plazoleta.foodcourt.domain.exception.EmptyOrderException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishDescriptionException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishPriceException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderDishesException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderQuantityException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidPaginationException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidSecurityPinException;
import com.pragma.plazoleta.foodcourt.domain.exception.NitAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderAlreadyAssignedException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderCannotBeCancelledException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotAssignedToEmployeeException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromEmployeeRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotInPreparationException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotPendingException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotReadyException;
import com.pragma.plazoleta.foodcourt.domain.exception.OwnerNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.RepeatedOrderDishException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotOwnerException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.MessagingServiceUnavailableException;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.NoDataFoundException;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.TraceabilityServiceUnavailableException;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.UnauthenticatedUserException;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.UsersServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class ControllerAdvisor {

    private static final String MESSAGE = "message";

    @ExceptionHandler(NoDataFoundException.class)
    public ResponseEntity<Map<String, String>> handleNoDataFoundException(
            NoDataFoundException ignoredNoDataFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(MESSAGE, ExceptionResponse.NO_DATA_FOUND.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getMostSpecificCause() instanceof UnrecognizedPropertyException unknownProperty) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap(MESSAGE,
                            "El campo '" + unknownProperty.getPropertyName()
                                    + "' no está permitido en esta petición"));
        }
        return ResponseEntity.badRequest()
                .body(Collections.singletonMap(MESSAGE,
                        "El cuerpo de la petición no es válido o tiene campos con un tipo incorrecto"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest()
                .body(Collections.singletonMap(MESSAGE,
                        "El parámetro '" + ex.getName() + "' tiene un formato inválido"));
    }

    @ExceptionHandler({OwnerNotFoundException.class, UserIsNotOwnerException.class,
            CategoryNotFoundException.class, InvalidDishPriceException.class,
            InvalidDishDescriptionException.class, EmptyDishUpdateException.class,
            InvalidPaginationException.class, EmptyOrderException.class, InvalidOrderQuantityException.class,
            RepeatedOrderDishException.class, InvalidOrderDishesException.class, InvalidSecurityPinException.class})
    public ResponseEntity<Map<String, String>> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.badRequest()
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(UnauthenticatedUserException.class)
    public ResponseEntity<Map<String, String>> handleUnauthenticated(UnauthenticatedUserException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return ResponseEntity.badRequest()
                .body(Collections.singletonMap(MESSAGE,
                        "El parámetro '" + ex.getParameterName() + "' es obligatorio"));
    }

    @ExceptionHandler({UserIsNotRestaurantOwnerException.class, EmployeeNotAssignedToRestaurantException.class,
            OrderNotFromEmployeeRestaurantException.class, OrderNotAssignedToEmployeeException.class,
            OrderNotFromCustomerException.class})
    public ResponseEntity<Map<String, String>> handleForbidden(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler({RestaurantNotFoundException.class, DishNotFoundException.class, OrderNotFoundException.class})
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler({NitAlreadyExistsException.class, DishNameAlreadyExistsException.class,
            UserAlreadyExistsException.class, CustomerHasOrderInProgressException.class,
            OrderNotPendingException.class, OrderAlreadyAssignedException.class,
            OrderNotInPreparationException.class, CustomerNotFoundException.class, OrderNotReadyException.class,
            OrderCannotBeCancelledException.class})
    public ResponseEntity<Map<String, String>> handleConflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(UsersServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleUsersServiceUnavailable(UsersServiceUnavailableException ex) {
        log.error("Users service unavailable", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(MessagingServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleMessagingServiceUnavailable(
            MessagingServiceUnavailableException ex) {
        log.error("Messaging service unavailable", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(TraceabilityServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleTraceabilityServiceUnavailable(
            TraceabilityServiceUnavailableException ex) {
        log.error("Traceability service unavailable", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonMap(MESSAGE, ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap(MESSAGE, "Ocurrió un error inesperado, intente más tarde"));
    }
}