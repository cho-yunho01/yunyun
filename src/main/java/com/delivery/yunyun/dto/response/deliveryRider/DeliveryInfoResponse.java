package com.delivery.yunyun.dto.response.deliveryRider;

import lombok.Builder;

@Builder
public record DeliveryInfoResponse(
        String name,
        String phoneNumber,
        Long orderId
) {
}
