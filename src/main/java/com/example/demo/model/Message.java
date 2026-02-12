package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {
    int id;
    String message;

    public static Message from(final String message) {
        return Message.builder()
                .message(message)
                .build();
    }
}
