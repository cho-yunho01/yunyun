package com.delivery.yunyun.dto.response.deliveryRider;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record OrderInfoResponse(
        String storeName,
        Long orderId,
        BigDecimal totalPrice,
        List<DeliveryOrderInfo> infoList,
        Boolean pickUp
) {
}
