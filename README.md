# 放轻松 fangQingSong · 心理健康小程序平台

> uni-app 小程序 + Spring Boot 后端 + 教师端 + 管理后台的情绪服务平台

## 简介
面向大学生的心理健康平台：uni-app 小程序前端 + Spring Boot 后端完整版 + 教师端（前后端）+ 管理后台 + 情绪服务。

## 功能与内容
- 学生端小程序（情绪记录、测评、内容）
- Spring Boot 后端与教师端
- 管理后台
- 情绪服务与 AI 接口

## 技术栈
uni-app、Vue、Spring Boot、MySQL、DeepSeek

## 目录结构
```text
fangqingsong/
├── backend/
├── components/
├── fqs_Teacher/
├── pages/
├── static/
├── utils/
├── .gitignore
├── androidPrivacy.json
├── App.vue
├── index.html
├── main.js
├── manifest.json
├── package-lock.json
├── package.json
├── pages.json
├── uni.promisify.adaptor.js
├── uni.scss
```

## 运行说明
后端各 Spring Boot 工程 mvn spring-boot:run；小程序用 HBuilderX 运行

## 备注
已剔除 zip 打包件、node_modules 与构建产物；数据库口令与 API Key 已脱敏。
本仓库由本地项目整理后上传：已剔除 node_modules、虚拟环境、构建产物、模型权重、数据库等大文件，敏感配置（.env、API Key、口令）已移除或脱敏。
