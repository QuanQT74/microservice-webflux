package com.dongquan.profileservice;

import com.dongquan.commonservice.common.CommonException;
import com.dongquan.profileservice.data.Profile;
import com.dongquan.profileservice.event.EventProducer;
import com.dongquan.profileservice.model.ProfileDTO;
import com.dongquan.profileservice.repository.ProfileRepository;
import com.dongquan.profileservice.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private EventProducer eventProducer;

    @InjectMocks
    private ProfileService profileService;

    @Test
    void createNewProfileRejectsDuplicateEmail() {
        String email = "existing@example.com";
        ProfileDTO request = new ProfileDTO();
        request.setEmail(email);
        when(profileRepository.findByEmail(email)).thenReturn(Mono.just(new Profile()));

        CommonException error = assertThrows(
                CommonException.class,
                () -> profileService.createNewProfile(request).block(Duration.ofSeconds(1))
        );

        assertEquals("PF02", error.getCode());
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verify(profileRepository, never()).save(any(Profile.class));
        verifyNoInteractions(eventProducer);
    }
    @Test
    void createNewProfileSavesProfileAndPublishesEventWhenEmailIsNew() {
        String email = "new@example.com";
        ProfileDTO request = new ProfileDTO();
        request.setEmail(email);
        request.setName("Test User");
        request.setRole("CUSTOMER");
        request.setInitialBalance(200.0);

        when(profileRepository.findByEmail(email)).thenReturn(Mono.empty());
        when(profileRepository.save(any(Profile.class))).thenAnswer(invocation -> {
            Profile profile = invocation.getArgument(0);
            profile.setId(1L);
            return Mono.just(profile);
        });
        when(eventProducer.send(eq("profileOnboarding"), anyString()))
                .thenReturn(Mono.empty());

        ProfileDTO result = profileService.createNewProfile(request)
                .block(Duration.ofSeconds(1));

        assertNotNull(result);
        assertEquals(Long.valueOf(1L), result.getId());
        assertEquals(email, result.getEmail());
        assertEquals("PENDING", result.getStatus());
        assertEquals(Double.valueOf(200.0), result.getInitialBalance());
        verify(profileRepository).save(any(Profile.class));
        verify(eventProducer).send(eq("profileOnboarding"), anyString());
    }
    @Test
    void getAllProfileMapsEntitiesToDtos() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setEmail("test@example.com");
        profile.setName("Test User");
        profile.setRole("CUSTOMER");
        profile.setStatus("PENDING");

        when(profileRepository.findAll()).thenReturn(Flux.just(profile));

        List<ProfileDTO> result = profileService.getAllProfile()
                .collectList()
                .block(Duration.ofSeconds(1));

        ProfileDTO expected = new ProfileDTO(
                1L, "test@example.com", "PENDING", "Test User", null, "CUSTOMER"
        );
        assertEquals(List.of(expected), result);
        verify(profileRepository).findAll();
    }
    @Test
    void createProfilePropagatesSaveErrorWithoutPublishingEvent() {
        ProfileDTO request = new ProfileDTO();
        request.setEmail("test@example.com");
        RuntimeException saveError = new IllegalStateException("Save failed");

        when(profileRepository.save(any(Profile.class))).thenReturn(Mono.error(saveError));

        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> profileService.createProfile(request).block(Duration.ofSeconds(1))
        );

        assertSame(saveError, actual);
        verifyNoInteractions(eventProducer);
    }
}
