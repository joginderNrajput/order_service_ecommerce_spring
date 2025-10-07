package com.learning.order_service.mapper;

import com.learning.order_service.dto.request.OrderRequestDTO;
import com.learning.order_service.dto.response.CreateOrderResponseDTO;
import com.learning.order_service.entity.Order;
import com.learning.order_service.enums.OrderStatus;

public class OrderMapper {
    public static Order toEntity(OrderRequestDTO dto){
        return Order.builder()
                .userId(dto.getUserId())
                .status(OrderStatus.PENDING)
                .build();
    }

    public static CreateOrderResponseDTO toCreateResponseOrderDTO(Order order){
        return CreateOrderResponseDTO.builder()
                .orderId(order.getId())
                .status(order.getStatus())
                .build();
    }
}
