package com.delivery.yunyun.service;

import com.delivery.yunyun.config.security.JwtTokenProvider;
import com.delivery.yunyun.domain.DeliveryRider;
import com.delivery.yunyun.domain.Order;
import com.delivery.yunyun.domain.OrderStatus;
import com.delivery.yunyun.domain.RiderStatus;
import com.delivery.yunyun.dto.request.deliveryRider.*;
import com.delivery.yunyun.dto.response.LoginResponse;
import com.delivery.yunyun.dto.response.deliveryRider.DeliveryOrderInfo;
import com.delivery.yunyun.dto.response.deliveryRider.OrderInfoResponse;
import com.delivery.yunyun.dto.response.deliveryRider.RiderInfoResponse;
import com.delivery.yunyun.error.CustomException;
import com.delivery.yunyun.error.ErrorCode;
import com.delivery.yunyun.repository.DeliveryRiderRepository;
import com.delivery.yunyun.repository.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@AllArgsConstructor
public class DeliveryRiderService {
    private final DeliveryRiderRepository deliveryRiderRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final StoreService storeService;
    private final OrderQueryService orderQueryService;

    public void deliveryOrderStatus(DeliveryRider rider, DeliveryRequest request) {
        // 조리 완료 후 픽업할 때
        if(request.status().equals("DELIVERING")){
            System.out.println("deliveryOrderStatus 들어옴");
            Order order = orderRepository.findById(request.orderId())
                    .orElseThrow(() -> new CustomException(ErrorCode.ORDER_NOT_FOUND));
            order.setOrderStatus(OrderStatus.DELIVERING);
            rider.setStatus(RiderStatus.DELIVERING);
            rider.setOrderId(request.orderId());

            orderRepository.save(order);
            deliveryRiderRepository.save(rider);

            simpMessagingTemplate.convertAndSend(
                    "/topic/owner/delivery/"+storeService.getOwnerId(order.getStoreId()),
                    DeliveryOrderInfoRequest.builder()
                            .name(rider.getName())
                            .phoneNumber(rider.getPhoneNumber())
                            .orderId(request.orderId())
                            .build()
            );

        }
        // 점주와 배달원 매칭작업할 때
        else if (request.status().equals("MATCHING")) {
            Order order = orderRepository.findById(request.orderId())
                    .orElseThrow(() -> new CustomException(ErrorCode.ORDER_NOT_FOUND));

            rider.setOrderId(request.orderId());

            deliveryRiderRepository.save(rider);

            simpMessagingTemplate.convertAndSend(
                    "/topic/owner/delivery/"+storeService.getOwnerId(order.getStoreId()),
                    DeliveryOrderInfoRequest.builder()
                            .name(rider.getName())
                            .phoneNumber(rider.getPhoneNumber())
                            .orderId(request.orderId())
                            .build()
            );
        }
        // 배달 중에서 배달 완료로 바꿀 때
        else{
            Order order = orderRepository.findById(request.orderId())
                    .orElseThrow(() -> new CustomException(ErrorCode.ORDER_NOT_FOUND));
            order.setOrderStatus(OrderStatus.DELIVERED);
            rider.setStatus(RiderStatus.AVAILABLE);
            rider.setOrderId(null);
            
            orderRepository.save(order);
            deliveryRiderRepository.save(rider);
        }
    }

    public void deliverStatus(DeliveryRider rider, DeliverStatusRequest request) {
        if(request.deliveryStatus().equals("AVAILABLE")){
            rider.setStatus(RiderStatus.AVAILABLE);
        }
        else{
            rider.setStatus(RiderStatus.INACTIVE);
        }
        deliveryRiderRepository.save(rider);
    }

    public void deliveryCreate(CreateDeliveryRiderRequest request) {
        DeliveryRider rider = DeliveryRider.builder()
                .userId(request.userId())
                .password(passwordEncoder.encode(request.password()))
                .name(request.name())
                .phoneNumber(request.phoneNumber())
                .roles(Collections.singletonList("ROLE_DELIVERY"))
                .build();
        deliveryRiderRepository.save(rider);
    }

    public void deliveryUpdate(DeliveryRider deliveryRider, UpdateDeliveryRiderRequest request) {
        if(request.password() != null){
            deliveryRider.setPassword(request.password());
        }
        if(request.phoneNumber() != null){
            deliveryRider.setPhoneNumber(request.phoneNumber());
        }

        deliveryRiderRepository.save(deliveryRider);
    }

    public void deliveryDelete(DeliveryRider deliveryRider) {
        deliveryRiderRepository.deleteById(deliveryRider.getId());
    }

    public RiderInfoResponse deliverInfo(DeliveryRider rider) {
        return RiderInfoResponse.builder()
                .userId(rider.getUserId())
                .phoneNumber(rider.getPhoneNumber())
                .status(String.valueOf(rider.getStatus()))
                .build();
    }

    public LoginResponse login(DeliveryRiderLoginRequest request) {
        DeliveryRider rider = deliveryRiderRepository.findByUserId(request.userId())
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        if(!passwordEncoder.matches(request.password(), rider.getPassword())){
            throw new CustomException(ErrorCode.INVALID_PASSWORD); // 패스워드 일치 오류
        }
        return LoginResponse.builder()
                .id(rider.getId())
                .token(jwtTokenProvider.createToken(request.userId(), rider.getRoles()))
                .build();
    }

    public void sendMessage(Long orderId){
        List<DeliveryRider> riderList = deliveryRiderRepository.findAllByStatus(RiderStatus.AVAILABLE);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.ORDER_NOT_FOUND));

        riderList.stream()
                .forEach(rider ->
                        simpMessagingTemplate
                                .convertAndSend("/topic/delivery/"+rider.getId(), DeliveryNotificationRequest.builder()
                                        .storeName(storeService.getStoreName(order.getStoreId()))
                                        .orderId(orderId)
                                        .type("DELIVERY")
                                        .build()));
    }

    public DeliveryRider getDeliveryByOrderId(Long orderId){
        DeliveryRider rider = deliveryRiderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        return rider;
    }

    public OrderInfoResponse getOrderInfo(DeliveryRider rider, Long orderId) {
        OrderInfoResponse orderInfo = orderQueryService.getOrderInfo(orderId);
        return orderInfo;
    }
}
