package com.codingshuttle.linkedInProject.postsService.event;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@Builder
public class PostLikedEvent {
    private Long likedUserId;
    private Long postId;
    private Long ownerUserId;
    private LocalDateTime likedAt;
}
