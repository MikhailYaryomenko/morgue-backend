package com.shade.morgue.deceased;

import com.shade.morgue.deceased.dto.DeceasedResponse;
import com.shade.morgue.deceased.dto.UpdateDeceasedRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@AutoConfigureMockMvc
@WithMockUser
public class DeceasedControllerTests {

    @Autowired
    protected RestTestClient restTestClient;

    @Test
    @DirtiesContext
    void shouldCreateNewDeceased() {
        Deceased newDeceased = new Deceased("TT0001");

        restTestClient.post()
                .uri("/deceased")
                .body(newDeceased)
                .exchange()
                .expectStatus().isCreated();
    }

    @Test
    void shouldReturnDeceasedAfterCreation() {

        Deceased newDeceased = new Deceased("AB0002");

        DeceasedResponse res = restTestClient.post()
                .uri("/deceased")
                .body(newDeceased)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DeceasedResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(res).isNotNull();

        restTestClient.get()
                .uri("/deceased/{id}", res.id())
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
                .body(newDeceased)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DeceasedResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(postResponse).isNotNull();

        DeceasedResponse getResponse = restTestClient.get()
                .uri("/deceased/{id}", postResponse.id())
                .exchange()
                .expectStatus().isOk()
                .expectBody(DeceasedResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(getResponse).isNotNull();

        Instant initialCreatedAt = getResponse.createdAt();

        restTestClient.patch()
                .uri("/deceased/{id}", getResponse.id())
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
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content.length()").isEqualTo(4)
                .jsonPath("$.numberOfElements").isEqualTo(4)
                .jsonPath("$.number").isEqualTo(0)
                .jsonPath("$.size").isEqualTo(4);
    }
}
