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
    private ResponseEntity<List<OrderInfoResponse>> getOrderInfo(@AuthenticationPrincipal DeliveryRider rider){
        List<OrderInfoResponse> response = deliveryMappingService.getOrderInfo(rider);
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
    public ResponseEntity<OrderInfoResponse> deliveryOrderStatus(@AuthenticationPrincipal DeliveryRider rider, @RequestBody DeliveryRequest request){
        OrderInfoResponse response = deliveryMappingService.deliveryOrderStatus(rider, request);
        return ResponseEntity.ok(response);
    }
    // 4. 조리 중에서 조리 완료로 변환
    @PostMapping("/cooking/{orderId}")
    public ResponseEntity<Void> completeCooking(@AuthenticationPrincipal Owner owner, @PathVariable Long orderId){
        deliveryMappingService.completeCooking(owner, orderId);
        return ResponseEntity.ok().build();
    }

}
