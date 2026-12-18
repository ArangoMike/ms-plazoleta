package com.pragma.plazoleta.foodcourt.domain.spi;

import com.pragma.plazoleta.foodcourt.domain.model.Employee;
import com.pragma.plazoleta.foodcourt.domain.model.Role;

import java.util.Optional;

public interface IUserClientPort {
    Optional<Role> findRoleByUserId(Long userId);

    Optional<String> findPhoneByUserId(Long userId);

    Long createEmployeeAccount(Employee employee);

    void deleteEmployeeAccount(Long employeeId);
}