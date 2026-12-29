package com.music.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.platform.entity.Song;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SongMapper extends BaseMapper<Song> {

    @Select("SELECT DISTINCT genre FROM song WHERE status = 'ON' AND genre <> '' ORDER BY genre")
    List<String> selectGenres();
}
