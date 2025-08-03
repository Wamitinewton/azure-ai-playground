package com.newton.azureaiplayground.person;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Person entity class for Spring AI chat responses.
 * Used to deserialize JSON responses from the AI model into Java objects.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Person {

    // Getters and Setters
    @JsonProperty("id")
    private Long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("age")
    private Integer age;

    @JsonProperty("country")
    private String country;

    @JsonProperty("email")
    private String email;


}