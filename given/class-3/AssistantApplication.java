// Class 1: the app starts here.
package com.scaler.shopnest.assistant;

import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AssistantApplication {
    public static void main(String[] args) {
        SpringApplication.run(AssistantApplication.class, args);
    }

    // Class 3: where chats are kept. In RAM for now, so a restart forgets them. Class 6 moves them to MySQL.
    @Bean
    SessionRepository sessionRepository() {
        return InMemorySessionRepository.builder().build();
    }
}
