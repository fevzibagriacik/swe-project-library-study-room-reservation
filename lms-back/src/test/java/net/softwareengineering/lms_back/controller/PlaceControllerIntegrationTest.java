package net.softwareengineering.lms_back.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;




import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-api.db?busy_timeout=10000")
@WithMockUser(roles = "MEMBER")// Since KAN-34 every /api call needs a login (REQ-S-23); these tests run as a logged-in member.
class PlaceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsAll324PlacesWhenNoFilterIsGiven() throws Exception {
        mockMvc.perform(get("/api/places"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(324));
    }

    @Test
    void filtersPlacesByType() throws Exception {
        mockMvc.perform(get("/api/places").param("type", "GROUP_ROOM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(16))
                .andExpect(jsonPath("$[0].code").value("G-01"))
                .andExpect(jsonPath("$[0].capacity").value(8))
                .andExpect(jsonPath("$[1].code").value("G-02"))
                .andExpect(jsonPath("$[1].capacity").value(6))
                .andExpect(jsonPath("$[2].code").value("G-03"))
                .andExpect(jsonPath("$[2].capacity").value(4));

        mockMvc.perform(get("/api/places").param("type", "INDIVIDUAL_ROOM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20));

        mockMvc.perform(get("/api/places").param("type", "SEAT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(288));
    }

    @Test
    void filtersPlacesByFloorAndType() throws Exception {
        mockMvc.perform(get("/api/places")
                        .param("floor", "FIRST")
                        .param("type", "GROUP_ROOM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(16));

        mockMvc.perform(get("/api/places")
                        .param("floor", "GROUND")
                        .param("type", "GROUP_ROOM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/places").param("floor", "GROUND"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(174));

        mockMvc.perform(get("/api/places").param("floor", "FIRST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(150));
    }

    @Test
    void marksAccessibilitySeatsInGroundFloorSeatList() throws Exception {
        mockMvc.perform(get("/api/places")
                        .param("floor", "GROUND")
                        .param("type", "SEAT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(154))
                .andExpect(jsonPath("$[93].code").value("S-094"))
                .andExpect(jsonPath("$[93].accessible").value(false))
                .andExpect(jsonPath("$[94].code").value("S-095"))
                .andExpect(jsonPath("$[94].accessible").value(true))
                .andExpect(jsonPath("$[99].code").value("S-100"))
                .andExpect(jsonPath("$[99].accessible").value(true))
                .andExpect(jsonPath("$[100].code").value("S-101"))
                .andExpect(jsonPath("$[100].accessible").value(false));
    }
}
