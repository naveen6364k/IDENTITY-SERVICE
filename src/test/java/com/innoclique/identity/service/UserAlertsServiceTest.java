package com.innoclique.identity.service;

import com.innoclique.identity.DTO.UserAlerts;
import com.innoclique.identity.repository.UserAlertRepository;
import com.innoclique.identity.responses.UserAlertsRresponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class UserAlertsServiceTest {

    @Mock
    private UserAlertRepository userAlertRepository;

    @InjectMocks
    private UserAlertsService userAlertsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllAlerts_Success() {
        UserAlerts alert = new UserAlerts();
        alert.setAlertID(1);
        alert.setAlertName("Test Alert");

        when(userAlertRepository.findAll()).thenReturn(Collections.singletonList(alert));

        UserAlertsRresponse response = userAlertsService.getAllAlerts();

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertEquals(1, response.getUserAlerts().size());
    }

    @Test
    void testGetAllAlerts_Empty() {
        when(userAlertRepository.findAll()).thenReturn(Collections.emptyList());

        UserAlertsRresponse response = userAlertsService.getAllAlerts();

        assertEquals(400, response.getStatusResponse().getStatusCode());
    }

    @Test
    void testGetAllAlerts_Exception() {
        when(userAlertRepository.findAll()).thenThrow(new RuntimeException("DB Error"));

        UserAlertsRresponse response = userAlertsService.getAllAlerts();

        assertEquals(500, response.getStatusResponse().getStatusCode());
    }
}
