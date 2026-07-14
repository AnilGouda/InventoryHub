package com.inventoryhub;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class InventoryHubApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring context wires up correctly (security, JPA, JWT beans, etc.)
    }
}
