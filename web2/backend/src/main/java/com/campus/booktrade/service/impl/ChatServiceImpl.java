package com.campus.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.booktrade.common.BizException;
import com.campus.booktrade.entity.*;
import com.campus.booktrade.mapper.*;
import com.campus.booktrade.service.ChatService;
import com.campus.booktrade.vo.ChatConversationVO;
import com.campus.booktrade.vo.ChatMessageVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private ConversationMapper conversationMapper;

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BookMapper bookMapper;

    @Override
    @Transactional
    public ChatConversationVO startConversation(Long userId, Long targetUserId, Long bookId) {
        if (userId.equals(targetUserId)) {
            throw new BizException("不能和自己聊天");
        }
        // Check if conversation already exists between these two users for this book
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
            .and(w1 -> w1.eq(Conversation::getUser1Id, userId).eq(Conversation::getUser2Id, targetUserId))
            .or(w2 -> w2.eq(Conversation::getUser1Id, targetUserId).eq(Conversation::getUser2Id, userId))
        );
        if (bookId != null) {
            wrapper.eq(Conversation::getBookId, bookId);
        }
        Conversation conv = conversationMapper.selectOne(wrapper);
        if (conv == null) {
            conv = new Conversation();
            conv.setUser1Id(userId);
            conv.setUser2Id(targetUserId);
            conv.setBookId(bookId);
            conv.setLastMessage("");
            conv.setLastTime(LocalDateTime.now());
            conversationMapper.insert(conv);
        }
        return buildConversationVO(conv, userId);
    }

    @Override
    public List<ChatConversationVO> listConversations(Long userId) {
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Conversation::getUser1Id, userId).or().eq(Conversation::getUser2Id, userId))
               .orderByDesc(Conversation::getLastTime);
        List<Conversation> convs = conversationMapper.selectList(wrapper);
        return convs.stream().map(conv -> buildConversationVO(conv, userId)).collect(Collectors.toList());
    }

    @Override
    public PageResult<ChatMessageVO> getMessages(Long userId, Long conversationId, Integer pageNum, Integer size) {
        Conversation conv = conversationMapper.selectById(conversationId);
        if (conv == null || (!conv.getUser1Id().equals(userId) && !conv.getUser2Id().equals(userId))) {
            throw new BizException("会话不存在");
        }

        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getConversationId, conversationId)
               .orderByAsc(ChatMessage::getCreateTime);

        Page<ChatMessage> page = new Page<>(pageNum, size);
        chatMessageMapper.selectPage(page, wrapper);

        List<ChatMessageVO> records = page.getRecords().stream().map(msg -> {
            User sender = userMapper.selectById(msg.getSenderId());
            return ChatMessageVO.builder()
                    .id(msg.getId())
                    .conversationId(msg.getConversationId())
                    .senderId(msg.getSenderId())
                    .senderName(sender != null ? sender.getNickname() : "")
                    .senderAvatar(sender != null ? sender.getAvatar() : null)
                    .content(msg.getContent())
                    .isRead(msg.getIsRead())
                    .createTime(msg.getCreateTime())
                    .build();
        }).collect(Collectors.toList());

        // Mark messages as read
        markRead(userId, conversationId);

        return PageResult.of(page, records);
    }

    @Override
    @Transactional
    public ChatMessageVO sendMessage(Long userId, Long conversationId, String content) {
        Conversation conv = conversationMapper.selectById(conversationId);
        if (conv == null || (!conv.getUser1Id().equals(userId) && !conv.getUser2Id().equals(userId))) {
            throw new BizException("会话不存在");
        }

        Long receiverId = conv.getUser1Id().equals(userId) ? conv.getUser2Id() : conv.getUser1Id();

        ChatMessage msg = new ChatMessage();
        msg.setConversationId(conversationId);
        msg.setSenderId(userId);
        msg.setReceiverId(receiverId);
        msg.setContent(content);
        msg.setIsRead(0);
        chatMessageMapper.insert(msg);

        // Update conversation last message
        conv.setLastMessage(content.length() > 100 ? content.substring(0, 100) + "..." : content);
        conv.setLastTime(LocalDateTime.now());
        conversationMapper.updateById(conv);

        User sender = userMapper.selectById(userId);
        return ChatMessageVO.builder()
                .id(msg.getId())
                .conversationId(msg.getConversationId())
                .senderId(msg.getSenderId())
                .senderName(sender != null ? sender.getNickname() : "")
                .senderAvatar(sender != null ? sender.getAvatar() : null)
                .content(msg.getContent())
                .isRead(msg.getIsRead())
                .createTime(msg.getCreateTime())
                .build();
    }

    @Override
    public void markRead(Long userId, Long conversationId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getConversationId, conversationId)
               .eq(ChatMessage::getReceiverId, userId)
               .eq(ChatMessage::getIsRead, 0);
        ChatMessage update = new ChatMessage();
        update.setIsRead(1);
        chatMessageMapper.update(update, wrapper);
    }

    @Override
    public int unreadChatCount(Long userId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getReceiverId, userId)
               .eq(ChatMessage::getIsRead, 0);
        Long count = chatMessageMapper.selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }

    private ChatConversationVO buildConversationVO(Conversation conv, Long currentUserId) {
        Long targetUserId = conv.getUser1Id().equals(currentUserId) ? conv.getUser2Id() : conv.getUser1Id();
        User targetUser = userMapper.selectById(targetUserId);

        String bookTitle = "";
        if (conv.getBookId() != null) {
            Book book = bookMapper.selectById(conv.getBookId());
            if (book != null) {
                bookTitle = book.getTitle();
            }
        }

        // Count unread messages
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getConversationId, conv.getId())
               .eq(ChatMessage::getReceiverId, currentUserId)
               .eq(ChatMessage::getIsRead, 0);
        Long unreadLong = chatMessageMapper.selectCount(wrapper);
        int unread = unreadLong != null ? unreadLong.intValue() : 0;

        return ChatConversationVO.builder()
                .conversationId(conv.getId())
                .targetUserId(targetUserId)
                .targetUserName(targetUser != null ? targetUser.getNickname() : "")
                .targetUserAvatar(targetUser != null ? targetUser.getAvatar() : null)
                .bookId(conv.getBookId())
                .bookTitle(bookTitle)
                .lastMessage(conv.getLastMessage())
                .lastTime(conv.getLastTime())
                .unreadCount(unread)
                .build();
    }
}
