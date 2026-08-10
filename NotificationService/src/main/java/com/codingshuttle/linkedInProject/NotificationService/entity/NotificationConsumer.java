package com.codingshuttle.linkedInProject.NotificationService.entity;

import com.codingshuttle.linkedInProject.NotificationService.client.ConnectionServiceClient;
import com.codingshuttle.linkedInProject.NotificationService.dto.PersonDto;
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


}
