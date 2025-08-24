package com.innoclique.identity.service;

import com.innoclique.identity.DTO.CityMaster;
import com.innoclique.identity.repository.CityMasterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class CityMasterServiceTest {

    @Mock
    private CityMasterRepository cityMasterRepository;

    @InjectMocks
    private CityMasterService cityMasterService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetCitysByState() {
        CityMaster cityMasterDTO = new CityMaster();
        cityMasterDTO.setStateId(1);

        CityMaster city = new CityMaster();
        city.setCityID(1);
        city.setCityName("Test City");
        city.setStateId(1);

        List<CityMaster> expectedCities = Collections.singletonList(city);

        when(cityMasterRepository.findByStateId(1)).thenReturn(expectedCities);

        List<CityMaster> actualCities = cityMasterService.getCitysByState(cityMasterDTO);

        assertEquals(expectedCities.size(), actualCities.size());
        assertEquals(expectedCities.get(0).getCityName(), actualCities.get(0).getCityName());
    }
}
