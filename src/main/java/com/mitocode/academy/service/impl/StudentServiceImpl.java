package com.mitocode.academy.service.impl;

import com.mitocode.academy.exception.DuplicateResourceException;
import com.mitocode.academy.model.Student;
import com.mitocode.academy.repo.IStudentRepo;
import com.mitocode.academy.service.IStudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl extends CRUDImpl<Student, String> implements IStudentService {

    private final IStudentRepo repo;

    @Override
    protected ReactiveMongoRepository<Student, String> getRepo() {
        return repo;
    }

    @Override
    public Mono<Student> save(Student student) {
        return repo.existsByDni(student.getDni())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DuplicateResourceException("El DNI '" + student.getDni() + "' ya está registrado."));
                    }
                    return super.save(student);
                });
    }

    @Override
    public Mono<Student> update(String id, Student student) {
        return repo.existsByDniAndIdNot(student.getDni(), id)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DuplicateResourceException("El DNI '" + student.getDni() + "' ya está registrado para otro estudiante."));
                    }
                    return super.update(id, student);
                });
    }

    @Override
    public Flux<Student> findAllOrderedByAge(String direction) {
        Sort.Direction sortDirection = direction.equalsIgnoreCase("ASC") ? Sort.Direction.ASC : Sort.Direction.DESC;
        return repo.findAll(Sort.by(sortDirection, "age"));
    }
}
