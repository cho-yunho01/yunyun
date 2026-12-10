package com.delivery.yunyun.controller;

import com.delivery.yunyun.domain.DeliveryRider;
import com.delivery.yunyun.dto.response.deliveryRider.OrderInfoResponse;
import com.delivery.yunyun.service.DeliveryMappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mapping")
public class DeliveryMappingController {
    private final DeliveryMappingService deliveryMappingService;

    // 1. 배달원의 현재 주문 정보
    @GetMapping("/order/info")
    private ResponseEntity<OrderInfoResponse> getOrderInfo(@AuthenticationPrincipal DeliveryRider rider, @RequestBody Long orderId){
        OrderInfoResponse response = deliveryMappingService.getOrderInfo(rider, orderId);
        return ResponseEntity.ok(response);
    }

}
