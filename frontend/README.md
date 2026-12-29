# 前端工程（Vue 3 + Vite）

`frontend` 是 Vue 单页应用，统一为 **LUMEN 声屿** 一套界面，支持 **夜间 / 日间一键切换**（夜间默认：暗色聆听室；日间：白底深字主题；管理后台固定为浅色 STUDIO 控制台），对接后端 `http://localhost:8080` 的 REST API。

主要能力：发现首页（统计、轮播图、热门歌曲、歌手 / 专辑预览）、歌曲库（筛选、歌词、评分、评论 / 回复 / 点赞、授权歌曲下载）、歌手、专辑、登录 / 注册 / 游客登录 / 忘记密码重置码流程、个人中心（收藏歌曲 / 歌手 / 专辑、歌单、播放历史、个人资料与修改密码）、站内消息铃铛、管理后台（含轮播图管理）。

## 技术栈

- Vue 3（`<script setup>`）
- Vite 6
- Vue Router 4
- Pinia
- Axios

## 启动方式

先确保后端已启动（默认 `http://localhost:8080`），然后：

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`。

> 如果本机环境变量为 `NODE_ENV=production` 或 npm 配置了忽略开发依赖，`npm install` 可能不会安装 Vite，此时改用 `npm install --include=dev`。

Vite 开发服务器已配置代理：

- `/api` → `http://localhost:8080`
- `/uploads` → `http://localhost:8080`

所以前端代码统一使用相对路径 `/api/...`，无需修改跨域配置。

生产构建：

```bash
npm run build
npm run preview
```

构建产物位于 `frontend/dist/`，部署时需要把 `/api`、`/uploads` 反向代理到后端，并为 `createWebHistory` 配置回退到 `index.html`。

## 页面与路由

| 路由 | 页面 | 说明 |
| --- | --- | --- |
| `/` | 发现首页 | 平台统计、首页轮播图（自动轮播，支持上一张 / 下一张 / 圆点切换，按 `linkType` 跳转歌曲详情或外部链接）、热门歌曲、歌手与专辑预览 |
| `/songs` | 歌曲库 | 搜索 / 分类 / 歌手筛选、分页、播放、收藏、加入歌单；歌曲详情含歌词、评分、评论 / 回复 / 点赞、授权歌曲下载（仅 `isDownloadable=1` 的歌曲可点击） |
| `/artists` | 歌手 | 搜索、查看歌手歌曲 |
| `/albums` | 专辑 | 查看专辑歌曲 |
| `/login` | 登录 / 注册 / 游客登录 / 忘记密码 | 正式账号登录需填写图形验证码；注册成功后回到登录页填写验证码登录（演示管理员 `admin / admin123` 可一键填入）；点击「游客登录 · 先逛逛」可免注册一键以游客身份进入（只读：仅浏览与试听）；「忘记密码」凭用户名 + 图形验证码获取 6 位重置码（演示模式直接展示并可一键填入），再设置新密码 |
| `/user` | 个人中心（需正式账号） | 我的收藏（歌曲 / 歌手 / 专辑三个分类）、我的歌单、播放历史、个人资料与修改密码 |
| `/admin` | 管理后台（需管理员） | STUDIO 总览、歌曲管理、歌手管理、专辑管理、评论审核、用户管理、轮播图管理、文件上传 |

全部页面共用同一套布局与设计系统，路由守卫统一处理登录与管理员 / 游客权限。

前台顶栏在登录后且非游客时显示**消息铃铛**（`MessageBell`）：未读角标、消息列表（系统 / 审核 / 公告）、分页加载更早消息、点击单条标记已读、全部已读，并每 60 秒刷新未读数量。

## 日间 / 夜间模式

- 默认 **夜间**：暗色聆听室（即原本的深色界面）。
- 点击顶部导航栏、登录页右上角或后台顶栏的「日间」按钮，即可一键切换为 **日间**（白色主题）；按钮显示当前可切换到的模式（日间显示月亮 +「夜间」，夜间显示太阳 +「日间」）。
- 模式记录在 `localStorage`（`mp_mode`），入口脚本在挂载前写入 `html[data-mode]`，避免刷新闪屏。
- 实现方式：`styles/theme.css` 定义夜间与日间两套语义变量（`--bg / --surface / --text / --accent / --header-bg` 等）及 `html[data-mode="day"]` 覆盖；`styles/day.css` 补充登录页、用户中心头图等少量仍写死深色的结构块。登录页左侧海报视觉在日间下保留深色装饰。
- 管理后台（STUDIO）本身为浅色控制台，不随模式变色，但后台顶栏的切换按钮会同步切换前台日间 / 夜间并持久化。

## 目录结构

```text
frontend/
├── index.html
├── package.json
├── vite.config.js
└── src/
    ├── api/                  Axios 实例与接口封装（auth / public / user / admin）
    ├── components/           通用组件（品牌标识 BrandMark、封面 CoverArt、播放条 PlayerBar、歌曲行 TrackRow、
    │                         弹窗 BaseModal / ConfirmHost、分页 Pager、上传 UploadField、歌单选择 PlaylistPicker、
    │                         消息铃铛 MessageBell、评分 Stars、均衡器 EqualizerBars、空状态 EmptyState、
    │                         提示宿主 ToastHost、ModeToggle 日夜切换、Icon 等）
    ├── layouts/              MainLayout（前台，含消息铃铛）与 AdminLayout（STUDIO 后台，含 7 个管理入口）
    ├── views/                页面视图（Home / Songs / Artists / Albums / Login / UserCenter）
    │   └── admin/            后台视图（总览、歌曲、歌手、专辑、评论审核、用户、轮播图）
    ├── router/               路由与登录 / 管理员 / 游客守卫
    ├── stores/               auth / favorite / player / ui / mode（夜间 / 日间模式）等共享状态
    ├── styles/               theme.css（设计系统 + 日夜变量）、day.css（日间补充覆盖）、admin.css（STUDIO 后台）
    ├── utils/                格式化、封面绘制、弹层、提示、下载（download.js）等工具
    ├── App.vue               统一入口：router-view + 全局提示宿主
    ├── main.js
    └── style.css             全局最小基础样式
```

## 说明

- 播放器使用浏览器 `HTMLAudioElement`，底部播放条控制播放队列、进度与音量，跨页面切换时播放不中断。
- 歌曲播放满 30 秒后，前端向 `POST /api/public/songs/{id}/play` 上报 `{ playDuration }`，后端据此累加播放量并记录播放历史（切歌后重新计时）。
- 角色分为普通用户（`USER`）、认证音乐人（`MUSICIAN`）、游客（`GUEST`）、管理员（`ADMIN`）。**游客模式**：登录页一键进入，导航显示「GUEST」标识，仅可浏览、查看评论与试听；收藏、歌单、评分、评论与点赞、下载等按钮会提示先登录正式账号，个人中心 / 管理后台会引导到登录页；游客不显示消息铃铛；游客可在头像菜单中「登录 / 注册正式账号」升级为正式用户或「退出游客模式」。
- 评论提交后需管理员审核通过才会公开显示，评论列表按「顶级评论 + 回复」两级展示，登录用户可回复与点赞。
- 收藏状态由 Pinia 维护，登录后自动同步，支持歌曲 / 歌手 / 专辑三种目标类型。
- **歌曲下载**：仅歌曲详情中 `isDownloadable === 1` 的歌曲可下载；`utils/download.js` 携带 token 请求 `/api/user/songs/{id}/download`，本地音频保存为文件，远程音频（如 SoundHelix 示例 MP3）因跨域无法直接读取，会回退为新窗口打开原地址。
- **站内消息**：`MessageBell` 调用 `/api/user/messages`、`/unread-count`、`/{id}/read`、`/read-all`，用于展示系统通知、审核结果、公告等消息。
- **首页轮播图** 来自 `GET /api/public/banners`；管理员可在 `/admin/banners` 维护标题、图片地址、跳转类型（不跳转 / 歌曲详情 / 外部链接）、排序与启用状态。演示数据的轮播图使用 `picsum.photos` 占位图，需要联网加载。
- 管理员上传的音频 / 图片保存在后端 `application.yml` 配置的 `file.upload-dir` 目录，通过 `/uploads/**` 访问。
- 前端**暂未提供页面**的能力：音乐人认证申请与作品 / 专辑管理（`/api/user/musician-apply`、`/api/musician/**`）、公开歌单广场（`/api/public/playlists`）、管理员的音乐人审核 / 分类管理 / 标签管理（`/api/admin/musician-applies`、`/api/admin/categories`、`/api/admin/tags`）；`notice / report / follow / operation_log` 为预留表，暂无前端页面。
- 前端暂无自动化测试与 lint 脚本，可用 `npm run build` 做构建冒烟检查。
