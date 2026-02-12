package com.example.demo.integration;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@EmbeddedKafka(
    partitions = 1,
    brokerProperties = {
        "listeners=PLAINTEXT://localhost:9092",
        "port=9092"
    }
)
@DirtiesContext
class KafkaToPostgresIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgres:15-alpine")
    )
            .withDatabaseName("pricing")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("db/init.sql");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.consumer.bootstrap-servers", () -> "localhost:9092");
        registry.add("spring.kafka.consumer.topic", () -> "test-topic");
        registry.add("spring.kafka.consumer.group-id", () -> "test-group");
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${spring.kafka.consumer.topic}")
    private String topic;

    @Test
    void shouldConsumeMessageAndStoreInDatabase() throws Exception {
        // Given
        String testMessage = "Integration test message";
        
        // Create Kafka producer
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(producerProps)) {
            // When - Send message to Kafka
            ProducerRecord<String, String> record = new ProducerRecord<>(topic, testMessage);
            producer.send(record).get(5, TimeUnit.SECONDS);
            producer.flush();
        }
        
        // Then - Verify message is stored in database
        await()
            .atMost(10, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM messages WHERE message = ?",
                    Integer.class,
                    testMessage
                );
                assertThat(count).isEqualTo(1);
            });
    }

    @Test
    void shouldHandleMultipleMessages() throws Exception {
        // Given
        String[] messages = {"Message 1", "Message 2", "Message 3"};
        
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(producerProps)) {
            // When - Send multiple messages
            for (String message : messages) {
                ProducerRecord<String, String> record = new ProducerRecord<>(topic, message);
                producer.send(record);
            }
            producer.flush();
        }
        
        // Then - Verify all messages are stored
        await()
            .atMost(10, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                for (String message : messages) {
                    Integer count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM messages WHERE message = ?",
                        Integer.class,
                        message
                    );
                    assertThat(count).isEqualTo(1);
                }
            });
    }
}