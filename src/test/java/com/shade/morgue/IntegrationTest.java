package com.shade.morgue;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.security.autoconfigure.SecurityProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public abstract class IntegrationTest {

    protected RestTestClient restTestClient;

    @BeforeEach
    protected void configureAuthenticatedClient(@Autowired RestTestClient client,
                                                @Autowired SecurityProperties security) {
        var user = security.getUser();
        restTestClient = client.mutate()
                .defaultHeaders(headers -> headers.setBasicAuth(user.getName(), user.getPassword()))
                .build();
    }
}
