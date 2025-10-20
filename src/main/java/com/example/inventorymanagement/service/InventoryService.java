package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dto.fault.CustomException;
import com.example.inventorymanagement.model.InventoryModel;
import com.example.inventorymanagement.model.ItemModel;
import com.example.inventorymanagement.repository.InventoryRepository;
import com.example.inventorymanagement.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.naming.InsufficientResourcesException;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public InventoryModel getById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new CustomException("Inventory not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<InventoryModel> getAllWithPagination(Pageable pageable) {
        return inventoryRepository.findAll(pageable);
    }

    @Transactional
    public InventoryModel save(InventoryModel inventory) {
        // Validate item exists
        ItemModel item = itemRepository.findById(inventory.getItem().getId())
                .orElseThrow(() -> new CustomException("Item not found with id: " + inventory.getItem().getId()));

        inventory.setItem(item);

        // For withdrawal, check if sufficient stock exists
        if (inventory.getType() == InventoryModel.InventoryType.W) {
            Integer currentStock = inventoryRepository.calculateRemainingStock(item.getId());
            if (currentStock < inventory.getQty()) {
                throw new CustomException(
                        "Insufficient stock for withdrawal. Current stock: " + currentStock +
                                ", Requested: " + inventory.getQty()
                );
            }
        }

        return inventoryRepository.save(inventory);
    }

    @Transactional
    public InventoryModel update(Long id, InventoryModel inventoryDetails) {
        InventoryModel inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new CustomException("Inventory not found with id: " + id));

        // Validate item exists
        ItemModel item = itemRepository.findById(inventoryDetails.getItem().getId())
                .orElseThrow(() -> new CustomException("Item not found with id: " + inventoryDetails.getItem().getId()));

        // Calculate stock impact of the change
        Integer currentStock = inventoryRepository.calculateRemainingStock(item.getId());

        // Revert the old transaction
        if (inventory.getType() == InventoryModel.InventoryType.T) {
            currentStock -= inventory.getQty();
        } else {
            currentStock += inventory.getQty();
        }

        // Apply new transaction
        if (inventoryDetails.getType() == InventoryModel.InventoryType.T) {
            currentStock += inventoryDetails.getQty();
        } else {
            currentStock -= inventoryDetails.getQty();
        }

        // Check if new stock would be negative
        if (currentStock < 0) {
            throw new CustomException(
                    "Invalid operation would result in negative stock: " + currentStock
            );
        }

        inventory.setItem(item);
        inventory.setQty(inventoryDetails.getQty());
        inventory.setType(inventoryDetails.getType());

        return inventoryRepository.save(inventory);
    }

    @Transactional
    public void delete(Long id) {
        InventoryModel inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new CustomException("Inventory not found with id: " + id));

        inventoryRepository.delete(inventory);
    }

}
