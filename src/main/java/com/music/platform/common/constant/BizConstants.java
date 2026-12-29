package com.music.platform.common.constant;

/**
 * 业务常量：角色与各类状态（与数据库中的字符串取值保持一致）
 */
public final class BizConstants {

    private BizConstants() {
    }

    /** 用户角色 */
    public static final String ROLE_USER = "USER";
    public static final String ROLE_MUSICIAN = "MUSICIAN";
    public static final String ROLE_GUEST = "GUEST";
    public static final String ROLE_ADMIN = "ADMIN";

    /** 系统内置游客账号（仅可通过 /api/auth/guest 一键进入，只读浏览与试听） */
    public static final String GUEST_USERNAME = "guest";
    public static final String GUEST_NICKNAME = "游客";

    /** 用户 / 歌手状态 */
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_DISABLED = "DISABLED";

    /** 通用启用 / 停用（上下架）状态 */
    public static final String STATUS_ON = "ON";
    public static final String STATUS_OFF = "OFF";

    /** 审核状态（作品、认证申请、评论通用） */
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    /** 举报处理状态 */
    public static final String REPORT_RESOLVED = "RESOLVED";

    /** 消息类型 */
    public static final String MSG_AUDIT = "AUDIT";
    public static final String MSG_SYSTEM = "SYSTEM";
    public static final String MSG_NOTICE = "NOTICE";

    /** 收藏目标类型 */
    public static final String FAVORITE_TYPE_SONG = "SONG";
    public static final String FAVORITE_TYPE_ARTIST = "ARTIST";
    public static final String FAVORITE_TYPE_ALBUM = "ALBUM";

    /** 播放计数阈值（秒） */
    public static final int PLAY_COUNT_THRESHOLD_SECONDS = 30;
}
