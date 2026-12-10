package com.podvigina.labs.controller;

import com.podvigina.labs.entity.CourseEntity;
import com.podvigina.labs.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration"
})
class CourseControllerTest {

    private static final int COURSE_ID = 1;
    private static final String COURSE_TITLE = "Основы Java";
    private static final int DURATION_HOURS = 72;
    private static final int UPDATED_DURATION_HOURS = 80;
    private static final int MISSING_ID = -1;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseRepository courseRepository;

    @Test
    void save_returnsCreatedId() throws Exception {
        Mockito.when(courseRepository.save(Mockito.any(CourseEntity.class))).thenAnswer(invocation -> {
            CourseEntity course = invocation.getArgument(0);
            course.setId(COURSE_ID);
            return COURSE_ID;
        });

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + COURSE_TITLE + "\",\"durationHours\":" + DURATION_HOURS + "}"))
                .andExpect(status().isCreated())
                .andExpect(content().string(String.valueOf(COURSE_ID)));
    }

    @Test
    void findById_returnsCourse() throws Exception {
        CourseEntity course = new CourseEntity(COURSE_ID, COURSE_TITLE, DURATION_HOURS);
        Mockito.when(courseRepository.findById(COURSE_ID)).thenReturn(course);

        mockMvc.perform(get("/api/courses/{id}", COURSE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(COURSE_ID))
                .andExpect(jsonPath("$.title").value(COURSE_TITLE))
                .andExpect(jsonPath("$.durationHours").value(DURATION_HOURS));
    }

    @Test
    void findById_returnsNotFound() throws Exception {
        Mockito.when(courseRepository.findById(MISSING_ID)).thenReturn(null);

        mockMvc.perform(get("/api/courses/{id}", MISSING_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByTitle_returnsCourse() throws Exception {
        CourseEntity course = new CourseEntity(COURSE_ID, COURSE_TITLE, DURATION_HOURS);
        Mockito.when(courseRepository.findByTitle(COURSE_TITLE)).thenReturn(course);

        mockMvc.perform(get("/api/courses").param("title", COURSE_TITLE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(COURSE_ID))
                .andExpect(jsonPath("$.title").value(COURSE_TITLE));
    }

    @Test
    void findAll_returnsCourses() throws Exception {
        CourseEntity course = new CourseEntity(COURSE_ID, COURSE_TITLE, DURATION_HOURS);
        Mockito.when(courseRepository.findAll()).thenReturn(List.of(course));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(COURSE_ID))
                .andExpect(jsonPath("$[0].title").value(COURSE_TITLE));
    }

    @Test
    void update_returnsNoContent() throws Exception {
        CourseEntity existing = new CourseEntity(COURSE_ID, COURSE_TITLE, DURATION_HOURS);
        Mockito.when(courseRepository.findById(COURSE_ID)).thenReturn(existing);

        mockMvc.perform(put("/api/courses/{id}", COURSE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + COURSE_TITLE + "\",\"durationHours\":" + UPDATED_DURATION_HOURS + "}"))
                .andExpect(status().isNoContent());

        Mockito.verify(courseRepository).update(Mockito.any(CourseEntity.class));
    }

    @Test
    void update_returnsNotFound() throws Exception {
        Mockito.when(courseRepository.findById(MISSING_ID)).thenReturn(null);

        mockMvc.perform(put("/api/courses/{id}", MISSING_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + COURSE_TITLE + "\",\"durationHours\":" + DURATION_HOURS + "}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteById_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/courses/{id}", COURSE_ID))
                .andExpect(status().isNoContent());

        Mockito.verify(courseRepository).deleteById(COURSE_ID);
    }

    @Test
    void findByTitle_returnsNotFound() throws Exception {
        Mockito.when(courseRepository.findByTitle(COURSE_TITLE)).thenReturn(null);

        mockMvc.perform(get("/api/courses").param("title", COURSE_TITLE))
                .andExpect(status().isNotFound());
    }
}
