package com.learning.order_service.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private String image;
    private String color;
    private int price;
    private String description;
    private int discount;
    private String model;
    //	private Long id;
    private String title;
    //	private String category;
    private Long categoryId;
    private String brand;
    private boolean popular;
}
