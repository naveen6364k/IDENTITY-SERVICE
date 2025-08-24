package com.innoclique.identity.service;

import com.innoclique.identity.DTO.StateMaster;
import com.innoclique.identity.entity.StateMasterEntity;
import com.innoclique.identity.repository.StateMasterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class StateMasterServiceTest {

    @Mock
    private StateMasterRepository stateMasterRepository;

    @InjectMocks
    private StateMasterService stateMasterService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllStates() {
        StateMasterEntity stateMasterEntity = new StateMasterEntity();
        stateMasterEntity.setStateId(1);
        stateMasterEntity.setStateName("Test State");

        List<StateMasterEntity> expectedStates = Collections.singletonList(stateMasterEntity);

        when(stateMasterRepository.findAll()).thenReturn(expectedStates);

        List<StateMaster> actualStates = stateMasterService.getAllStates();

        assertEquals(expectedStates.size(), actualStates.size());
        assertEquals(expectedStates.get(0).getStateName(), actualStates.get(0).getStateName());
    }
}
