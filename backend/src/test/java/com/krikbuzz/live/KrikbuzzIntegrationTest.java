package com.krikbuzz.live;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class KrikbuzzIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("token").asText();
    }

    @Test
    void demoMatchAndBallReplayEndpointWork() throws Exception {
        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id=='demo')]").exists());

        MvcResult replay = mockMvc.perform(get("/api/matches/demo/balls?since=5&limit=50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))))
                .andReturn();

        JsonNode balls = objectMapper.readTree(replay.getResponse().getContentAsString());
        long prev = 5;
        for (JsonNode b : balls) {
            long seq = b.get("seq").asLong();
            assertTrue(seq > prev, "Expected strictly increasing seq");
            prev = seq;
        }
    }

    @Test
    void roleBasedAccessControlProtectsAdminEndpoints() throws Exception {
        String fanToken = loginAndGetToken("viratfan@krikbuzz.live", "Fan@123");
        String adminToken = loginAndGetToken("admin@krikbuzz.live", "Admin@123");

        mockMvc.perform(get("/api/admin/overview"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/overview")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + fanToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/overview")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMatches", greaterThanOrEqualTo(1)));

        mockMvc.perform(post("/api/admin/matches/demo/simulate/step")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seq", greaterThan(14)));
    }

    @Test
    void chatEnforcesModeration422AndRateLimit429() throws Exception {
        String signupBody = "{\"username\":\"ratetest_user\",\"email\":\"ratetest@krikbuzz.live\",\"displayName\":\"Rate Tester\",\"password\":\"Test@1234\"}";
        MvcResult signupRes = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signupBody))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(signupRes.getResponse().getContentAsString()).get("token").asText();

        // 1. Abusive message -> HTTP 422 (counted against rate limit bucket 1)
        mockMvc.perform(post("/api/matches/demo/chat")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"you are an asshole\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        // 2-5. Next 4 clean messages succeed (total 5 in window)
        for (int i = 1; i <= 4; i++) {
            mockMvc.perform(post("/api/matches/demo/chat")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"content\":\"Great shot number " + i + "!\"}"))
                    .andExpect(status().isCreated());
        }

        // 6. 6th message in 10 seconds -> HTTP 429
        mockMvc.perform(post("/api/matches/demo/chat")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"One message too fast!\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.status").value(429));
    }

    @Test
    void predictionLifecycleAndAskMatchWork() throws Exception {
        String fanToken = loginAndGetToken("viratfan@krikbuzz.live", "Fan@123");

        MvcResult upcomingRes = mockMvc.perform(get("/api/matches/demo/predictions/upcoming")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + fanToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode ctx = objectMapper.readTree(upcomingRes.getResponse().getContentAsString());
        assertTrue(ctx.get("openForPredictions").asBoolean());

        mockMvc.perform(post("/api/matches/demo/predictions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + fanToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bucket\":\"SIX_TO_TEN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.predictedBucket").value("SIX_TO_TEN"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        // Attempting to predict for an already-started over (0) must fail with 409
        mockMvc.perform(post("/api/matches/demo/predictions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + fanToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bucket\":\"ZERO_TO_FIVE\",\"targetOver\":0}"))
                .andExpect(status().isConflict());

        // Ask the Match returns grounded data
        mockMvc.perform(post("/api/matches/demo/ai/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is the current run rate?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grounded").value(true))
                .andExpect(jsonPath("$.answer", containsString("run rate")));
    }
}
