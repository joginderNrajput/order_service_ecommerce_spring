package com.learning.order_service.dto.response;

import com.learning.order_service.dto.Message;
import com.learning.order_service.enums.OrderStatus;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderResponseDTO {
    private Long orderId;
    private OrderStatus status;
}
