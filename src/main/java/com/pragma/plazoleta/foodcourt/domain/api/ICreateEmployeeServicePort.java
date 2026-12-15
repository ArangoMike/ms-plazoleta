package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.Employee;

public interface ICreateEmployeeServicePort {
    Employee createEmployee(Employee employee);
}