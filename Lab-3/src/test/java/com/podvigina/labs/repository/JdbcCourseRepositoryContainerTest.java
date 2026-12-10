package com.podvigina.labs.repository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class JdbcCourseRepositoryContainerTest {

    private static final String COURSE_TITLE = "Основы Java";
    private static final String UPDATED_TITLE = "Основы Java SE";
    private static final int DURATION_HOURS = 72;
    private static final int UPDATED_DURATION_HOURS = 80;

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18")
            .withDatabaseName("courses_db")
            .withUsername("course_user")
            .withPassword("course_password");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void restCrudFlowAgainstPostgres() throws Exception {
        MvcResult saveResult = mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + COURSE_TITLE + "\",\"durationHours\":" + DURATION_HOURS + "}"))
                .andExpect(status().isCreated())
                .andReturn();

        int id = Integer.parseInt(saveResult.getResponse().getContentAsString());
        Assertions.assertTrue(id > 0);

        mockMvc.perform(get("/api/courses/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(COURSE_TITLE))
                .andExpect(jsonPath("$.durationHours").value(DURATION_HOURS));

        mockMvc.perform(get("/api/courses").param("title", COURSE_TITLE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(put("/api/courses/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + UPDATED_TITLE + "\",\"durationHours\":" + UPDATED_DURATION_HOURS + "}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/courses/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(UPDATED_TITLE))
                .andExpect(jsonPath("$.durationHours").value(UPDATED_DURATION_HOURS));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        mockMvc.perform(delete("/api/courses/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/courses/{id}", id))
                .andExpect(status().isNotFound());
    }
}
