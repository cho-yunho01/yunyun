package com.delivery.yunyun.dto.request.deliveryRider;

import lombok.Builder;

@Builder
public record DeliveryOrderInfoRequest(
        String name,
        String phoneNumber,
        Long orderId
) {
}
