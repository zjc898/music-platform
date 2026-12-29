package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.platform.common.BusinessException;
import com.music.platform.common.PageResult;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.entity.Message;
import com.music.platform.mapper.MessageMapper;
import com.music.platform.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;

    @Override
    public void sendSystemMessage(Long receiverId, String type, String title, String content) {
        if (receiverId == null) {
            return;
        }
        Message message = new Message();
        message.setSenderId(null);
        message.setReceiverId(receiverId);
        message.setType(type);
        message.setTitle(title);
        message.setContent(content == null ? "" : content);
        message.setIsRead(0);
        messageMapper.insert(message);
    }

    @Override
    public PageResult<Message> pageMine(long page, long size, Integer isRead) {
        Long userId = requireUserId();
        Page<Message> pageParam = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, userId)
                .eq(isRead != null, Message::getIsRead, isRead)
                .orderByDesc(Message::getId);
        Page<Message> result = messageMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result);
    }

    @Override
    public long unreadCount() {
        Long userId = requireUserId();
        Long count = messageMapper.selectCount(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0));
        return count == null ? 0L : count;
    }

    @Override
    public void markRead(Long messageId) {
        Long userId = requireUserId();
        Message message = messageMapper.selectById(messageId);
        if (message == null || !Objects.equals(message.getReceiverId(), userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }
        if (Integer.valueOf(1).equals(message.getIsRead())) {
            return;
        }
        message.setIsRead(1);
        messageMapper.updateById(message);
    }

    @Override
    public void markAllRead() {
        Long userId = requireUserId();
        messageMapper.update(null, new LambdaUpdateWrapper<Message>()
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1));
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
