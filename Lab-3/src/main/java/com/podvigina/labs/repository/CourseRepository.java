package com.podvigina.labs.repository;

import com.podvigina.labs.entity.CourseEntity;

import java.util.List;

public interface CourseRepository {

    int save(CourseEntity course);

    CourseEntity findById(int id);

    CourseEntity findByTitle(String title);

    List<CourseEntity> findAll();

    boolean update(CourseEntity course);

    void deleteById(int id);
}
