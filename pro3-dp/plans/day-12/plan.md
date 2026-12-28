# 第 12 天：关注、取关、共同关注

**目标：** 登录用户可以关注或取关博主。博主页能显示是否已关注，以及共同关注列表。  
**预计：** 3 小时  
**今天不写：** Feed 推送、滚动分页。

## 仓库

- 对照：`ref\hmdp` 的 `FollowController`、`FollowServiceImpl`

## 做完应满足

- [ ] `PUT /follow/{id}/true` 关注成功，`tb_follow` 多一行
- [ ] `PUT /follow/{id}/false` 取关成功，对应行被删掉
- [ ] 不能关注自己
- [ ] `GET /follow/or/not/{id}` 返回当前是否已关注
- [ ] `GET /follow/common/{id}` 返回共同关注的用户
- [ ] Redis 里当前用户的关注集合与数据库一致

## 步骤

### 1. 补 Follow 接口

起步代码的 `FollowController` 是空的。按前端实际请求补三个接口：

- `PUT /follow/{followUserId}/{isFollow}`
- `GET /follow/or/not/{followUserId}`
- `GET /follow/common/{id}`

这些接口都要登录。

### 2. 关注和取关同时写库和 Redis

关注：

1. 当前用户 id 从 `UserHolder` 取
2. 写入 `tb_follow`
3. `SADD follows:用户id 对方id`

取关做相反操作。

数据库是最终记录，Redis Set 是为了后面求共同关注。两边都要改。

### 3. 是否关注

`SISMEMBER follows:当前用户 对方id`  
如果 Redis 还没有这个集合，可以回源数据库再回填。今天至少保证：刚关注完再查询，结果是 true。

### 4. 共同关注

当前用户的关注集合，和对方的关注集合求交集：

```text
SINTER follows:我 follows:对方
```

把交集里的用户 id 查成 `UserDTO` 列表返回。页面上会显示共同关注的头像和昵称。

### 5. 页面验收

1. 登录后打开别人的主页 `/other-info`
2. 点关注，按钮状态变化
3. 刷新后仍显示已关注
4. 如果双方有共同关注的人，列表不为空
5. 取关后状态恢复

可用种子用户：先登录 `13686869696`，再去看另一个用户。

## 收工

明天做 Feed：关注的人发笔记后，粉丝收件箱能刷到。前端关注页请求的是：

`GET /blog/of/follow?lastId=...&offset=...`
