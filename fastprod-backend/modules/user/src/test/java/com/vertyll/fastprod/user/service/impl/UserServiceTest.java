package com.vertyll.fastprod.user.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

import com.vertyll.fastprod.file.api.PictureCrop;
import com.vertyll.fastprod.file.api.ProfilePictures;
import com.vertyll.fastprod.sharedinfrastructure.enums.RoleType;
import com.vertyll.fastprod.sharedinfrastructure.exception.ApiException;
import com.vertyll.fastprod.user.dto.ProfileUpdateDto;
import com.vertyll.fastprod.user.dto.UserResponseDto;
import com.vertyll.fastprod.user.entity.Role;
import com.vertyll.fastprod.user.entity.User;
import com.vertyll.fastprod.user.identity.IdentityProvider;
import com.vertyll.fastprod.user.mapper.UserMapper;
import com.vertyll.fastprod.user.repository.UserRepository;
import com.vertyll.fastprod.user.service.RoleService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleService roleService;

    @Mock
    private IdentityProvider identityProvider;

    @Mock
    private ProfilePictures pictures;

    private UserServiceImpl userService;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private Role userRole;
    private Role managerRole;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(
            userRepository,
            roleService,
            identityProvider,
            Mappers.getMapper(UserMapper.class),
            pictures
        );
        userRole = Role.builder().name(RoleType.USER).description("User role").build();
        managerRole = Role.builder().name(RoleType.MANAGER).description("Manager role").build();
    }

    @Test
    void currentUser_WhenFirstSignIn_ShouldCreateAccountFromToken() {
        when(userRepository.findByKeycloakIdWithRoles("kc-1")).thenReturn(Optional.empty());
        when(roleService.getOrCreateDefaultRole(RoleType.USER)).thenReturn(userRole);
        when(roleService.getOrCreateDefaultRole(RoleType.MANAGER)).thenReturn(managerRole);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDto result =
                userService.currentUser(token("kc-1", "jan@example.com", true, "USER", "MANAGER", "offline_access"));

        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertEquals("kc-1", saved.getKeycloakId());
        assertEquals("jan@example.com", saved.getEmail());
        assertEquals("Jan", saved.getFirstName());
        assertEquals("Kowalski", saved.getLastName());
        assertTrue(saved.isVerified());
        assertEquals(Set.of(RoleType.USER, RoleType.MANAGER), result.roles());
    }

    @Test
    void currentUser_WhenAccountExists_ShouldFollowTheToken() {
        User existing = User.builder()
            .keycloakId("kc-1")
            .firstName("Stare")
            .lastName("Imię")
            .email("stary@example.com")
            .roles(Set.of(managerRole))
            .verified(false)
            .build();
        when(userRepository.findByKeycloakIdWithRoles("kc-1")).thenReturn(Optional.of(existing));
        when(roleService.getOrCreateDefaultRole(RoleType.USER)).thenReturn(userRole);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDto result = userService.currentUser(token("kc-1", "jan@example.com", true, "USER"));

        assertEquals("jan@example.com", result.email());
        assertEquals(Set.of(RoleType.USER), result.roles());
        assertTrue(result.isVerified());
    }

    @Test
    void currentUser_WhenAccountChangedAfterTheToken_ShouldKeepTheChange() {
        User renamed = account();
        ReflectionTestUtils.setField(renamed, "updatedAt", LocalDateTime.now().plusMinutes(1));
        renamed.rename("Janusz", "Nowak");
        when(userRepository.findByKeycloakIdWithRoles("kc-1")).thenReturn(Optional.of(renamed));
        when(roleService.getOrCreateDefaultRole(RoleType.USER)).thenReturn(userRole);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDto result = userService.currentUser(token("kc-1", "jan@example.com", true, "USER"));

        assertEquals("Janusz", result.firstName());
        assertEquals("Nowak", result.lastName());
    }

    @Test
    void changeCurrentUserPicture_ShouldReplaceTheOldOne() {
        User user = account();
        user.replacePicture("pictures/old.jpg");
        MockMultipartFile picture = new MockMultipartFile(
            "picture",
            new byte[] {
                1
            }
        );
        PictureCrop crop = new PictureCrop(0, 0, 10, 10);
        when(userRepository.findByKeycloakIdWithRoles("kc-1")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(pictures.store(picture, crop)).thenReturn("pictures/new.jpg");
        when(pictures.url("pictures/new.jpg")).thenReturn("/pictures/new.jpg");

        UserResponseDto result =
                userService.changeCurrentUserPicture(token("kc-1", "jan@example.com", true, "USER"), picture, crop);

        assertEquals("/pictures/new.jpg", result.pictureUrl());
        verify(pictures).deleteAfterCommit("pictures/old.jpg");
    }

    @Test
    void removeCurrentUserPicture_ShouldForgetItAndItsFile() {
        User user = account();
        user.replacePicture("pictures/old.jpg");
        when(userRepository.findByKeycloakIdWithRoles("kc-1")).thenReturn(Optional.of(user));

        userService.removeCurrentUserPicture(token("kc-1", "jan@example.com", true, "USER"));

        assertNull(user.getPicturePath());
        verify(pictures).deleteAfterCommit("pictures/old.jpg");
    }

    @Test
    void currentUser_WhenTokenHasNoEmail_ShouldRefuse() {
        Jwt token = Jwt.withTokenValue("t")
            .header("alg", "none")
            .subject("kc-1")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(60))
            .build();

        ApiException exception = assertThrows(ApiException.class, () -> userService.currentUser(token));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getErrorCode().status());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateCurrentUserProfile_ShouldRenameInKeycloakAndLocally() {
        User existing = User.builder()
            .keycloakId("kc-1")
            .firstName("Jan")
            .lastName("Kowalski")
            .email("jan@example.com")
            .verified(true)
            .build();
        when(userRepository.findByKeycloakIdWithRoles("kc-1")).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDto result = userService.updateCurrentUserProfile(
            token("kc-1", "jan@example.com", true, "USER"),
            new ProfileUpdateDto("Janusz", "Nowak")
        );

        verify(identityProvider).rename("kc-1", "Janusz", "Nowak");
        assertEquals("Janusz", result.firstName());
        assertEquals("Nowak", result.lastName());
    }

    @Test
    void updateCurrentUserProfile_WhenAccountMissing_ShouldThrowNotFound() {
        when(userRepository.findByKeycloakIdWithRoles("kc-1")).thenReturn(Optional.empty());

        Jwt token = token("kc-1", "jan@example.com", false);
        ProfileUpdateDto update = new ProfileUpdateDto("Jan", "Nowak");

        ApiException exception =
                assertThrows(ApiException.class, () -> userService.updateCurrentUserProfile(token, update));

        assertEquals(HttpStatus.NOT_FOUND, exception.getErrorCode().status());
        assertEquals("errors.user.notFound", exception.getMessage());
        verify(identityProvider, never()).rename(any(), any(), any());
    }

    private static User account() {
        return User.builder()
            .keycloakId("kc-1")
            .firstName("Jan")
            .lastName("Kowalski")
            .email("jan@example.com")
            .verified(true)
            .build();
    }

    private static Jwt token(String subject, String email, boolean verified, String... roles) {
        return Jwt.withTokenValue("t")
            .header("alg", "none")
            .subject(subject)
            .claim("email", email)
            .claim("email_verified", verified)
            .claim("given_name", "Jan")
            .claim("family_name", "Kowalski")
            .claim("realm_access", Map.of("roles", List.of(roles)))
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(60))
            .build();
    }
}
