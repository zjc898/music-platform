package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.dto.CategoryDTO;
import com.music.platform.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {

    /** 公开接口：仅启用中的分类，按 sort、id 升序 */
    List<Category> listPublic();

    /** 管理端：全部分类（含停用），按 sort、id 升序 */
    List<Category> listAll();

    Category create(CategoryDTO categoryDTO);

    Category update(Long id, CategoryDTO categoryDTO);

    void delete(Long id);
}
