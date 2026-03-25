package com.mitocode.academy.service;

import com.mitocode.academy.model.Student;
import reactor.core.publisher.Flux;

public interface IStudentService extends ICRUD<Student, String> {
    Flux<Student> findAllOrderedByAge(String direction);
}
