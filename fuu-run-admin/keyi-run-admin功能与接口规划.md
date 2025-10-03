# `keyi-run` 管理端功能与接口规划

## 1. 项目目标

开发一个功能完善的网页管理后台，用于管理 `keyi-run` 项目的各项业务数据和系统配置。

## 2. 核心功能模块与对应接口

### 2.1 系统管理
*   **功能:** 管理PC端和微信端用户信息、系统配置、文件存储配置。
*   **主要接口:**
    *   `/system/userpc` (用户管理): `GET /list`, `POST /add`, `PUT /{id}` (更新), `DELETE /{id}`
    *   `/system/userwx` (微信用户管理): (控制器存在，具体接口待查)
    *   `/system/oss/config` (OSS配置管理): `GET /list`, `GET /{ossConfigId}`, `POST`, `PUT`, `DELETE`
    *   `/system/system` (系统配置): `GET /monitor`, `PUT /config/edit`, `GET /perms/list`, `POST /roleperms/handle`
    *   `/system/profile` (个人资料 - 管理员): `POST /bindEmail`, `GET /sendEmailCode`, `GET /bindPhone`

### 2.2 订单管理
*   **功能:** 查看、筛选、操作订单，管理订单标签。
*   **主要接口:**
    *   `/order/order` (订单管理): `GET /list/hall`, `GET /list/user`, `GET /detail/{orderId}`, `POST /cancel`, `POST /complete`, `GET /accept`, `GET /delivery`, `GET /refund`
    *   `/order/tag` (标签管理): `GET /list`, `POST /add`, `PUT /{id}`, `DELETE /{id}` (推测)
    *   `/order/appeal` (申诉管理): (控制器存在，具体接口待查)

### 2.3 支付与资金管理
*   **功能:** 查看资金流水、钱包信息。
*   **主要接口:**
    *   `/payment` (资金管理): `GET /wallet/page`, `GET /wallet/curr`, `GET /capital/list`, `GET /recode/last`

### 2.4 数据统计与监控 (待定)
*   **功能:** 查看系统监控信息、业务统计数据。
*   **主要接口:**
    *   `/system/system/monitor` (系统监控): `GET /monitor`
    *   (可能有其他统计相关接口)

## 3. 技术实现

*   **前端框架:** `@umijs/max`
*   **UI 组件库:** `Ant Design` 及其 `Pro` 系列组件
*   **开发语言:** TypeScript
*   **对接后端:** `/Users/luobowen/Documents/fuu-run-/fuu-run` 项目中 `fuu-admin` 模块提供的管理端API

## 4. 预期效果

提供一个直观、高效、易用的管理界面，方便运营和管理人员对 `keyi-run` 项目的各个业务环节进行有效监控和操作。