package com.delivery.yunyun.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private DeliveryRider deliveryRider;

    @ManyToOne(fetch = FetchType.LAZY)
    private  Order order;

    private Boolean matching;

//    아직 Enum값으론 안 해도 괜찮을 듯
//    @Enumerated(EnumType.STRING)
//    private MatchingStatus matchingStatus;
}
