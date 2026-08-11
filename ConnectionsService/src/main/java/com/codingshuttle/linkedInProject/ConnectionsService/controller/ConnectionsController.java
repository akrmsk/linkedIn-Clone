package com.codingshuttle.linkedInProject.ConnectionsService.controller;

import com.codingshuttle.linkedInProject.ConnectionsService.dto.PersonDto;
import com.codingshuttle.linkedInProject.ConnectionsService.service.ConnectionsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/core")
public class ConnectionsController {
    private final ConnectionsService connectionsService;

    @GetMapping("/{userId}/first-degree")
    public ResponseEntity<List<PersonDto>> getFirstDegreeConnections(@PathVariable Long userId){
        return new ResponseEntity<>(connectionsService.getFirstDegreeConnections(userId), HttpStatus.OK);
    }

    @GetMapping("/{userId}/second-degree")
    public ResponseEntity<List<PersonDto>> getSecondDegreeConnections(@PathVariable Long userId){
        return new ResponseEntity<>(connectionsService.getSecondDegreeConnections(userId), HttpStatus.OK);
    }

    @GetMapping("/{userId}/third-degree")
    public ResponseEntity<List<PersonDto>> getThirdDegreeConnections(@PathVariable Long userId){
        return new ResponseEntity<>(connectionsService.getThirdDegreeConnections(userId), HttpStatus.OK);
    }

    @GetMapping("/{userId}/request-sent")
    public ResponseEntity<List<PersonDto>> getAllRequestsSent(@PathVariable Long userId){
        return new ResponseEntity<>(connectionsService.getAllRequestsSent(userId),HttpStatus.OK);
    }

    @GetMapping("/{userId}/request-received")
    public ResponseEntity<List<PersonDto>> getAllRequestsReceived(@PathVariable Long userId){
        return new ResponseEntity<>(connectionsService.getAllRequestsReceived(userId),HttpStatus.OK);
    }

    @PostMapping(path = "/request/{userId}")
    public ResponseEntity<Void> sendConnectionRequest(@PathVariable Long userId){
        connectionsService.sendConnectionRequest(userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/request/{senderId}/accept")
    public ResponseEntity<Void> acceptConnectionRequest(@PathVariable Long senderId) {
        connectionsService.acceptConnectionRequest(senderId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/request/{senderId}/reject")
    public ResponseEntity<Void> rejectConnectionRequest(@PathVariable Long senderId) {
        connectionsService.rejectConnectionRequest(senderId);
        return ResponseEntity.ok().build();
    }






}
