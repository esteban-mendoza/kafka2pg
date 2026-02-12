package com.example.demo.kafka.consumer;

import com.example.demo.model.Message;
import com.example.demo.service.MessageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class MessageConsumerTest {

    @Mock
    private MessageService messageService;

    @InjectMocks
    private MessageConsumer messageConsumer;

    @Test
    void shouldProcessMessage() {
        // Given
        String message = "Test message";
        
        // When
        messageConsumer.processMessage(message);
        
        // Then
        verify(messageService, times(1)).saveMessage(any(Message.class));
    }
}
