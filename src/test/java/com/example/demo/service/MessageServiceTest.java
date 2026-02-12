package com.example.demo.service;

import com.example.demo.dao.MessageDAO;
import com.example.demo.model.Message;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageDAO messageDAO;

    @InjectMocks
    private MessageService messageService;

    @Test
    void shouldSaveMessage() {
        // Given
        String content = "Test message";
        Message message = Message.from(content);
        
        // When
        messageService.saveMessage(message);
        
        // Then
        verify(messageDAO, times(1)).insertMessage(content);
    }
}