package com.shade.morgue;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.security.autoconfigure.SecurityProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.context.annotation.Import;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(IntegrationTest.CsrfController.class)
public abstract class IntegrationTest {

    protected RestTestClient restTestClient;

    @BeforeEach
    protected void configureAuthenticatedClient(@Autowired RestTestClient client,
                                                @Autowired SecurityProperties security) {
        var user = security.getUser();
        var authenticatedClient = client.mutate()
                .defaultHeaders(headers -> headers.setBasicAuth(user.getName(), user.getPassword()))
                .build();

        var response = authenticatedClient.get()
                .uri("/csrf")
                .exchange()
                .expectStatus().isOk()
                .expectBody(CsrfResponse.class)
                .returnResult();

        var csrf = Objects.requireNonNull(response.getResponseBody(), "Missing CSRF response");
        var session = Objects.requireNonNull(response.getResponseCookies().getFirst("JSESSIONID"),
                "Missing CSRF session cookie");

        restTestClient = authenticatedClient.mutate()
                .defaultCookie(session.getName(), session.getValue())
                .defaultHeader(csrf.headerName(), csrf.token())
                .build();
    }

    record CsrfResponse(String headerName, String token) {}

    @TestComponent
    @RestController
    static class CsrfController {

        @GetMapping("/csrf")
        CsrfResponse csrf(CsrfToken csrf) {
            return new CsrfResponse(csrf.getHeaderName(), csrf.getToken());
        }
    }
}
