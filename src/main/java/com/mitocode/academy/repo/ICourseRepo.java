package com.mitocode.academy.repo;

import com.mitocode.academy.model.Course;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import reactor.core.publisher.Mono;

public interface ICourseRepo extends ReactiveMongoRepository<Course, String> {
    Mono<Boolean> existsByName(String name);
    Mono<Boolean> existsByNameAndIdNot(String name, String id);
    Mono<Boolean> existsByAcronym(String acronym);
    Mono<Boolean> existsByAcronymAndIdNot(String acronym, String id);
}
