# 图书借阅系统运行说明

## 目录结构

- backend：SpringBoot 后端代码
- frontend：Vue 前端代码
- database：MySQL 数据库脚本
- docs：课程设计报告

## 数据库初始化

使用 MySQL 执行：

```sql
source database/init.sql;
```

也可以复制 `database/init.sql` 中的内容到 MySQL 客户端执行。

## 后端运行

1. 修改 `backend/src/main/resources/application.yml` 中的 MySQL 用户名和密码。
2. 进入 `backend` 目录。
3. 执行：

```bash
mvn spring-boot:run
```

后端默认地址：`http://localhost:8080`。

## 前端运行

进入 `frontend` 目录后执行：

```bash
npm.cmd install
npm.cmd run dev
```

前端默认地址：`http://localhost:5173`。

## 测试账号

- 用户名：admin
- 密码：123456
- 角色：管理员

## 说明

如果 PowerShell 提示 npm 脚本执行策略受限，请使用 `npm.cmd`，不要直接使用 `npm`。
