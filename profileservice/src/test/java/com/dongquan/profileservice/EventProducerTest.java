package com.dongquan.profileservice;

import com.dongquan.profileservice.event.EventProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Flux;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderRecord;
import reactor.kafka.sender.SenderResult;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventProducerTest {

    @Mock
    private KafkaSender<String, String> sender;

    @InjectMocks
    private EventProducer eventProducer;

    @Test
    void sendPassesTopicAndMessageToKafkaSender() {
        String topic = "profileOnboarding";
        String message = """
                {"email":"test@example.com"}
                """;

        when(sender.<String>send(any())).thenAnswer(invocation -> {
            Publisher<SenderRecord<String, String, String>> records =
                    invocation.getArgument(0);

            return Flux.from(records).doOnNext(record -> {
                assertEquals(topic, record.topic());
                assertEquals(message, record.value());
            }).thenMany(Flux.<SenderResult<String>>empty());
        });

        assertEquals("OK", eventProducer.send(topic, message)
                .block(Duration.ofSeconds(1)));
    }
}