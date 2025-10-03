# Keyi-Run 校园跑腿服务平台软件开发计划 (管理端)

## 1. 项目概述

### 1.1 项目背景
Keyi-Run 校园跑腿服务平台是一个为校园用户提供便捷跑腿服务的平台。需要支持商家参与，形成消费者、跑腿员、商家三方交互的商业模式。

根据合同要求，本软件提供外卖代取、快递代取、食堂代送、代取文件等服务，支持多站点运营，适合校园内大众使用。同时提供智能调度、实时追踪等功能，为送货人以及使用者带来便利。系统预计开发打印系统，适配微信的第三方支付系统，接入高德导航API，具备完整流水系统，方便统计，并具有隐私保护系统，防止用户信息泄露。

### 1.2 设计目标
1. 实现商家入驻和管理功能
2. 支持商家发布商品和服务
3. 实现消费者直接向商家下单，委派跑腿员接单的功能
4. 支持跑腿员为商家配送商品
5. 实现消费者与跑腿员c2c代送代取等跑腿服务
6. 支持三方资金结算机制
7. 保证系统的可扩展性和稳定性
8. 满足合同规定的各项功能需求
9. 开发功能完善的网页管理后台，实现对用户、商家、跑腿员、订单、资金、系统配置等核心模块的统一管理。

## 2. 系统架构设计

### 2.1 整体架构
项目采用前后端分离的微服务架构，管理端作为独立的前端应用，通过API与后端服务交互。

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐   ----------------
│   消费者端        │    │   商家端        │    │   跑腿员端      │    ｜   管理员端      ｜
│  (Uni-app)      │    │  (Uni-app)      │    │  (Uni-app)      │  ｜   （网页Web）   ｜
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘   ----------------
          │                      │                      │
          └──────────────────────┼──────────────────────-────────────────
                                 │
                    ┌────────────▼────────────┐
                    │      API Gateway        │
                    └────────────┬────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         │                       │                       │
┌────────▼────────┐    ┌────────▼────────┐    ┌────────▼────────┐
│   用户服务      │    │   订单服务      │    │   支付服务      │
│ (fuu-system)    │    │ (fuu-order)     │    │ (fuu-payment)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌────────────▼────────────┐
                    │        数据库           │
                    │    (MySQL + Redis)      │
                    └─────────────────────────┘
```

### 2.2 技术栈

#### 2.2.1 管理端技术栈
- **框架**: Umi Max 4.1.1 (基于 Ant Design Pro)
- **语言**: TypeScript 5.3.3
- **UI库**: Ant Design 5.13.2, @ant-design/pro-components, @ant-design/charts
- **构建工具**: pnpm
- **代码规范**: ESLint, Prettier

## 3. 管理端模块设计与功能实现

### 3.1 系统主要模块

根据合同要求和系统设计，管理端主要包含以下核心模块：

#### 3.1.1 用户与权限管理
管理平台所有用户（消费者、商家、跑腿员）及其权限。

主要功能包括：
- **PC用户管理**:
  - 新增PC用户：`POST /system/userpc/add`
  - 编辑PC用户：`PUT /system/userpc/edit`
  - 重置PC用户密码：`PUT /system/userpc/resetPwd/{uId}`
  - 删除PC用户：`DELETE /system/userpc/{uIds}`
  - PC用户列表：`GET /system/userpc/list`
- **小程序用户管理**:
  - 编辑小程序用户权限：`PUT /system/userwx/edit`
  - 小程序用户列表：`GET /system/userwx/list`
- **权限管理**:
  - 权限树列表：`GET /system/system/perms/list`
  - 指定角色权限列表：`GET /system/system/perms/{userType}`
  - 角色权限分配：`POST /system/system/roleperms/handle`
  - 新增权限点：`POST /system/system/perms/add`
  - 删除权限点：`DELETE /system/system/perms/del`

#### 3.1.2 校区与区域管理
管理平台运营的校区及校区内的区域。

主要功能包括：
- **校区管理**:
  - 新增校区：`POST /address/school/add`
  - 编辑校区：`PUT /address/school/edit`
  - 校区列表：`GET /address/school/list`
  - 校区详情：`GET /address/school/{id}`
- **区域管理**:
  - 新增校区区域：`POST /address/region/add`
  - 编辑校区区域：`PUT /address/region/edit`
  - 校区区域列表：`GET /address/region/list/{schoolId}`
  - 校区区域通用列表：`GET /address/region/list/user`
  - 删除校区区域：`DELETE /address/region/{schoolRegionIds}`

#### 3.1.3 订单监管
查看和处理所有订单状态，确保服务流程正常。

主要功能包括：
- **订单列表与详情**:
  - 大厅订单列表：`GET /order/order/list/hall`
  - 指定用户订单列表：`GET /order/order/list/user`
  - 订单详情：`GET /order/order/detail/{orderId}`
- **订单操作**:
  - 新建订单：`POST /order/order/add` (用于系统干预或测试)
  - 补发支付：`GET /order/order/payAgain/{orderId}`
  - 订单退款：`GET /order/order/refund`
  - 取消订单：`POST /order/order/cancel`
  - 取消前置检查：`GET /order/order/cancelbefore/{orderId}`
  - 跑腿员接单：`GET /order/order/accept/{orderId}` (用于系统干预)
  - 跑腿员配送：`GET /order/order/delivery/{orderId}` (用于系统干预)
  - 完成订单：`POST /order/order/complete` (用于系统干预)
  - 补充凭证：`POST /order/order/updateImages`
  - 确认送达：`GET /order/order/confirm/{orderId}` (用于系统干预)
  - 获取联系号码：`GET /order/order/phone/{orderId}`
- **申诉与沟通**:
  - 申诉列表：`GET /order/appeal/list`
  - 指定订单申诉详情：`GET /order/appeal/{orderId}`
  - 提交申诉：`POST /order/appeal` (用于系统干预)
  - 处理申诉：`PUT /order/appeal/edit`
  - 订单聊天记录：`GET /order/chat/list/{orderId}`
  - 聊天上下文信息：`GET /order/chat/initchat/{orderId}`

#### 3.1.4 资金管理
管理平台资金流水和结算。

主要功能包括：
- **资金明细**:
  - 当前资金明细：`GET /payment/capital/list`
  - 钱包列表：`GET /payment/wallet/page`
  - 当前用户钱包：`GET /payment/wallet/curr`
- **提现管理**:
  - 提现申请列表：`GET /payment/withdraw/page`
  - 提交提现：`POST /payment/recode`
  - 处理提现：`PUT /payment/recode/edit`
  - 最近一次提现：`GET /payment/recode/last`

#### 3.1.5 标签管理
管理订单相关的标签，便于分类和筛选。

主要功能包括：
- **标签维护**:
  - 新增标签：`POST /order/tag/add`
  - 编辑标签：`PUT /order/tag/edit`
  - 标签列表：`GET /order/tag/list`
  - 指定条件标签：`GET /order/tag/list/user`
  - 删除标签：`DELETE /order/tag/{tagIds}`

#### 3.1.6 对象存储与配置
管理平台文件存储配置和文件。

主要功能包括：
- **OSS配置管理**:
  - OSS配置列表：`GET /system/oss/config/list`
  - OSS配置详情：`GET /system/oss/config/{ossConfigId}`
  - 新增OSS配置：`POST /system/oss/config`
  - 编辑OSS配置：`PUT /system/oss/config`
  - 删除OSS配置：`DELETE /system/oss/config/{ossConfigIds}`
  - 启停OSS配置：`PUT /system/oss/config/changeStatus`
- **OSS文件管理**:
  - OSS文件列表：`GET /system/oss/list`
  - 上传文件：`POST /system/oss/upload`
  - 下载文件：`GET /system/oss/download/{ossId}`
  - 删除文件：`DELETE /system/oss/{ossIds}`

#### 3.1.7 系统配置
配置平台各项参数和规则。

主要功能包括：
- **公共内容管理**:
  - 公告协议内容：`GET /agreement`
  - 轮播与展示:
    - 获取轮播图：`GET /carousel`
    - 新增轮播图：`POST /carousel`
    - 更新指定轮播图：`PUT /carousel/{index}`
    - 删除指定轮播图：`DELETE /carousel/{index}`
- **基础配置**:
  - 修改全局配置：`POST /system/system/config/edit`
  - 服务器监控：`GET /system/system/monitor`
- **个人资料与账号安全**:
  - 修改密码：`PUT /system/profile/updatePwd`
  - 发送邮箱验证码：`GET /system/profile/sendEmailCode`
  - 绑定邮箱：`POST /system/profile/bindEmail`
  - 更新个人资料：`PUT /system/profile`
  - 绑定手机号：`GET /system/profile/bindPhone`
  - 手机号按钮可见性：`GET /system/profile/canReqPhone`

### 3.2 登录与门户
管理端的基础接入功能。

主要功能包括：
- 管理端账号登录：`POST /login/admin`


## 4. 开发计划与步骤

- **用户与权限管理模块**:
  - 实现 PC 用户列表、增删改查、重置密码功能。
  - 实现 小程序 用户列表、权限编辑功能。
  - 实现 权限树、角色分配、权限点管理功能。
- **校区与区域管理模块**:
  - 实现 校区列表、增删改查功能。
  - 实现 区域列表、增删改查功能。
- **订单监管模块**:
  - 实现 订单大厅列表、用户订单列表、订单详情查看。
  - 实现 订单状态变更、取消、退款、补充凭证等操作。
  - 实现 申诉列表、申诉详情、申诉处理功能。
  - 实现 订单聊天记录查看。
- **资金管理模块**:
  - 实现 资金明细列表、钱包列表查看。
  - 实现 提现申请列表、处理提现功能。
- **标签管理模块**:
  - 实现 标签列表、增删改查功能。
- **OSS管理模块**:
  - 实现 OSS 配置列表、增删改查、启停功能。
  - 实现 OSS 文件列表、上传、删除功能。
- **系统配置模块**:
  - 实现 轮播图列表、增删改查功能。
  - 实现 协议内容管理 (可能需要额外接口)。
  - 实现 全局配置修改功能。
  - 实现 个人资料更新、邮箱/手机绑定、密码修改功能。
  - 实现 服务器监控页面。


