package com.podvigina.labs.service;

import com.podvigina.labs.entity.CourseEntity;
import com.podvigina.labs.exception.CourseNotFoundException;
import com.podvigina.labs.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository repository;

    public CourseServiceImpl(CourseRepository repository) {
        this.repository = repository;
    }

    @Override
    public int save(CourseEntity course) {
        repository.save(course);
        return course.getId();
    }

    @Override
    public CourseEntity findById(int id) {
        CourseEntity course = repository.findById(id);
        if (course == null) {
            throw new CourseNotFoundException("Курс с id=" + id + " не найден");
        }
        return course;
    }

    @Override
    public CourseEntity findByTitle(String title) {
        CourseEntity course = repository.findByTitle(title);
        if (course == null) {
            throw new CourseNotFoundException("Курс с названием '" + title + "' не найден");
        }
        return course;
    }

    @Override
    public List<CourseEntity> findAll() {
        return repository.findAll();
    }

    @Override
    public void update(CourseEntity course) {
        CourseEntity existing = repository.findById(course.getId());
        if (existing == null) {
            throw new CourseNotFoundException("Курс с id=" + course.getId() + " не найден");
        }
        repository.update(course);
    }

    @Override
    public void deleteById(int id) {
        repository.deleteById(id);
    }
}