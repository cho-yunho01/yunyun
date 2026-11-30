package com.delivery.yunyun.repository;

import com.delivery.yunyun.domain.FavoriteStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteStoreRepository extends JpaRepository<FavoriteStore, Long> {
    boolean existsByCustomer_CustomerIdAndStore_StoreId(Long customerId, Long storeId);

    Optional<FavoriteStore> findByCustomer_CustomerIdAndStore_StoreId(Long customerId, Long storeId);

    List<FavoriteStore> findAllByCustomer_CustomerId(Long customerId);
}
