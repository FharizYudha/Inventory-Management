package com.example.inventorymanagement.service;

import com.example.inventorymanagement.dto.fault.CustomException;
import com.example.inventorymanagement.model.ItemModel;
import com.example.inventorymanagement.repository.InventoryRepository;
import com.example.inventorymanagement.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private ItemService itemService;

    private ItemModel testItem;

    @BeforeEach
    void setUp() {
        testItem = new ItemModel();
        testItem.setId(1L);
        testItem.setName("Test Item");
        testItem.setPrice(100.0);
    }

    @Test
    void testGetById_Success() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(inventoryRepository.calculateRemainingStock(1L)).thenReturn(50);

        ItemModel result = itemService.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Item", result.getName());
        assertEquals(50, result.getRemainingStock());
        verify(itemRepository).findById(1L);
        verify(inventoryRepository).calculateRemainingStock(1L);
    }

    @Test
    void testGetById_NotFound() {
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomException.class, () -> itemService.getById(1L));
        verify(itemRepository).findById(1L);
    }

    @Test
    void testGetAllWithPagination() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ItemModel> itemPage = new PageImpl<>(Arrays.asList(testItem));

        when(itemRepository.findAll(pageable)).thenReturn(itemPage);
        when(inventoryRepository.calculateRemainingStock(anyLong())).thenReturn(50);

        Page<ItemModel> result = itemService.getAllWithPagination(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(50, result.getContent().get(0).getRemainingStock());
        verify(itemRepository).findAll(pageable);
    }

    @Test
    void testSave() {
        when(itemRepository.save(any(ItemModel.class))).thenReturn(testItem);

        ItemModel result = itemService.save(testItem);

        assertNotNull(result);
        assertEquals("Test Item", result.getName());
        verify(itemRepository).save(testItem);
    }

    @Test
    void testUpdate_Success() {
        ItemModel updatedDetails = new ItemModel();
        updatedDetails.setName("Updated Item");
        updatedDetails.setPrice(200.0);

        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(itemRepository.save(any(ItemModel.class))).thenReturn(testItem);

        ItemModel result = itemService.update(1L, updatedDetails);

        assertNotNull(result);
        assertEquals("Updated Item", result.getName());
        assertEquals(200.0, result.getPrice());
        verify(itemRepository).findById(1L);
        verify(itemRepository).save(testItem);
    }

    @Test
    void testDelete_Success() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        doNothing().when(itemRepository).delete(testItem);

        itemService.delete(1L);

        verify(itemRepository).findById(1L);
        verify(itemRepository).delete(testItem);
    }

    @Test
    void testDelete_NotFound() {
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomException.class, () -> itemService.delete(1L));
        verify(itemRepository).findById(1L);
        verify(itemRepository, never()).delete(any());
    }

}
