package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "restaurants",
        uniqueConstraints = @UniqueConstraint(name = "uk_restaurants_nit", columnNames = "nit"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, length = 20)
    private String nit;
    @Column(nullable = false, length = 200)
    private String address;
    @Column(nullable = false, length = 13)
    private String phone;
    @Column(name = "logo_url", nullable = false, length = 500)
    private String logoUrl;
    @Column(name = "owner_id", nullable = false)
    private Long ownerId;
}