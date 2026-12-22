package com.shade.morgue.deceased;

import com.shade.morgue.deceased.dto.DeceasedResponse;
import com.shade.morgue.deceased.dto.UpdateDeceasedRequest;
import org.junit.jupiter.api.Test;
import com.shade.morgue.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

public class DeceasedControllerTests extends ApiTest {

    private String token;

    @BeforeEach
    void authenticate() {
        token = login();
    }

    @Test
    @DirtiesContext
    void shouldCreateNewDeceased() {
        Deceased newDeceased = new Deceased("TT0001");

        restTestClient.post()
                .uri("/deceased")
                .headers(headers -> headers.setBearerAuth(token))
                .body(newDeceased)
                .exchange()
                .expectStatus().isCreated();
    }

    @Test
    void shouldReturnDeceasedAfterCreation() {

        Deceased newDeceased = new Deceased("AB0002");

        DeceasedResponse res = restTestClient.post()
                .uri("/deceased")
                .headers(headers -> headers.setBearerAuth(token))
                .body(newDeceased)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DeceasedResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(res).isNotNull();

        restTestClient.get()
                .uri("/deceased/{id}", res.id())
                .headers(headers -> headers.setBearerAuth(token))
                .exchange()
                .expectStatus().isOk()
                .expectBody(DeceasedResponse.class)
                .value(response -> {
                    assert response != null;
                    assertThat(response.id()).isEqualTo(res.id());
                    assertThat(response.deceasedId()).isEqualTo("AB0002");
                });
    }

    @Test
    void shouldPatchAnExistingDeceased() {
        Deceased newDeceased = new Deceased("PT0003");

        DeceasedResponse res = restTestClient.post()
                .uri("/deceased")
                .headers(headers -> headers.setBearerAuth(token))
                .body(newDeceased)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DeceasedResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(res).isNotNull();
        assertThat(res.deletionRequested()).isEqualTo(false);

        restTestClient.patch()
                .uri("/deceased/{id}", res.id())
                .headers(headers -> headers.setBearerAuth(token))
                .body(new UpdateDeceasedRequest(null, true))
                .exchange()
                .expectStatus().isOk()
                .expectBody(DeceasedResponse.class)
                .value(response -> {
                    assert response != null;
                    assertThat(response.id()).isEqualTo(res.id());
                    assertThat(response.deletionRequested()).isEqualTo(true);
                });
    }

    @Test
    void shouldChangeLastModifiedAt() {
        Deceased newDeceased = new Deceased("PT0003");

        DeceasedResponse res = restTestClient.post()
                .uri("/deceased")
                .headers(headers -> headers.setBearerAuth(token))
                .body(newDeceased)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DeceasedResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(res).isNotNull();
        Instant initialLastModifiedAt = res.lastModifiedAt();

        restTestClient.patch()
                .uri("/deceased/{id}", res.id())
                .headers(headers -> headers.setBearerAuth(token))
                .body(new UpdateDeceasedRequest(null, true))
                .exchange()
                .expectStatus().isOk()
                .expectBody(DeceasedResponse.class)
                .value(response -> {
                    assert response != null;
                    assertThat(response.lastModifiedAt()).isNotEqualTo(initialLastModifiedAt);
                });
    }

    @Test
    void shouldNotChangeCreatedAt() {
        Deceased newDeceased = new Deceased("PT0004");

        DeceasedResponse postResponse = restTestClient.post()
                .uri("/deceased")
                .headers(headers -> headers.setBearerAuth(token))
                .body(newDeceased)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DeceasedResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(postResponse).isNotNull();

        DeceasedResponse getResponse = restTestClient.get()
                .uri("/deceased/{id}", postResponse.id())
                .headers(headers -> headers.setBearerAuth(token))
                .exchange()
                .expectStatus().isOk()
                .expectBody(DeceasedResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(getResponse).isNotNull();

        Instant initialCreatedAt = getResponse.createdAt();

        restTestClient.patch()
                .uri("/deceased/{id}", getResponse.id())
                .headers(headers -> headers.setBearerAuth(token))
                .body(new UpdateDeceasedRequest(null, true))
                .exchange()
                .expectStatus().isOk()
                .expectBody(DeceasedResponse.class)
                .value(response -> {
                    assert response != null;
                    assertThat(response.createdAt()).isEqualTo(initialCreatedAt);
                });
    }

    @Test
    void ShouldReturnAPageOfDeceased() {
        restTestClient.get()
                .uri("/deceased?page=0&size=4")
                .headers(headers -> headers.setBearerAuth(token))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content.length()").isEqualTo(4)
                .jsonPath("$.numberOfElements").isEqualTo(4)
                .jsonPath("$.number").isEqualTo(0)
                .jsonPath("$.size").isEqualTo(4);
    }
}
