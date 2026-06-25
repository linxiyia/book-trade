package com.campus.booktrade.controller;

import com.campus.booktrade.common.CurrentUser;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.common.BizException;
import com.campus.booktrade.service.ChatService;
import com.campus.booktrade.vo.ChatConversationVO;
import com.campus.booktrade.vo.ChatMessageVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Value("${upload.path}")
    private String uploadPath;

    private File chatUploadDir;

    @PostConstruct
    public void init() {
        chatUploadDir = new File(uploadPath, "chat").getAbsoluteFile();
        if (!chatUploadDir.exists()) {
            chatUploadDir.mkdirs();
        }
    }

    @GetMapping("/conversations")
    public Result<List<ChatConversationVO>> listConversations(@CurrentUser Long userId) {
        return Result.ok(chatService.listConversations(userId));
    }

    @PostMapping("/conversations")
    public Result<ChatConversationVO> startConversation(@CurrentUser Long userId,
                                                         @RequestBody Map<String, Long> body) {
        Long targetUserId = body.get("targetUserId");
        Long bookId = body.get("bookId");
        return Result.ok(chatService.startConversation(userId, targetUserId, bookId));
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public Result<PageResult<ChatMessageVO>> getMessages(@CurrentUser Long userId,
                                                          @PathVariable Long conversationId,
                                                          @RequestParam(defaultValue = "1") Integer page,
                                                          @RequestParam(defaultValue = "50") Integer size) {
        return Result.ok(chatService.getMessages(userId, conversationId, page, size));
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public Result<ChatMessageVO> sendMessage(@CurrentUser Long userId,
                                              @PathVariable Long conversationId,
                                              @RequestBody Map<String, String> body) {
        String content = body.get("content");
        return Result.ok(chatService.sendMessage(userId, conversationId, content));
    }

    @PostMapping("/conversations/{conversationId}/messages/image")
    public Result<ChatMessageVO> sendImageMessage(@CurrentUser Long userId,
                                                   @PathVariable Long conversationId,
                                                   @RequestParam("file") MultipartFile file) {
        try {
            String originalName = file.getOriginalFilename();
            String ext = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
            String filename = UUID.randomUUID().toString() + ext;
            if (!chatUploadDir.exists()) chatUploadDir.mkdirs();
            file.transferTo(new File(chatUploadDir, filename));
            String imageUrl = "/uploads/chat/" + filename;
            return Result.ok(chatService.sendMessage(userId, conversationId, imageUrl));
        } catch (Exception e) {
            throw new BizException("图片上传失败");
        }
    }

    @GetMapping("/unread-count")
    public Result<Integer> unreadCount(@CurrentUser Long userId) {
        return Result.ok(chatService.unreadChatCount(userId));
    }
}
