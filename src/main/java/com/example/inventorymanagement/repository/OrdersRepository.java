package com.example.inventorymanagement.repository;

import com.example.inventorymanagement.model.OrdersModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdersRepository extends JpaRepository<OrdersModel,Long> {
    boolean existsByOrderNo(String orderNo);
}
