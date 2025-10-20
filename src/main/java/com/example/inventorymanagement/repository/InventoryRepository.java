package com.example.inventorymanagement.repository;

import com.example.inventorymanagement.model.InventoryModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryRepository extends JpaRepository<InventoryModel,Long> {

    @Query("SELECT COALESCE(SUM(CASE WHEN i.type = 'T' THEN i.qty ELSE -i.qty END), 0) " +
            "FROM InventoryModel i WHERE i.item.id = :itemId")
    Integer calculateRemainingStock(@Param("itemId") Long itemId);

}
