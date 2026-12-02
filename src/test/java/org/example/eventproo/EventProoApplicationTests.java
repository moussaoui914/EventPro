package org.example.eventproo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles; // N'oubliez pas l'import

@SpringBootTest
@ActiveProfiles("test") // <-- Ajoutez cette ligne
class EventProoApplicationTests {

    @Test
    void contextLoads() {
    }

}