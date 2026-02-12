package com.example.demo.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(MessageDAO.class)
@ActiveProfiles("test")
class MessageDAOTest {

    @Autowired
    private MessageDAO messageDAO;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldInsertMessage() {
        // Given
        String message = "Test message";
        
        // When
        messageDAO.insertMessage(message);
        
        // Then
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM messages WHERE message = ?", 
            Integer.class, 
            message
        );
        assertThat(count).isEqualTo(1);
    }
}