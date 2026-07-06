package com.srt.todo.infrastructure.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.srt.todo.application.usecase.ChangePassword;
import com.srt.todo.application.usecase.GetProfile;
import com.srt.todo.application.usecase.UpdateProfile;
import com.srt.todo.domain.exception.InvalidCredentialsException;
import com.srt.todo.domain.model.User;
import com.srt.todo.infrastructure.security.CurrentUserResolver;
import com.srt.todo.infrastructure.security.SecurityConfig;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class UserControllerTest {

  private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

  @Autowired private MockMvc mockMvc;

  @MockitoBean private GetProfile getProfile;
  @MockitoBean private UpdateProfile updateProfile;
  @MockitoBean private ChangePassword changePassword;
  @MockitoBean private CurrentUserResolver currentUserResolver;
  @MockitoBean private JwtDecoder jwtDecoder;

  @BeforeEach
  void setUp() {
    when(currentUserResolver.requireCurrentUserId()).thenReturn(USER_ID);
  }

  @Test
  void getProfileRequiresAuthentication() throws Exception {
    mockMvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
  }

  @Test
  void getProfileReturnsUserWithoutPassword() throws Exception {
    User user = User.restore(USER_ID, "alice@example.com", "alice", "Alice", "hashed");
    when(getProfile.getById(USER_ID)).thenReturn(user);

    mockMvc
        .perform(get("/api/users/me").with(jwt().jwt(b -> b.subject(USER_ID.toString()))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("alice@example.com"))
        .andExpect(jsonPath("$.passwordHash").doesNotExist());
  }

  @Test
  void updateProfileReturnsUpdatedUser() throws Exception {
    User updated = User.restore(USER_ID, "alice@example.com", "alice", "Alice Cooper", "hashed");
    when(updateProfile.update(any())).thenReturn(updated);

    mockMvc
        .perform(
            put("/api/users/me")
                .with(jwt().jwt(b -> b.subject(USER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"displayName\":\"Alice Cooper\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.displayName").value("Alice Cooper"));
  }

  @Test
  void updateProfileRejectsBlankDisplayName() throws Exception {
    mockMvc
        .perform(
            put("/api/users/me")
                .with(jwt().jwt(b -> b.subject(USER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"displayName\":\"\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.fieldErrors[0].field").value("displayName"));
  }

  @Test
  void changePasswordReturns204() throws Exception {
    mockMvc
        .perform(
            put("/api/users/me/password")
                .with(jwt().jwt(b -> b.subject(USER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"current123\",\"newPassword\":\"newpassword\"}"))
        .andExpect(status().isNoContent());
  }

  @Test
  void changePasswordReturns401OnWrongCurrentPassword() throws Exception {
    doThrow(new InvalidCredentialsException()).when(changePassword).change(any());

    mockMvc
        .perform(
            put("/api/users/me/password")
                .with(jwt().jwt(b -> b.subject(USER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"wrong\",\"newPassword\":\"newpassword\"}"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  void changePasswordRejectsShortNewPassword() throws Exception {
    mockMvc
        .perform(
            put("/api/users/me/password")
                .with(jwt().jwt(b -> b.subject(USER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"current123\",\"newPassword\":\"short\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.fieldErrors[0].field").value("newPassword"));
  }
}
