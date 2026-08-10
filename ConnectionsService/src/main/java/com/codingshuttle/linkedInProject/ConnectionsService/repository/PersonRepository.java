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

    //first degree connections
    @Query("""
            MATCH (me:User {id: $id})-[:CONNECTED_TO]-(user:User)
                              RETURN user
        """)
    List<Person> getFirstDegreeConnections(Long id);

    //second degree connections
    @Query("""
    MATCH (me:User {id: $userId})
          -[:CONNECTED_TO]-(mutual:User)
          -[:CONNECTED_TO]-(user:User)
    WHERE user <> me
      AND NOT (me)-[:CONNECTED_TO]-(user)
    RETURN DISTINCT user
    ORDER BY user.name
    """)
    List<Person> getSecondDegreeConnections(Long id);

    //Third degree connections
    @Query("""
    MATCH (me:User {id: $userId})
          -[:CONNECTED_TO]-(first:User)
          -[:CONNECTED_TO]-(second:User)
          -[:CONNECTED_TO]-(user:User)
    WHERE user <> me
      AND NOT (me)-[:CONNECTED_TO]-(user)
      AND NOT (
          (me)-[:CONNECTED_TO]-(first2:User)
          -[:CONNECTED_TO]-(user)
      )
    RETURN DISTINCT user
    ORDER BY user.name
    """)
    List<Person> getThirdDegreeConnections(Long id);

    @Query("""
    MATCH (me:User {id: $userId})-[:SENT_REQUEST]->(user:User)
    RETURN user
    """)
    List<Person> getAllRequestsSent(Long userId);

    @Query("""
    MATCH (user:User)-[:SENT_REQUEST]->(me:User {id: $userId})
    RETURN user
    """)
    List<Person> getAllRequestsReceived(Long userId);


}
