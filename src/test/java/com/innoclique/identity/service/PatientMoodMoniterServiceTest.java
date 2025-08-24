package com.innoclique.identity.service;

import com.innoclique.identity.DTO.PatientMoodMoniter;
import com.innoclique.identity.entity.PatientMoodMoniterEntity;
import com.innoclique.identity.repository.PatientMoodMoniterRepository;
import com.innoclique.identity.responses.StatusResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class PatientMoodMoniterServiceTest {

    @Mock
    private PatientMoodMoniterRepository patientMoodMoniterRepository;

    @InjectMocks
    private PatientMoodMoniterService patientMoodMoniterService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testInsertMoodStatus_Success() {
        PatientMoodMoniter dto = new PatientMoodMoniter();
        dto.setPlid(1);
        dto.setMoodStatusID(1);

        when(patientMoodMoniterRepository.save(any(PatientMoodMoniterEntity.class))).thenReturn(new PatientMoodMoniterEntity());

        StatusResponse response = patientMoodMoniterService.insertMoodStatus(dto);

        assertEquals(200, response.getStatusCode());
        assertEquals("MoodStatus Inserted Successfully", response.getMessage());
    }

    @Test
    void testInsertMoodStatus_InvalidId() {
        PatientMoodMoniter dto = new PatientMoodMoniter();
        dto.setPlid(1);
        dto.setMoodStatusID(0); // Invalid ID

        StatusResponse response = patientMoodMoniterService.insertMoodStatus(dto);

        assertEquals(400, response.getStatusCode());
        assertEquals("MoodStatus was not Inserted invalid ID", response.getMessage());
    }

    @Test
    void testInsertMoodStatus_Exception() {
        PatientMoodMoniter dto = new PatientMoodMoniter();
        dto.setPlid(1);
        dto.setMoodStatusID(1);

        when(patientMoodMoniterRepository.save(any(PatientMoodMoniterEntity.class))).thenThrow(new RuntimeException("DB Error"));

        StatusResponse response = patientMoodMoniterService.insertMoodStatus(dto);

        assertEquals(500, response.getStatusCode());
        assertEquals("Internal Server Error", response.getMessage());
    }
}
