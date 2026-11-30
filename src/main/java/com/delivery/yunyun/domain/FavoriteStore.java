package com.delivery.yunyun.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteStore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long favoriteStoreId;

    @ManyToOne
    private Customer customer;

    @ManyToOne
    private Store store;
}
