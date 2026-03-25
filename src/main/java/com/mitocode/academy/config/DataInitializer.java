package com.mitocode.academy.config;

import com.mitocode.academy.model.Course;
import com.mitocode.academy.model.Role;
import com.mitocode.academy.model.Student;
import com.mitocode.academy.model.User;
import com.mitocode.academy.repo.ICourseRepo;
import com.mitocode.academy.repo.IStudentRepo;
import com.mitocode.academy.repo.IUserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import reactor.core.publisher.Mono;

import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final IStudentRepo studentRepo;
    private final ICourseRepo courseRepo;
    private final IUserRepo userRepo;
    private final BCryptPasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            userRepo.count().flatMap(count -> {
                if (count == 0) {
                    Role adminRole = new Role(null, "ADMIN");
                    Role userRole = new Role(null, "USER");

                    User admin = new User(null, "admin", passwordEncoder.encode("admin"), true, Arrays.asList(adminRole));
                    User user = new User(null, "user", passwordEncoder.encode("user"), true, Arrays.asList(userRole));

                    return userRepo.saveAll(Arrays.asList(admin, user)).then();
                }
                return Mono.empty();
            }).subscribe(null, err -> System.err.println("Error initializing users: " + err.getMessage()));

            studentRepo.count().flatMap(count -> {
                if (count == 0) {
                    Student s1 = new Student(null, "Anderson", "Orellana", "12345678", 25);
                    Student s2 = new Student(null, "Juan", "Garcia", "87654321", 30);
                    Student s3 = new Student(null, "Pedro", "Suarez", "11223344", 33);
                    Student s4 = new Student(null, "Carmen", "Quiroz", "44332211", 35);
                    Student s5 = new Student(null, "Deysi", "Navarro", "22446688", 20);

                    return studentRepo.saveAll(Arrays.asList(s1, s2, s3, s4, s5)).then();
                }
                return Mono.empty();
            }).subscribe(null, err -> System.err.println("Error initializing students: " + err.getMessage()));

            courseRepo.count().flatMap(count -> {
                if (count == 0) {
                    Course c1 = new Course(null, "Microservicios con Spring Cloud", "MCSVSC", true);
                    Course c2 = new Course(null, "Spring Webflux", "SWFX", true);
                    Course c3 = new Course(null, "Spring AI Developer", "SAID", true);

                    return courseRepo.saveAll(Arrays.asList(c1, c2, c3)).then();
                }
                return Mono.empty();
            }).subscribe(null, err -> System.err.println("Error initializing courses: " + err.getMessage()));
        };
    }
}
