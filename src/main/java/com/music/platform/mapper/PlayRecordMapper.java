package com.music.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.platform.entity.PlayRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface PlayRecordMapper extends BaseMapper<PlayRecord> {

    @Select("SELECT song_id AS songId, MAX(created_at) AS lastPlayedAt, COUNT(*) AS playTimes " +
            "FROM play_record WHERE user_id = #{userId} " +
            "GROUP BY song_id ORDER BY MAX(id) DESC LIMIT #{offset}, #{size}")
    List<Map<String, Object>> selectPlayHistory(@Param("userId") Long userId,
                                                @Param("offset") long offset,
                                                @Param("size") long size);

    @Select("SELECT COUNT(DISTINCT song_id) FROM play_record WHERE user_id = #{userId}")
    long countPlaySongs(@Param("userId") Long userId);
}
