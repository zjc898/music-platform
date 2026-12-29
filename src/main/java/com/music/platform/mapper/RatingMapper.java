package com.music.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.platform.entity.Rating;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface RatingMapper extends BaseMapper<Rating> {

    @Select("SELECT ROUND(AVG(score), 1) FROM rating WHERE song_id = #{songId}")
    Double selectAverageScore(@Param("songId") Long songId);

    @Select("<script>" +
            "SELECT song_id AS songId, ROUND(AVG(score), 1) AS averageScore, COUNT(*) AS ratingCount " +
            "FROM rating WHERE song_id IN " +
            "<foreach collection='songIds' item='id' open='(' separator=',' close=')'>#{id}</foreach> " +
            "GROUP BY song_id" +
            "</script>")
    List<Map<String, Object>> selectStats(@Param("songIds") Collection<Long> songIds);
}
