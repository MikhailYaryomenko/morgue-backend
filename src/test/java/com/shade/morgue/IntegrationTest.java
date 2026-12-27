package com.shade.morgue;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.security.autoconfigure.SecurityProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Objects;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public abstract class IntegrationTest {

    protected RestTestClient restTestClient;

    private record CsrfResponse(
            String headerName,
            String parameterName,
            String token
    ) {}

    @BeforeEach
    protected void configureAuthenticatedClient(@Autowired RestTestClient client,
                                                @Autowired SecurityProperties security) {
        SecurityProperties.User user = security.getUser();

        EntityExchangeResult<CsrfResponse> result = client.get()
                .uri("/csrf")
                .exchange()
                .expectStatus().isOk()
                .expectBody(CsrfResponse.class)
                .returnResult();

        CsrfResponse csrf = Objects.requireNonNull(result.getResponseBody());

        String sessionId = Objects.requireNonNull(
                result.getResponseCookies().getFirst("JSESSIONID")
        ).getValue();

        restTestClient = client.mutate()
                .defaultCookie("JSESSIONID", sessionId)
                .defaultHeader(csrf.headerName(), csrf.token())
                .defaultHeaders(headers -> {
                    headers.setBasicAuth(user.getName(), user.getPassword());
                })
                .build();
    }
}
