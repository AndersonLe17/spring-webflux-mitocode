package com.mitocode.academy.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Document(collection = "students")
public class Student {

    @Id
    @EqualsAndHashCode.Include
    private String id;

    @NotEmpty
    @Size(min = 3, max = 50)
    @Field(name = "first_name")
    private String firstName;

    @NotEmpty
    @Size(min = 3, max = 50)
    @Field(name = "last_name")
    private String lastName;

    @NotEmpty
    @Size(min = 8, max = 8)
    private String dni;

    @Min(value = 1)
    private int age;
}
