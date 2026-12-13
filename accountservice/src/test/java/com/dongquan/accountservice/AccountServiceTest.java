package com.dongquan.accountservice;

import com.dongquan.accountservice.data.Account;
import com.dongquan.accountservice.model.AccountDTO;
import com.dongquan.accountservice.repository.AccountRepository;
import com.dongquan.accountservice.service.AccountService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void createNewAccountGeneratesIdWhenMissing() {
        AccountDTO request = AccountDTO.builder()
                .email("test@example.com")
                .currency("VND")
                .balance(200.0)
                .reserved(25.0)
                .build();

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0, Account.class)));

        AccountDTO result = accountService.createNewAccount(request)
                .block(Duration.ofSeconds(1));

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());
        Account saved = captor.getValue();

        assertNotNull(saved.getId());
        assertEquals(saved.getId(), UUID.fromString(saved.getId()).toString());

        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());
        assertEquals(request.getEmail(), result.getEmail());
        assertEquals(request.getCurrency(), result.getCurrency());
        assertEquals(request.getBalance(), result.getBalance());
        assertEquals(request.getReserved(), result.getReserved());
    }
    @Test
    void createNewAccountGeneratesIdWhenIdIsBlank() {
        AccountDTO request = AccountDTO.builder()
                .id("   ")
                .email("test@example.com")
                .currency("VND")
                .build();

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0, Account.class)));

        AccountDTO result = accountService.createNewAccount(request)
                .block(Duration.ofSeconds(1));

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());

        String savedId = captor.getValue().getId();
        assertNotNull(savedId);
        assertEquals(UUID.fromString(savedId).toString(), savedId);
        assertNotNull(result);
        assertEquals(savedId, result.getId());
    }

    @Test
    void createNewAccountKeepsExistingId() {
        String existingId = "existing-id";
        AccountDTO request = AccountDTO.builder()
                .id(existingId)
                .email("test@example.com")
                .currency("VND")
                .build();

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0, Account.class)));

        AccountDTO result = accountService.createNewAccount(request)
                .block(Duration.ofSeconds(1));

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());

        assertEquals(existingId, captor.getValue().getId());
        assertNotNull(result);
        assertEquals(existingId, result.getId());
    }
    @Test
    void createNewAccountPropagatesSaveError() {
        AccountDTO request = AccountDTO.builder()
                .email("test@example.com")
                .currency("VND")
                .build();
        IllegalStateException saveError = new IllegalStateException("Save failed");

        when(accountRepository.save(any(Account.class))).thenReturn(Mono.error(saveError));

        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> accountService.createNewAccount(request).block(Duration.ofSeconds(1))
        );

        assertSame(saveError, actual);
    }
    @Test
    void constructorSetsAccountFields() {
        Account account = new Account(
                "account-1", "test@example.com", "VND", 200.0, 25.0
        );

        assertEquals("account-1", account.getId());
        assertEquals("test@example.com", account.getEmail());
        assertEquals("VND", account.getCurrency());
        assertEquals(200.0, account.getBalance());
        assertEquals(25.0, account.getReverver());
    }
}