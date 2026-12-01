package com.dongquan.profileservice;

import com.dongquan.profileservice.model.ProfileDTO;
import com.dongquan.profileservice.controller.ProfileController;
import com.dongquan.profileservice.service.ProfileService;
import com.dongquan.profileservice.utils.Constant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class ProfileControlerTest {
    @Mock
    private ProfileService profileService;

    @InjectMocks
    private ProfileController profileController;

    private ProfileDTO profileDTO;

    @BeforeEach
    void setUp() {
        profileDTO = new ProfileDTO(
                1L,
                "test@gmail.com",
                Constant.STATUS_PROFILE_PENDING,
                "name",
                200.0,
                "ADMIN"
        );
    }
    @Test
    void getAllProfileSuccess() {
        when(profileService.getAllProfile()).thenReturn(Flux.just(profileDTO));

        ResponseEntity<Flux<ProfileDTO>> response = profileController.getAllProfile();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                List.of(profileDTO),
                response.getBody().collectList().block(Duration.ofSeconds(1))
        );
        verify(profileService).getAllProfile();
    }

    @Test
    void checkDuplicateReturnsTrueWhenEmailExists() {
        String email = profileDTO.getEmail();
        when(profileService.checkDuplicate(email)).thenReturn(Mono.just(true));

        ResponseEntity<Mono<Boolean>> response = profileController.checkDuplicate(email);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(Boolean.TRUE, response.getBody().block(Duration.ofSeconds(1)));
        verify(profileService).checkDuplicate(email);
    }

    @Test
    void createNewProfileReturnsCreatedForValidRequest() {
        String json = """
                {
                    "email": "test@gmail.com",
                    "name": "name",
                    "initialBalance": 200.0,
                    "role": "CUSTOMER"
                }
                """;
        ProfileDTO request = new ProfileDTO(null, "test@gmail.com", null, "name", 200.0, "CUSTOMER");
        profileDTO.setRole("CUSTOMER");
        when(profileService.createNewProfile(request)).thenReturn(Mono.just(profileDTO));

        ResponseEntity<Mono<ProfileDTO>> response = profileController.createNewProfile(json);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(profileDTO, response.getBody().block(Duration.ofSeconds(1)));
        verify(profileService).createNewProfile(request);
    }
}
