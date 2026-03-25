package com.mitocode.academy.repo;

import com.mitocode.academy.model.Enrollment;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface IEnrollmentRepo extends ReactiveMongoRepository<Enrollment, String> {
}
