package com.codingshuttle.linkedInProject.ConnectionsService.service;

import com.codingshuttle.linkedInProject.ConnectionsService.auth.AuthContextHolder;
import com.codingshuttle.linkedInProject.ConnectionsService.dto.PersonDto;
import com.codingshuttle.linkedInProject.ConnectionsService.entity.Person;
import com.codingshuttle.linkedInProject.ConnectionsService.event.ConnectionAcceptedEvent;
import com.codingshuttle.linkedInProject.ConnectionsService.event.ConnectionRequestedEvent;
import com.codingshuttle.linkedInProject.ConnectionsService.exception.BadRequestException;
import com.codingshuttle.linkedInProject.ConnectionsService.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.serialization.LongSerializer;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConnectionsService {

    private final PersonRepository personRepository;
    private final ModelMapper modelMapper;

    private final KafkaTemplate<Long, ConnectionAcceptedEvent>
            connectionAcceptedEventKafkaTemplate;

    private final KafkaTemplate<Long, ConnectionRequestedEvent>
            connectionRequestedEventKafkaTemplate;


    // =========================
    // GET CONNECTIONS
    // =========================

    public List<PersonDto> getFirstDegreeConnections(Long userId) {

        List<Person> people =
                personRepository.getFirstDegreeConnections(userId);

        return people.stream()
                .map(this::convertToDto)
                .toList();
    }


    public List<PersonDto> getSecondDegreeConnections(Long userId) {

        List<Person> people =
                personRepository.getSecondDegreeConnections(userId);

        return people.stream()
                .map(this::convertToDto)
                .toList();
    }


    public List<PersonDto> getThirdDegreeConnections(Long userId) {

        List<Person> people =
                personRepository.getThirdDegreeConnections(userId);

        return people.stream()
                .map(this::convertToDto)
                .toList();
    }


    public List<PersonDto> getAllRequestsSent(Long userId) {

        List<Person> people =
                personRepository.getAllRequestsSent(userId);

        return people.stream()
                .map(this::convertToDto)
                .toList();
    }


    public List<PersonDto> getAllRequestsReceived(Long userId) {

        List<Person> people =
                personRepository.getAllRequestsReceived(userId);

        return people.stream()
                .map(this::convertToDto)
                .toList();
    }


    // =========================
    // SEND REQUEST
    // =========================

    public void sendConnectionRequest(Long receiverId) {

        Long senderId = AuthContextHolder.getCurrentUserId();

        if (senderId.equals(receiverId)) {
            throw new BadRequestException(
                    "You cannot send a connection request to yourself"
            );
        }

        if (personRepository.alreadyConnected(senderId, receiverId)) {
            throw new BadRequestException(
                    "Users are already connected"
            );
        }

        // Sender already sent request
        if (personRepository.connectionRequestExists(
                senderId,
                receiverId
        )) {
            throw new BadRequestException(
                    "Connection request already sent"
            );
        }

        // Receiver already sent request
        if (personRepository.connectionRequestExists(
                receiverId,
                senderId
        )) {
            throw new BadRequestException(
                    "This user has already sent you a connection request"
            );
        }

        personRepository.addConnectionRequest(
                senderId,
                receiverId
        );

        ConnectionRequestedEvent event =
                ConnectionRequestedEvent.builder()
                        .senderId(senderId)
                        .receiverId(receiverId)
                        .build();

        connectionRequestedEventKafkaTemplate.send(
                "connection-requested-topic",
                event
        );
    }


    // =========================
    // ACCEPT REQUEST
    // =========================

    public void acceptConnectionRequest(Long senderId) {

        Long receiverId = AuthContextHolder.getCurrentUserId();

        if (senderId.equals(receiverId)) {
            throw new BadRequestException(
                    "You cannot accept your own connection request"
            );
        }

        if (personRepository.alreadyConnected(
                senderId,
                receiverId
        )) {
            throw new BadRequestException(
                    "Users are already connected"
            );
        }

        if (!personRepository.connectionRequestExists(
                senderId,
                receiverId
        )) {
            throw new BadRequestException(
                    "Connection request does not exist"
            );
        }

        personRepository.acceptConnectionRequest(
                senderId,
                receiverId
        );

        ConnectionAcceptedEvent event =
                ConnectionAcceptedEvent.builder()
                        .senderId(senderId)
                        .receiverId(receiverId)
                        .build();

        connectionAcceptedEventKafkaTemplate.send(
                "connection-accepted-topic",
                event
        );
    }


    // =========================
    // REJECT REQUEST
    // =========================

    public void rejectConnectionRequest(Long senderId) {

        Long receiverId = AuthContextHolder.getCurrentUserId();

        if (senderId.equals(receiverId)) {
            throw new BadRequestException(
                    "You cannot reject your own connection request"
            );
        }

        if (personRepository.alreadyConnected(
                senderId,
                receiverId
        )) {
            throw new BadRequestException(
                    "Users are already connected"
            );
        }

        if (!personRepository.connectionRequestExists(
                senderId,
                receiverId
        )) {
            throw new BadRequestException(
                    "Connection request does not exist"
            );
        }

        personRepository.rejectConnectionRequest(
                senderId,
                receiverId
        );
    }


    // =========================
    // DTO MAPPING
    // =========================

    private PersonDto convertToDto(Person person) {

        PersonDto dto = new PersonDto();

        dto.setUserId(person.getId());
        dto.setName(person.getName());

        return dto;
    }
}