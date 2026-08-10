package com.codingshuttle.linkedInProject.NotificationService.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostLikedEvent {
    private Long likedUserId;
    private Long postId;
    private Long ownerUserId;
    private LocalDateTime likedAt;
}
