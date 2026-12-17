package net.softwareengineering.lms_back.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import net.softwareengineering.lms_back.seed.UserSeedLoader;

// KAN-53, D-12: the password is checked once at login; later requests carry only the
// session cookie, so BCrypt does not run on every request (NFR-01, NFR-02).
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-session.db?busy_timeout=10000")
class SessionLoginIntegrationTest {

    private static final String MEMBER = "ayse.yilmaz@library.test";

    @Autowired
    private MockMvc mockMvc;

    private String loginBody(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    @Test
    void loginCreatesSessionThatLaterRequestsUseWithoutPassword() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(MEMBER))
                .andExpect(jsonPath("$.role").value("MEMBER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn();

        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertThat(session).isNotNull();

        // No Authorization header: only the session identifies the member.
        mockMvc.perform(get("/api/places").session(session))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(MEMBER));
    }

    // After logout the old session is rejected, even if someone kept its cookie.
    @Test
    void afterLogoutTheOldSessionIsRejectedWith401() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(post("/api/auth/logout").with(csrf()).session(session))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/places").session(session))
                .andExpect(status().isUnauthorized());
    }

    // The password is no longer accepted on ordinary requests: an HTTP Basic header
    // would make BCrypt run on every request again (D-12).
    @Test
    void basicHeaderWithCorrectPasswordIsNoLongerAccepted() throws Exception {
        mockMvc.perform(get("/api/places").with(httpBasic(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    // With a session cookie the browser sends the login on its own, so a state-changing request
    // must also carry the CSRF token that only the React app can read (KAN-53 criterion).
    @Test
    void requestWithSessionButWithoutCsrfTokenIsRejectedWith403() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(post("/api/bookings").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placeId\": 1, \"start\": \"2030-01-07T10:00:00\", \"end\": \"2030-01-07T11:00:00\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isForbidden());
    }

    // The React app asks for the CSRF token before its first POST (the login); the token comes
    // in the XSRF-TOKEN cookie, which the app reads and sends back in the X-XSRF-TOKEN header.
    @Test
    void csrfTokenIsHandedOutWithoutLogin() throws Exception {
        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void loginWithWrongPasswordIsRejectedWith401() throws Exception {
        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(MEMBER, "wrong-password")))
                .andExpect(status().isUnauthorized());
    }
}
