package com.codingshuttle.linkedInProject.ConnectionsService.entity;


import lombok.Data;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Data
@Node("User")
public class Person {

    @Id
    private Long id;

    private String name;

    private String email;

    private String headline;

    private String location;
}
