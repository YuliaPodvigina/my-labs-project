package com.podvigina.labs.config;

import com.podvigina.labs.repository.CourseRepository;
import com.podvigina.labs.repository.JdbcCourseRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class PersistenceConfig {

    @Bean
    @ConditionalOnBean(DataSource.class)
    public CourseRepository courseRepository(DataSource dataSource) {
        return new JdbcCourseRepository(dataSource);
    }
}