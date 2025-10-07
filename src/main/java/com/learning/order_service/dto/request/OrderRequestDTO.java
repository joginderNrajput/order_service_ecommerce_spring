package com.learning.order_service.dto.request;

import com.learning.order_service.dto.OrderItemDTO;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequestDTO {
    private Long userId;
    private List<OrderItemDTO> items;
}
