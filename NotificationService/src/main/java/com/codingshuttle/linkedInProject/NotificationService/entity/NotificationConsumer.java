package com.codingshuttle.linkedInProject.NotificationService.entity;

import com.codingshuttle.linkedInProject.NotificationService.client.ConnectionServiceClient;
import com.codingshuttle.linkedInProject.NotificationService.dto.PersonDto;
import com.codingshuttle.linkedInProject.NotificationService.event.ConnectionAcceptedEvent;
import com.codingshuttle.linkedInProject.NotificationService.event.ConnectionRequestedEvent;
import com.codingshuttle.linkedInProject.NotificationService.event.PostCreatedEvent;
import com.codingshuttle.linkedInProject.NotificationService.event.PostLikedEvent;
import com.codingshuttle.linkedInProject.NotificationService.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationConsumer {

    private final ConnectionServiceClient connectionServiceClient;
    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = "post-created-topic")
    public void postCreatedTopicConsume(PostCreatedEvent postCreatedEvent){
        List<PersonDto> firstDegreeConnections=connectionServiceClient
                .getFirstDegreeConnections(postCreatedEvent.getOwnerUserId());

        for(PersonDto person: firstDegreeConnections ){
            Long recipientId=person.getUserId();
            Notification notification=Notification
                    .builder()
                    .userId(recipientId)
                    .message("user id:"+postCreatedEvent.getOwnerUserId()+" has created a new post!")
                    .build();

            log.info(
                    "Creating notification for user {} because user {} created post {}",
                    recipientId,
                    postCreatedEvent.getOwnerUserId(),
                    postCreatedEvent.getPostId()
            );
            notificationRepository.save(notification);
        }
    }

    @KafkaListener(topics = "post-liked-topic")
    public void postLikedTopicConsume(PostLikedEvent postLikedEvent){
        Long recipientId= postLikedEvent.getOwnerUserId();
        Notification notification=Notification.builder()
                .userId(recipientId)
                .message("user id:"+postLikedEvent.getLikedUserId()+" has liked your post")
                .build();
        log.info(
                "Creating like notification for user {} from user {} on post {}",
                recipientId,
                postLikedEvent.getLikedUserId(),
                postLikedEvent.getPostId()
        );
        notificationRepository.save(notification);
    }

    @KafkaListener(topics = "connection-requested-topic")
    public void connectionRequestedTopicConsume(ConnectionRequestedEvent connectionRequestedEvent){
        Long receiverId= connectionRequestedEvent.getReceiverId();
        Long senderId= connectionRequestedEvent.getSenderId();
        Notification notification=Notification.builder()
                .userId(receiverId)
                .message("User " + senderId + " sent you a connection request")
                .build();
        notificationRepository.save(notification);
    }

    @KafkaListener(topics = "connection-accepted-topic")
    public void connectionAcceptedTopicConsume(ConnectionAcceptedEvent connectionAcceptedEvent){
        Long receiverId= connectionAcceptedEvent.getReceiverId();
        Long senderId= connectionAcceptedEvent.getSenderId();
        Notification notification=Notification.builder()
                .userId(senderId)
                .message("User " + receiverId + " accepted your connection request")
                .build();
        notificationRepository.save(notification);
    }


}
