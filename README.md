# 音乐资源管理平台（music-platform）

基于 Spring Boot + MyBatis-Plus + MySQL 的音乐资源管理与分享平台，包含用户认证、歌手/专辑/歌曲管理、音乐人认证与作品审核、收藏、歌单、评分、评论、播放历史、站内消息、首页轮播图、歌曲下载与后台管理等功能。当前定位为学习/仿真演示项目，前端采用单个 Vue 3 工程（`frontend/`），统一为 **LUMEN 声屿** 一套界面风格，支持**夜间 / 日间一键切换**：夜间（默认）为暗色聆听室，日间为白底深字主题；管理后台固定为浅色 STUDIO 控制台。

## 功能概览

- **认证与账号**：注册、图形验证码登录、游客一键登录（只读）、忘记密码（用户名 + 图形验证码获取 6 位重置码）、个人资料与修改密码
- **内容浏览**：发现首页（平台统计、轮播图、热门歌曲、歌手/专辑预览）、歌曲库（关键词 / 分类 / 歌手筛选）、歌手、专辑，歌曲支持歌词、1~5 星评分、评论 / 回复 / 点赞
- **音乐人流程（后端接口）**：用户提交音乐人认证申请 → 管理员审核（通过后升级为 `MUSICIAN` 并自动创建歌手档案）→ 音乐人上传 / 管理作品与专辑 → 管理员审核作品（通过 / 驳回并填写原因）→ 站内消息通知
- **收藏与歌单**：收藏支持歌曲 / 歌手 / 专辑三类；歌单支持公开 / 私有、添加 / 移除歌曲
- **播放与下载**：播放满 30 秒计入播放量并记录播放历史（游客试听不归属账号）；仅授权下载（`is_downloadable=1`）且已上架的歌曲可下载，下载会记录次数与下载明细
- **消息与运营**：站内消息（系统 / 审核 / 公告，未读计数、标记已读、全部已读）、首页轮播图及后台管理
- **管理后台（STUDIO）**：总览、歌曲管理、歌手管理、专辑管理、评论审核、用户管理、轮播图管理

> 部分能力目前只有后端接口或预留表结构，前端未提供页面，详见下文「功能边界与预留内容」。

## 技术栈

- Java 17
- Spring Boot 3.3.5
- MyBatis-Plus 3.5.7
- MySQL 8.x（建议 8.0.16+，建表脚本使用了 CHECK 约束与外键）
- JWT（jjwt 0.12.6）
- BCrypt（spring-security-crypto）
- Maven
- 前端：Vue 3 + Vite 6 + Vue Router 4 + Pinia 2 + Axios

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.9+
- MySQL 8.x（已启动，默认端口 3306）
- Node.js 18+（运行前端）

### 2. 初始化数据库

在项目根目录执行（Windows 下建议在 cmd 中执行）：

```bash
mysql -u root -p --default-character-set=utf8mb4 < src/main/resources/db/schema.sql
mysql -u root -p --default-character-set=utf8mb4 < src/main/resources/db/data.sql
```

说明：

- `schema.sql`：创建 `music_platform` 数据库及 22 张业务表（其中 `notice / report / follow / operation_log` 为预留表，详见「功能边界」）
- `data.sql`：导入覆盖全部 22 张表的演示数据，可重复执行（`INSERT IGNORE` + 显式列名），不会覆盖已有数据
  - 12 个演示用户、12 位歌手（4 位基础 + 8 位新增，其中 3 位绑定音乐人账号）、18 张专辑、45 首歌曲（42 首上架，待审核 / 已驳回 / 已下架各 1 首）
  - 12 个分类、20 个标签、101 条歌曲标签关联、9 个歌单（8 公开 + 1 私有）、55 条歌单歌曲关联
  - 35 条收藏、22 条评论、25 条评论点赞、56 条评分、44 条播放记录、18 条下载记录、17 条关注
  - 5 条音乐人申请、27 条站内消息、4 条公告、5 张轮播图、5 条举报、22 条操作日志
  - 扩展数据的 id 统一使用 `101+` 区间，避免与基础数据（id 1~9）、运行期自增数据以及 `AdminInitializer` 创建的 `admin / guest` 冲突
  - 脚本通过 `@admin_id` 变量引用管理员（`username = 'admin'`）；全新库首次执行时管理员尚未由后端创建，相关可空字段（审核人 / 处理人 / 发布人等）写入 `NULL`，属于预期行为
- 管理员账号与内置游客账号不包含在 SQL 中，由后端首次启动时自动创建
- `data.sql` 依赖 `schema.sql` 的表结构，建议先建表再导入；仓库中的 `backup/` 目录为升级前的手工备份（已被 `.gitignore` 忽略），不参与初始化

如果不想用命令行，也可以在 Navicat / DataGrip / MySQL Workbench 中依次运行这两个文件（注意文件编码为 UTF-8）。

### 3. 检查数据库连接配置

默认配置位于 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/music_platform?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: "123456"
```

如果你本机 MySQL 的账号或密码不是 `root / 123456`，修改 `username`、`password`（以及必要时的 `url`）即可。

### 4. 启动后端

```bash
mvn spring-boot:run
```

启动后服务地址：`http://localhost:8080`。

如需打包运行：

```bash
mvn clean package -DskipTests
java -jar target/music-platform-1.0-SNAPSHOT.jar
```

### 5. 默认账号

首次启动时，`AdminInitializer` 会检查 `user` 表中是否存在 `admin`，不存在则自动创建：

- 管理员用户名：`admin`，密码：`admin123`，角色：`ADMIN`
- 内置游客账号：`guest`（角色 `GUEST`，随机不可用密码，不能用密码登录）

登录示例（curl）：

```bash
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

系统内置四类角色：`USER`（普通用户）、`MUSICIAN`（认证音乐人）、`GUEST`（游客）、`ADMIN`（管理员）。

- 登录页点击「游客登录 · 先逛逛」，或调用 `POST /api/auth/guest`（无需账号密码与验证码），即可一键以游客身份进入；
- 游客**只读**：可浏览首页 / 歌曲库 / 歌手 / 专辑、查看歌词与评论、试听并正常计入播放量（播放记录不归属到共享账号）；收藏、歌单、评分、评论、点赞、下载、资料修改、音乐人申请、后台管理等 `/api/user/**`、`/api/musician/**`、`/api/admin/**` 接口一律返回 403；
- `guest` 与 `admin` 为系统保留用户名，注册时不可占用；管理员可在后台禁用 / 启用游客账号。

#### 演示账号（由 `data.sql` 导入）

以下 12 个账号统一密码为 **`music123`**（BCrypt 加密存储）：

| 用户名 | 角色 | 状态 | 说明 |
| --- | --- | --- | --- |
| `demo_listener` | USER | ACTIVE | 常用演示听众，有收藏、歌单、消息 |
| `demo_musicfan` | USER | ACTIVE | 活跃听众，有公开歌单和私有歌单 |
| `demo_nightowl` | USER | ACTIVE | 夜猫子听众 |
| `demo_sunny` | USER | ACTIVE | 晴天收集者 |
| `demo_vinyl` | USER | ACTIVE | 黑胶旅人，收藏较多华语歌曲 |
| `demo_vip` | USER | ACTIVE | 深夜电台 |
| `demo_disabled` | USER | DISABLED | 已禁用账号，用于后台状态展示 |
| `demo_pending` | USER | ACTIVE | 有 pending 状态的音乐人认证申请 |
| `demo_rejected` | USER | ACTIVE | 有 rejected 状态的音乐人认证申请 |
| `musician_lin` | MUSICIAN | ACTIVE | 认证音乐人「林间鹿」（歌手 id 101） |
| `musician_chen` | MUSICIAN | ACTIVE | 认证音乐人「陈屿」（歌手 id 102） |
| `musician_aurora` | MUSICIAN | ACTIVE | 认证音乐人「Aurora 极光」（歌手 id 103） |

登录成功后返回的 `token` 用于调用需要认证的接口：

```bash
curl http://localhost:8080/api/admin/ping -H "Authorization: Bearer <token>"
```

### 6. 常用接口

**认证 `/api/auth`**

- `GET /api/auth/captcha`：获取图形验证码
- `POST /api/auth/login`：账号密码 + 验证码登录
- `POST /api/auth/register`：注册（用户名 + 验证码）
- `POST /api/auth/guest`：游客一键登录（无需请求体）
- `POST /api/auth/password/reset-code`：忘记密码第一步，凭用户名 + 图形验证码获取重置码
- `POST /api/auth/password/reset`：忘记密码第二步，凭重置码设置新密码
- `GET /api/auth/me`：当前登录用户信息

**公开浏览 `/api/public`（无需登录，带有效 token 时会识别身份）**

- `GET /api/public/songs?page=1&size=10`：公开歌曲分页（支持 `keyword / genre / categoryId / artistId / albumId`）
- `GET /api/public/songs/{id}`：歌曲详情（含歌手、专辑、分类、标签、平均分与评分人数）
- `POST /api/public/songs/{id}/play`：播放上报（可选 `{ "playDuration": 秒数 }`，满 30 秒计一次播放量）
- `GET /api/public/songs/{songId}/comments`：已审核评论及回复
- `GET /api/public/artists`、`/api/public/albums`（可选 `artistId`）、`/api/public/genres`、`/api/public/categories`、`/api/public/tags`
- `GET /api/public/banners`：启用的轮播图（按 `sort` 升序）
- `GET /api/public/playlists?page=1&size=10`、`GET /api/public/playlists/{id}`：公开歌单列表与详情

**用户 `/api/user/**`（需正式账号登录，游客访问返回 403）**

- 个人资料：`PUT /api/user/profile`、`PUT /api/user/password`
- 收藏：`GET /api/user/favorites`（可按 `type=SONG/ARTIST/ALBUM` 筛选）、`GET /api/user/favorites/ids`、`POST|DELETE /api/user/favorites/{type}/{targetId}`、`GET /api/user/favorites/{type}/{targetId}/check`
- 歌单：`GET|POST /api/user/playlists`、`GET|PUT|DELETE /api/user/playlists/{id}`、`POST|DELETE /api/user/playlists/{id}/songs/{songId}`
- 评分：`PUT|GET|DELETE /api/user/songs/{songId}/rating`
- 评论：`POST /api/user/songs/{songId}/comments`、`DELETE /api/user/comments/{id}`、`POST /api/user/comments/{id}/like`
- 播放历史：`GET /api/user/history`、`DELETE /api/user/history`
- 下载：`GET /api/user/songs/{id}/download`（仅已上架且 `is_downloadable=1` 的歌曲，记录下载明细并累加下载次数）
- 站内消息：`GET /api/user/messages`、`GET /api/user/messages/unread-count`、`PATCH /api/user/messages/{id}/read`、`PATCH /api/user/messages/read-all`
- 文件上传：`POST /api/user/files/upload`
- 音乐人申请：`GET|POST /api/user/musician-apply`

**音乐人 `/api/musician/**`（需 `MUSICIAN` 或 `ADMIN`）**

- 作品：`GET|POST /api/musician/songs`、`GET|PUT|DELETE /api/musician/songs/{id}`
- 专辑：`GET|POST /api/musician/albums`、`PUT|DELETE /api/musician/albums/{id}`

**管理端 `/api/admin/**`（需 `ADMIN`）**

- `GET /api/admin/ping`：连通性检查
- 歌曲：`GET|POST /api/admin/songs`、`GET|PUT|DELETE /api/admin/songs/{id}`、`PATCH /api/admin/songs/{id}/status`、`PATCH /api/admin/songs/{id}/audit`
- 歌手：`GET|POST /api/admin/artists`、`GET|PUT|DELETE /api/admin/artists/{id}`
- 专辑：`GET|POST /api/admin/albums`、`GET|PUT|DELETE /api/admin/albums/{id}`
- 评论审核：`GET /api/admin/comments`、`PATCH /api/admin/comments/{id}/status`、`DELETE /api/admin/comments/{id}`
- 用户管理：`GET /api/admin/users`、`PATCH /api/admin/users/{id}/status`
- 轮播图：`GET|POST /api/admin/banners`、`PUT|DELETE /api/admin/banners/{id}`
- 分类：`GET|POST /api/admin/categories`、`PUT|DELETE /api/admin/categories/{id}`
- 标签：`GET|POST /api/admin/tags`、`PUT|DELETE /api/admin/tags/{id}`
- 音乐人审核：`GET /api/admin/musician-applies`、`PATCH /api/admin/musician-applies/{id}/audit`
- 文件上传：`POST /api/admin/files/upload`

### 7. 前端

前端为单个 Vue 3 + Vite 工程 `frontend/`，对接后端 `http://localhost:8080`。先启动后端，再执行：

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`。

前端统一为 **LUMEN 声屿** 一套界面，全部页面在同一个应用内直接跳转；页面顶部提供「日间 / 夜间」一键切换按钮：

| 端 | 说明 |
| --- | --- |
| 前台（夜间：暗色聆听室 / 日间：白色主题） | 发现首页（平台统计、轮播图、热门歌曲、歌手/专辑预览）、歌曲库（搜索 / 分类 / 歌手筛选、歌词、评分、评论 / 回复 / 点赞、授权歌曲下载）、歌手、专辑、登录 / 注册（图形验证码、游客一键登录、忘记密码重置码流程） |
| 个人中心（`/user`，需正式账号） | 我的收藏（歌曲 / 歌手 / 专辑三个分类）、我的歌单、播放历史、个人资料与修改密码；前台顶栏（登录后且非游客）提供站内消息铃铛：未读角标、消息列表、点击标记已读、全部已读，每 60 秒刷新未读数 |
| 管理后台（`/admin`，需管理员） | STUDIO 控制台（始终浅色）：总览、歌曲管理、歌手管理、专辑管理、评论审核、用户管理、**轮播图管理** |

- 默认夜间模式；点击顶部（或登录页右上角、后台顶栏）的「日间」按钮切换为白色日间主题，选择记录在 `localStorage`（`mp_mode`）中，刷新后保持。
- 登录页左侧海报与首页部分封面/唱片视觉在日间模式下保留深色装饰，其余页面背景、卡片、表单、弹窗、播放条均为浅色。

详细说明见 `frontend/README.md`。

### 8. 功能边界与预留内容

- **后端接口已提供、前端暂未开放页面**：
  - 音乐人认证申请与作品 / 专辑管理（`/api/user/musician-apply`、`/api/musician/**`），个人中心暂无音乐人工作台入口
  - 管理员的音乐人申请审核、分类管理、标签管理接口（`/api/admin/musician-applies`、`/api/admin/categories`、`/api/admin/tags`），后台导航暂无对应页面
  - 公开歌单接口（`/api/public/playlists`）已提供，前端暂未做独立「歌单广场」页面，歌单目前通过个人中心与「加入歌单」弹窗使用
- **预留表**：`notice`（公告）、`report`（举报）、`follow`（关注）、`operation_log`（操作日志）已在 `schema.sql` 与 `data.sql` 中，但后端暂无对应实体 / Mapper / 接口，前端也没有页面；`operation_log` 目前不会自动记录，`data.sql` 中为演示用静态数据
- **下载**：仅歌曲详情中标记为可下载（`is_downloadable=1`）的已上架歌曲支持下载；远程示例音频会重定向到源地址，前端会回退为新窗口打开
- **密码重置**：演示模式没有邮件服务，重置码通过 `demoCode` 字段直接返回前端展示，重置码存于内存（10 分钟有效、60 秒内不可重复获取、连续输错 5 次作废）

## 目录结构

```text
src/main/java/com/music/platform/
├── common/       统一响应、分页、异常处理、用户上下文、业务常量
├── config/       MVC/跨域/静态资源、JWT/文件/密码配置、管理员与游客初始化等
├── controller/   公开、用户、音乐人、管理端接口（27 个控制器）
├── dto/          请求参数
├── entity/       数据库实体（18 个）
├── interceptor/  登录鉴权与角色拦截器
├── mapper/       MyBatis-Plus Mapper
├── service/      业务接口及实现
├── utils/        JWT 工具
└── vo/           响应对象

src/main/resources/
├── application.yml
└── db/
    ├── schema.sql      建库建表脚本（v2 结构，全新安装）
    └── data.sql        全量演示数据脚本（覆盖 22 张表）

src/test/java/com/music/platform/service/impl/
└── PasswordResetServiceImplTest.java   密码重置流程单元测试（7 个用例）

frontend/          Vue 3 + Vite 前端（LUMEN 声屿，端口 5173）
backup/            升级前手工 SQL 备份（已被 .gitignore 忽略）
```

## 测试说明

- 后端现有 1 个单元测试类 `PasswordResetServiceImplTest`（密码重置流程，7 个用例），可执行 `mvn test` 运行
- 前端暂无自动化测试脚本，可用 `npm run build` 做构建冒烟检查

## 注意事项

- 本项目为仿真演示用途，`admin / admin123`、演示账号统一密码 `music123`、数据库默认密码和 JWT 默认密钥仅便于本地直接运行；若后续部署到公网，请修改默认密码、数据库密码和 JWT 密钥，并收紧跨域配置、移除密码重置的 `demoCode` 返回
- 演示歌曲使用 SoundHelix 公开示例 MP3，首页轮播图使用 `picsum.photos` 占位图，均需要联网加载；离线环境下音频无法播放、轮播图无法显示
- 文件上传默认目录为 `D:/music-platform/uploads`（见 `application.yml`），如目录不存在请自行创建或修改配置；上传文件通过 `/uploads/**` 访问
- 密码重置码与图形验证码保存在后端内存中，重启服务后失效，也不支持多实例部署
- 数据库结构变更直接维护在 `schema.sql` 中，暂无 Flyway / Liquibase 等迁移工具；升级已有数据库前请先手工备份
