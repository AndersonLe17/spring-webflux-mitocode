package com.mitocode.academy.service.impl;

import com.mitocode.academy.model.User;
import com.mitocode.academy.repo.IUserRepo;
import com.mitocode.academy.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends CRUDImpl<User, String> implements IUserService {

    private final IUserRepo repo;

    @Override
    protected ReactiveMongoRepository<User, String> getRepo() {
        return repo;
    }

    @Override
    public Mono<User> findOneByUsername(String username) {
        return repo.findOneByUsername(username);
    }
}
