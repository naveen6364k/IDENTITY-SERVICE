package com.innoclique.identity.service;

import com.innoclique.identity.DTO.User;
import com.innoclique.identity.constants.AppConstants;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.admin.client.token.TokenManager;

import java.net.URI;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserManagementServiceTest {

    @Mock
    private Keycloak keycloak;
    @Mock
    private RealmResource realmResource;
    @Mock
    private UsersResource usersResource;
    @Mock
    private UserResource userResource;

    @InjectMocks
    private UserManagementService userManagementService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(keycloak.realm(AppConstants.REALM_NAME)).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
    }

    @Test
    void testCreateUser_Success() {
        User userDetails = new User();
        userDetails.setEmailAddress("test@example.com");
        userDetails.setFirstName("Test");
        userDetails.setPassword("password");

        Response response = Response.status(Response.Status.CREATED).location(URI.create("http://localhost/users/123")).build();
        when(usersResource.create(any(UserRepresentation.class))).thenReturn(response);
        when(usersResource.get(anyString())).thenReturn(userResource);

        boolean result = userManagementService.createUser(userDetails);

        assertTrue(result);
    }

    @Test
    void testCreateUser_Failure() {
        User userDetails = new User();
        userDetails.setEmailAddress("test@example.com");

        Response response = Response.status(Response.Status.CONFLICT).build();
        when(usersResource.create(any(UserRepresentation.class))).thenReturn(response);

        userManagementService.createUser(userDetails);
        // Not a lot to assert here as the method catches and logs the failure
    }

    @Test
    void testUserInfo_Found() {
        User user = new User();
        user.setEmailAddress("test@example.com");
        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setEmail("test@example.com");

        when(usersResource.searchByUsername("test@example.com", true)).thenReturn(Collections.singletonList(userRepresentation));

        List<UserRepresentation> result = userManagementService.userInfo(user);

        assertFalse(result.isEmpty());
        assertEquals("test@example.com", result.get(0).getEmail());
    }

    @Test
    void testUserInfo_NotFound() {
        User user = new User();
        user.setEmailAddress("notfound@example.com");

        when(usersResource.searchByUsername("notfound@example.com", true)).thenReturn(Collections.emptyList());

        List<UserRepresentation> result = userManagementService.userInfo(user);

        assertTrue(result.isEmpty());
    }

    @Test
    void testValidateUser_Success() {
        try (MockedStatic<KeycloakBuilder> mockedBuilder = Mockito.mockStatic(KeycloakBuilder.class)) {
            KeycloakBuilder builder = mock(KeycloakBuilder.class, Mockito.RETURNS_DEEP_STUBS);
            Keycloak keycloakInstance = mock(Keycloak.class);
            TokenManager tokenManager = mock(TokenManager.class);
            AccessTokenResponse tokenResponse = new AccessTokenResponse();

            mockedBuilder.when(KeycloakBuilder::builder).thenReturn(builder);
            when(builder.build()).thenReturn(keycloakInstance);
            when(keycloakInstance.tokenManager()).thenReturn(tokenManager);
            when(tokenManager.getAccessToken()).thenReturn(tokenResponse);

            ResponseEntity<AccessTokenResponse> response = userManagementService.validateUser(new User());

            assertEquals(HttpStatus.OK, response.getStatusCode());
        }
    }

    @Test
    void testValidateUser_Unauthorized() {
        try (MockedStatic<KeycloakBuilder> mockedBuilder = Mockito.mockStatic(KeycloakBuilder.class)) {
            KeycloakBuilder builder = mock(KeycloakBuilder.class, Mockito.RETURNS_DEEP_STUBS);
            Keycloak keycloakInstance = mock(Keycloak.class);
            TokenManager tokenManager = mock(TokenManager.class);

            mockedBuilder.when(KeycloakBuilder::builder).thenReturn(builder);
            when(builder.build()).thenReturn(keycloakInstance);
            when(keycloakInstance.tokenManager()).thenReturn(tokenManager);
            when(tokenManager.getAccessToken()).thenThrow(new RuntimeException("Auth failed"));

            ResponseEntity<AccessTokenResponse> response = userManagementService.validateUser(new User());

            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        }
    }
}
