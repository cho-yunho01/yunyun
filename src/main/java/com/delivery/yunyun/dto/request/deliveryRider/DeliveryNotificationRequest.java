package com.delivery.yunyun.dto.request.deliveryRider;

import lombok.Builder;

@Builder
public record DeliveryNotificationRequest(
        String storeName,
        String type,
        Long orderId
) {
}
