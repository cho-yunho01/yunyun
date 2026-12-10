package com.delivery.yunyun.dto.response.deliveryRider;

import lombok.Builder;

@Builder
public record DeliveryOrderInfo(
        String menuName,
        Integer quantity
) {
}
