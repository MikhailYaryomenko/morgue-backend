package com.shade.morgue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class MorgueApplicationTests {

    @Autowired
    protected RestTestClient restTestClient;

    @Test
    void contextLoads() {}

    @Test
    void shouldReturnNotFound()         {
        restTestClient.get()
                .uri("/a-non-existent-endpoint")
                .exchange()
                .expectStatus().isNotFound();
    }
}
