# 面试管理系统 (Interview Management System)

一个基于 Spring Boot + Vue 3 的面试管理系统，支持候选人管理、在线面试、自动抽题和评分功能。

## 📋 功能特性

### 核心功能
- **候选人管理** - 维护候选人基本信息（姓名、级别、职位等）
- **系统维护** - 管理系统信息（公司名称、系统名称）
- **在线面试** - 实时面试界面，支持评分和换题
- **自动抽题** - 根据候选人级别和职位自动抽取技术题和业务题
- **面试评分** - 支持 0-10 分评分，实时保存
- **结果查看** - 查看面试结果和详细评分

### 特色功能
- ✨ **换题功能** - 面试过程中可以更换当前题目
- ✨ **分数保留** - 切换题目时自动保存和恢复已评分数
- ✨ **进度显示** - 实时显示面试进度
- ✨ **参考答案** - 面试过程中可查看参考答案

## 🛠️ 技术栈

### 后端
- **框架**: Spring Boot 3.2.4
- **ORM**: MyBatis
- **数据库**: MySQL
- **JDK**: Java 17
- **构建工具**: Maven

### 前端
- **框架**: Vue 3
- **UI 组件库**: Element Plus
- **HTTP 客户端**: Axios
- **路由**: Vue Router
- **构建工具**: Vite

## 📁 项目结构

```
graded-interview/
├── backend/                    # 后端 Spring Boot 项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/interview/
│   │   │   │   ├── controller/    # REST 控制器
│   │   │   │   ├── entity/        # 实体类
│   │   │   │   ├── mapper/        # MyBatis Mapper
│   │   │   │   ├── service/       # 业务逻辑层
│   │   │   │   └── InterviewApplication.java
│   │   │   └── resources/
│   │   │       ├── mapper/        # MyBatis XML 映射文件
│   │   │       └── application.yml
│   │   └── test/
│   │       └── java/
│   ├── pom.xml
│   └── package-lock.json
├── frontend/                   # 前端 Vue 3 项目
│   ├── src/
│   │   ├── api/                # API 封装
│   │   ├── assets/             # 静态资源
│   │   ├── components/         # 公共组件
│   │   ├── router/             # 路由配置
│   │   ├── views/              # 页面组件
│   │   │   ├── CandidateList.vue    # 候选人列表
│   │   │   ├── InterviewRoom.vue    # 面试房间
│   │   │   ├── ResultList.vue       # 结果列表
│   │   │   ├── ResultDetail.vue     # 结果详情
│   │   │   ├── StartInterview.vue   # 开始面试
│   │   │   └── SystemInfoList.vue   # 系统信息
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── docs/                       # 文档
│   └── plans/
│       └── 2026-03-11-interview-system.md
└── README.md
```

## 🚀 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Node.js 18+
- Maven 3.6+

### 1. 数据库配置

创建数据库并执行建表语句（见graded_interview_db）

### 2. 后端启动

```bash
# 进入后端目录
cd backend

# 修改数据库配置（如需要）
# 编辑 src/main/resources/application.yml

# 编译并启动
mvn spring-boot:run
```

后端服务将在 `http://localhost:8081` 启动

### 3. 前端启动

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

## 📖 API 接口

### 候选人管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/candidates` | 获取所有候选人 |
| GET | `/api/candidates/{id}` | 获取候选人详情 |
| POST | `/api/candidates` | 创建候选人 |
| PUT | `/api/candidates/{id}` | 更新候选人 |
| DELETE | `/api/candidates/{id}` | 删除候选人 |

### 系统信息
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/system-infos` | 获取所有系统信息 |
| POST | `/api/system-infos` | 创建系统信息 |
| PUT | `/api/system-infos/{id}` | 更新系统信息 |
| DELETE | `/api/system-infos/{id}` | 删除系统信息 |

### 面试管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/interview/{id}` | 获取面试数据 |
| POST | `/api/interview/start` | 开始面试 |
| POST | `/api/interview/submit-score` | 提交评分 |
| POST | `/api/interview/replace-question` | 更换题目 |
| POST | `/api/interview/finish/{id}` | 完成面试 |
| GET | `/api/interview/results` | 获取所有面试结果 |
| PUT | `/api/interview/grading/{id}` | 更新定级结果 |

## 💡 使用指南

### 1. 创建候选人
1. 进入"候选人管理"页面
2. 点击"新增候选人"
3. 填写候选人信息（姓名、面试级别、面试职位）
4. 点击"确定"保存

### 2. 开始面试
1. 在候选人列表中点击"开始面试"
2. 进入面试房间页面
3. 查看当前题目和参考答案
4. 给出评分（0-10 分）
5. 点击"下一题"或"换一题"

### 3. 查看结果
1. 面试完成后自动跳转到结果页面
2. 可在"面试结果"页面查看所有面试记录
3. 点击"详情"查看具体评分
4. 可编辑"定级结果"（只能等于或低于面试级别）

## ⚙️ 配置说明

### 后端配置 (application.yml)

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/graded_interview_db
    username: root
    password: your_password
    
mybatis:
  mapper-locations: classpath:mapper/*.xml
```

### 前端配置 (api/index.js)

```javascript
const api = axios.create({
  baseURL: 'http://localhost:8081/api',
  timeout: 5000
})
```

## 🔧 开发说明

### 添加新题目类型
1. 创建新的实体类和 Mapper
2. 在 `InterviewServiceImpl` 中添加抽题逻辑
3. 更新前端面试页面显示逻辑

### 修改评分规则
1. 修改后端 `InterviewServiceImpl` 中的评分计算逻辑
2. 更新前端评分组件的范围和验证

## 📝 常见问题

### Q: 点击"换一题"提示网络错误？
A: 确保后端服务已启动且运行在 8081 端口。

### Q: 编辑功能无法使用？
A: 检查浏览器控制台是否有 CORS 错误，确保后端 `@CrossOrigin` 配置正确。

### Q: 分数保存后丢失？
A: 刷新页面会重置状态，建议在完成面试前不要刷新页面。

## 📄 许可证

本项目仅供学习和参考使用。

## 🙏 致谢

感谢我自己！
