package com.innoclique.identity.service;

import com.innoclique.identity.DTO.MoodStatus;
import com.innoclique.identity.entity.MoodLableEntity;
import com.innoclique.identity.entity.MoodstatusEntity;
import com.innoclique.identity.repository.MoodLableRepository;
import com.innoclique.identity.repository.MoodStatusRepository;
import com.innoclique.identity.responses.MoodStatusResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Time;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

class MoodStatusServiceTest {

    @Mock
    private MoodStatusRepository moodStatusRepository;

    @Mock
    private MoodLableRepository moodLableRepository;

    @InjectMocks
    private MoodStatusService moodStatusService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetWishMoods_Success() {
        MoodStatus moodStatus = new MoodStatus();
        moodStatus.setTime("10:00:00");

        MoodstatusEntity moodstatusEntity = new MoodstatusEntity();
        moodstatusEntity.setMoodID(1);
        moodstatusEntity.setMoodName("Happy");

        when(moodStatusRepository.findAll()).thenReturn(Collections.singletonList(moodstatusEntity));
        when(moodLableRepository.findAll()).thenReturn(Collections.emptyList());

        MoodStatusResponse response = moodStatusService.getWishMoods(moodStatus);

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertNotNull(response.getResultList());
    }

    @Test
    void testGetWish() {
        MoodLableEntity morning = new MoodLableEntity();
        morning.setWish("GOODMORNING");
        morning.setTime(Time.valueOf("12:00:00"));

        MoodLableEntity afternoon = new MoodLableEntity();
        afternoon.setWish("GOODAFTERNOON");
        afternoon.setTime(Time.valueOf("16:00:00"));

        when(moodLableRepository.findAll()).thenReturn(List.of(morning, afternoon));

        assertEquals("GOODMORNING", moodStatusService.getWish("10:00:00"));
        assertEquals("GOODAFTERNOON", moodStatusService.getWish("14:00:00"));
        assertEquals("GOODEVENING", moodStatusService.getWish("18:00:00"));
    }

    @Test
    void testGetAllMoodStatus_Success() {
        MoodstatusEntity moodstatusEntity = new MoodstatusEntity();
        moodstatusEntity.setMoodID(1);
        moodstatusEntity.setMoodName("Happy");

        when(moodStatusRepository.findAll()).thenReturn(Collections.singletonList(moodstatusEntity));

        MoodStatusResponse response = moodStatusService.getAllMoodStatus();

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertNotNull(response.getResultList());
    }

    @Test
    void testGetAllMoodStatus_Empty() {
        when(moodStatusRepository.findAll()).thenReturn(Collections.emptyList());

        MoodStatusResponse response = moodStatusService.getAllMoodStatus();

        assertEquals(400, response.getStatusResponse().getStatusCode());
    }
}
