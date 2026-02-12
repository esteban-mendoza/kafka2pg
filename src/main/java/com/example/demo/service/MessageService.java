package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dao.MessageDAO;
import com.example.demo.model.Message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class MessageService {
    private final MessageDAO messageDAO;

    @Transactional
    public void saveMessage(final Message message) {
        log.info("Saving message: {}", message);
        messageDAO.insertMessage(message.getMessage());
    }

}
