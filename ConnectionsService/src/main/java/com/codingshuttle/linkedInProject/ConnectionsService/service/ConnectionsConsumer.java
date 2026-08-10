package com.codingshuttle.linkedInProject.ConnectionsService.service;


import com.codingshuttle.linkedInProject.ConnectionsService.entity.Person;
import com.codingshuttle.linkedInProject.ConnectionsService.event.UserCreatedEvent;
import com.codingshuttle.linkedInProject.ConnectionsService.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConnectionsConsumer {
    private final PersonRepository personRepository;

    @KafkaListener(topics = "user-created-topic")
    public void handleUserCreatedTopic(UserCreatedEvent userCreatedEvent){
        System.out.println("🔥 USER CREATED EVENT RECEIVED: " + userCreatedEvent);
        Person newUser=new Person();
        newUser.setId(userCreatedEvent.getUserId());
        newUser.setName(userCreatedEvent.getName());
        personRepository.save(newUser);
    }
}
