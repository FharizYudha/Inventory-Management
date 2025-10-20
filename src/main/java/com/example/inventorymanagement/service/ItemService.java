package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dto.fault.CustomException;
import com.example.inventorymanagement.model.ItemModel;
import com.example.inventorymanagement.repository.InventoryRepository;
import com.example.inventorymanagement.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public ItemModel getById(Long id) {
        ItemModel item = itemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Item not found with id: " + id));

        // Calculate and set remaining stock
        Integer remainingStock = inventoryRepository.calculateRemainingStock(id);
        item.setRemainingStock(remainingStock);

        return item;
    }

    @Transactional(readOnly = true)
    public Page<ItemModel> getAllWithPagination(Pageable pageable) {
        Page<ItemModel> items = itemRepository.findAll(pageable);

        // Set remaining stock for each item
        items.forEach(item -> {
            Integer remainingStock = inventoryRepository.calculateRemainingStock(item.getId());
            item.setRemainingStock(remainingStock);
        });

        return items;
    }

    @Transactional
    public ItemModel save(ItemModel item) {
        return itemRepository.save(item);
    }

    @Transactional
    public ItemModel update(Long id, ItemModel itemDetails) {
        ItemModel item = itemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Item not found with id: " + id));

        item.setName(itemDetails.getName());
        item.setPrice(itemDetails.getPrice());

        return itemRepository.save(item);
    }

    @Transactional
    public void delete(Long id) {
        ItemModel item = itemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Item not found with id: " + id));

        itemRepository.delete(item);
    }

}
