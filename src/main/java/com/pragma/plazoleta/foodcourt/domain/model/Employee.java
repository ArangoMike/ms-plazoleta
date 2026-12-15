package com.pragma.plazoleta.foodcourt.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Employee {
    private Long id;
    private Long restaurantId;
    private String firstName;
    private String lastName;
    private String documentNumber;
    private String phone;
    private String email;
    private String password;
}