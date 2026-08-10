package com.codingshuttle.linkedInProject.userService.service;

import com.codingshuttle.linkedInProject.userService.dto.LoginRequestDto;
import com.codingshuttle.linkedInProject.userService.dto.SignUpRequestDto;
import com.codingshuttle.linkedInProject.userService.dto.UserDto;
import com.codingshuttle.linkedInProject.userService.entity.User;
import com.codingshuttle.linkedInProject.userService.event.UserCreatedEvent;
import com.codingshuttle.linkedInProject.userService.exception.BadRequestException;
import com.codingshuttle.linkedInProject.userService.repository.UserRepository;
import com.codingshuttle.linkedInProject.userService.utils.BCrypt;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final JwtService jwtService;
    private final KafkaTemplate<Long, UserCreatedEvent> userCreatedEventKafkaTemplate;
    public UserDto signup(SignUpRequestDto signUpRequestDto) {
        if(userRepository.existsByEmail(signUpRequestDto.getEmail())){
            throw new RuntimeException("User already exists! SignUp not allowed!");
        }
        User user=new User();
        user.setName(signUpRequestDto.getName());
        user.setEmail(signUpRequestDto.getEmail());
        user.setPassword(BCrypt.hash(signUpRequestDto.getPassword()));
        user=userRepository.save(user);
        //create event
        UserCreatedEvent userCreatedEvent=UserCreatedEvent.builder()
                .userId(user.getId())
                .name(signUpRequestDto.getName())
                .build();
        //send to kafka
        userCreatedEventKafkaTemplate.send("user-created-topic",userCreatedEvent);

        return modelMapper.map(user,UserDto.class);
    }

    public String login(LoginRequestDto loginRequestDto) {
        User user=userRepository.findByEmail(loginRequestDto.getEmail()).orElseThrow(() -> new BadRequestException("User not found"));
        boolean passwordMatched=BCrypt.match(loginRequestDto.getPassword(),user.getPassword());
        if(!passwordMatched) throw new BadRequestException("Email or password Incorrect!");
        String accessToken=jwtService.generateAccessToken(user);
        return accessToken;

    }
}
