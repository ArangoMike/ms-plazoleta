package com.pragma.plazoleta.foodcourt.application.handler;

import com.pragma.plazoleta.foodcourt.application.dto.request.EmployeeRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.EmployeeResponseDto;

public interface IEmployeeHandler {

    EmployeeResponseDto createEmployee(Long restaurantId, EmployeeRequestDto requestDto);
}