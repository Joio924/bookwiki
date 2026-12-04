# BookWiki · 海洋生物知识库

一个前后端分离的海洋生物科普内容管理与阅读系统：后台按「电子书 → 文档目录 → 富文本正文」三层组织资料，前台用分类导航、卡片列表和阅读页呈现给读者，阅读量、点赞量与每日趋势都会沉淀成可回溯的数据。

> 项目起点是课程实训的原始代码，界面、分类体系、角色权限、收藏与统计口径在这一版里做了重做与修正。

![首页](docs/screenshots/01-home.png)

## 功能

**读者侧**

- 分类导航：5 个类群 / 15 个二级分类，点分类即筛选卡片列表
- 卡片列表：封面、简介、文档数、阅读数、点赞数，支持按名称搜索（300ms 防抖）
- 阅读页：左侧文档目录树（总览 + 小节），右侧富文本正文，支持点赞
- 收藏：登录后可收藏 / 取消收藏，在「我的收藏」里集中查看
- 首页数据概览：总阅读、总点赞、今日阅读、点赞率、预计今日阅读、近 30 天趋势折线

**管理侧**（仅 `admin` 角色）

- 电子书管理：封面（上传）、名称、两级分类（级联选择）、简介
- 分类管理：两级分类树，有子分类时禁止删除
- 文档管理：目录树 + wangEditor 富文本编辑，父文档用树选择器，删除整枝
- 用户管理：账号、昵称、角色、重置密码

![阅读页](docs/screenshots/02-reader.png)

## 技术栈

| 层 | 选型 |
| --- | --- |
| 后端 | Spring Boot 2.6.8、MyBatis-Plus、MySQL 8、Redis、RocketMQ、WebSocket、AOP、雪花 ID |
| 前端 | Vue 3、TypeScript、Ant Design Vue 4、ECharts、wangEditor、Vuex、Vue Router、Axios |
| 构建 | Maven（JDK 17）、Vue CLI 5 |

## 目录结构

```
bookwiki/
├─ backend/          Spring Boot 服务（8088）
│  ├─ src/main/java/com/gec/bookwiki/{controller,service,mapper,entity,dto,req,resp,interceptor,job,config,util}
│  ├─ src/main/resources/{application.properties,mapper/*.xml}
│  └─ upload/        上传的封面图片（静态映射为 /image/**）
├─ frontend/         Vue 3 前端（8090）
│  ├─ src/{views,components,router,store,utils,styles}
│  └─ public/        index.html、md5.js、session-storage.js、favicon
└─ db/               演示数据与迁移脚本
```

## 本地运行

前置：JDK 17、Maven 3.6+、Node 16+、MySQL 8、Redis（RocketMQ 可选，见下）。

```bash
# 1. 建库并导入结构与演示数据（库名 obwiki，含 13 本电子书 / 78 篇文档 / 30 天快照 / 4 个账号）
mysql -uroot -p -e "create database if not exists obwiki default charset utf8mb4"
mysql -uroot -p --default-character-set=utf8mb4 obwiki < db/init.sql

# 2. 后端（默认连 localhost:3306/obwiki，账号密码可用 MYSQL_USER / MYSQL_PASSWORD 覆盖）
cd backend && mvn spring-boot:run

# 3. 前端
cd frontend && npm install && npm run serve
```

`db/` 下的其他脚本是这次改造的过程产物，可按需重放：

| 脚本 | 作用 |
| --- | --- |
| `init.sql` | 完整库（结构 + 数据），一条命令还原演示环境 |
| `role-and-category.sql` | 增加 `role` 字段、`favorite` 表，重建两级分类并重新归属电子书 |
| `demo-content-seed.sql` | 生成 13 本 × 6 篇的科普内容（`gen-content-seed.js` 的输出） |
| `demo-snapshot-seed.sql` | 补最近 30 天的阅读 / 点赞快照，让首页趋势图有数据 |

默认地址：前端 http://localhost:8090，后端 http://localhost:8088。

演示账号：`admin / 123456`（管理员）、`test / 123456`（普通用户）。

> 密码规则：前端 `hexMd5(密码 + KEY)`（KEY 在 `public/js/md5.js`），后端再 md5 一次入库，所以库里存的是双重 md5。

## 接口一览（节选）

| 模块 | 接口 |
| --- | --- |
| 分类 | `GET /category/all`、`POST /category/save`、`DELETE /category/delete/{id}` |
| 电子书 | `GET /ebook/list`、`POST /ebook/save`、`DELETE /ebook/delete/{id}` |
| 文档 | `GET /doc/all[/{ebookId}]`、`POST /doc/save`、`GET /doc/remove?ids=`、`GET /doc/vote/{id}` |
| 正文 | `GET /content/findContent/{id}` |
| 用户 | `POST /user/login`、`GET /user/logout/{token}`、`GET /user/list`、`POST /user/save`、`POST /user/resetPassword` |
| 收藏 | `GET /favorite/list`、`GET /favorite/ids`、`POST /favorite/toggle` |
| 统计 | `GET /ebookSnapshot/getStatistic`、`GET /ebookSnapshot/get30Statistic` |
| 上传 | `POST /upload`（返回 `/image/xxx.jpg`，由 `FileUploadConfig` 静态映射） |

所有接口统一返回 `CommonResp{success, message, content}`。

## 权限设计

三层校验，不只是隐藏按钮：

1. `LoginInterceptor`：校验请求头 `token` 在 Redis 中有效；
2. `AdminInterceptor`：写操作与用户管理接口校验 `role=admin`，否则返回 403；
3. 前端：路由 `meta.adminRequire` 守卫 + 按角色渲染导航。

## 几个实现细节（面试可讲）

- **点赞去重**：Redis key `DOC_VOTE_{id}_{ip}`，24 小时内同一 IP 只能点一次。
- **MQ 不可用降级**：点赞成功后发 `VOTE_TOPIC`，由消费者推 WebSocket；本地没装 RocketMQ 时 `convertAndSend` 会抛异常，代码里做了 try/catch 降级为直连 WebSocket，保证功能可用。
- **分类树只存 `parent_id`**：后端返回扁平列表，前端 `array2Tree` 组装两级菜单，避免多表查询。
- **快照统计**：定时任务每分钟写当日快照，首页取昨天与今天做差值，30 天趋势取增量。
- **雪花 ID**：`doc_id` / `ebook_id` 用雪花 ID，JS 侧处理要注意 `Number` 精度（脚本里用 BigInt 或字符串）。

## 截图

| 后台 | 收藏 |
| --- | --- |
| ![后台](docs/screenshots/03-admin-ebook.png) | ![收藏](docs/screenshots/04-favorites.png) |

## License

仅用于学习与个人作品展示，原始业务代码版权归课程实训提供方所有。
