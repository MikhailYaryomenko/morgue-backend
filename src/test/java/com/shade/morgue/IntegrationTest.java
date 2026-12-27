package com.shade.morgue;

import com.shade.morgue.csrf.dto.CsrfResponse;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.security.autoconfigure.SecurityProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public abstract class IntegrationTest {

    protected RestTestClient restTestClient;

    @BeforeEach
    protected void configureAuthenticatedClient(@Autowired RestTestClient client,
                                                @Autowired SecurityProperties security) {
        SecurityProperties.User user = security.getUser();

        EntityExchangeResult<CsrfResponse> result = client.get()
                .uri("/csrf")
                .headers(headers -> headers.setBasicAuth(user.getName(), user.getPassword()))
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
                .defaultHeaders(headers -> headers.setBasicAuth(user.getName(), user.getPassword()))
                .build();
    }
}
