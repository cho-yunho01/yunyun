package com.delivery.yunyun.service;

import com.delivery.yunyun.domain.DeliveryRider;
import com.delivery.yunyun.domain.Order;
import com.delivery.yunyun.domain.OrderItem;
import com.delivery.yunyun.dto.response.deliveryRider.DeliveryOrderInfo;
import com.delivery.yunyun.dto.response.deliveryRider.OrderInfoResponse;
import com.delivery.yunyun.error.CustomException;
import com.delivery.yunyun.error.ErrorCode;
import com.delivery.yunyun.repository.DeliveryMappingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryMappingService {

    private final DeliveryMappingRepository deliveryMappingRepository;
    private final MenuService menuService;
    private final StoreService storeService;

    public OrderInfoResponse getOrderInfo(DeliveryRider rider, Long orderId) {

        Order order = deliveryMappingRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new CustomException(ErrorCode.ORDER_NOT_FOUND))
                .getOrder();

        List<OrderItem> orderItems = order.getOrderItemList();

        List<DeliveryOrderInfo> deliveryOrderInfos =
                menuService.getOrderInfo(orderItems);

        String storeName = storeService.getStoreName(order.getStoreId());

        return OrderInfoResponse.builder()
                .storeName(storeName)
                .orderId(orderId)
                .totalPrice(order.getTotalPrice())
                .infoList(deliveryOrderInfos)
                .build();
    }
}