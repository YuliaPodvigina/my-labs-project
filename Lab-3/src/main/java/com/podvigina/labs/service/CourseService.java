package com.podvigina.labs.service;

import com.podvigina.labs.entity.CourseEntity;

import java.util.List;

public interface CourseService {

    int save(CourseEntity course);

    CourseEntity findById(int id);

    CourseEntity findByTitle(String title);

    List<CourseEntity> findAll();

    void update(CourseEntity course);

    void deleteById(int id);
}