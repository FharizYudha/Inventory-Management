package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dto.fault.CustomException;
import com.example.inventorymanagement.model.InventoryModel;
import com.example.inventorymanagement.model.ItemModel;
import com.example.inventorymanagement.model.OrdersModel;
import com.example.inventorymanagement.repository.InventoryRepository;
import com.example.inventorymanagement.repository.ItemRepository;
import com.example.inventorymanagement.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrdersRepository orderRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private OrderService orderService;

    private ItemModel testItem;
    private OrdersModel testOrder;

    @BeforeEach
    void setUp() {
        testItem = new ItemModel();
        testItem.setId(1L);
        testItem.setName("Test Item");
        testItem.setPrice(100.0);

        testOrder = new OrdersModel();
        testOrder.setId(1L);
        testOrder.setOrderNo("O1");
        testOrder.setItem(testItem);
        testOrder.setQty(5);
    }

    @Test
    void testSave_Success() {
        when(orderRepository.existsByOrderNo("O1")).thenReturn(false);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(inventoryRepository.calculateRemainingStock(1L)).thenReturn(10);
        when(orderRepository.save(any(OrdersModel.class))).thenReturn(testOrder);
        when(inventoryRepository.save(any(InventoryModel.class))).thenReturn(new InventoryModel());

        OrdersModel result = orderService.save(testOrder);

        assertNotNull(result);
        assertEquals("O1", result.getOrderNo());
        assertEquals(500.0, result.getPrice()); // 100 * 5
        verify(orderRepository).save(any(OrdersModel.class));
        verify(inventoryRepository).save(any(InventoryModel.class));
    }

    @Test
    void testSave_InsufficientStock() {
        when(orderRepository.existsByOrderNo("O1")).thenReturn(false);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(inventoryRepository.calculateRemainingStock(1L)).thenReturn(3); // Less than required

        assertThrows(CustomException.class, () -> orderService.save(testOrder));
        verify(orderRepository, never()).save(any());
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void testSave_ZeroStock() {
        when(orderRepository.existsByOrderNo("O1")).thenReturn(false);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(inventoryRepository.calculateRemainingStock(1L)).thenReturn(0);

        assertThrows(CustomException.class, () -> orderService.save(testOrder));
    }

}
