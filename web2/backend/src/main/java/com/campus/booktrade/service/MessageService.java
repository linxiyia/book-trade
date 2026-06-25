package com.campus.booktrade.service;

import com.campus.booktrade.vo.MessageVO;
import com.campus.booktrade.vo.PageResult;

public interface MessageService {
    void send(Long userId, String title, String content, Integer type, Long relatedId);
    PageResult<MessageVO> list(Long userId, Integer type, Integer isRead, Integer page, Integer size);
    int unreadCount(Long userId);
    void markRead(Long userId, Long messageId);
    void markAllRead(Long userId);
}
