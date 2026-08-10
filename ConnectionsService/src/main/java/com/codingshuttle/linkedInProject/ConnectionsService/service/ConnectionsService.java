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
}
