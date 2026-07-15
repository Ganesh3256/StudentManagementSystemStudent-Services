package com.org.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-service")
public interface CourseFeignClient {

    @GetMapping("/api/courses/{id}")
    CourseResponse getCourseById(@PathVariable Long id);

}