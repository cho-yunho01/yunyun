package com.delivery.yunyun.controller;

import com.delivery.yunyun.domain.DeliveryRider;
import com.delivery.yunyun.domain.Owner;
import com.delivery.yunyun.dto.request.deliveryRider.DeliveryRequest;
import com.delivery.yunyun.dto.response.deliveryRider.DeliveryInfoResponse;
import com.delivery.yunyun.dto.response.deliveryRider.OrderInfoResponse;
import com.delivery.yunyun.service.DeliveryMappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    // 2. 점주의 배달원 매칭 정보
    @GetMapping("/owner/deliver/info")
    private ResponseEntity<List<DeliveryInfoResponse>> getDeliveryInfo(@AuthenticationPrincipal Owner owner){
        List<DeliveryInfoResponse> response = deliveryMappingService.getDeliveryInfo(owner);
        return ResponseEntity.ok(response);
    }

    // 3. 주문상태 변화
    @PostMapping("/order/status")
    public ResponseEntity<?> deliveryOrderStatus(@AuthenticationPrincipal DeliveryRider rider, @RequestBody DeliveryRequest request){
        deliveryMappingService.deliveryOrderStatus(rider, request);
        return ResponseEntity.ok().build();
    }

}
