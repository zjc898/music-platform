package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.ResultCode;
import com.music.platform.dto.TagDTO;
import com.music.platform.entity.Tag;
import com.music.platform.mapper.TagMapper;
import com.music.platform.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    private final TagMapper tagMapper;

    @Override
    public List<Tag> listAll() {
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>().orderByAsc(Tag::getId));
    }

    @Override
    public Tag create(TagDTO tagDTO) {
        String name = tagDTO.getName().trim();
        ensureNameUnique(name, null);
        Tag tag = new Tag();
        tag.setName(name);
        try {
            tagMapper.insert(tag);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "标签名称已存在");
        }
        Tag saved = tagMapper.selectById(tag.getId());
        return saved == null ? tag : saved;
    }

    @Override
    public Tag update(Long id, TagDTO tagDTO) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "标签不存在");
        }
        String name = tagDTO.getName().trim();
        ensureNameUnique(name, id);
        tag.setName(name);
        try {
            tagMapper.updateById(tag);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "标签名称已存在");
        }
        Tag saved = tagMapper.selectById(id);
        return saved == null ? tag : saved;
    }

    @Override
    public void delete(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "标签不存在");
        }
        // song_tag 外键 ON DELETE CASCADE 会自动移除歌曲与标签的关联
        tagMapper.deleteById(id);
    }

    private void ensureNameUnique(String name, Long excludeId) {
        Long count = tagMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, name)
                .ne(excludeId != null, Tag::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "标签名称已存在");
        }
    }
}
