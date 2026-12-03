package com.fstevanovic.userservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import com.jayway.jsonpath.JsonPath;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The whole stack with the real security filter chain, the real database (H2 + Liquibase seed
 * data) and no mocks: who may call what, and what the errors look like.
 * <p>
 * Seed users (see the Liquibase changelog): {@code filip} is an admin, {@code john} a regular
 * user, both with the demo password {@code changeme}.
 */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class UserApiSecurityTest {

    private static final String NEW_USER = "{\"name\":\"Ada Lovelace\",\"username\":\"%s\",\"password\":\"secret123\","
            + "\"email\":\"ada@example.com\",\"gender\":\"female\"}";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void noCredentialsIsA401() throws Exception {
        mvc.perform(get("/users")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsA401() throws Exception {
        mvc.perform(get("/users").with(httpBasic("filip", "wrong"))).andExpect(status().isUnauthorized());
    }

    @Test
    void unknownUserIsA401() throws Exception {
        mvc.perform(get("/users").with(httpBasic("nobody", "changeme"))).andExpect(status().isUnauthorized());
    }

    @Test
    void anyAuthenticatedUserCanRead_andThePasswordIsNeverReturned() throws Exception {
        mvc.perform(get("/users").with(httpBasic("john", "changeme")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(10)))
                .andExpect(content().string(not(containsString("password"))))
                .andExpect(content().string(not(containsString("$2"))));

        mvc.perform(get("/users/1").with(httpBasic("john", "changeme")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("filip"));
    }

    @Test
    void aRegularUserCannotCreateUpdateOrDelete() throws Exception {
        mvc.perform(post("/users").with(httpBasic("john", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_USER.formatted("blocked")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(12403))
                .andExpect(jsonPath("$.message").value("The user is not an admin"));

        mvc.perform(put("/users/2").with(httpBasic("john", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Hacked\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/users/2").with(httpBasic("john", "changeme")))
                .andExpect(status().isForbidden());

        // and nothing was changed or created
        mvc.perform(get("/users/2").with(httpBasic("john", "changeme")))
                .andExpect(jsonPath("$.name").value(not("Hacked")));
    }

    @Test
    void anAdminCanCreate_andTheNewUserCanLogInWithTheHashedPassword() throws Exception {
        mvc.perform(post("/users").with(httpBasic("filip", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_USER.formatted("ada")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("ada"))
                .andExpect(jsonPath("$.role").value("user"));

        mvc.perform(get("/users").with(httpBasic("ada", "secret123"))).andExpect(status().isOk());
    }

    @Test
    void anAdminChangingAPasswordHashesIt() throws Exception {
        MvcResult created = mvc.perform(post("/users").with(httpBasic("filip", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_USER.formatted("grace")))
                .andExpect(status().isCreated())
                .andReturn();
        Number id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mvc.perform(put("/users/" + id).with(httpBasic("filip", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"password\":\"new-secret-1\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/users").with(httpBasic("grace", "new-secret-1"))).andExpect(status().isOk());
        mvc.perform(get("/users").with(httpBasic("grace", "secret123"))).andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateUsernameIsA409() throws Exception {
        mvc.perform(post("/users").with(httpBasic("filip", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_USER.formatted("john")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(12409))
                .andExpect(jsonPath("$.message").value("Username already exists"));
    }

    @Test
    void invalidBodyIsA400WithDetails() throws Exception {
        mvc.perform(post("/users").with(httpBasic("filip", "changeme"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(12400))
                .andExpect(jsonPath("$.details").isNotEmpty());
    }

    @Test
    void anAdminGetsA404ForAMissingUser() throws Exception {
        mvc.perform(delete("/users/9999").with(httpBasic("filip", "changeme")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(12404));
    }
}
