package net.softwareengineering.lms_back.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;
import net.softwareengineering.lms_back.service.MessageService;

// KAN-60, course guide Section 8: an unexpected error is logged at ERROR with the request line,
// the user number and the error class; its message is not logged, because it may hold personal data.
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-unexpected-error-log.db?busy_timeout=10000")
class UnexpectedErrorLogIntegrationTest {

    private static final String ALI = "ali.demir@library.test";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    // A failure the application does not expect: the message box service breaks.
    @MockitoBean
    private MessageService messageService;

    private MockHttpSession member() throws Exception {
        return (MockHttpSession) mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + ALI + "\",\"password\":\"" + UserSeedLoader.MEMBER_PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    @Test
    void anUnexpectedErrorIsLoggedAtErrorLevelWithoutItsMessage(CapturedOutput output) throws Exception {
        when(messageService.openMessageBox(anyLong()))
                .thenThrow(new IllegalStateException("broken for " + ALI));
        MockHttpSession session = member();

        assertThatThrownBy(() -> mockMvc.perform(get("/api/messages/mine").session(session)))
                .hasRootCauseInstanceOf(IllegalStateException.class);

        assertThat(output.getOut().lines().filter(line -> line.contains("Unexpected error")).toList())
                .singleElement().asString()
                .contains("ERROR", "GET /api/messages/mine",
                        "user=" + userRepository.findByEmail(ALI).orElseThrow().getId(),
                        "error=java.lang.IllegalStateException");
        assertThat(output.getOut()).doesNotContain(ALI, UserSeedLoader.MEMBER_PASSWORD, "JSESSIONID");
    }

    @Test
    void aRefusedRequestIsNotAnUnexpectedError(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/api/members").session(member())).andExpect(status().isForbidden());

        assertThat(output.getOut()).doesNotContain("Unexpected error");
    }
}
