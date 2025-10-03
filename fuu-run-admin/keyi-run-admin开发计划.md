# `keyi-run` 项目开发计划 (基于实际后端API)

## 1. 项目概述

*   **项目名称:** keyi-run
*   **项目类型:** 网页管理端后台系统
*   **目标:** 基于 `fuu-run-admin` 项目骨架，开发一个前端管理界面，对接 `/Users/luobowen/Documents/fuu-run-/fuu-run` 项目中 `fuu-admin` 模块提供的管理端API。

## 2. 技术栈 (继承自 `fuu-run-admin`)

*   **前端框架:** `@umijs/max`
*   **编程语言:** TypeScript
*   **UI 库:** `antd`, `@ant-design/pro-components`, `@ant-design/charts`, `@ant-design/icons`
*   **状态管理:** Umi Max `model` / `initialState` / `useModel`
*   **网络请求:** Umi Max `request` 插件
*   **构建工具:** `pnpm`, `@umijs/max` 内置
*   **代码规范:** ESLint, Prettier, Husky, Lint-staged
*   **API 文档:** OpenAPI (Swagger) - 如果后端提供

## 3. 后端API分析与前端功能模块映射

根据搜索到的 Controller 信息，后端API主要包含以下几个方面，前端管理端应提供相应的界面进行管理：

*   **系统管理 (System - `/system`):**
    *   **用户管理 (PC用户 - `/system/userpc`):** `/list`, `/add`, `/update`, `/delete` 等
    *   **用户管理 (微信用户 - `/system/userwx`):** (具体API路径未搜索到，但存在控制器)
    *   **配置管理 (OSS配置 - `/system/oss/config`):** `/list`, `/get/{id}`, `/add`, `/edit`, `/delete`
    *   **系统信息 (系统配置 - `/system/system`):** `/monitor`, `/config/edit`, `/perms/list`, `/perms/{userType}`, `/roleperms/handle`, `/perms/add`
    *   **个人资料 (Profile - `/system/profile`):** `/bindEmail`, `/sendEmailCode`, `/bindPhone`, `/canReqPhone`
*   **订单管理 (Order - `/order`):**
    *   **订单管理 (Order - `/order/order`):** `/list/hall`, `/list/user`, `/detail/{id}`, `/cancel`, `/complete`, `/accept`, `/delivery`, `/refund`, `/payAgain/{id}`, `/phone/{id}`, `/updateImages`
    *   **标签管理 (Tag - `/order/tag`):** `/list`, `/list/user`, `/add` (可能包含更新/删除)
    *   **申诉管理 (Appeal - `/order/appeal`):** (控制器存在，API未搜索到)
    *   **聊天管理 (Chat - `/order/chat`):** (控制器存在，API未搜索到)
*   **支付管理 (Payment - `/payment`):**
    *   **资金管理 (Money - `/payment`):** `/withdraw/page`, `/wallet/curr`, `/wallet/page`, `/capital/list`, `/recode`, `/recode/last`
    *   **支付回调 (Notify - `/notify`):** `/payNotify`, `/refundNotify` (此为后端内部接口，前端无需直接管理)
*   **通知/日志 (待定):** 可能存在其他未列出的日志或通知管理接口。

## 4. 前端开发计划

*   **阶段一: 项目初始化 (1-2 天)**
    *   复制 `fuu-run-admin` 项目结构，重命名为 `keyi-run-admin`。
    *   更新 `package.json`, `title`, `config/config.ts` (修改 `title`, `proxy` 指向实际后端API地址，例如 `http://localhost:8080`)。
    *   安装依赖 (`pnpm install`)。

*   **阶段二: 框架与基础功能开发 (2-3 天)**
    *   配置路由 (`config/routes.ts`)，根据后端API模块设计菜单和页面路由，如 `/system/userpc`, `/system/ossconfig`, `/order/list`, `/payment/wallet` 等。
    *   实现权限逻辑 (`access.ts`, `app.tsx`)。
    *   配置国际化 (`locales`)。
    *   设置全局状态 (`app.tsx`)。
    *   开发基础布局 (`src/layouts`)。
    *   实现登录/登出页面 (可能需要对接后端的登录API，如果后端有提供)。

*   **阶段三: 核心功能模块开发 (重点) (8-15 天)**
    *   **系统管理模块:**
        *   **PC用户管理页:** 实现 `/system/userpc` 相关的列表、增删改查、搜索、分页功能。使用 `ProTable` 和 `ProForm`。
        *   **微信用户管理页:** (基于控制器，推测API路径和功能)。
        *   **OSS配置管理页:** 实现 `/system/oss/config` 相关的列表、增删改查功能。
        *   **系统设置页:** 实现 `/system/system` 相关配置修改功能。
        *   **个人资料页:** 实现 `/system/profile` 相关的绑定邮箱、绑定手机等功能。
    *   **订单管理模块:**
        *   **订单列表页:** 实现 `/order/order` 的 `/list/hall` 和 `/list/user` 功能，支持不同状态筛选、详情查看。
        *   **订单详情页:** 实现 `/order/order/detail/{orderId}` 功能。
        *   **标签管理页:** 实现 `/order/tag` 的列表、添加功能。
        *   **申诉/聊天管理页:** (根据具体API开发)。
    *   **支付管理模块:**
        *   **钱包/资金流水页:** 实现 `/payment/wallet/page`, `/payment/capital/list`, `/payment/recode/last` 等功能。

*   **阶段四: 联调、优化与测试 (2-4 天)**
    *   与后端API进行详细联调，确保所有功能按预期工作。
    *   根据实际接口返回数据调整前端UI和交互逻辑。
    *   进行UI/UX优化，修正样式和细节问题。
    *   进行功能测试。

*   **阶段五: 部署准备 (1-2 天)**
    *   配置生产环境构建脚本和代理。
    *   执行构建 (`npm run build`)。
    *   确认部署流程。

## 5. 时间估算

*   **总计:** 预计 14 - 26 个工作日 (未包含后端API开发时间、等待联调和复杂问题修复时间)。
*   **影响因素:** API复杂度、前端UI设计需求、联调效率、团队协作。

## 6. 关键点

*   **API对接:** 严格按照 `fuu-run/fuu-admin` 中发现的API路径和方法进行前端开发。
*   **UI组件复用:** 继续使用 `@ant-design/pro-components` (如 `ProTable`, `ProForm`) 加速开发。
*   **权限管理:** 根据后端权限设计，实现相应的前端权限控制。
*   **数据交互:** 利用 `ahooks` 的 `useRequest` 和 Umi 的 `request` 插件管理数据请求状态。