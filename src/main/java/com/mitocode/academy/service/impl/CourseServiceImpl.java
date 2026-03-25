package com.mitocode.academy.service.impl;

import com.mitocode.academy.exception.DuplicateResourceException;
import com.mitocode.academy.model.Course;
import com.mitocode.academy.repo.ICourseRepo;
import com.mitocode.academy.service.ICourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl extends CRUDImpl<Course, String> implements ICourseService {

    private final ICourseRepo repo;

    @Override
    protected ReactiveMongoRepository<Course, String> getRepo() {
        return repo;
    }

    @Override
    public Mono<Course> save(Course course) {
        return repo.existsByName(course.getName())
                .flatMap(existsName -> {
                    if (existsName) {
                        return Mono.error(new DuplicateResourceException("El curso '" + course.getName() + "' ya existe."));
                    }
                    return repo.existsByAcronym(course.getAcronym());
                })
                .flatMap(existsAcronym -> {
                    if (existsAcronym) {
                        return Mono.error(new DuplicateResourceException("Las siglas '" + course.getAcronym() + "' ya están registradas para otro curso."));
                    }
                    return super.save(course);
                });
    }

    @Override
    public Mono<Course> update(String id, Course course) {
        return repo.existsByNameAndIdNot(course.getName(), id)
                .flatMap(existsName -> {
                    if (existsName) {
                        return Mono.error(new DuplicateResourceException("El nombre '" + course.getName() + "' ya está registrado para otro curso."));
                    }
                    return repo.existsByAcronymAndIdNot(course.getAcronym(), id);
                })
                .flatMap(existsAcronym -> {
                    if (existsAcronym) {
                        return Mono.error(new DuplicateResourceException("Las siglas '" + course.getAcronym() + "' ya están registradas para otro curso."));
                    }
                    return super.update(id, course);
                });
    }
}
