package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dto.fault.CustomException;
import com.example.inventorymanagement.model.InventoryModel;
import com.example.inventorymanagement.model.ItemModel;
import com.example.inventorymanagement.model.OrdersModel;
import com.example.inventorymanagement.repository.InventoryRepository;
import com.example.inventorymanagement.repository.ItemRepository;
import com.example.inventorymanagement.repository.OrdersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrdersRepository orderRepository;
    private final ItemRepository itemRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public OrdersModel getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new CustomException("Order not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<OrdersModel> getAllWithPagination(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    @Transactional
    public OrdersModel save(OrdersModel order) {
        // Check if order number already exists
        if (orderRepository.existsByOrderNo(order.getOrderNo())) {
            throw new CustomException("Order number already exists: " + order.getOrderNo());
        }

        // Validate item exists
        ItemModel item = itemRepository.findById(order.getItem().getId())
                .orElseThrow(() -> new CustomException("Item not found with id: " + order.getItem().getId()));

        // Check remaining stock
        Integer remainingStock = inventoryRepository.calculateRemainingStock(item.getId());
        if (remainingStock < order.getQty()) {
            throw new CustomException(
                    "Insufficient stock for item: " + item.getName() +
                            ". Available: " + remainingStock +
                            ", Requested: " + order.getQty()
            );
        }

        order.setItem(item);
        order.setPrice(item.getPrice() * order.getQty());

        // Save order
        OrdersModel savedOrder = orderRepository.save(order);

        // Automatically create withdrawal inventory transaction
        InventoryModel withdrawal = new InventoryModel();
        withdrawal.setItem(item);
        withdrawal.setQty(order.getQty());
        withdrawal.setType(InventoryModel.InventoryType.W);
        inventoryRepository.save(withdrawal);

        return savedOrder;
    }

    @Transactional
    public OrdersModel update(Long id, OrdersModel orderDetails) {
        OrdersModel order = orderRepository.findById(id)
                .orElseThrow(() -> new CustomException("Order not found with id: " + id));

        // Check if order number is being changed and if it already exists
        if (!order.getOrderNo().equals(orderDetails.getOrderNo()) &&
                orderRepository.existsByOrderNo(orderDetails.getOrderNo())) {
            throw new CustomException("Order number already exists: " + orderDetails.getOrderNo());
        }

        // Validate item exists
        ItemModel item = itemRepository.findById(orderDetails.getItem().getId())
                .orElseThrow(() -> new CustomException("Item not found with id: " + orderDetails.getItem().getId()));

        // Check remaining stock (considering the current order's quantity)
        Integer remainingStock = inventoryRepository.calculateRemainingStock(item.getId());

        // If item changed or quantity increased, validate stock
        if (!order.getItem().getId().equals(item.getId()) || orderDetails.getQty() > order.getQty()) {
            int additionalQtyNeeded = orderDetails.getQty();
            if (order.getItem().getId().equals(item.getId())) {
                additionalQtyNeeded = orderDetails.getQty() - order.getQty();
            }

            if (remainingStock < additionalQtyNeeded) {
                throw new CustomException(
                        "Insufficient stock for item: " + item.getName() +
                                ". Available: " + remainingStock +
                                ", Additional needed: " + additionalQtyNeeded
                );
            }
        }

        order.setOrderNo(orderDetails.getOrderNo());
        order.setItem(item);
        order.setQty(orderDetails.getQty());
        order.setPrice(item.getPrice() * orderDetails.getQty());

        return orderRepository.save(order);
    }

    @Transactional
    public void delete(Long id) {
        OrdersModel order = orderRepository.findById(id)
                .orElseThrow(() -> new CustomException("Order not found with id: " + id));

        orderRepository.delete(order);
    }

}
