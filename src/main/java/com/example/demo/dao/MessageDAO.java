package com.example.demo.dao;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class MessageDAO {

    public final static String INSERT_MESSAGE = "INSERT INTO public.messages (message) VALUES (:message)";

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public void insertMessage(String message) {
        final MapSqlParameterSource params = new MapSqlParameterSource().addValue("message", message);
        jdbcTemplate.update(INSERT_MESSAGE, params);
    }

}
