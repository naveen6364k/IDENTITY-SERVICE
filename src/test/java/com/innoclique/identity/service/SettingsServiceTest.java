package com.innoclique.identity.service;

import com.innoclique.identity.DTO.*;
import com.innoclique.identity.entity.AlertConfigEntity;
import com.innoclique.identity.entity.LocationDetailsEntity;
import com.innoclique.identity.entity.UserEntity;
import com.innoclique.identity.entity.UserLocationEntity;
import com.innoclique.identity.repository.*;
import com.innoclique.identity.responses.AlertConfigResponse;
import com.innoclique.identity.responses.FetchUsersReponse;
import com.innoclique.identity.responses.StatusResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class SettingsServiceTest {

    @Mock
    private AlertConfigRepository alertConfigRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserLocationRepository userLocationRepository;
    @Mock
    private LocationRepository locationRepository;
    @Mock
    private SecurityGroupRepository securityGroupRepository;

    @InjectMocks
    private SettingsService settingsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAlertConfig() {
        AlertConfigEntity config = new AlertConfigEntity();
        config.setName("TestName");
        config.setDescription("TestDesc");
        config.setDescriptionValue(10);

        when(alertConfigRepository.findAll()).thenReturn(Collections.singletonList(config));

        AlertConfigResponse response = settingsService.alertConfig();

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertNotNull(response.getJsonStructure());
    }

    @Test
    void testAddUser_Success() {
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");

        LocationMapping locationMapping = new LocationMapping();

        when(userRepository.findByFirstNameAndLastName("John", "Doe")).thenReturn(null);
        when(userRepository.save(any(UserEntity.class))).thenAnswer(i -> i.getArgument(0));

        StatusResponse response = settingsService.addUser(user, locationMapping);

        assertEquals(200, response.getStatusCode());
    }

    @Test
    void testAddUser_UserExists() {
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");

        when(userRepository.findByFirstNameAndLastName("John", "Doe")).thenReturn(new UserEntity());

        StatusResponse response = settingsService.addUser(user, new LocationMapping());

        assertEquals(400, response.getStatusCode());
    }

    @Test
    void testUpdateUser_Success() {
        User user = new User();
        user.setUserId(1);

        when(userRepository.findById(1)).thenReturn(Optional.of(new UserEntity()));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(i -> i.getArgument(0));

        StatusResponse response = settingsService.updateUser(user, new LocationMapping());

        assertEquals(200, response.getStatusCode());
    }

    @Test
    void testUpdateUser_NotFound() {
        User user = new User();
        user.setUserId(1);

        when(userRepository.findById(1)).thenReturn(Optional.empty());

        StatusResponse response = settingsService.updateUser(user, new LocationMapping());

        assertEquals(404, response.getStatusCode());
    }

    @Test
    void testFetchUsersList() {
        UserEntity userEntity = new UserEntity();
        userEntity.setUserId(1);
        userEntity.setSecurityGroupId(1);

        when(userRepository.findAll()).thenReturn(Collections.singletonList(userEntity));
        when(securityGroupRepository.findGroupNameBySecurityGroupId(1)).thenReturn("Admin");
        when(userLocationRepository.findByUserAndDefaultFlag(any(UserEntity.class), 1)).thenReturn(null);

        FetchUsersReponse response = settingsService.fetchUsersList();

        assertEquals(200, response.getStatusResponse().getStatusCode());
        assertEquals(1, response.getUsers().size());
    }
}
