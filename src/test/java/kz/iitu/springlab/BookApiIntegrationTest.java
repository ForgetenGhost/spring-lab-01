package kz.iitu.springlab;

import kz.iitu.springlab.catalog.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.flyway.enabled=true",
                "spring.jpa.hibernate.ddl-auto=validate",
                "spring.datasource.driver-class-name=org.postgresql.Driver"
        })
@Testcontainers
@AutoConfigureRestTestClient
class BookApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    RestTestClient restClient;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    PasswordEncoder encoder;

    // Arrange: известный пароль админа (хеш из V5 не соответствует admin123)
    @BeforeEach
    void knownAdminPassword() {
        jdbc.update("UPDATE app_user SET password_hash = ? WHERE username = 'admin'",
                encoder.encode("admin123"));
    }

    @Test
    void createsThenReadsBackABook() {
        Book newBook = new Book(null, "Dune", "Frank Herbert", 1965);

        restClient.post().uri("/api/books")
                .headers(h -> h.setBasicAuth("admin", "admin123"))
                .contentType(MediaType.APPLICATION_JSON)
                .body(newBook)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(Book.class)
                .value(book -> assertThat(book.getTitle()).isEqualTo("Dune"));

        restClient.get().uri("/api/books")
                .headers(h -> h.setBasicAuth("admin", "admin123"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(Book[].class)
                .value(books -> assertThat(books).extracting(Book::getTitle).contains("Dune"));
    }
}
