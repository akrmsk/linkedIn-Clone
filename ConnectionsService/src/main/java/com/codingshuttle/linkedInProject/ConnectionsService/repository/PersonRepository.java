package com.codingshuttle.linkedInProject.ConnectionsService.repository;

import com.codingshuttle.linkedInProject.ConnectionsService.entity.Person;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends Neo4jRepository<Person, Long> {

    Optional<Person> findById(Long id);

    @Query("""
            MATCH (me:User {id: $id})-[:CONNECTED_TO]-(user:User)
                              RETURN user
        """)
    List<Person> getFirstDegreeConnections(Long id);


}
