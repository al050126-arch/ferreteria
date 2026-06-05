package com.hibernate.ferreteria.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Articulos {
    private Long id;
    private String nombrearticulo;
    private Double precio;
    private Integer existencia;
}
