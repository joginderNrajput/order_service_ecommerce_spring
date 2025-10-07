package com.learning.order_service.mapper;

import com.learning.order_service.dto.OrderItemDTO;
import com.learning.order_service.entity.Order;
import com.learning.order_service.entity.OrderItem;

public class OrderItemMapper {

    public static OrderItem toEntity(OrderItemDTO orderItemDTO, Order order, double pricePerUnit, double totalPrice){
        return OrderItem.builder()
                .order(order)
                .productId(orderItemDTO.getProductId())
                .pricePerUnit(pricePerUnit)
                .quantity(orderItemDTO.getQuantity())
                .totalPrice(totalPrice)
                .build();
    }
}
