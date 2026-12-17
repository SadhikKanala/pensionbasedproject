package com.sadhik.pension;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PortalTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    private static final String PASSWORD = "Test-only-example-172";
    private String input(String email) {
        return """
            {"fullName":"Demo User","email":"%s","password":"%s"}
            """.formatted(email, PASSWORD);
    }

    private MockHttpSession registerAndLogin(String email) throws Exception {
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(input(email)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.passwordHash").doesNotExist())
            .andExpect(jsonPath("$.password").doesNotExist());
        return (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf())
                .param("email", email).param("password", PASSWORD))
            .andExpect(status().isNoContent()).andReturn().getRequest().getSession(false);
    }

    @Test void anonymousAccessAndCsrf() throws Exception {
        for (String path : new String[]{"/api/members", "/api/auth/me", "/api/claims", "/api/members/1/estimate"}) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
        }
        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(input("missing@example.com")))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
    }

    @Test void accountLifecycle() throws Exception {
        MockHttpSession session = registerAndLogin("Demo@example.com");
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("demo@example.com"));
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(input("demo@example.com")))
            .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/login").with(csrf()).param("email","demo@example.com").param("password","wrong"))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        assertTrue(session.isInvalid());
    }

    @Test void accountsCannotReadOrChangeEachOthersRecords() throws Exception {
        var a = registerAndLogin("a@example.com");
        var b = registerAndLogin("b@example.com");
        String list = mvc.perform(get("/api/members").session(a)).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        long id = json.readTree(list).get(0).get("id").asLong();
        String member = "/api/members/" + id;
        mvc.perform(get(member + "/estimate").session(a)).andExpect(jsonPath("$.monthlyPension").value(27000.0));
        mvc.perform(get(member).session(b)).andExpect(status().isNotFound());
        mvc.perform(get(member + "/estimate").session(b)).andExpect(status().isNotFound());
        String body = "{\"memberId\":" + id + "}";
        mvc.perform(post("/api/claims").session(b).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isNotFound());
        String created = mvc.perform(post("/api/claims").session(a).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String decision = "/api/claims/" + json.readTree(created).get("id").asLong() + "/decision";
        mvc.perform(get("/api/claims").session(b)).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(patch(decision).session(b).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APPROVED\"}"))
            .andExpect(status().isNotFound());
        mvc.perform(patch(decision).session(a).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APPROVED\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
    }
}
