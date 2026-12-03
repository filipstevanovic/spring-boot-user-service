package com.fstevanovic.userservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The same stack as {@link UserApiSecurityTest}, but on a real PostgreSQL started by Testcontainers
 * instead of H2. It proves the Liquibase changelog (sequence, seed data, unique constraint) and the
 * JPA mapping work on the database engine this kind of service would actually run on, not only on
 * the in-memory one. Needs a running Docker daemon.
 */
@SpringBootTest(properties = {
        "spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect",
        "spring.jpa.hibernate.ddl-auto=none"
})
@Testcontainers
class UserApiPostgresTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    private static final String NEW_USER = "{\"name\":\"Grace Hopper\",\"username\":\"%s\",\"password\":\"secret123\","
            + "\"email\":\"grace@example.com\",\"gender\":\"female\"}";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void liquibaseSeedsTheUsersAndTheSeededAdminCanAuthenticate() throws Exception {
        mvc.perform(get("/users").with(httpBasic("filip", "changeme")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(10)));
    }

    @Test
    void adminCreatesAUserWhoCanThenLogIn() throws Exception {
        mvc.perform(post("/users").with(httpBasic("filip", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_USER.formatted("grace")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("grace"));

        mvc.perform(get("/users").with(httpBasic("grace", "secret123"))).andExpect(status().isOk());
    }

    @Test
    void uniqueUsernameIsEnforcedAs409() throws Exception {
        mvc.perform(post("/users").with(httpBasic("filip", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_USER.formatted("dup")))
                .andExpect(status().isCreated());
        mvc.perform(post("/users").with(httpBasic("filip", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_USER.formatted("dup")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(12409));
    }

    @Test
    void regularUserCannotCreate() throws Exception {
        mvc.perform(post("/users").with(httpBasic("john", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_USER.formatted("nope")))
                .andExpect(status().isForbidden());
    }
}
