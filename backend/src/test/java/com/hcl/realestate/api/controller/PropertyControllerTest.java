package com.hcl.realestate.api.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Days 26-29: Spring Boot PropertyController REST API Tests")
class PropertyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/v1/properties supports JSON and XML content negotiation")
    void testGetPropertiesAndContentNegotiation() throws Exception {
        mockMvc.perform(get("/api/v1/properties").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/v1/properties").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));
    }

    @Test
    @DisplayName("POST creates property (201 + Location), PATCH updates partially, nested enquiry works, DELETE returns 204")
    void testCrudPatchAndNestedEnquiries() throws Exception {
        String createPayload = """
                {
                  "ownerId": 1,
                  "title": "Greenwood 2BHK",
                  "description": "Corner flat",
                  "propertyType": "APARTMENT",
                  "city": "Hyderabad",
                  "locality": "Gachibowli",
                  "bhk": 2,
                  "monthlyRent": 30000.0,
                  "depositAmount": 60000.0
                }
                """;

        String location = mockMvc.perform(post("/api/v1/properties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");

        assert location != null;

        mockMvc.perform(patch(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monthlyRent\": 32000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyRent").value(32000.0))
                .andExpect(jsonPath("$.title").value("Greenwood 2BHK"));

        mockMvc.perform(post(location + "/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seekerId\": 10, \"message\": \"Is parking included?\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Is parking included?"));

        mockMvc.perform(get(location + "/enquiries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].seekerId").value(10));

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());
    }
}
