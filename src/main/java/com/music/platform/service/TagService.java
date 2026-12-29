package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.dto.TagDTO;
import com.music.platform.entity.Tag;

import java.util.List;

public interface TagService extends IService<Tag> {

    List<Tag> listAll();

    Tag create(TagDTO tagDTO);

    Tag update(Long id, TagDTO tagDTO);

    void delete(Long id);
}
