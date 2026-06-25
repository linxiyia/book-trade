package com.campus.booktrade.vo;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ChatConversationVO {
    private Long conversationId;
    private Long targetUserId;
    private String targetUserName;
    private String targetUserAvatar;
    private Long bookId;
    private String bookTitle;
    private String lastMessage;
    private LocalDateTime lastTime;
    private int unreadCount;
}
