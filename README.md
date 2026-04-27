# 青少年近视防控管理系统

基于 Spring Boot 的青少年近视防控管理平台，面向医院、学校和家长提供视力筛查、干预治疗、配镜服务、预约就诊、公益礼包等全流程管理功能。系统支持四端用户：管理员（超级管理员/区域管理员）、医生、家长。

## 功能模块

| 模块 | 说明 | 端 |
|------|------|-----|
| 用户认证与管理 | 手机号登录、微信小程序登录、验证码校验、多角色权限控制 | 全端 |
| 学生与患者服务 | 学生档案管理、患者身份关联、家长绑定与解绑、智能删除（含物理删除已销号数据） | 医生/家长 |
| 医院与机构管理 | 医院/学校信息管理、医校协同关系 | 管理员 |
| 视光档案与检查 | 视力检查记录、视功能检测、生长发育跟踪、视光档案整合 | 医生 |
| 视力干预与治疗 | 干预方案生成与评估、字典配置管理 | 医生 |
| 配镜服务管理 | 配镜记录、处方生成、取镜提醒 | 医生/家长 |
| 预约与就诊管理 | 号源管理、预约创建与取消、医生加号、就诊流程、复诊计划 | 家长/医生 |
| 综合报告 | 家长端/医生端综合报告、眼轴发育曲线图 | 家长/医生 |
| 研究分组管理 | 患者研究分组分配（预防组/控制组/干预组/治疗组） | 医生/管理员 |
| 公益礼包 | 公益礼包发放/撤销/领取/核销、全流程统计与Excel导出 | 管理员/医生/家长 |
| 消息与通知 | 微信服务号模板消息推送、消息通知中心、意见反馈 | 全端 |
| 微信二维码 | 区域咨询企微二维码管理 | 管理员/家长 |
| 内容与资讯 | 健康资讯发布、文章分类管理 | 管理员 |
| 系统配置 | 研究分组配置、字典管理、企微二维码管理 | 管理员 |
| **优惠券管理** | 优惠券发放/领取/核销 | 管理员/家长 |
| **实时聊天** | WebSocket 实时通信（通知模块保留，聊天功能已废弃） | 家长 |

## 用户角色

| 角色 | 说明 |
|------|------|
| `admin` | 超级管理员，拥有系统全部权限 |
| `area_admin` | 区域管理员，仅能管理本区域内的数据 |
| `doctor` | 医生/医院端，负责视力检查、号源管理、礼包核销等 |
| `parent` | 家长端，预约挂号、查看报告、领取礼包等 |

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | JDK |
| Spring Boot | 3.5.7 | 基础框架 |
| MySQL | 8.0 | 关系型数据库 |
| Redis | 7 | 缓存中间件 |
| Sa-Token | 1.37.0 | 权限认证（JWT模式） |
| MyBatis-Plus | 3.5.5 | ORM框架 |
| Knife4j | 4.4.0 | API文档（OpenAPI3） |
| X-File-Storage | 2.3.0 | 文件存储（阿里云OSS） |
| Hutool | 5.8.38 | 工具库 |
| EasyExcel | 3.3.4 | Excel导入导出 |
| Redisson | 3.37.0 | 分布式锁（优惠券领取等场景） |
| WebSocket | - | 实时通信（通知推送，聊天模块已废弃） |

## 项目结构

```
src/main/java/com/swpu/myopia_management/
├── annotation/          # 自定义注解（@NotifyMessage、@NeedVisionWarning 等）
├── aop/                 # 切面处理（通知发送、视力预警、优惠券状态修改）
├── common/              # 通用返回结果（Result）与状态码（ResultCode）
├── config/              # 配置类（CORS、Redis、Sa-Token、Swagger、WebSocket 等）
├── constant/            # 枚举常量（UserType、UserVoucherStateEnum 等）
├── context/             # 上下文管理
├── controller/          # 控制器层（26 个 Controller）
├── exception/           # 全局异常处理（BusinessException、GlobalExceptionHandler）
├── interceptor/         # 拦截器（WebSocket 认证）
├── mapper/              # MyBatis Mapper 接口
├── model/               # 实体、DTO、VO
│   ├── dto/             # 数据传输对象
│   ├── entity/         # 数据库实体
│   └── vo/              # 视图对象
├── redis/               # Redis 服务封装与缓存 Key 前缀定义
├── service/             # 业务逻辑层（42 个 Service）
│   └── impl/           # 业务实现
├── task/                # 定时任务（优惠券过期处理等）
├── util/                # 工具类（RegionUtil、TimeUtil 等）
└── websocket/           # WebSocket 配置与消息处理
```

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0+
- Redis 7+

### 1. 克隆项目

```bash
git clone https://github.com/your-username/myopia_management.git
cd myopia_management
```

### 2. 初始化数据库

执行项目中的 SQL 初始化脚本：

```bash
mysql -u root -p your_database < src/main/resources/db/myopia_management.sql
```

### 3. 配置应用

复制配置模板并填入真实值：

```bash
cp src/main/resources/application-template.yml src/main/resources/application-local.yml
```

编辑 `application-local.yml`，填入你的数据库和 Redis 连接信息。

### 4. 环境变量配置

以下环境变量需在部署时配置（也可直接在 `application-local.yml` 中指定）：

| 变量名 | 说明 | 示例 |
|--------|------|------|
| `DB_HOST` | 数据库主机 | localhost |
| `DB_PORT` | 数据库端口 | 3306 |
| `DB_NAME` | 数据库名 | myopia_management |
| `DB_USERNAME` | 数据库用户名 | root |
| `DB_PASSWORD` | 数据库密码 | your-password |
| `REDIS_HOST` | Redis主机 | localhost |
| `REDIS_PORT` | Redis端口 | 6379 |
| `REDIS_PASSWORD` | Redis密码 | your-password |
| `JWT_SECRET_KEY` | JWT密钥（至少32字符） | your-jwt-secret-key |
| `SMS_ACCESS_KEY_ID` | 阿里云短信AccessKeyId | - |
| `SMS_ACCESS_KEY_SECRET` | 阿里云短信AccessKeySecret | - |
| `SMS_SIGN_NAME` | 短信签名 | - |
| `SMS_TEMPLATE_CODE` | 短信模板Code | - |
| `OSS_ACCESS_KEY` | 阿里云OSS AccessKey | - |
| `OSS_SECRET_KEY` | 阿里云OSS SecretKey | - |
| `OSS_END_POINT` | OSS Endpoint | oss-cn-hangzhou.aliyuncs.com |
| `OSS_BUCKET_NAME` | OSS Bucket名称 | - |
| `WECHAT_APP_ID` | 微信小程序AppID | - |
| `WECHAT_APP_SECRET` | 微信小程序AppSecret | - |

### 5. 启动应用

```bash
# 使用Maven
./mvnw spring-boot:run

# 或先打包再运行
./mvnw clean package -DskipTests
java -jar target/myopia_management-0.0.1-SNAPSHOT.jar
```

### 6. 访问API文档

启动后访问：`http://localhost:8080/doc.html`

## 已废弃模块

> 以下模块代码仍保留，但已标记 `@Deprecated`，后续版本将移除。

| 模块 | 说明 | 相关文件 |
|------|------|----------|
| 优惠券管理 | 优惠券发放、领取、核销全流程 | `CouponManagementController`、`UserCouponController`、`VoucherService`、`VoucherServiceImpl` 等 |
| 实时聊天 | WebSocket 双向实时聊天（通知推送功能保留） | `ChatController`、`ChatRecordService` |

## License

MIT License
