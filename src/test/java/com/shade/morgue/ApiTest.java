package com.shade.morgue;

import com.shade.morgue.auth.AuthController.LoginRequest;
import com.shade.morgue.auth.AuthController.LoginResponse;
import java.nio.file.Files;
import java.security.KeyPairGenerator;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public abstract class ApiTest {
    @Autowired
    protected RestTestClient restTestClient;

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry properties) throws Exception {
        var path = Files.createTempFile("test-key", ".pem");
        path.toFile().deleteOnExit();
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        var key = generator.generateKeyPair().getPrivate();
        Files.writeString(path, "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder().encodeToString(key.getEncoded())
                + "\n-----END PRIVATE KEY-----\n");
        String database = "jdbc:h2:mem:" + java.util.UUID.randomUUID();
        properties.add("spring.datasource.url", () -> database);
        properties.add("morgue.jwt.key", () -> path.toUri().toString());
        properties.add("morgue.admin.username", () -> "testuser");
        properties.add("morgue.admin.password", () -> "testpassword");
    }

    protected String login() {
        return restTestClient.post().uri("/auth/login")
                .body(new LoginRequest("testuser", "testpassword"))
                .exchange().expectStatus().isOk()
                .expectBody(LoginResponse.class).returnResult().getResponseBody().accessToken();
    }
}
