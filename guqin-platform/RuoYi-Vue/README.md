# guqin-backend

古琴数字化平台后端服务，提供管理后台与用户端所需的认证授权、内容管理、曲目资料、琴派信息、指法知识、定弦配置等 API 能力。

## 项目简介

本项目基于 RuoYi 分离版二次开发，围绕古琴内容管理与数字化展示场景，承载后台管理、业务数据维护、文件上传、权限控制和基础系统能力。

## 技术栈

- Java 8
- Spring Boot 2.5
- Spring Security
- JWT
- MyBatis
- MySQL
- Redis
- Maven
- RuoYi

## 关联仓库

| 仓库 | 说明 |
| --- | --- |
| [guqin-backend](https://github.com/jiangyi3265/guqin-backend) | 后端服务，提供统一 API、权限、业务数据管理 |
| [guqin-admin](https://github.com/jiangyi3265/guqin-admin) | 管理后台，面向运营与内容维护 |
| [guqin-app](https://github.com/jiangyi3265/guqin-app) | 用户端，面向古琴学习、打谱与内容展示 |

## 快速启动

### 1. 环境准备

- JDK 8
- Maven 3.6+
- MySQL 5.7+/8.0
- Redis

### 2. 初始化数据库

- 导入 `sql` 目录下脚本
- 根据本地环境修改 `ruoyi-admin/src/main/resources/application-druid.yml`
- 按需修改 `ruoyi-admin/src/main/resources/application.yml`

### 3. 启动项目

```bash
mvn clean install
mvn --pl ruoyi-admin spring-boot:run
```

默认启动后端管理服务后，可配合 `guqin-admin` 与 `guqin-app` 进行联调。

## 简历描述

可用于简历中的项目表述：

> 负责古琴数字化平台后端服务开发，基于 Spring Boot + Spring Security + MyBatis 搭建权限认证与业务中台，完成曲目、琴派、指法、定弦等核心模块建设，支撑管理后台与用户端的统一 API 服务。
