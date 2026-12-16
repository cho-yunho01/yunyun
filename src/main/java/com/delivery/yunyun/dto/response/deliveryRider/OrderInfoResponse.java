package com.delivery.yunyun.dto.response.deliveryRider;

import com.delivery.yunyun.domain.MatchingStatus;
import com.delivery.yunyun.domain.OrderStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record OrderInfoResponse(
        String storeName,
        Long orderId,
        BigDecimal totalPrice,
        List<DeliveryOrderInfo> infoList,
        OrderStatus orderStatus,
        MatchingStatus matchingStatus
) {
}
