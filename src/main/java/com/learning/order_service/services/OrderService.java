package com.learning.order_service.services;

import com.learning.order_service.dto.request.OrderRequestDTO;
import com.learning.order_service.dto.response.CreateOrderResponseDTO;
import org.springframework.stereotype.Service;

@Service
public interface OrderService {
    CreateOrderResponseDTO createOrder(OrderRequestDTO requestDTO);
}
