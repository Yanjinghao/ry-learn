# 点评后端

这里是自己写业务的地方。起步代码来自课程仓库的 `init` 分支：实体、Mapper、Controller 骨架已经在，登录、缓存、秒杀等业务要自己补。

完整实现只放在 `..\ref\hmdp`，卡住时打开同名类对照，不要在对照仓库里改代码。

## 本机约定

- 后端端口 **8082**。苍穹外卖继续用 8081，不用关。
- 前端页面端口 **8090**。浏览器请求 `/api/...`，Vue 开发服务去掉 `/api` 后转到 `http://127.0.0.1:8082`。
- 统一返回体是 `Result`：`success=true` 成功，失败看 `errorMsg`。登录令牌放在请求头 `authorization`。
- MySQL：`root / admin`，端口 3306，库名 `hmdp`。
- Redis：Docker 容器 `redis`，端口 6379，无密码。版本需要 6.2 以上，附近商户要用 `GEOSEARCH`。
- 探店图片存到 `D:\workspace\ry\pro3-dp\frontend\public\imgs\`。

## 启动

```powershell
docker start redis
docker exec redis redis-cli ping

cd D:\workspace\ry\pro3-dp\backend
mvn spring-boot:run
```

前端：

```powershell
cd D:\workspace\ry\pro3-dp\frontend
npm install
npm run serve
```

浏览器打开 http://localhost:8090 。

接口文档：后端启动后打开 http://localhost:8082/doc.html 。

## 导入数据库

`hmdp.sql` 不会自己建库。先建库再导入：

```powershell
mysql -uroot -padmin -e "CREATE DATABASE IF NOT EXISTS hmdp DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
cmd /c "mysql -uroot -padmin hmdp < D:\workspace\ry\pro3-dp\hmdp.sql"
```

脚本里有 `DROP TABLE`，这个库里原有的表会被删掉重建。不要在 `sky_take_out` 或 `week1_shop` 上运行。
