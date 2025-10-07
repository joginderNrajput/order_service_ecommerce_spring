package com.learning.order_service.services.impl;

import com.learning.order_service.clients.ProductServiceClient;
import com.learning.order_service.dto.OrderItemDTO;
import com.learning.order_service.dto.ProductDTO;
import com.learning.order_service.dto.request.OrderRequestDTO;
import com.learning.order_service.dto.response.CreateOrderResponseDTO;
import com.learning.order_service.entity.Order;
import com.learning.order_service.entity.OrderItem;
import com.learning.order_service.mapper.OrderItemMapper;
import com.learning.order_service.mapper.OrderMapper;
import com.learning.order_service.repository.OrderRepository;
import com.learning.order_service.services.OrderService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    public final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ProductServiceClient productServiceClient){
        this.orderRepository = orderRepository;
        this.productServiceClient = productServiceClient;
    }
    @Override
    public CreateOrderResponseDTO createOrder(OrderRequestDTO requestDTO) {
        Order order = OrderMapper.toEntity(requestDTO);


        List<OrderItem> items = new ArrayList<>();

        for(OrderItemDTO itemDTO : requestDTO.getItems()){
            ProductDTO product = productServiceClient.getProductById(itemDTO.getProductId());
            double pricePerUnit = product.getPrice();
            double totalPrice = pricePerUnit * itemDTO.getQuantity();

            OrderItem orderItem = OrderItemMapper.toEntity(itemDTO, order, pricePerUnit, totalPrice);
            items.add(orderItem);
        }

        order.setItems(items);
        Order createdOrder = orderRepository.save(order);

        return OrderMapper.toCreateResponseOrderDTO(createdOrder);
    }
}
