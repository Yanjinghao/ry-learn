# 第 11 天：达人探店

**目标：** 能打开发布页并保存笔记；能打开笔记详情；同一用户点赞可取消；详情页能看到最早点赞的人。  
**预计：** 3 小时  
**今天不写：** 关注、Feed。

## 仓库

- 对照：`ref\hmdp` 的 `BlogController`、`BlogServiceImpl`

## 做完应满足

- [ ] 登录后能上传图片并发布笔记
- [ ] `GET /blog/{id}` 返回笔记，并带上作者昵称、头像、当前用户是否点过赞
- [ ] 第一次点赞 `liked + 1`，再点一次取消，`liked - 1`
- [ ] 未登录点赞返回 401
- [ ] `GET /blog/likes/{id}` 返回最早点赞的若干用户
- [ ] 首页热门笔记也能显示当前用户是否点过赞

## 步骤

### 1. 先补详情查询

起步代码的 `BlogController` 没有 `GET /blog/{id}`，详情页现在打不开。  
新增这个接口，Service 里：

1. 按 id 查 `tb_blog`
2. 查作者，填 `name`、`icon`
3. 如果当前已登录，查 Redis 判断是否点过赞，填 `isLike`

`queryHotBlog` 也要给每条笔记补 `isLike`。没登录时 `isLike` 为 false。

### 2. 发布笔记

`POST /blog` 起步代码已经会保存。今天确认：

- 必须登录
- 图片先走 `POST /upload/blog`
- 图片落到 `frontend\public\imgs\`
- 发布成功后首页或「我的」能看到新笔记

如果上传失败，先检查 `SystemConstants.IMAGE_UPLOAD_DIR` 目录是否存在。

### 3. 点赞改成 Set

现在的 `PUT /blog/like/{id}` 只会 `liked + 1`，可以无限点。

改成：

1. 用 `blog:liked:笔记id` 这个 Set 保存点过赞的用户
2. `SISMEMBER` 判断当前用户是否已点赞
3. 没点过：数据库 `liked + 1`，`SADD`
4. 点过：数据库 `liked - 1`，`SREM`

数据库和 Redis 的顺序要固定。失败时至少不要出现 Redis 已记录、数据库没加一这种明显不一致。

### 4. 点赞排行改用 ZSet

Set 不能按时间排序。排行榜改用 ZSet：

- key 仍可用 `blog:liked:笔记id`
- member 是用户 id
- score 是点赞时间戳

点赞 `ZADD`，取消 `ZREM`。  
`GET /blog/likes/{id}` 用 `ZRANGE ... 0 4` 取最早 5 个用户，再按这个顺序查用户信息。返回顺序必须和 Redis 取出来的顺序一致。

如果第 3 步已经用 Set 做完，这一步要把结构换成 ZSet，并改掉 `isLike` 的判断，改成 `ZSCORE`。

### 5. 页面验收

1. 打开一篇已有笔记详情
2. 点赞后按钮高亮，数字加 1
3. 再点一次取消
4. 刷新后状态仍正确
5. 详情页能看到点赞用户头像

## 收工

明天做关注、取关和共同关注。前端会请求：

- `PUT /follow/{id}/{isFollow}`
- `GET /follow/or/not/{id}`
- `GET /follow/common/{id}`
