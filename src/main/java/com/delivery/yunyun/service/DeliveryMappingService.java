package com.delivery.yunyun.service;

import com.delivery.yunyun.domain.*;
import com.delivery.yunyun.dto.request.deliveryRider.DeliveryNotificationRequest;
import com.delivery.yunyun.dto.request.deliveryRider.DeliveryRequest;
import com.delivery.yunyun.dto.response.deliveryRider.DeliveryInfoResponse;
import com.delivery.yunyun.dto.response.deliveryRider.DeliveryOrderInfo;
import com.delivery.yunyun.dto.response.deliveryRider.OrderInfoResponse;
import com.delivery.yunyun.error.CustomException;
import com.delivery.yunyun.error.ErrorCode;
import com.delivery.yunyun.repository.DeliveryMappingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryMappingService {

    private final DeliveryMappingRepository deliveryMappingRepository;
    private final MenuService menuService;
    private final StoreService storeService;
    private final OrderService orderService;
    private final SimpMessagingTemplate simpMessagingTemplate;

    public List<OrderInfoResponse> getOrderInfo(DeliveryRider rider) {

        List<DeliveryMapping> deliveryMappingList = deliveryMappingRepository.findAllByDeliveryRider_Id(rider.getId());

        // 나중에 성능 따져봤을 때 고려해보기
        return deliveryMappingList.stream()
                .filter(mapping -> mapping.getOrder().getOrderStatus() != OrderStatus.DELIVERED)
                .map(
                mapping -> {
                    Order order = mapping.getOrder();

                    List<OrderItem> orderItems = order.getOrderItemList();

                    List<DeliveryOrderInfo> deliveryOrderInfos =
                            menuService.getOrderInfo(orderItems);

                    String storeName = storeService.getStoreName(order.getStoreId());

                    return OrderInfoResponse.builder()
                            .storeName(storeName)
                            .orderId(order.getOrderId())
                            .totalPrice(order.getTotalPrice())
                            .infoList(deliveryOrderInfos)
                            .orderStatus(order.getOrderStatus())
                            .matchingStatus(mapping.getMatchingStatus())
                            .build();
                }
        ).toList();
    }

    public List<DeliveryInfoResponse> getDeliveryInfo(Owner owner) {
        Long storeId = owner.getStoreId();
        List<DeliveryMapping> deliveryMappingList = deliveryMappingRepository.findAllByOrder_StoreId(storeId);
        // 나중에 성능 개선 필요해보임
        return deliveryMappingList.stream().map(
                mapping -> {
                    DeliveryRider rider = mapping.getDeliveryRider();
                    Order order = mapping.getOrder();
                    return DeliveryInfoResponse.builder()
                            .name(rider.getName())
                            .phoneNumber(rider.getPhoneNumber())
                            .orderId(order.getOrderId())
                            .build();
                }
        ).toList();
    }

    public OrderInfoResponse deliveryOrderStatus(DeliveryRider rider, DeliveryRequest request) {
        // 조리 완료 후 픽업할 때
        if(request.status().equals("DELIVERING")){
            Order order = deliveryMappingRepository.findByOrder_OrderId(request.orderId())
                    .orElseThrow(() -> new CustomException(ErrorCode.ORDER_NOT_FOUND))
                    .getOrder();

            order.setOrderStatus(OrderStatus.DELIVERING);
            rider.setStatus(RiderStatus.DELIVERING);

            DeliveryMapping deliveryMapping = deliveryMappingRepository.findByOrder_OrderId(request.orderId())
                            .orElseThrow(() -> new CustomException(ErrorCode.DELIVERY_MAPPING_NOT_FOUND));

            deliveryMapping.setMatchingStatus(MatchingStatus.DELIVERED);
            deliveryMapping.setOrder(order);
            deliveryMapping.setDeliveryRider(rider);

            deliveryMappingRepository.save(deliveryMapping);

            return null;

        }
        // 점주와 배달원 매칭작업할 때
        else if (request.status().equals("MATCHING")) {
            Order order = orderService.getOrderEntity(request.orderId());

            DeliveryMapping deliveryMapping = DeliveryMapping.builder()
                    .deliveryRider(rider)
                    .order(order)
                    .matchingStatus(MatchingStatus.WAITING)
                    .build();

            List<OrderItem> orderItems = order.getOrderItemList();

            List<DeliveryOrderInfo> deliveryOrderInfos =
                    menuService.getOrderInfo(orderItems);

            String storeName = storeService.getStoreName(order.getStoreId());

            deliveryMappingRepository.save(deliveryMapping);

            simpMessagingTemplate.convertAndSend(
                    "/topic/owner/delivery/"+storeService.getOwnerId(order.getStoreId()),
                    DeliveryInfoResponse.builder()
                            .name(rider.getName())
                            .phoneNumber(rider.getPhoneNumber())
                            .orderId(request.orderId())
                            .build()
            );
            return OrderInfoResponse.builder()
                    .storeName(storeName)
                    .orderId(order.getOrderId())
                    .totalPrice(order.getTotalPrice())
                    .infoList(deliveryOrderInfos)
                    .orderStatus(order.getOrderStatus())
                    .matchingStatus(deliveryMapping.getMatchingStatus())
                    .build();
        }
        // 배달 중에서 배달 완료로 바꿀 때
        else{
            Order order = deliveryMappingRepository.findByOrder_OrderId(request.orderId())
                    .orElseThrow(() -> new CustomException(ErrorCode.ORDER_NOT_FOUND))
                    .getOrder();

            order.setOrderStatus(OrderStatus.DELIVERED);

            // 라이더 상태값에 대해 고민해보기
            rider.setStatus(RiderStatus.AVAILABLE);

            // 일단 매칭기록은 삭제하지 않는 방향으로 설정 나중에 기록으로 찾아봐야 하기 때문
            DeliveryMapping deliveryMapping = deliveryMappingRepository.findByOrder_OrderId(request.orderId())
                    .orElseThrow(() -> new CustomException(ErrorCode.DELIVERY_MAPPING_NOT_FOUND));

            deliveryMapping.setMatchingStatus(MatchingStatus.DELIVERED);
            deliveryMapping.setOrder(order);
            deliveryMapping.setDeliveryRider(rider);

            deliveryMappingRepository.save(deliveryMapping);

        }
        return null;
    }

    public void completeCooking(Owner owner, Long orderId) {
        System.out.println("completeCooking 들어옴");
        DeliveryMapping deliveryMapping = deliveryMappingRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.DELIVERY_MAPPING_NOT_FOUND));

        Order order = deliveryMapping.getOrder();

        order.setOrderStatus(OrderStatus.COOKING_COMPLETED);

        deliveryMapping.setMatchingStatus(MatchingStatus.PICKED_UP);

        deliveryMappingRepository.save(deliveryMapping);


        simpMessagingTemplate.convertAndSend("/topic/delivery/completed/"+deliveryMapping.getDeliveryRider().getId(),
                DeliveryNotificationRequest.builder()
                        .storeName(storeService.getStoreName(order.getStoreId()))
                        .orderId(orderId)
                        .type("PICK_UP")
                        .build()
        );
    }
}