# 外卖 Sky-Take-Out

## 技术栈

SpringBoot+Mysql+Vue3+WebSocket+Redis+ElementUI

## 环境搭建

- **前端**
  - Web文件夹下运行nginx.exe文件
- 小程序
  - 微信开发者工具打开 WeiXinApp 文件夹
- 后端
  - 更改sky-server里面的application-dev.yml文件内容
- 数据库
  - 运行sky_take_out.sql

## 项目截图

- ![image-20240426195901149](./image/image-20240426195901149.png)

- ![image-20240426195929170](./image/image-20240426195929170.png)
- ![image-20240426195959737](./image/image-20240426195959737.png)
- ![image-20240426200014740](./image/image-20240426200014740.png)
- ![image-20240426200102763](./image/image-20240426200102763.png)


# 看redis缓存
# docker exec -it redis redis-cli
# 看key
# keys *${key}*
# 看value
# get ${key}

# 库名 sky_take_out
# 启动项目
mvn -pl sky-server -am spring-boot:run
或者直接在sky-server执行mvn spring-boot:run

# 前端
cd D:\workspace\ry\pro2-cq\project-sky-admin-vue-ts
npm install --legacy-peer-deps
启动
$env:NODE_OPTIONS="--openssl-legacy-provider"
npm run serve