package com.codingshuttle.linkedInProject.ConnectionsService.service;

import com.codingshuttle.linkedInProject.ConnectionsService.dto.PersonDto;
import com.codingshuttle.linkedInProject.ConnectionsService.entity.Person;
import com.codingshuttle.linkedInProject.ConnectionsService.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

@RequiredArgsConstructor
public class ConnectionsService {
    private final PersonRepository personRepository;
    private final ModelMapper modelMapper;


    public List<PersonDto> getFirstDegreeConnections(Long userId) {
        List<Person> people = personRepository.getFirstDegreeConnections(userId);

        return people.stream()
                .map(person -> modelMapper.map(person, PersonDto.class))
                .toList();
    }

    public List<PersonDto> getSecondDegreeConnections(Long userId) {
        List<Person> people = personRepository.getSecondDegreeConnections(userId);
        return people.stream()
                .map(person -> modelMapper.map(person, PersonDto.class))
                .toList();
    }

    public List<PersonDto> getThirdDegreeConnections(Long userId) {
        List<Person> people = personRepository.getThirdDegreeConnections(userId);
        return people.stream()
                .map(person -> modelMapper.map(person, PersonDto.class))
                .toList();
    }

    public List<PersonDto> getAllRequestsSent(Long userId) {
        List<Person> people=personRepository.getAllRequestsSent(userId);

        return people.stream()
                .map(person ->modelMapper.map(person, PersonDto.class))
                .toList();
    }

    public List<PersonDto> getAllRequestsReceived(Long userId) {
        List<Person> people=personRepository.getAllRequestsReceived(userId);
        return people.stream()
                .map(person ->modelMapper.map(person, PersonDto.class))
                .toList();
    }
}
