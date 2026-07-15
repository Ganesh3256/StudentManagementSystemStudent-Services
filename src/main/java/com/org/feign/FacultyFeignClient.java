package com.org.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "faculty-service")
public interface FacultyFeignClient {
	
	@GetMapping("/api/faculties/{id}")
	FacultyResponse getFacultyById(@PathVariable Long id);

}
