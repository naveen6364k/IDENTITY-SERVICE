package com.innoclique.identity.service;

import com.innoclique.identity.DTO.MenuItems;
import com.innoclique.identity.repository.MenuItemsRepository;
import com.innoclique.identity.responses.MenuItemsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class MenuItemsServiceTest {

    @Mock
    private MenuItemsRepository menuItemsRepository;

    @InjectMocks
    private MenuItemsService menuItemsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetMenuItemsByParentID_Success() {
        MenuItems menuItem = new MenuItems();
        menuItem.setMenuID(1);
        menuItem.setMenuName("Test Menu");

        when(menuItemsRepository.findMenuItemsByParentID(1, 0)).thenReturn(Collections.singletonList(menuItem));

        MenuItemsResponse response = menuItemsService.getMenuItemsByParentID(1, 0);

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertEquals(1, response.getMenuItems().size());
    }

    @Test
    void testGetMenuItemsByParentID_NotFound() {
        when(menuItemsRepository.findMenuItemsByParentID(1, 0)).thenReturn(null);

        MenuItemsResponse response = menuItemsService.getMenuItemsByParentID(1, 0);

        assertEquals(400, response.getStatusResponse().getStatusCode());
    }

    @Test
    void testGetMenuItemsByParentID_Exception() {
        when(menuItemsRepository.findMenuItemsByParentID(1, 0)).thenThrow(new RuntimeException("DB error"));

        MenuItemsResponse response = menuItemsService.getMenuItemsByParentID(1, 0);

        assertEquals(500, response.getStatusResponse().getStatusCode());
    }
}
