package com.mitocode.academy.repo;

import com.mitocode.academy.model.Student;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import reactor.core.publisher.Mono;

public interface IStudentRepo extends ReactiveMongoRepository<Student, String> {
    Mono<Boolean> existsByDni(String dni);
    Mono<Boolean> existsByDniAndIdNot(String dni, String id);
}
