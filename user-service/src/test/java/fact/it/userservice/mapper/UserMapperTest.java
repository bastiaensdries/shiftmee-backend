package fact.it.userservice.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import fact.it.userservice.dto.UserRequest;
import fact.it.userservice.dto.UserResponse;
import fact.it.userservice.model.Role;
import fact.it.userservice.model.User;
import org.junit.jupiter.api.Test;

class UserMapperTest {

    private final UserMapper userMapper = new UserMapper();

    @Test
    void toEntity_mapsAllFieldsAndLeavesRoleEmpty() {
        // Arrange
        UserRequest request =
                UserRequest.builder()
                        .name("Test Vrijwilliger")
                        .phone("0470 00 00 00")
                        .imageUrl("/images/photo")
                        .build();

        // Act
        User user = userMapper.toEntity("vrijwilliger@example.com", request);

        // Assert
        assertNull(user.getId());
        assertEquals("vrijwilliger@example.com", user.getEmail());
        assertEquals("Test Vrijwilliger", user.getName());
        assertEquals("0470 00 00 00", user.getPhone());
        assertEquals("/images/photo", user.getImageUrl());
        assertNull(user.getRole());
    }

    @Test
    void toEntity_withNullOptionalFields_mapsNullPhoneAndImageUrl() {
        // Arrange
        UserRequest request = UserRequest.builder().name("Test Vrijwilliger").build();

        // Act
        User user = userMapper.toEntity("vrijwilliger@example.com", request);

        // Assert
        assertEquals("vrijwilliger@example.com", user.getEmail());
        assertEquals("Test Vrijwilliger", user.getName());
        assertNull(user.getPhone());
        assertNull(user.getImageUrl());
        assertNull(user.getRole());
    }

    @Test
    void updateEntity_updatesRequestFieldsAndKeepsIdEmailAndRole() {
        // Arrange
        User user =
                User.builder()
                        .id(1L)
                        .email("oud@example.com")
                        .name("Oude Naam")
                        .phone("Oud telefoonnummer")
                        .imageUrl("/images/old")
                        .role(Role.ORGANIZER)
                        .build();
        UserRequest request =
                UserRequest.builder()
                        .name("Nieuwe Naam")
                        .phone("Nieuw telefoonnummer")
                        .imageUrl("/images/new")
                        .build();

        // Act
        userMapper.updateEntity(user, request);

        // Assert
        assertEquals(1L, user.getId());
        assertEquals("oud@example.com", user.getEmail());
        assertEquals("Nieuwe Naam", user.getName());
        assertEquals("Nieuw telefoonnummer", user.getPhone());
        assertEquals("/images/new", user.getImageUrl());
        assertEquals(Role.ORGANIZER, user.getRole());
    }

    @Test
    void updateEntity_withNullOptionalFields_clearsPhoneAndImageUrl() {
        // Arrange
        User user =
                User.builder()
                        .id(1L)
                        .email("oud@example.com")
                        .name("Oude Naam")
                        .phone("Oud telefoonnummer")
                        .imageUrl("/images/old")
                        .role(Role.VOLUNTEER)
                        .build();
        UserRequest request = UserRequest.builder().name("Nieuwe Naam").build();

        // Act
        userMapper.updateEntity(user, request);

        // Assert
        assertEquals(1L, user.getId());
        assertEquals("oud@example.com", user.getEmail());
        assertEquals("Nieuwe Naam", user.getName());
        assertNull(user.getPhone());
        assertNull(user.getImageUrl());
        assertEquals(Role.VOLUNTEER, user.getRole());
    }

    @Test
    void toResponse_mapsAllFields() {
        // Arrange
        User user =
                User.builder()
                        .id(1L)
                        .email("vrijwilliger@example.com")
                        .name("Test Vrijwilliger")
                        .phone("0470 00 00 00")
                        .imageUrl("/images/photo")
                        .role(Role.VOLUNTEER)
                        .build();

        // Act
        UserResponse response = userMapper.toResponse(user);

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("vrijwilliger@example.com", response.getEmail());
        assertEquals("Test Vrijwilliger", response.getName());
        assertEquals("0470 00 00 00", response.getPhone());
        assertEquals("/images/photo", response.getImageUrl());
        assertEquals(Role.VOLUNTEER, response.getRole());
    }

    @Test
    void toResponse_withNullOptionalFields_mapsNullPhoneAndImageUrl() {
        // Arrange
        User user =
                User.builder()
                        .id(1L)
                        .email("vrijwilliger@example.com")
                        .name("Test Vrijwilliger")
                        .role(Role.VOLUNTEER)
                        .build();

        // Act
        UserResponse response = userMapper.toResponse(user);

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("vrijwilliger@example.com", response.getEmail());
        assertEquals("Test Vrijwilliger", response.getName());
        assertNull(response.getPhone());
        assertNull(response.getImageUrl());
        assertEquals(Role.VOLUNTEER, response.getRole());
    }
}
