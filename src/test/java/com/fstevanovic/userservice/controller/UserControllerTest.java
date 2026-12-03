package com.fstevanovic.userservice.controller;

import com.fstevanovic.userservice.dto.UserRequest;
import com.fstevanovic.userservice.dto.UserResponse;
import com.fstevanovic.userservice.exception.ApplicationException;
import com.fstevanovic.userservice.exception.ExceptionEnum;
import com.fstevanovic.userservice.service.UserService;
import com.fstevanovic.userservice.util.UserGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import com.fstevanovic.userservice.exception.GlobalExceptionHandler;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;

import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

import static org.mockito.Mockito.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest {

    @InjectMocks
    private UserController userController;

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    private final JsonMapper jsonMapper = JsonMapper.builder()
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .build();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createUser_ShouldReturnCreatedUser() throws Exception {
        UserRequest userRequest = UserGenerator.testUserRequest();
        var expectedId = 1L;

        when(userService.createUser(userRequest)).thenReturn(UserGenerator.testUserResponse());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().json(jsonMapper.writeValueAsString(UserGenerator.testUserResponse())));
    }

    @Test
    void createUser_ShouldReturnError_WhenApplicationExceptionThrown() throws Exception {
        var userRequest = UserGenerator.testUserRequest();
        when(userService.createUser(any(UserRequest.class))).thenThrow(new ApplicationException(ExceptionEnum.BAD_REQUEST));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(userRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllUsers_ShouldReturnUserList() throws Exception {
        List<UserResponse> userList = new ArrayList<>();
        when(userService.getAllUsers()).thenReturn(userList);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(content().json(jsonMapper.writeValueAsString(userList)));
    }

    @Test
    void getUser_ShouldReturnUser_WhenFound() throws Exception {
        var userId = 1L;
        var userResponse = UserGenerator.testUserResponse();
        when(userService.getUser(userId)).thenReturn(userResponse);

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(content().json(jsonMapper.writeValueAsString(userResponse)));
    }

    @Test
    void getUser_ShouldReturnNotFound_WhenUserNotFound() throws Exception {
        var userId = 1L;
        when(userService.getUser(userId)).thenThrow(new ApplicationException(ExceptionEnum.NOT_FOUND));

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser() throws Exception {
        var userId = 1L;
        var userRequest = UserGenerator.testUserRequest();
        var userResponse = UserGenerator.testUserResponse();
        when(userService.updateUser(eq(userId), any(UserRequest.class))).thenReturn(userResponse);

        mockMvc.perform(put("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(userRequest)))
                .andExpect(status().isOk())
                .andExpect(content().json(jsonMapper.writeValueAsString(userResponse)));
    }

    @Test
    void updateUser_ShouldReturnNotFound_WhenUserNotFound() throws Exception {
        Long userId = 1L;
        var userResponse = UserGenerator.testUserResponse();
        when(userService.updateUser(eq(userId), any(UserRequest.class))).thenThrow(new ApplicationException(ExceptionEnum.NOT_FOUND));

        mockMvc.perform(put("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(userResponse)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_ShouldReturnDeletedId() throws Exception {
        Long userId = 1L;
        when(userService.deleteUser(userId)).thenReturn(userId);

        mockMvc.perform(delete("/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(content().string(userId.toString()));
    }

    @Test
    void deleteUser_ShouldReturnNotFound_WhenUserNotFound() throws Exception {
        Long userId = 1L;
        when(userService.deleteUser(userId)).thenThrow(new ApplicationException(ExceptionEnum.NOT_FOUND));

        mockMvc.perform(delete("/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void createUser_ShouldReject_WhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ada\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(12400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details").isArray());

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_ShouldReject_InvalidEmailShortPasswordAndUnknownRole() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ada\",\"username\":\"ada\",\"password\":\"short\","
                                + "\"email\":\"not-an-email\",\"gender\":\"female\",\"role\":\"root\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(3))
                .andExpect(jsonPath("$.details[0]").value("email: must be a well-formed email address"))
                .andExpect(jsonPath("$.details[1]").value("password: size must be between 8 and 72"))
                .andExpect(jsonPath("$.details[2]").value("role: must be 'admin' or 'user'"));

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_ShouldReject_MalformedJson() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(12400))
                .andExpect(jsonPath("$.message").value("Malformed request body"));
    }

    @Test
    void updateUser_ShouldAcceptAPartialBody() throws Exception {
        when(userService.updateUser(anyLong(), any(UserRequest.class))).thenReturn(UserGenerator.testUserResponse());

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New Name\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void updateUser_ShouldReject_AFieldThatIsPresentButInvalid() throws Exception {
        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("email: must be a well-formed email address"));

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_ShouldMapConflictAndForbiddenAndUnexpectedErrors() throws Exception {
        var body = jsonMapper.writeValueAsString(UserGenerator.testUserRequest());

        when(userService.createUser(any(UserRequest.class)))
                .thenThrow(new ApplicationException(ExceptionEnum.CONFLICT, "Username already exists"))
                .thenThrow(new org.springframework.security.access.AccessDeniedException("The user is not an admin"))
                .thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(12409))
                .andExpect(jsonPath("$.message").value("Username already exists"));

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(12403));

        // The real cause is logged, never leaked to the client.
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(12500))
                .andExpect(jsonPath("$.message").value("Generic exception"));
    }

    @Test
    void unsupportedMethodKeepsItsOwnStatusInsteadOfBecomingA500() throws Exception {
        mockMvc.perform(patch("/users/1"))
                .andExpect(status().isMethodNotAllowed());
    }
}
