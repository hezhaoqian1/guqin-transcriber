# 交互式古琴打谱辅助工具

面向古琴减字谱数字化整理、学习与校对场景的一体化辅助平台。系统围绕传统减字谱“识别门槛高、语义结构复杂、节奏信息留白、人工打谱效率低”的问题，构建了从谱面识别、结构化编辑、现代谱转写、知识检索、音频辅助到曲库管理的完整工作流。

本项目来源于毕业设计《交互式古琴打谱辅助工具的设计与实现》，采用前后端分离的 B/S 架构：用户端提供打谱与学习交互，管理端负责曲目、琴派、指法和定弦等基础数据维护，后端提供开放 API、权限管理和业务数据持久化能力。

## 在线演示

- 用户端：http://ypp.oksja.cn/
- 管理端：http://yppht.oksja.cn/

## 核心功能

### 谱面识别

支持上传减字谱图片或 PDF 文件，通过后端识别服务解析谱面内容，输出结构化谱字序列。识别结果包含减字字符、右手指法、弦序、左手指法、徽位、发音类型、音高信息和置信度，便于后续人工校对与编辑。

### 编辑与转写

提供三栏联动编辑界面：左侧展示减字谱序列，中间展示谱字语义结构树，右侧实时渲染简谱或五线谱。系统根据定弦方案、弦序、徽位和发音类型计算音高，并支持时值、拍号、速度配置，以及 TXT、JSON、MusicXML 等格式导出。

### 知识展示

将古琴领域知识结构化展示，包括右手/左手指法百科、十三徽位比例、琴派资料和定弦方案。该模块既面向学习者查询，也为谱面识别、音高映射和人工校对提供语义支撑。

### 音频打谱

基于浏览器音频分析能力，对上传音频或实时录音进行音高、起讫点、节拍和调式估计，生成可编辑的简谱草案。播放时根据时间轴高亮当前音符，用声学线索辅助解决减字谱节奏表达不明确的问题。

### 曲库管理

按山水、花木、送别、自然、人物、边塞、叙事、修身等主题组织古琴曲目，支持搜索、排序、收藏、曲目详情、版本信息和作品上传。曲库数据可与编辑器联动，形成从资源检索到打谱编辑的闭环。

## 技术架构

```text
┌─────────────────────────────────────────────────────────────┐
│ 用户端 musicFront-end                                        │
│ Vue 3 / Vue Router / Element Plus / Web Audio / SVG notation │
└───────────────────────────────┬─────────────────────────────┘
                                │ /api/guqin/*
┌───────────────────────────────▼─────────────────────────────┐
│ 后端 RuoYi-Vue                                                │
│ Spring Boot / Spring Security / JWT / MyBatis / Redis         │
│ 曲目、琴派、指法、定弦、识别开放 API                          │
└───────────────────────────────┬─────────────────────────────┘
                                │
┌───────────────────────────────▼─────────────────────────────┐
│ MySQL 数据库                                                   │
│ guqin_piece / guqin_piece_version / guqin_school              │
│ guqin_technique / guqin_tuning / guqin_tuning_string          │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│ 管理端 RuoYi-Vue3                                             │
│ Vue 3 / Element Plus / Pinia / Axios                          │
│ 面向后台数据维护与系统管理                                    │
└─────────────────────────────────────────────────────────────┘
```

## 技术亮点

- **减字谱结构化中间表示**：将谱字从普通字符串拆解为右手指法、弦序、左手指法、徽位、发音类型和音高信息，降低后续转写与校对复杂度。
- **基于定弦与十三徽位的音高映射**：内置正调、慢三弦、慢一三弦、紧五弦等定弦方案，并结合徽位比例与发音类型计算现代音高。
- **三栏联动编辑模型**：减字谱、语义结构树、现代谱视图保持实时同步，用户可以从符号、语义和音高三个层面校对打谱结果。
- **多模态辅助打谱**：谱面识别提供视觉符号序列，音频分析提供时间轴和节奏草案，二者共同降低人工打谱的认知负担。
- **标准化导出**：支持 JSON 保留结构化数据，支持 MusicXML 与通用制谱软件衔接，便于长期保存和后续加工。
- **前后端分离部署**：Nginx 托管静态资源并反向代理 API，用户端、管理端和后端服务可以独立构建和部署。

## 项目结构

```text
.
├── guqin-platform/
│   ├── musicFront-end/          # 用户端：古琴打谱、识别、曲库、知识与音频分析
│   ├── RuoYi-Vue/               # 后端：Spring Boot + RuoYi 业务服务
│   ├── RuoYi-Vue3/              # 管理端：Vue3 后台管理系统
│   ├── nginx_ypp.oksja.cn.conf  # 用户端 Nginx 部署示例
│   └── nginx_yppht.oksja.cn.conf# 管理端 Nginx 部署示例
└── README.md
```

## 快速启动

### 1. 后端服务

环境要求：

- JDK 8+
- Maven 3.6+
- MySQL 5.7+/8.0
- Redis

初始化数据库：

```bash
cd guqin-platform/RuoYi-Vue
mysql -u root -p < sql/ry_20250522.sql
mysql -u root -p < sql/quartz.sql
mysql -u root -p < sql/guqin.sql
```

配置数据库和 Redis。开源版本的敏感配置已改为环境变量占位，可通过环境变量覆盖：

```bash
export MYSQL_URL='jdbc:mysql://localhost:3306/yinpu?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8'
export MYSQL_USERNAME='root'
export MYSQL_PASSWORD='your-password'
export REDIS_HOST='localhost'
export REDIS_PORT='6379'
export REDIS_PASSWORD=''
export RUOYI_TOKEN_SECRET='replace-with-a-long-random-secret'
```

启动：

```bash
mvn clean install
mvn --pl ruoyi-admin spring-boot:run
```

默认后端端口为 `8089`。

### 2. 用户端

```bash
cd guqin-platform/musicFront-end
npm install
npm run dev
```

生产构建：

```bash
npm run build
```

用户端接口统一请求 `/api/guqin/*`，本地联调时可在 Vite 或 Nginx 中代理到后端服务。

### 3. 管理端

```bash
cd guqin-platform/RuoYi-Vue3
npm install
npm run dev
```

生产构建：

```bash
npm run build:prod
```

管理端默认通过 `/prod-api` 访问后端。

## 主要接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/guqin/pieces/all` | 获取全部曲目 |
| `GET` | `/api/guqin/pieces/{pieceId}` | 获取曲目详情 |
| `POST` | `/api/guqin/piece` | 上传/新增曲目 |
| `GET` | `/api/guqin/schools` | 获取琴派列表 |
| `GET` | `/api/guqin/techniques` | 获取指法列表 |
| `GET` | `/api/guqin/tunings` | 获取定弦方案 |
| `POST` | `/api/guqin/recognition/analyze` | 上传谱面并返回识别结果 |

## 数据模型

核心业务表：

- `guqin_piece`：曲目基础信息
- `guqin_piece_version`：曲目版本与琴派来源
- `guqin_school`：琴派资料
- `guqin_technique`：右手/左手指法百科
- `guqin_tuning`：定弦方案
- `guqin_tuning_string`：定弦下七根弦的散音、唱名和音名

识别结果在后端以 VO 形式返回，核心结构包括：

- `GuqinRecognitionResultVo`：文件信息、识别模式、提示、识别序列
- `GuqinRecognitionCharVo`：单个谱字结果
- `GuqinRecognitionComponentVo`：右手指法、弦序、左手指法、徽位、发音类型
- `GuqinRecognitionPitchVo`：唱名、音名、MIDI 编号

## 部署说明

仓库提供了 Nginx 配置示例：

- `guqin-platform/nginx_ypp.oksja.cn.conf`：用户端站点，静态资源目录为 `/www/wwwroot/ypp.oksja.cn/dist`，`/api/` 代理到后端。
- `guqin-platform/nginx_yppht.oksja.cn.conf`：管理端站点，静态资源目录为 `/www/wwwroot/yppht.oksja.cn/dist`，`/prod-api/` 代理到后端。

Vue Router 使用 history 模式，部署时需要配置：

```nginx
location / {
    try_files $uri $uri/ /index.html;
}
```

## 论文背景

古琴传统减字谱以高度抽象的文字组合记录演奏动作，主要表达指法、弦序和徽位，而节奏信息存在较多留白。传统打谱需要在纸质谱本、文字注解、录音资料和通用制谱工具之间反复切换，学习与整理成本较高。

本系统尝试通过软件工程方式整合图像识别、音频辅助、结构化知识和交互式编辑能力，为古琴非遗资源的数字化整理、标准化保存和学习传播提供一个可运行的工程原型。

## License

本项目基于 RuoYi 生态进行二次开发，遵循 MIT License 开源。详见各子项目中的 `LICENSE` 文件。
