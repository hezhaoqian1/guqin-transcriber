# guqin-admin

古琴数字化平台管理后台，面向运营与内容管理人员，负责曲目、琴派、指法、定弦及基础系统配置的可视化维护。

## 项目简介

本项目基于 RuoYi-Vue3 二次开发，提供后台管理控制台，覆盖权限菜单、内容录入、数据维护、运营管理与平台配置等管理场景。

## 技术栈

- Vue 3
- Vite
- Element Plus
- Pinia
- Vue Router
- Axios
- RuoYi-Vue3

## 关联仓库

| 仓库 | 说明 |
| --- | --- |
| [guqin-backend](https://github.com/jiangyi3265/guqin-backend) | 后端服务，提供统一 API、权限、业务数据管理 |
| [guqin-admin](https://github.com/jiangyi3265/guqin-admin) | 管理后台，面向运营与内容维护 |
| [guqin-app](https://github.com/jiangyi3265/guqin-app) | 用户端，面向古琴学习、打谱与内容展示 |

## 快速启动

### 1. 环境准备

- Node.js 18+
- npm 9+

### 2. 安装依赖

```bash
npm install
```

### 3. 启动开发环境

```bash
npm run dev
```

### 4. 生产构建

```bash
npm run build:prod
```

联调时请确保 `guqin-backend` 已完成本地启动，并检查 `.env.development` 中的接口地址配置。

## 简历描述

可用于简历中的项目表述：

> 负责古琴数字化平台管理后台开发，基于 Vue 3 + Vite + Element Plus 构建运营控制台，实现曲目、琴派、指法、定弦等内容管理模块，并与 Spring Boot 后端完成权限、接口和数据联调。
