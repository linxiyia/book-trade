package com.campus.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.booktrade.common.BizException;
import com.campus.booktrade.entity.Message;
import com.campus.booktrade.mapper.MessageMapper;
import com.campus.booktrade.service.MessageService;
import com.campus.booktrade.vo.MessageVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public void send(Long userId, String title, String content, Integer type, Long relatedId) {
        Message msg = new Message();
        msg.setUserId(userId);
        msg.setTitle(title);
        msg.setContent(content);
        msg.setType(type != null ? type : 0);
        msg.setRelatedId(relatedId);
        msg.setIsRead(0);
        messageMapper.insert(msg);
    }

    @Override
    public PageResult<MessageVO> list(Long userId, Integer type, Integer isRead, Integer pageNum, Integer size) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getUserId, userId);
        if (type != null) {
            wrapper.eq(Message::getType, type);
        }
        if (isRead != null) {
            wrapper.eq(Message::getIsRead, isRead);
        }
        wrapper.orderByDesc(Message::getCreateTime);

        Page<Message> page = new Page<>(pageNum, size);
        messageMapper.selectPage(page, wrapper);

        List<MessageVO> records = page.getRecords().stream().map(msg ->
                MessageVO.builder()
                        .id(msg.getId())
                        .title(msg.getTitle())
                        .content(msg.getContent())
                        .type(msg.getType())
                        .relatedId(msg.getRelatedId())
                        .isRead(msg.getIsRead())
                        .createTime(msg.getCreateTime())
                        .build()
        ).collect(Collectors.toList());

        return PageResult.of(page, records);
    }

    @Override
    public int unreadCount(Long userId) {
        Long count = messageMapper.selectCount(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getUserId, userId)
                        .eq(Message::getIsRead, 0));
        return count != null ? count.intValue() : 0;
    }

    @Override
    public void markRead(Long userId, Long messageId) {
        Message msg = messageMapper.selectById(messageId);
        if (msg == null) {
            throw new BizException("消息不存在");
        }
        if (!msg.getUserId().equals(userId)) {
            throw new BizException("无权操作该消息");
        }
        if (msg.getIsRead() == 1) {
            return; // already read, no error needed
        }
        msg.setIsRead(1);
        messageMapper.updateById(msg);
    }

    @Override
    public void markAllRead(Long userId) {
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getUserId, userId)
               .eq(Message::getIsRead, 0)
               .set(Message::getIsRead, 1);
        messageMapper.update(null, wrapper);
    }
}
