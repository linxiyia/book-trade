package com.campus.booktrade.controller;

import com.campus.booktrade.common.CurrentUser;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.service.MessageService;
import com.campus.booktrade.vo.MessageVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @GetMapping
    public Result<PageResult<MessageVO>> list(@CurrentUser Long userId,
                                                @RequestParam(required = false) Integer type,
                                                @RequestParam(required = false) Integer isRead,
                                                @RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "20") Integer size) {
        return Result.ok(messageService.list(userId, type, isRead, page, size));
    }

    @GetMapping("/unread-count")
    public Result<Integer> unreadCount(@CurrentUser Long userId) {
        return Result.ok(messageService.unreadCount(userId));
    }

    @PutMapping("/{id}/read")
    public Result<?> markRead(@CurrentUser Long userId, @PathVariable Long id) {
        messageService.markRead(userId, id);
        return Result.ok();
    }

    @PutMapping("/read-all")
    public Result<?> markAllRead(@CurrentUser Long userId) {
        messageService.markAllRead(userId);
        return Result.ok();
    }
}
