package net.softwareengineering.lms_back.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-23, REQ-U-11: 401 without login, 403 for a member calling a staff function,
// 200 for staff. Logs in with the seeded accounts through POST /api/auth/login (KAN-53), so the
// BCrypt check runs too; the later requests carry only the session.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-security.db?busy_timeout=10000")
class SecurityIntegrationTest {

    private static final String MEMBER = "ayse.yilmaz@library.test";
    private static final String STAFF = UserSeedLoader.MANAGER_EMAIL;

    @Autowired
    private MockMvc mockMvc;

    private MockHttpServletRequestBuilder loginRequest(String email, String password) {
        return post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}");
    }

    private MockHttpSession login(String email, String password) throws Exception {
        return (MockHttpSession) mockMvc.perform(loginRequest(email, password))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    @Test
    void requestWithoutLoginIsRejectedWith401() throws Exception {
        mockMvc.perform(get("/api/places"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"));
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
        // With a valid CSRF token (KAN-53), so the 401 comes from the missing login.
        mockMvc.perform(post("/api/users").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    // KAN-45 (proposal Section 10): Docker Compose and the deployment check call the health
    // endpoint without an account. Only the health status is open; the other actuator
    // endpoints still need a login.
    @Test
    void healthEndpointIsOpenWithoutLoginAndOtherActuatorEndpointsAreNot() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mockMvc.perform(get("/actuator"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordOrUnknownAccountIsRejectedWith401() throws Exception {
        mockMvc.perform(loginRequest(MEMBER, "wrong-password"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(loginRequest("nobody@library.test", UserSeedLoader.MEMBER_PASSWORD))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void memberCallingStaffFunctionIsRejectedWith403() throws Exception {
        mockMvc.perform(get("/api/users").session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users/1").session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void staffCallingStaffFunctionGets200() throws Exception {
        mockMvc.perform(get("/api/users").session(login(STAFF, UserSeedLoader.STAFF_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(22))
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test
    void memberCanUseMemberFunctions() throws Exception {
        mockMvc.perform(get("/api/places").session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(324));
    }

    @Test
    void loginCheckReturnsTheAccountAndItsRole() throws Exception {
        mockMvc.perform(get("/api/auth/me").session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(MEMBER))
                .andExpect(jsonPath("$.role").value("MEMBER"));
        mockMvc.perform(get("/api/auth/me").session(login(STAFF, UserSeedLoader.STAFF_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STAFF"));
    }

    @Test
    void unknownUserStays404ForStaff() throws Exception {
        mockMvc.perform(get("/api/users/999999").session(login(STAFF, UserSeedLoader.STAFF_PASSWORD)))
                .andExpect(status().isNotFound());
    }
}