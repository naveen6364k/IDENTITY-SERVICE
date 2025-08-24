package com.innoclique.identity.service;

import com.innoclique.identity.DTO.Location;
import com.innoclique.identity.DTO.Provider;
import com.innoclique.identity.entity.LocationDetailsEntity;
import com.innoclique.identity.repository.LocationRepository;
import com.innoclique.identity.repository.ProviderRepository;
import com.innoclique.identity.responses.EditLocationDetailsResponse;
import com.innoclique.identity.responses.LocationResponse;
import com.innoclique.identity.responses.ProviderResponse;
import com.innoclique.identity.responses.StatusResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class LocationServiceTest {

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private ProviderRepository providerRepository;

    @InjectMocks
    private LocationService locationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testQuery() {
        assertThrows(UnsupportedOperationException.class, () -> locationService.query(new Location()));
    }

    @Test
    void testGetAllLocations_Success() {
        LocationDetailsEntity locationEntity = new LocationDetailsEntity();
        locationEntity.setLocationId(1);
        locationEntity.setLocationName("Test Location");

        when(locationRepository.findAll()).thenReturn(Collections.singletonList(locationEntity));

        LocationResponse response = locationService.getAllLocations();

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertEquals(1, response.getTotalRecords());
        assertEquals(1, response.getFinalList().size());
    }

    @Test
    void testGetAllLocations_Empty() {
        when(locationRepository.findAll()).thenReturn(Collections.emptyList());

        LocationResponse response = locationService.getAllLocations();

        assertEquals(400, response.getStatusResponse().getStatusCode());
        assertNull(response.getTotalRecords());
        assertTrue(response.getFinalList().isEmpty());
    }

    @Test
    void testEditLocations_Success() {
        Location location = new Location();
        location.setLocationId(1);

        LocationDetailsEntity locationEntity = new LocationDetailsEntity();
        locationEntity.setLocationId(1);

        when(locationRepository.findByLocationId(1)).thenReturn(locationEntity);

        EditLocationDetailsResponse response = locationService.editLocations(location);

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertNotNull(response.getResult());
    }

    @Test
    void testEditLocations_NotFound() {
        Location location = new Location();
        location.setLocationId(1);

        when(locationRepository.findByLocationId(1)).thenReturn(null);

        EditLocationDetailsResponse response = locationService.editLocations(location);

        assertEquals(400, response.getStatusResponse().getStatusCode());
    }

    @Test
    void testUpdateLocation_Success() {
        Location locationDTO = new Location();
        locationDTO.setLocationId(1);
        locationDTO.setLocationName("Updated Name");

        LocationDetailsEntity locationEntity = new LocationDetailsEntity();
        locationEntity.setLocationId(1);

        when(locationRepository.findByLocationId(1)).thenReturn(locationEntity);
        when(locationRepository.save(any(LocationDetailsEntity.class))).thenAnswer(i -> {
            LocationDetailsEntity savedEntity = i.getArgument(0);
            savedEntity.setLocationId(1); // Simulate saving
            return savedEntity;
        });

        EditLocationDetailsResponse response = locationService.updateLocation(locationDTO);

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertEquals("Updated Name", response.getResult().getLocationName());
    }

    @Test
    void testAddLocation_Success() {
        LocationDetailsEntity locationEntity = new LocationDetailsEntity();
        locationEntity.setLocationName("New Location");

        when(locationRepository.save(any(LocationDetailsEntity.class))).thenAnswer(i -> {
            LocationDetailsEntity savedEntity = i.getArgument(0);
            savedEntity.setLocationId(1); // Simulate saving
            return savedEntity;
        });

        StatusResponse response = locationService.addLocation(locationEntity);

        assertEquals(200, response.getStatusCode());
    }

    @Test
    void testAddLocation_Failure() {
        LocationDetailsEntity locationEntity = new LocationDetailsEntity();
        locationEntity.setLocationName("New Location");

        when(locationRepository.save(any(LocationDetailsEntity.class))).thenAnswer(i -> i.getArgument(0));

        StatusResponse response = locationService.addLocation(locationEntity);

        assertEquals(400, response.getStatusCode());
    }

    @Test
    void testGetAllProviders_Success() {
        Provider provider = new Provider();
        provider.setProviderId(1);
        provider.setProviderName("Test Provider");

        when(providerRepository.getAllProviders()).thenReturn(Collections.singletonList(provider));

        ProviderResponse response = locationService.getAllProviders();

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertFalse(response.getResult().isEmpty());
    }

    @Test
    void testGetAllProviders_Empty() {
        when(providerRepository.getAllProviders()).thenReturn(null);

        ProviderResponse response = locationService.getAllProviders();

        assertEquals(400, response.getStatusResponse().getStatusCode());
        assertNull(response.getResult());
    }
}
