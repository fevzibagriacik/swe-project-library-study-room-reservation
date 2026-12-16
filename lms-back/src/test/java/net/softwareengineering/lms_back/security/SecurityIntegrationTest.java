package net.softwareengineering.lms_back.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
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
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-23, REQ-U-11: 401 without login, 403 for a member calling a staff function,
// 200 for staff. Logs in with the seeded accounts over HTTP Basic, so the BCrypt check runs too.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-security.db?busy_timeout=10000")
class SecurityIntegrationTest {

    private static final String MEMBER = "ayse.yilmaz@library.test";
    private static final String STAFF = UserSeedLoader.MANAGER_EMAIL;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requestWithoutLoginIsRejectedWith401() throws Exception {
        mockMvc.perform(get("/api/places"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"));
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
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
        mockMvc.perform(get("/api/places").with(httpBasic(MEMBER, "wrong-password")))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/places").with(httpBasic("nobody@library.test", UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void memberCallingStaffFunctionIsRejectedWith403() throws Exception {
        mockMvc.perform(get("/api/users").with(httpBasic(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users/1").with(httpBasic(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void staffCallingStaffFunctionGets200() throws Exception {
        mockMvc.perform(get("/api/users").with(httpBasic(STAFF, UserSeedLoader.STAFF_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(22))
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test
    void memberCanUseMemberFunctions() throws Exception {
        mockMvc.perform(get("/api/places").with(httpBasic(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(324));
    }

    @Test
    void loginCheckReturnsTheAccountAndItsRole() throws Exception {
        mockMvc.perform(get("/api/auth/me").with(httpBasic(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(MEMBER))
                .andExpect(jsonPath("$.role").value("MEMBER"));
        mockMvc.perform(get("/api/auth/me").with(httpBasic(STAFF, UserSeedLoader.STAFF_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STAFF"));
    }

    @Test
    void unknownUserStays404ForStaff() throws Exception {
        mockMvc.perform(get("/api/users/999999").with(httpBasic(STAFF, UserSeedLoader.STAFF_PASSWORD)))
                .andExpect(status().isNotFound());
    }
}