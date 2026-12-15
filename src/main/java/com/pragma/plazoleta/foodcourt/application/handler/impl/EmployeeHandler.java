package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.request.EmployeeRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.EmployeeResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IEmployeeHandler;
import com.pragma.plazoleta.foodcourt.application.mapper.IEmployeeRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IEmployeeResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateEmployeeServicePort;
import com.pragma.plazoleta.foodcourt.domain.model.Employee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class EmployeeHandler implements IEmployeeHandler {

    private final ICreateEmployeeServicePort createEmployeeServicePort;
    private final IEmployeeRequestMapper employeeRequestMapper;
    private final IEmployeeResponseMapper employeeResponseMapper;

    @Override
    public EmployeeResponseDto createEmployee(Long restaurantId, EmployeeRequestDto requestDto) {
        Employee employee = employeeRequestMapper.toEmployee(requestDto, restaurantId);
        return employeeResponseMapper.toResponse(createEmployeeServicePort.createEmployee(employee));
    }
}