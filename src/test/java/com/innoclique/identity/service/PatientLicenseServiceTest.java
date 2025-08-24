package com.innoclique.identity.service;

import com.innoclique.identity.DTO.License;
import com.innoclique.identity.DTO.LicenseValidation;
import com.innoclique.identity.entity.PatientDetailsEntity;
import com.innoclique.identity.entity.PatientLocationMappingEntity;
import com.innoclique.identity.repository.LocationRepository;
import com.innoclique.identity.repository.PatientDetailsRepository;
import com.innoclique.identity.repository.PatientLicenseValidationRepository;
import com.innoclique.identity.repository.PatientLocationMappingRepository;
import com.innoclique.identity.responses.LicenseResponse;
import com.innoclique.identity.responses.StatusResponse;
import com.innoclique.identity.utils.LicenseKeyGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Date;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class PatientLicenseServiceTest {

    @Mock
    private PatientDetailsRepository patientDetailsRepository;
    @Mock
    private LicenseKeyGenerator licenseKeyGenerator;
    @Mock
    private LocationRepository locationRepository;
    @Mock
    private PatientLocationMappingRepository patientLocationMappingRepository;
    @Mock
    private PatientLicenseValidationRepository patientLicenseValidationRepository;

    @InjectMocks
    private PatientLicenseService patientLicenseService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGeneratePatientLicense_Success() {
        License license = new License();
        license.setPatientId(1);
        license.setLocationName("Test Location");
        license.setProviderId(1);
        license.setVisitDate(new Date(System.currentTimeMillis()));

        PatientDetailsEntity patient = new PatientDetailsEntity();
        patient.setPatientId(1);
        patient.setFirstName("John");
        patient.setLastName("Doe");
        patient.setDateOfBirth(Date.valueOf("1990-01-01"));

        when(locationRepository.findLocationIdByLocationName("Test Location")).thenReturn(1);
        when(patientDetailsRepository.findById(1)).thenReturn(Optional.of(patient));
        when(licenseKeyGenerator.generateLicenseKey(anyString(), anyString(), anyString(), anyString())).thenReturn("test-license-key");
        when(patientLocationMappingRepository.save(any(PatientLocationMappingEntity.class))).thenReturn(new PatientLocationMappingEntity());

        StatusResponse response = patientLicenseService.generatePatientLicense(license);

        assertEquals(200, response.getStatusCode());
    }

    @Test
    void testGeneratePatientLicense_PatientNotFound() {
        License license = new License();
        license.setPatientId(1);

        when(patientDetailsRepository.findById(1)).thenReturn(Optional.empty());

        StatusResponse response = patientLicenseService.generatePatientLicense(license);

        assertEquals(404, response.getStatusCode());
    }

    @Test
    void testValidateLicenseKey_Success() {
        LicenseValidation validation = new LicenseValidation();
        validation.setPatientId(1);

        when(patientLicenseValidationRepository.validateLicenseKey("valid-key")).thenReturn(Collections.singletonList(validation));

        LicenseResponse response = patientLicenseService.validateLicenseKey("valid-key");

        assertEquals(200, response.getStatusResponse().getStatusCode());
    }

    @Test
    void testValidateLicenseKey_InvalidKey() {
        when(patientLicenseValidationRepository.validateLicenseKey("invalid-key")).thenReturn(Collections.emptyList());

        LicenseResponse response = patientLicenseService.validateLicenseKey("invalid-key");

        assertEquals(400, response.getStatusResponse().getStatusCode());
    }

    @Test
    void testValidateLicenseKey_EmptyPatientId() {
        LicenseValidation validation = new LicenseValidation();
        validation.setPatientId(0); // Empty patient ID

        when(patientLicenseValidationRepository.validateLicenseKey("empty-patient-id-key")).thenReturn(Collections.singletonList(validation));

        LicenseResponse response = patientLicenseService.validateLicenseKey("empty-patient-id-key");

        assertEquals(400, response.getStatusResponse().getStatusCode());
    }
}
