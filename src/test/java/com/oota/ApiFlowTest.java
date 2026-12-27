package com.oota;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import com.oota.service.DonationService;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** Runs whole journeys through the real API, security rules and an in-memory database. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiFlowTest {
    private static final String HOTEL = "hotel@oota.demo";
    private static final String NGO = "ngo@oota.demo";
    private static final String FAMILY = "family@oota.demo";

    @Autowired MockMvc mvc;
    @Autowired DonationService donations;

    private ResultActions as(String email, String role, MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.with(user(email).roles(role)).with(csrf()));
    }

    private ResultActions send(String email, String role, String path, String json) throws Exception {
        return as(email, role, post(path).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static int id(ResultActions result) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id");
    }

    private static String meal(int servings, Instant cookedAt, Instant pickupBy) {
        return """
                {"foodType":"COOKED","title":"Sambar rice","diet":"VEG","servings":%d,"preparedAt":"%s","pickupBy":"%s",
                 "address":"2, Mysore Road","area":"Kengeri","city":"Bengaluru"}""".formatted(servings, cookedAt, pickupBy);
    }

    private int listMeal(int servings) throws Exception {
        Instant now = Instant.now();
        return id(send(HOTEL, "DONOR", "/api/donor/donations", meal(servings, now, now.plus(Duration.ofHours(3))))
                .andExpect(status().isCreated()));
    }

    @Test
    void foodGoesFromListingToHandover() throws Exception {
        int donation = listMeal(50);
        as(NGO, "RECIPIENT", get("/api/notifications")).andExpect(jsonPath("$.items[0].donationId").value(donation));
        as(NGO, "RECIPIENT", get("/api/donations/" + donation)).andExpect(jsonPath("$.pickupAddress").value(nullValue()));

        int request = id(send(NGO, "RECIPIENT", "/api/recipient/donations/" + donation + "/requests", "{\"servings\":30}")
                .andExpect(status().isCreated()));
        send(NGO, "RECIPIENT", "/api/recipient/donations/" + donation + "/requests", "{\"servings\":5}")
                .andExpect(status().isUnprocessableContent());

        String accepted = send(HOTEL, "DONOR", "/api/donor/requests/" + request + "/accept", "")
                .andExpect(status().isOk()).andExpect(jsonPath("$.pickupCode").value(nullValue()))
                .andReturn().getResponse().getContentAsString();
        assertTrue(accepted.contains("ACCEPTED"));
        as(NGO, "RECIPIENT", get("/api/donations/" + donation))
                .andExpect(jsonPath("$.availableServings").value(20))
                .andExpect(jsonPath("$.pickupAddress").value("2, Mysore Road"));

        String mine = as(NGO, "RECIPIENT", get("/api/recipient/requests")).andReturn().getResponse().getContentAsString();
        String code = JsonPath.read(mine, "$[0].pickupCode");
        String wrong = code.equals("111111") ? "222222" : "111111";
        String collect = "/api/donor/requests/" + request + "/collect";
        send(HOTEL, "DONOR", collect, "{\"code\":\"" + wrong + "\"}").andExpect(status().isUnprocessableContent());
        send(HOTEL, "DONOR", collect, "{\"code\":\"" + code + "\"}").andExpect(jsonPath("$.status").value("COLLECTED"));
        send(NGO, "RECIPIENT", "/api/recipient/requests/" + request + "/rating", "{\"rating\":5}")
                .andExpect(jsonPath("$.rating").value(5));
    }

    @Test
    void unsafeFoodIsRejected() throws Exception {
        Instant now = Instant.now();
        send(HOTEL, "DONOR", "/api/donor/donations", meal(10, now.minus(Duration.ofHours(5)), now.plus(Duration.ofHours(1))))
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.message", containsString("safe limit")));
        send(HOTEL, "DONOR", "/api/donor/donations", meal(10, now, now.plus(Duration.ofHours(6))))
                .andExpect(status().isUnprocessableContent());
        send(HOTEL, "DONOR", "/api/donor/donations", meal(5000, now, now.plus(Duration.ofHours(2))))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void overdueListingsAreClosed() throws Exception {
        int donation = listMeal(20);
        int request = id(send(FAMILY, "RECIPIENT", "/api/recipient/donations/" + donation + "/requests", "{\"servings\":4}"));
        donations.expireOverdue(Instant.now().plus(Duration.ofHours(4)));
        as(HOTEL, "DONOR", get("/api/donations/" + donation)).andExpect(jsonPath("$.status").value("EXPIRED"));
        send(HOTEL, "DONOR", "/api/donor/requests/" + request + "/accept", "").andExpect(status().isUnprocessableContent());
    }

    @Test
    void rolesAndOwnershipAreEnforced() throws Exception {
        mvc.perform(get("/api/donor/donations")).andExpect(status().isUnauthorized());
        as(NGO, "RECIPIENT", get("/api/donor/donations")).andExpect(status().isForbidden());
        as(HOTEL, "DONOR", get("/api/admin/users")).andExpect(status().isForbidden());
        mvc.perform(post("/api/donor/donations").with(user(HOTEL).roles("DONOR"))).andExpect(status().isForbidden());

        int donation = listMeal(20);
        String other = "restaurant@oota.demo";
        as(other, "DONOR", get("/api/donations/" + donation)).andExpect(status().isNotFound());
        send(other, "DONOR", "/api/donor/donations/" + donation + "/cancel", "").andExpect(status().isNotFound());
        int request = id(send(FAMILY, "RECIPIENT", "/api/recipient/donations/" + donation + "/requests", "{\"servings\":4}"));
        send(other, "DONOR", "/api/donor/requests/" + request + "/accept", "").andExpect(status().isNotFound());
    }

    @Test
    void newOrganisationsWaitForVerification() throws Exception {
        String register = """
                {"accountType":"NGO","name":"New Trust","email":"New@Trust.org","password":"password1","phone":"9000000099",
                 "address":"1, Main Road","area":"Hebbal","city":"Bengaluru","registrationNumber":"KA/77","peopleServed":40}""";
        var created = mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(register))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.user.canTransact").value(false))
                .andExpect(content().string(not(containsString("$2a$"))));
        int userId = JsonPath.read(created.andReturn().getResponse().getContentAsString(), "$.user.id");
        int donation = listMeal(20);
        String path = "/api/recipient/donations/" + donation + "/requests";
        send("new@trust.org", "RECIPIENT", path, "{\"servings\":4}").andExpect(status().isForbidden());
        send("admin@oota.demo", "ADMIN", "/api/admin/users/" + userId + "/verified", "{\"value\":true}").andExpect(status().isOk());
        send("new@trust.org", "RECIPIENT", path, "{\"servings\":4}").andExpect(status().isCreated());

        // Suspension ends open requests and blocks the account at once
        send("admin@oota.demo", "ADMIN", "/api/admin/users/" + userId + "/active", "{\"value\":false}").andExpect(status().isOk());
        as("new@trust.org", "RECIPIENT", get("/api/recipient/requests")).andExpect(status().isUnauthorized());
        as(HOTEL, "DONOR", get("/api/donor/requests")).andExpect(jsonPath("$[0].status").value("CANCELLED"));
    }

    @Test
    void adminAccountsCannotBeRegistered() throws Exception {
        String body = """
                {"accountType":"ADMIN","name":"X","email":"x@x.org","password":"password1","phone":"9000000099",
                 "address":"1","area":"A","city":"B"}""";
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void passwordGuessingIsLimited() throws Exception {
        String wrong = "{\"email\":\"donor@oota.demo\",\"password\":\"nope\"}";
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(wrong))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(wrong))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void visitorsSeeListingsWithoutPrivateDetails() throws Exception {
        mvc.perform(get("/api/public/donations")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[*].pickupAddress", everyItem(nullValue())))
                .andExpect(content().string(not(containsString("Ananya"))));
        as(NGO, "RECIPIENT", get("/api/recipient/donations?diet=VEG&sort=soonest"))
                .andExpect(jsonPath("$[*].diet", everyItem(oneOf("VEG", "VEGAN"))));
    }

    @Test
    void simulationFollowsTheRealRulesAndSavesNothing() throws Exception {
        String before = mvc.perform(get("/api/public/stats")).andReturn().getResponse().getContentAsString();
        String last = "$.steps[-1:]";
        mvc.perform(get("/api/public/simulation")).andExpect(status().isOk())
                .andExpect(jsonPath("$.steps[?(@.refused == true)]", hasSize(2)))
                .andExpect(jsonPath(last + ".food.collected").value(80))
                .andExpect(jsonPath(last + ".food.available").value(20))
                .andExpect(jsonPath(last + ".food.reserved").value(0))
                .andExpect(jsonPath(last + ".food.status").value("COMPLETED"));
        assertEquals(before, mvc.perform(get("/api/public/stats")).andReturn().getResponse().getContentAsString());
    }

    @Test
    void resetRestoresTheFirstRunState() throws Exception {
        String register = """
                {"accountType":"INDIVIDUAL_DONOR","name":"Extra","email":"extra@test.org","password":"password1",
                 "phone":"9000000099","address":"1","area":"A","city":"Bengaluru"}""";
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(register))
                .andExpect(status().isCreated());
        listMeal(20);
        mvc.perform(post("/api/public/reset")).andExpect(status().isForbidden()); // no CSRF token
        mvc.perform(post("/api/public/reset").with(csrf())).andExpect(status().isNoContent());
        as("admin@oota.demo", "ADMIN", get("/api/admin/users")).andExpect(jsonPath("$", hasSize(8)))
                .andExpect(content().string(not(containsString("extra@test.org"))));
        as("admin@oota.demo", "ADMIN", get("/api/admin/donations")).andExpect(jsonPath("$", hasSize(14)));
    }
}
