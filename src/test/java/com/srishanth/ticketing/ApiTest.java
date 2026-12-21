package com.srishanth.ticketing;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void accessAndPagination() throws Exception {
        mvc.perform(get("/api/v1/events")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/events?size=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/bookings/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/bookings/me").header("Authorization","Bearer bad"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerSession() throws Exception {
        String body = json.writeValueAsString(java.util.Map.of("email", "buyer@test.com", "password", "test-only-123"));
        mvc.perform(post("/api/v1/auth/register").contentType("application/json").content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("CUSTOMER"));
        mvc.perform(post("/api/v1/auth/register").contentType("application/json").content(body))
                .andExpect(status().isConflict());
        var login = mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn();
        String bearer = "Bearer " + json.readTree(login.getResponse().getContentAsString()).get("token").asText();
        mvc.perform(get("/api/v1/bookings/me").header("Authorization", bearer)).andExpect(status().isOk());
        mvc.perform(delete("/api/v1/events/1").header("Authorization", bearer)).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/bookings").header("Authorization", bearer).contentType("application/json")
                .content("{}")).andExpect(status().isBadRequest());
    }

    @Test
    void browserPreflight() throws Exception {
        mvc.perform(options("/api/v1/events").header("Origin","http://localhost:5173")
                .header("Access-Control-Request-Method","GET"))
                .andExpect(header().string("Access-Control-Allow-Origin","http://localhost:5173"));
        mvc.perform(options("/api/v1/events").header("Origin","https://unlisted.example")
                .header("Access-Control-Request-Method","GET")).andExpect(status().isForbidden());
    }
}
