package com.delivery.yunyun.repository;

import com.delivery.yunyun.domain.DeliveryMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryMappingRepository extends JpaRepository<DeliveryMapping, Long> {
    Optional<DeliveryMapping> findByOrder_OrderId(Long orderId);
}
