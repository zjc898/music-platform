package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.BusinessException;
import com.music.platform.common.ResultCode;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.dto.CategoryDTO;
import com.music.platform.entity.Category;
import com.music.platform.entity.Song;
import com.music.platform.mapper.CategoryMapper;
import com.music.platform.mapper.SongMapper;
import com.music.platform.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final SongMapper songMapper;

    @Override
    public List<Category> listPublic() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, BizConstants.STATUS_ON)
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId));
    }

    @Override
    public List<Category> listAll() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId));
    }

    @Override
    public Category create(CategoryDTO categoryDTO) {
        String name = normalizeName(categoryDTO.getName());
        ensureNameUnique(name, null);

        Category category = new Category();
        category.setName(name);
        category.setSort(categoryDTO.getSort() == null ? 0 : categoryDTO.getSort());
        category.setStatus(normalizeStatus(categoryDTO.getStatus(), BizConstants.STATUS_ON));
        try {
            categoryMapper.insert(category);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
        Category saved = categoryMapper.selectById(category.getId());
        return saved == null ? category : saved;
    }

    @Override
    public Category update(Long id, CategoryDTO categoryDTO) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "分类不存在");
        }
        String name = normalizeName(categoryDTO.getName());
        ensureNameUnique(name, id);

        category.setName(name);
        if (categoryDTO.getSort() != null) {
            category.setSort(categoryDTO.getSort());
        }
        if (categoryDTO.getStatus() != null && !categoryDTO.getStatus().isBlank()) {
            category.setStatus(normalizeStatus(categoryDTO.getStatus(), category.getStatus()));
        }
        try {
            categoryMapper.updateById(category);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
        Category saved = categoryMapper.selectById(id);
        return saved == null ? category : saved;
    }

    @Override
    public void delete(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "分类不存在");
        }
        Long songCount = songMapper.selectCount(new LambdaQueryWrapper<Song>()
                .eq(Song::getCategoryId, id));
        if (songCount != null && songCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该分类下还有歌曲，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    private String normalizeName(String name) {
        return name == null ? "" : name.trim();
    }

    private void ensureNameUnique(String name, Long excludeId) {
        Long count = categoryMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name)
                .ne(excludeId != null, Category::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
    }

    private String normalizeStatus(String status, String defaultValue) {
        if (status == null || status.isBlank()) {
            return defaultValue;
        }
        if (!BizConstants.STATUS_ON.equals(status) && !BizConstants.STATUS_OFF.equals(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类状态只能是 ON 或 OFF");
        }
        return status;
    }
}
