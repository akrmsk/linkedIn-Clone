package com.codingshuttle.linkedInProject.NotificationService.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ConnectionAcceptedEvent {
    private Long senderId;
    private Long receiverId;
}
