package com.shade.morgue;

import org.junit.jupiter.api.Test;

class MorgueApplicationTests extends IntegrationTest {

    @Test
    void contextLoads() {}

    @Test
    void shouldReturnNotFound() {
        restTestClient.get()
                .uri("/a-non-existent-endpoint")
                .exchange()
                .expectStatus().isNotFound();
    }
}
