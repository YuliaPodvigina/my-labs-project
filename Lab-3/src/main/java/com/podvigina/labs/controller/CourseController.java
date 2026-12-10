package com.podvigina.labs.controller;

import com.podvigina.labs.entity.CourseEntity;
import com.podvigina.labs.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping
    public ResponseEntity<Integer> save(@RequestBody CourseEntity course) {
        int id = courseService.save(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }

    @GetMapping("/{id}")
    public CourseEntity findById(@PathVariable("id") int id) {
        return courseService.findById(id);
    }

    @GetMapping(params = "title")
    public CourseEntity findByTitle(@RequestParam("title") String title) {
        return courseService.findByTitle(title);
    }

    @GetMapping
    public List<CourseEntity> findAll() {
        return courseService.findAll();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable("id") int id, @RequestBody CourseEntity course) {
        course.setId(id);
        courseService.update(course);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable("id") int id) {
        courseService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
