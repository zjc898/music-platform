-- ============================================================
-- 音乐资源管理平台 数据库初始化脚本（v2 结构）
-- 适用：MySQL 8.0.16+（使用了 CHECK 约束与外键）
-- 使用：mysql -u root -p --default-character-set=utf8mb4 < src/main/resources/db/schema.sql
--
-- 说明：
--   1. 全新环境直接执行本脚本（schema.sql + data.sql）即可。
--   2. 旧版表名与核心字段（user / artist / album / song / comment / favorite /
--      playlist / playlist_song / rating）保持不变，方便后端平滑迁移。
--   3. 旧版 user_behavior 表已由 play_record 表取代（播放明细 + 计次标记）。
-- ============================================================

CREATE DATABASE IF NOT EXISTS `music_platform`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `music_platform`;

SET NAMES utf8mb4;

-- ----------------------------
-- 1. 用户表
--    角色：USER（普通用户）/ MUSICIAN（认证音乐人）/ GUEST（游客）/ ADMIN（管理员）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`      VARCHAR(50)  NOT NULL COMMENT '用户名（登录账号）',
    `password`      VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    `nickname`      VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '昵称',
    `avatar`        VARCHAR(255) NOT NULL DEFAULT '' COMMENT '头像地址',
    `email`         VARCHAR(100) NOT NULL DEFAULT '' COMMENT '邮箱',
    `phone`         VARCHAR(20)  NOT NULL DEFAULT '' COMMENT '手机号',
    `role`          VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER / MUSICIAN / GUEST / ADMIN',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE（正常）/ DISABLED（禁用）',
    `last_login_at` DATETIME              DEFAULT NULL COMMENT '最后登录时间',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`),
    KEY `idx_user_role_status` (`role`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 2. 音乐人认证申请表
--    用户申请 → 管理员审核 → 通过后 user.role 变为 MUSICIAN 并创建 artist 档案
-- ----------------------------
CREATE TABLE IF NOT EXISTS `musician_apply` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '申请ID',
    `user_id`       BIGINT       NOT NULL COMMENT '申请用户ID',
    `artist_name`   VARCHAR(100) NOT NULL COMMENT '艺名（音乐人名称）',
    `real_name`     VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '真实姓名',
    `intro`         VARCHAR(500) NOT NULL DEFAULT '' COMMENT '个人简介',
    `proof_url`     VARCHAR(255) NOT NULL DEFAULT '' COMMENT '证明材料附件地址',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING（待审核）/ APPROVED（已通过）/ REJECTED（已驳回）',
    `reject_reason` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '驳回原因',
    `reviewed_by`   BIGINT                DEFAULT NULL COMMENT '审核人（管理员ID）',
    `reviewed_at`   DATETIME              DEFAULT NULL COMMENT '审核时间',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_apply_user` (`user_id`, `status`),
    KEY `idx_apply_status` (`status`, `id`),
    KEY `idx_apply_reviewer` (`reviewed_by`),
    CONSTRAINT `fk_apply_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_apply_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='音乐人认证申请表';

-- ----------------------------
-- 3. 歌手（音乐人）表
--    user_id 为空表示由管理员直接录入的歌手；非空表示与 MUSICIAN 账号一对一绑定
-- ----------------------------
CREATE TABLE IF NOT EXISTS `artist` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '歌手ID',
    `user_id`    BIGINT                DEFAULT NULL COMMENT '关联的用户账号ID（管理员录入的歌手可为空）',
    `name`       VARCHAR(100) NOT NULL COMMENT '歌手名',
    `avatar`     VARCHAR(255) NOT NULL DEFAULT '' COMMENT '头像地址',
    `intro`      VARCHAR(500) NOT NULL DEFAULT '' COMMENT '简介',
    `status`     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE / DISABLED',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_artist_user` (`user_id`),
    KEY `idx_artist_name` (`name`),
    CONSTRAINT `fk_artist_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌手（音乐人）表';

-- ----------------------------
-- 4. 音乐分类表（取代旧版自由文本 genre，作为标准分类）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `category` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`       VARCHAR(50) NOT NULL COMMENT '分类名称（如：流行、摇滚）',
    `sort`       INT         NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `status`     VARCHAR(20) NOT NULL DEFAULT 'ON' COMMENT '状态：ON（启用）/ OFF（停用）',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_name` (`name`),
    KEY `idx_category_status_sort` (`status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='音乐分类表';

-- ----------------------------
-- 5. 专辑表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `album` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '专辑ID',
    `title`        VARCHAR(100) NOT NULL COMMENT '专辑名',
    `artist_id`    BIGINT                DEFAULT NULL COMMENT '所属歌手ID',
    `cover_url`    VARCHAR(255) NOT NULL DEFAULT '' COMMENT '封面地址',
    `description`  VARCHAR(500) NOT NULL DEFAULT '' COMMENT '专辑简介',
    `release_date` DATE                  DEFAULT NULL COMMENT '发行日期',
    `status`       VARCHAR(20)  NOT NULL DEFAULT 'ON' COMMENT '状态：ON（正常）/ OFF（下线）',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_album_artist` (`artist_id`),
    KEY `idx_album_title` (`title`),
    CONSTRAINT `fk_album_artist` FOREIGN KEY (`artist_id`) REFERENCES `artist` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专辑表';

-- ----------------------------
-- 6. 歌曲表
--    状态流转：PENDING（待审核）→ ON（已上架）/ REJECTED（已驳回）→ OFF（已下架）
--    驳回须填 reject_reason，音乐人修改后可重新提交（状态回到 PENDING）
--    genre 为旧版自由文本字段，仅为兼容旧代码保留；新代码请使用 category_id
-- ----------------------------
CREATE TABLE IF NOT EXISTS `song` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '歌曲ID',
    `title`           VARCHAR(100) NOT NULL COMMENT '歌名',
    `artist_id`       BIGINT                DEFAULT NULL COMMENT '歌手ID',
    `album_id`        BIGINT                DEFAULT NULL COMMENT '所属专辑ID',
    `category_id`     BIGINT                DEFAULT NULL COMMENT '分类ID（关联 category.id）',
    `genre`           VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '旧版流派文本（兼容保留，新代码请使用 category_id）',
    `duration`        INT          NOT NULL DEFAULT 0 COMMENT '时长（秒）',
    `file_url`        VARCHAR(255) NOT NULL COMMENT '音频文件地址',
    `file_md5`        CHAR(32)              DEFAULT NULL COMMENT '音频文件MD5（用于判断重复上传，远程/演示音频可为空）',
    `file_size`       BIGINT       NOT NULL DEFAULT 0 COMMENT '音频文件大小（字节）',
    `cover_url`       VARCHAR(255) NOT NULL DEFAULT '' COMMENT '封面地址',
    `lyrics`          TEXT                  DEFAULT NULL COMMENT '歌词',
    `is_downloadable` TINYINT   NOT NULL DEFAULT 0 COMMENT '是否授权可下载：0 否 / 1 是',
    `play_count`      BIGINT       NOT NULL DEFAULT 0 COMMENT '播放量（播放超过30秒计一次）',
    `download_count`  BIGINT       NOT NULL DEFAULT 0 COMMENT '下载次数',
    `status`          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING / ON / REJECTED / OFF',
    `reject_reason`   VARCHAR(255) NOT NULL DEFAULT '' COMMENT '驳回原因',
    `uploader_id`     BIGINT                DEFAULT NULL COMMENT '上传人（音乐人用户ID，管理员后台直接录入可为空）',
    `audited_by`      BIGINT                DEFAULT NULL COMMENT '审核人（管理员ID）',
    `audited_at`      DATETIME              DEFAULT NULL COMMENT '审核时间',
    `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_song_file_md5` (`file_md5`),
    KEY `idx_song_artist` (`artist_id`),
    KEY `idx_song_album` (`album_id`),
    KEY `idx_song_category` (`category_id`),
    KEY `idx_song_genre` (`genre`),
    KEY `idx_song_title` (`title`),
    KEY `idx_song_status_play` (`status`, `play_count`, `id`),
    KEY `idx_song_uploader` (`uploader_id`, `status`),
    KEY `idx_song_auditor` (`audited_by`),
    CONSTRAINT `fk_song_artist` FOREIGN KEY (`artist_id`) REFERENCES `artist` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_song_album` FOREIGN KEY (`album_id`) REFERENCES `album` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_song_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_song_uploader` FOREIGN KEY (`uploader_id`) REFERENCES `user` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_song_auditor` FOREIGN KEY (`audited_by`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌曲表';

-- ----------------------------
-- 7. 标签表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `tag` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    `name`       VARCHAR(50) NOT NULL COMMENT '标签名',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tag_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签表';

-- ----------------------------
-- 8. 歌曲-标签关联表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `song_tag` (
    `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `song_id` BIGINT NOT NULL COMMENT '歌曲ID',
    `tag_id`  BIGINT NOT NULL COMMENT '标签ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_song_tag` (`song_id`, `tag_id`),
    KEY `idx_song_tag_tag` (`tag_id`),
    CONSTRAINT `fk_song_tag_song` FOREIGN KEY (`song_id`) REFERENCES `song` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_song_tag_tag` FOREIGN KEY (`tag_id`) REFERENCES `tag` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌曲标签关联表';

-- ----------------------------
-- 9. 歌单表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `playlist` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '歌单ID',
    `user_id`     BIGINT       NOT NULL COMMENT '创建用户ID',
    `name`        VARCHAR(100) NOT NULL COMMENT '歌单名',
    `description` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '歌单简介',
    `cover_url`   VARCHAR(255) NOT NULL DEFAULT '' COMMENT '封面地址',
    `is_public`   TINYINT   NOT NULL DEFAULT 1 COMMENT '是否公开：0 私有 / 1 公开',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_playlist_user` (`user_id`, `id`),
    KEY `idx_playlist_public` (`is_public`, `id`),
    CONSTRAINT `fk_playlist_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌单表';

-- ----------------------------
-- 10. 歌单-歌曲关联表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `playlist_song` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `playlist_id` BIGINT   NOT NULL COMMENT '歌单ID',
    `song_id`     BIGINT   NOT NULL COMMENT '歌曲ID',
    `sort`        INT      NOT NULL DEFAULT 0 COMMENT '歌单内排序（越小越靠前）',
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_playlist_song` (`playlist_id`, `song_id`),
    KEY `idx_playlist_song_song` (`song_id`),
    CONSTRAINT `fk_playlist_song_playlist` FOREIGN KEY (`playlist_id`) REFERENCES `playlist` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_playlist_song_song` FOREIGN KEY (`song_id`) REFERENCES `song` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌单歌曲关联表';

-- ----------------------------
-- 11. 收藏表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `favorite` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
    `target_type` VARCHAR(20)  NOT NULL COMMENT '收藏目标类型：SONG / ARTIST / ALBUM',
    `target_id`   BIGINT       NOT NULL COMMENT '收藏目标ID（歌曲/歌手/专辑）',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_favorite_user_target` (`user_id`, `target_type`, `target_id`),
    KEY `idx_favorite_user_created` (`user_id`, `created_at`, `id`),
    KEY `idx_favorite_target` (`target_type`, `target_id`),
    CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- ----------------------------
-- 12. 评论表（需审核，支持楼中楼回复）
--     parent_id 为 0 表示顶级评论；回复的 parent_id 指向顶级评论（不支持多级嵌套）
--     注意：parent_id 使用 0 作为哨兵值，因此不建自引用外键
-- ----------------------------
CREATE TABLE IF NOT EXISTS `comment` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `user_id`    BIGINT       NOT NULL COMMENT '评论用户ID',
    `song_id`    BIGINT       NOT NULL COMMENT '歌曲ID',
    `parent_id`  BIGINT       NOT NULL DEFAULT 0 COMMENT '父评论ID（0 表示顶级评论）',
    `content`    VARCHAR(500) NOT NULL COMMENT '评论内容',
    `status`     VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING（待审核）/ APPROVED（已通过）/ REJECTED（已驳回）',
    `like_count` INT          NOT NULL DEFAULT 0 COMMENT '点赞数（冗余计数，明细见 comment_like）',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_comment_song_status` (`song_id`, `status`, `id`),
    KEY `idx_comment_user` (`user_id`),
    KEY `idx_comment_parent` (`parent_id`),
    CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_song` FOREIGN KEY (`song_id`) REFERENCES `song` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- ----------------------------
-- 13. 评论点赞表（保证同一用户对同一评论只能点赞一次）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `comment_like` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
    `comment_id` BIGINT   NOT NULL COMMENT '评论ID',
    `user_id`    BIGINT   NOT NULL COMMENT '点赞用户ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_comment_like_comment_user` (`comment_id`, `user_id`),
    KEY `idx_comment_like_user` (`user_id`),
    CONSTRAINT `fk_comment_like_comment` FOREIGN KEY (`comment_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论点赞表';

-- ----------------------------
-- 14. 评分表（1-5 分，每人每首歌一条，可修改）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `rating` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '评分ID',
    `user_id`    BIGINT   NOT NULL COMMENT '用户ID',
    `song_id`    BIGINT   NOT NULL COMMENT '歌曲ID',
    `score`      INT      NOT NULL COMMENT '评分（1-5）',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次评分时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最近修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rating_user_song` (`user_id`, `song_id`),
    KEY `idx_rating_song` (`song_id`),
    CONSTRAINT `fk_rating_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rating_song` FOREIGN KEY (`song_id`) REFERENCES `song` (`id`) ON DELETE CASCADE,
    CONSTRAINT `chk_rating_score` CHECK (`score` BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌曲评分表';

-- ----------------------------
-- 15. 播放记录表（取代旧版 user_behavior 的 PLAY 行为）
--     play_duration 达到 30 秒才计一次播放量（counted = 1）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `play_record` (
    `id`            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id`       BIGINT            DEFAULT NULL COMMENT '用户ID（游客为 NULL）',
    `song_id`       BIGINT   NOT NULL COMMENT '歌曲ID',
    `play_duration` INT      NOT NULL DEFAULT 0 COMMENT '本次播放时长（秒）',
    `counted`       TINYINT NOT NULL DEFAULT 0 COMMENT '是否已计入播放量：0 否 / 1 是（播放超30秒）',
    `ip`            VARCHAR(50) NOT NULL DEFAULT '' COMMENT '客户端IP',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '播放时间',
    PRIMARY KEY (`id`),
    KEY `idx_play_record_user` (`user_id`, `created_at`),
    KEY `idx_play_record_song` (`song_id`, `created_at`),
    CONSTRAINT `fk_play_record_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_play_record_song` FOREIGN KEY (`song_id`) REFERENCES `song` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='播放记录表';

-- ----------------------------
-- 16. 下载记录表（仅授权可下载的歌曲）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `download_record` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id`    BIGINT   NOT NULL COMMENT '用户ID',
    `song_id`    BIGINT   NOT NULL COMMENT '歌曲ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下载时间',
    PRIMARY KEY (`id`),
    KEY `idx_download_user` (`user_id`, `created_at`),
    KEY `idx_download_song` (`song_id`),
    CONSTRAINT `fk_download_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_download_song` FOREIGN KEY (`song_id`) REFERENCES `song` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='下载记录表';

-- ----------------------------
-- 17. 关注表（用户关注歌手）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `follow` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '关注ID',
    `user_id`    BIGINT   NOT NULL COMMENT '用户ID',
    `artist_id`  BIGINT   NOT NULL COMMENT '被关注的歌手ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_follow_user_artist` (`user_id`, `artist_id`),
    KEY `idx_follow_artist` (`artist_id`),
    CONSTRAINT `fk_follow_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_follow_artist` FOREIGN KEY (`artist_id`) REFERENCES `artist` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户关注歌手表';

-- ----------------------------
-- 18. 消息表（系统通知 / 审核结果通知等）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `message` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `sender_id`   BIGINT                DEFAULT NULL COMMENT '发送人ID（NULL 表示系统）',
    `receiver_id` BIGINT       NOT NULL COMMENT '接收人ID',
    `type`        VARCHAR(20)  NOT NULL DEFAULT 'SYSTEM' COMMENT '类型：SYSTEM（系统）/ AUDIT（审核结果）/ NOTICE（公告）',
    `title`       VARCHAR(100) NOT NULL COMMENT '消息标题',
    `content`     VARCHAR(500) NOT NULL DEFAULT '' COMMENT '消息内容',
    `is_read`     TINYINT   NOT NULL DEFAULT 0 COMMENT '是否已读：0 未读 / 1 已读',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_message_receiver` (`receiver_id`, `is_read`, `id`),
    KEY `idx_message_sender` (`sender_id`),
    CONSTRAINT `fk_message_sender` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_message_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站内消息表';

-- ----------------------------
-- 19. 公告表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `notice` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title`        VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content`      TEXT                  DEFAULT NULL COMMENT '公告内容',
    `status`       VARCHAR(20)  NOT NULL DEFAULT 'ON' COMMENT '状态：ON（已发布）/ OFF（已下线）',
    `publisher_id` BIGINT                DEFAULT NULL COMMENT '发布人（管理员ID）',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_notice_status` (`status`, `id`),
    KEY `idx_notice_publisher` (`publisher_id`),
    CONSTRAINT `fk_notice_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- ----------------------------
-- 20. 轮播图表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `banner` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
    `title`      VARCHAR(100) NOT NULL DEFAULT '' COMMENT '标题',
    `image_url`  VARCHAR(255) NOT NULL COMMENT '图片地址',
    `link_type`  VARCHAR(20)  NOT NULL DEFAULT 'NONE' COMMENT '跳转类型：NONE（不跳转）/ SONG（歌曲详情）/ URL（外部链接）',
    `link_id`    BIGINT                DEFAULT NULL COMMENT '关联歌曲ID（link_type=SONG 时使用）',
    `link_url`   VARCHAR(255) NOT NULL DEFAULT '' COMMENT '外部链接（link_type=URL 时使用）',
    `sort`       INT          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `status`     VARCHAR(20)  NOT NULL DEFAULT 'ON' COMMENT '状态：ON（启用）/ OFF（停用）',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_banner_status_sort` (`status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轮播图表';

-- ----------------------------
-- 21. 举报表
--     target_type：SONG（歌曲）/ COMMENT（评论），target_id 为对应表主键（多态关联，不建外键）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `report` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '举报ID',
    `reporter_id`   BIGINT       NOT NULL COMMENT '举报人ID',
    `target_type`   VARCHAR(20)  NOT NULL COMMENT '举报对象类型：SONG（歌曲）/ COMMENT（评论）',
    `target_id`     BIGINT       NOT NULL COMMENT '举报对象ID',
    `reason`        VARCHAR(100) NOT NULL COMMENT '举报原因',
    `description`   VARCHAR(500) NOT NULL DEFAULT '' COMMENT '补充说明',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING（待处理）/ RESOLVED（已处理）/ REJECTED（已驳回）',
    `handle_result` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '处理结果说明',
    `handler_id`    BIGINT                DEFAULT NULL COMMENT '处理人（管理员ID）',
    `handled_at`    DATETIME              DEFAULT NULL COMMENT '处理时间',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
    PRIMARY KEY (`id`),
    KEY `idx_report_status` (`status`, `id`),
    KEY `idx_report_target` (`target_type`, `target_id`),
    KEY `idx_report_reporter` (`reporter_id`, `created_at`),
    KEY `idx_report_handler` (`handler_id`),
    CONSTRAINT `fk_report_reporter` FOREIGN KEY (`reporter_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_report_handler` FOREIGN KEY (`handler_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='举报表';

-- ----------------------------
-- 22. 操作日志表（记录后台管理端的写操作）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id`        BIGINT                DEFAULT NULL COMMENT '操作人ID（未登录为 NULL）',
    `username`       VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '操作人用户名',
    `module`         VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '所属模块（如：歌曲管理、审核管理）',
    `operation`      VARCHAR(100) NOT NULL DEFAULT '' COMMENT '操作描述',
    `method`         VARCHAR(10)  NOT NULL DEFAULT '' COMMENT '请求方式（GET/POST/...）',
    `request_url`    VARCHAR(255) NOT NULL DEFAULT '' COMMENT '请求地址',
    `request_params` TEXT                  DEFAULT NULL COMMENT '请求参数（JSON）',
    `ip`             VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '客户端IP',
    `status`         VARCHAR(20)  NOT NULL DEFAULT 'SUCCESS' COMMENT '结果：SUCCESS / FAIL',
    `error_msg`      TEXT                  DEFAULT NULL COMMENT '失败原因',
    `cost_time`      BIGINT       NOT NULL DEFAULT 0 COMMENT '耗时（毫秒）',
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_operation_log_user` (`user_id`, `created_at`),
    KEY `idx_operation_log_module` (`module`, `created_at`),
    CONSTRAINT `fk_operation_log_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';
