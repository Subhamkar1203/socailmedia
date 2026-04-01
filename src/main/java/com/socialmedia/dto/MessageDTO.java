package com.socialmedia.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MessageDTO {

    private Integer messageId;

    private Integer senderId;
    private String senderUsername;

    private Integer receiverId;
    private String receiverUsername;

    private String content;

    private LocalDateTime createdAt;

    private boolean isMine;

    public LocalDateTime getTimestamp() {
        return createdAt;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.createdAt = timestamp;
    }
}
