package com.campus.booktrade.service;

import com.campus.booktrade.vo.ChatConversationVO;
import com.campus.booktrade.vo.ChatMessageVO;
import com.campus.booktrade.vo.PageResult;
import java.util.List;

public interface ChatService {
    /** Start or find existing conversation between two users about a book */
    ChatConversationVO startConversation(Long userId, Long targetUserId, Long bookId);

    /** List all conversations for current user */
    List<ChatConversationVO> listConversations(Long userId);

    /** Get messages in a conversation (paginated) */
    PageResult<ChatMessageVO> getMessages(Long userId, Long conversationId, Integer page, Integer size);

    /** Send a message in a conversation */
    ChatMessageVO sendMessage(Long userId, Long conversationId, String content);

    /** Mark messages as read in a conversation */
    void markRead(Long userId, Long conversationId);

    /** Get unread message count across all conversations */
    int unreadChatCount(Long userId);
}
