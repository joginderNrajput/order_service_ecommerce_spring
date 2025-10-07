package com.learning.order_service.controllers;

import com.learning.order_service.dto.request.OrderRequestDTO;
import com.learning.order_service.dto.response.CreateOrderResponseDTO;
import com.learning.order_service.services.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("api")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService){
        this.orderService = orderService;
    }

    @PostMapping("/createOrder")
    public CreateOrderResponseDTO createOrder(@RequestBody OrderRequestDTO request){
        return orderService.createOrder(request);
    }
}
