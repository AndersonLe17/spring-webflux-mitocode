package com.mitocode.academy.repo;

import com.mitocode.academy.model.User;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface IUserRepo extends ReactiveMongoRepository<User, String> {
    Mono<User> findOneByUsername(String username);
}
