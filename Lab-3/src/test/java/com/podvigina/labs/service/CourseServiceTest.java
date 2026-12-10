package com.podvigina.labs.service;

import com.podvigina.labs.entity.CourseEntity;
import com.podvigina.labs.exception.CourseNotFoundException;
import com.podvigina.labs.repository.CourseRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    private static final int COURSE_ID = 1;
    private static final int SECOND_COURSE_ID = 2;
    private static final int MISSING_ID = -1;
    private static final String COURSE_TITLE = "Основы Java";
    private static final String SECOND_TITLE = "Базы данных";
    private static final String MISSING_TITLE = "Нет такого курса";
    private static final int DURATION_HOURS = 72;
    private static final int UPDATED_DURATION_HOURS = 80;

    @Mock
    private CourseRepository repository;

    @InjectMocks
    private CourseServiceImpl service;

    @Test
    void save_returnsIdFromEntity() {
        CourseEntity course = new CourseEntity(COURSE_ID, COURSE_TITLE, DURATION_HOURS);

        int actualId = service.save(course);

        Assertions.assertEquals(COURSE_ID, actualId);
        Mockito.verify(repository).save(course);
    }

    @Test
    void findById_returnsCourseWhenPresent() {
        CourseEntity course = new CourseEntity(COURSE_ID, COURSE_TITLE, DURATION_HOURS);
        Mockito.when(repository.findById(COURSE_ID)).thenReturn(course);

        CourseEntity actual = service.findById(COURSE_ID);

        Assertions.assertEquals(COURSE_ID, actual.getId());
        Assertions.assertEquals(COURSE_TITLE, actual.getTitle());
        Assertions.assertEquals(DURATION_HOURS, actual.getDurationHours());
    }

    @Test
    void findById_throwsWhenMissing() {
        Mockito.when(repository.findById(MISSING_ID)).thenReturn(null);

        CourseNotFoundException exception = Assertions.assertThrows(
                CourseNotFoundException.class,
                () -> service.findById(MISSING_ID)
        );

        Assertions.assertTrue(exception.getMessage().contains(String.valueOf(MISSING_ID)));
        Mockito.verify(repository).findById(MISSING_ID);
    }

    @Test
    void findByTitle_returnsCourseWhenPresent() {
        CourseEntity course = new CourseEntity(COURSE_ID, COURSE_TITLE, DURATION_HOURS);
        Mockito.when(repository.findByTitle(COURSE_TITLE)).thenReturn(course);

        CourseEntity actual = service.findByTitle(COURSE_TITLE);

        Assertions.assertEquals(COURSE_ID, actual.getId());
        Assertions.assertEquals(COURSE_TITLE, actual.getTitle());
        Assertions.assertEquals(DURATION_HOURS, actual.getDurationHours());
    }

    @Test
    void findByTitle_throwsWhenMissing() {
        Mockito.when(repository.findByTitle(MISSING_TITLE)).thenReturn(null);

        CourseNotFoundException exception = Assertions.assertThrows(
                CourseNotFoundException.class,
                () -> service.findByTitle(MISSING_TITLE)
        );

        Assertions.assertTrue(exception.getMessage().contains(MISSING_TITLE));
        Mockito.verify(repository).findByTitle(MISSING_TITLE);
    }

    @Test
    void findAll_returnsCourses() {
        CourseEntity javaCourse = new CourseEntity(COURSE_ID, COURSE_TITLE, DURATION_HOURS);
        CourseEntity dbCourse = new CourseEntity(SECOND_COURSE_ID, SECOND_TITLE, DURATION_HOURS);
        Mockito.when(repository.findAll()).thenReturn(List.of(javaCourse, dbCourse));

        List<CourseEntity> actual = service.findAll();

        Assertions.assertEquals(2, actual.size());
        Assertions.assertEquals(COURSE_ID, actual.get(0).getId());
        Assertions.assertEquals(SECOND_TITLE, actual.get(1).getTitle());
    }

    @Test
    void update_updatesWhenCourseExists() {
        CourseEntity existing = new CourseEntity(COURSE_ID, COURSE_TITLE, DURATION_HOURS);
        CourseEntity updated = new CourseEntity(COURSE_ID, COURSE_TITLE, UPDATED_DURATION_HOURS);
        Mockito.when(repository.findById(COURSE_ID)).thenReturn(existing);

        service.update(updated);

        Mockito.verify(repository).findById(COURSE_ID);
        Mockito.verify(repository).update(updated);
    }

    @Test
    void update_throwsWhenCourseMissing() {
        CourseEntity missing = new CourseEntity(MISSING_ID, COURSE_TITLE, DURATION_HOURS);
        Mockito.when(repository.findById(MISSING_ID)).thenReturn(null);

        Assertions.assertThrows(CourseNotFoundException.class, () -> service.update(missing));
        Mockito.verify(repository).findById(MISSING_ID);
        Mockito.verify(repository, Mockito.never()).update(Mockito.any());
    }

    @Test
    void deleteById_delegatesToRepository() {
        service.deleteById(COURSE_ID);

        Mockito.verify(repository).deleteById(COURSE_ID);
    }
}