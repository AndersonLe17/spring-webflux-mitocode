package com.mitocode.academy.config;

import com.mitocode.academy.handler.CourseHandler;
import com.mitocode.academy.handler.EnrollmentHandler;
import com.mitocode.academy.handler.LoginHandler;
import com.mitocode.academy.handler.StudentHandler;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;

@Configuration
public class RouterConfig {

    @Bean
    @RouterOperations({
            @RouterOperation(path = "/login", method = RequestMethod.POST, beanClass = LoginHandler.class, beanMethod = "login")
    })
    public RouterFunction<ServerResponse> authRoutes(LoginHandler handler) {
        return RouterFunctions.route(POST("/login"), handler::login);
    }

    @Bean
    @RouterOperations({
            @RouterOperation(path = "/students", method = RequestMethod.GET, beanClass = StudentHandler.class, beanMethod = "findAll"),
            @RouterOperation(path = "/students/{id}", method = RequestMethod.GET, beanClass = StudentHandler.class, beanMethod = "findById"),
            @RouterOperation(path = "/students", method = RequestMethod.POST, beanClass = StudentHandler.class, beanMethod = "save"),
            @RouterOperation(path = "/students/{id}", method = RequestMethod.PUT, beanClass = StudentHandler.class, beanMethod = "update"),
            @RouterOperation(path = "/students/{id}", method = RequestMethod.DELETE, beanClass = StudentHandler.class, beanMethod = "delete")
    })
    public RouterFunction<ServerResponse> studentRoutes(StudentHandler handler) {
        return RouterFunctions.route(GET("/students"), handler::findAll)
                .andRoute(GET("/students/{id}"), handler::findById)
                .andRoute(POST("/students"), handler::save)
                .andRoute(PUT("/students/{id}"), handler::update)
                .andRoute(DELETE("/students/{id}"), handler::delete);
    }

    @Bean
    @RouterOperations({
            @RouterOperation(path = "/courses", method = RequestMethod.GET, beanClass = CourseHandler.class, beanMethod = "findAll"),
            @RouterOperation(path = "/courses/{id}", method = RequestMethod.GET, beanClass = CourseHandler.class, beanMethod = "findById"),
            @RouterOperation(path = "/courses", method = RequestMethod.POST, beanClass = CourseHandler.class, beanMethod = "save"),
            @RouterOperation(path = "/courses/{id}", method = RequestMethod.PUT, beanClass = CourseHandler.class, beanMethod = "update"),
            @RouterOperation(path = "/courses/{id}", method = RequestMethod.DELETE, beanClass = CourseHandler.class, beanMethod = "delete")
    })
    public RouterFunction<ServerResponse> courseRoutes(CourseHandler handler) {
        return RouterFunctions.route(GET("/courses"), handler::findAll)
                .andRoute(GET("/courses/{id}"), handler::findById)
                .andRoute(POST("/courses"), handler::save)
                .andRoute(PUT("/courses/{id}"), handler::update)
                .andRoute(DELETE("/courses/{id}"), handler::delete);
    }

    @Bean
    @RouterOperations({
            @RouterOperation(path = "/enrollments", method = RequestMethod.GET, beanClass = EnrollmentHandler.class, beanMethod = "findAll"),
            @RouterOperation(path = "/enrollments/{id}", method = RequestMethod.GET, beanClass = EnrollmentHandler.class, beanMethod = "findById"),
            @RouterOperation(path = "/enrollments", method = RequestMethod.POST, beanClass = EnrollmentHandler.class, beanMethod = "save"),
            @RouterOperation(path = "/enrollments/{id}", method = RequestMethod.PUT, beanClass = EnrollmentHandler.class, beanMethod = "update"),
            @RouterOperation(path = "/enrollments/{id}", method = RequestMethod.DELETE, beanClass = EnrollmentHandler.class, beanMethod = "delete")
    })
    public RouterFunction<ServerResponse> enrollmentRoutes(EnrollmentHandler handler) {
        return RouterFunctions.route(GET("/enrollments"), handler::findAll)
                .andRoute(GET("/enrollments/{id}"), handler::findById)
                .andRoute(POST("/enrollments"), handler::save)
                .andRoute(PUT("/enrollments/{id}"), handler::update)
                .andRoute(DELETE("/enrollments/{id}"), handler::delete);
    }
}
