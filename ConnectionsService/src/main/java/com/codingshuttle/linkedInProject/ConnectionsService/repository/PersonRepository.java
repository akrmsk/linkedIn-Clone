package com.codingshuttle.linkedInProject.ConnectionsService.repository;

import com.codingshuttle.linkedInProject.ConnectionsService.entity.Person;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonRepository extends Neo4jRepository<Person, Long> {


    // =========================
    // FIRST DEGREE
    // =========================

    @Query("""
        MATCH (me:User {id: $userId})
              -[:CONNECTED_TO]-(user:User)
        RETURN DISTINCT user
        ORDER BY user.name
        """)
    List<Person> getFirstDegreeConnections(Long userId);


    // =========================
    // SECOND DEGREE
    // =========================

    @Query("""
        MATCH (me:User {id: $userId})
              -[:CONNECTED_TO]-(mutual:User)
              -[:CONNECTED_TO]-(user:User)

        WHERE user <> me
          AND NOT (me)-[:CONNECTED_TO]-(user)

        RETURN DISTINCT user
        ORDER BY user.name
        """)
    List<Person> getSecondDegreeConnections(Long userId);


    // =========================
    // THIRD DEGREE
    // =========================

    @Query("""
        MATCH (me:User {id: $userId})
              -[:CONNECTED_TO]-(first:User)
              -[:CONNECTED_TO]-(second:User)
              -[:CONNECTED_TO]-(user:User)

        WHERE user <> me
          AND NOT (me)-[:CONNECTED_TO]-(user)
          AND NOT (me)-[:CONNECTED_TO]-(first)
        RETURN DISTINCT user
        ORDER BY user.name
        """)
    List<Person> getThirdDegreeConnections(Long userId);


    // =========================
    // REQUESTS SENT
    // =========================

    @Query("""
        MATCH (me:User {id: $userId})
              -[:SENT_REQUEST]->(user:User)

        RETURN DISTINCT user
        ORDER BY user.name
        """)
    List<Person> getAllRequestsSent(Long userId);


    // =========================
    // REQUESTS RECEIVED
    // =========================

    @Query("""
        MATCH (user:User)-[:SENT_REQUEST]->
              (me:User {id: $userId})

        RETURN DISTINCT user
        ORDER BY user.name
        """)
    List<Person> getAllRequestsReceived(Long userId);


    // =========================
    // CHECK REQUEST
    // =========================

    @Query("""
        MATCH (sender:User {id: $senderId})
              -[:SENT_REQUEST]->
              (receiver:User {id: $receiverId})

        RETURN count(*) > 0
        """)
    boolean connectionRequestExists(
            Long senderId,
            Long receiverId
    );


    // =========================
    // CHECK CONNECTION
    // =========================

    @Query("""
        MATCH (a:User {id: $userId1})
              -[:CONNECTED_TO]-
              (b:User {id: $userId2})

        RETURN count(*) > 0
        """)
    boolean alreadyConnected(
            Long userId1,
            Long userId2
    );


    // =========================
    // SEND REQUEST
    // =========================

    @Query("""
        MATCH (sender:User {id: $senderId})
        MATCH (receiver:User {id: $receiverId})

        CREATE (sender)-[:SENT_REQUEST]->(receiver)
        """)
    void addConnectionRequest(
            Long senderId,
            Long receiverId
    );


    // =========================
    // ACCEPT REQUEST
    // =========================

    @Query("""
        MATCH (sender:User {id: $senderId})
              -[r:SENT_REQUEST]->
              (receiver:User {id: $receiverId})

        DELETE r

        CREATE (sender)-[:CONNECTED_TO]->(receiver)
        CREATE (receiver)-[:CONNECTED_TO]->(sender)
        """)
    void acceptConnectionRequest(
            Long senderId,
            Long receiverId
    );


    // =========================
    // REJECT REQUEST
    // =========================

    @Query("""
        MATCH (sender:User {id: $senderId})
              -[r:SENT_REQUEST]->
              (receiver:User {id: $receiverId})

        DELETE r
        """)
    void rejectConnectionRequest(
            Long senderId,
            Long receiverId
    );
}