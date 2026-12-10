package com.podvigina.labs.service;

import com.podvigina.labs.entity.CourseEntity;
import com.podvigina.labs.exception.CourseNotFoundException;
import com.podvigina.labs.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    public int save(CourseEntity course) {
        repository.save(course);
        return course.getId();
    }

    public CourseEntity findById(int id) {
        CourseEntity course = repository.findById(id);
        if (course == null) {
            throw new CourseNotFoundException("Курс с id=" + id + " не найден");
        }
        return course;
    }

    public CourseEntity findByTitle(String title) {
        CourseEntity course = repository.findByTitle(title);
        if (course == null) {
            throw new CourseNotFoundException("Курс с названием '" + title + "' не найден");
        }
        return course;
    }

    public List<CourseEntity> findAll() {
        return repository.findAll();
    }

    public void update(CourseEntity course) {
        CourseEntity existing = repository.findById(course.getId());
        if (existing == null) {
            throw new CourseNotFoundException("Курс с id=" + course.getId() + " не найден");
        }
        repository.update(course);
    }

    public void deleteById(int id) {
        repository.deleteById(id);
    }
}
