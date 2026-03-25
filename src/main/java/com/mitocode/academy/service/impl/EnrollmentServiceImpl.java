package com.mitocode.academy.service.impl;

import com.mitocode.academy.model.Enrollment;
import com.mitocode.academy.repo.IEnrollmentRepo;
import com.mitocode.academy.service.IEnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl extends CRUDImpl<Enrollment, String> implements IEnrollmentService {

    private final IEnrollmentRepo repo;

    @Override
    protected ReactiveMongoRepository<Enrollment, String> getRepo() {
        return repo;
    }
}
