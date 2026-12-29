package com.music.platform.service;

import com.music.platform.common.PageResult;
import com.music.platform.entity.Message;

public interface MessageService {

    /** 发送系统消息（sender_id 为 NULL） */
    void sendSystemMessage(Long receiverId, String type, String title, String content);

    PageResult<Message> pageMine(long page, long size, Integer isRead);

    long unreadCount();

    void markRead(Long messageId);

    void markAllRead();
}
