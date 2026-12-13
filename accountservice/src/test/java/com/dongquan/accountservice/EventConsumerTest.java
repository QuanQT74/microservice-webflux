package com.dongquan.accountservice;

import com.dongquan.accountservice.event.EventConsumer;
import com.dongquan.accountservice.model.AccountDTO;
import com.dongquan.accountservice.service.AccountService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;
import reactor.kafka.receiver.ReceiverRecord;


import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventConsumerTest {

    @Mock
    private ReceiverOptions<String, String> options;

    @Mock
    private KafkaReceiver<String, String> receiver;

    @Mock
    private ReceiverRecord<String, String> record;

    @Mock
    private AccountService accountService;

    @Test
    void profileOnboardingMapsEventToAccount() {
        when(options.subscription(Set.of("profileOnboarding"))).thenReturn(options);
        when(receiver.receive()).thenReturn(Flux.empty());
        when(record.value()).thenReturn("""
                {"email":"test@example.com","initialBalance":200.0}
                """);
        when(accountService.createNewAccount(any(AccountDTO.class))).thenReturn(Mono.empty());

        try (MockedStatic<KafkaReceiver> kafka = mockStatic(KafkaReceiver.class)) {
            kafka.when(() -> KafkaReceiver.create(options)).thenReturn(receiver);

            EventConsumer consumer = new EventConsumer(options);
            ReflectionTestUtils.setField(consumer, "accountService", accountService);

            consumer.profileOnboarding(record);
        }

        ArgumentCaptor<AccountDTO> captor = ArgumentCaptor.forClass(AccountDTO.class);
        verify(accountService).createNewAccount(captor.capture());

        AccountDTO account = captor.getValue();
        assertEquals("test@example.com", account.getEmail());
        assertEquals(200.0, account.getBalance());
        assertEquals(0.0, account.getReserved());
        assertEquals("VND", account.getCurrency());
    }
}
