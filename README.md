# 智能招聘系统 (Smart Recruitment System)

## 项目简介

本项目是"面向对象技术"课程的综合设计作业，实现了一个基于Java的智能招聘系统。系统运用面向对象的分析与设计方法，包含完整的UML模型设计和代码实现。

## 项目结构

```
OOP_PJ/
├── doc/                                    # 设计文档
│   ├── 需求报告.md                          # 系统需求分析报告
│   ├── Class Diagram.txt                   # 类图 (PlantUML)
│   ├── Sequence Diagram.md                 # 顺序图
│   └── State Diagram.md                    # 状态图
├── src/
│   ├── main/java/com/recruitment/
│   │   ├── Main.java                       # 主程序入口
│   │   ├── config/                         # 配置管理
│   │   │   └── SystemConfig.java          # 系统配置(单例)
│   │   ├── enums/                          # 枚举类型
│   │   │   ├── UserType.java              # 用户类型
│   │   │   ├── UserStatus.java            # 用户状态
│   │   │   ├── JobStatus.java             # 职位状态
│   │   │   ├── ApplicationStatus.java     # 申请状态
│   │   │   ├── InterviewType.java         # 面试类型
│   │   │   └── AIInterviewStatus.java     # AI面试状态
│   │   ├── model/
│   │   │   ├── entity/                    # 实体类
│   │   │   │   ├── User.java             # 用户基类(抽象)
│   │   │   │   ├── JobSeeker.java        # 求职者
│   │   │   │   ├── Recruiter.java        # 招聘者
│   │   │   │   ├── SystemAdmin.java      # 系统管理员
│   │   │   │   ├── Job.java              # 职位
│   │   │   │   ├── Resume.java           # 简历
│   │   │   │   ├── Application.java      # 投递申请
│   │   │   │   └── Interview.java        # 面试
│   │   │   └── valueobject/               # 值对象
│   │   │       ├── SalaryRange.java      # 薪资范围
│   │   │       ├── Education.java        # 教育背景
│   │   │       ├── WorkExperience.java   # 工作经历
│   │   │       ├── Skill.java            # 技能
│   │   │       └── ProjectExperience.java # 项目经验
│   │   ├── pattern/                        # 设计模式实现
│   │   │   ├── observer/                  # 观察者模式
│   │   │   │   ├── Observer.java         # 观察者接口
│   │   │   │   ├── EventManager.java     # 事件管理器
│   │   │   │   └── NotificationService.java # 通知服务
│   │   │   ├── factory/                   # 工厂模式
│   │   │   │   ├── UserFactory.java      # 用户工厂接口
│   │   │   │   ├── JobSeekerFactory.java # 求职者工厂
│   │   │   │   ├── RecruiterFactory.java # 招聘者工厂
│   │   │   │   ├── AdminFactory.java     # 管理员工厂
│   │   │   │   └── UserFactoryManager.java # 工厂管理器
│   │   │   └── strategy/                  # 策略模式
│   │   │       ├── MatchStrategy.java    # 匹配策略接口
│   │   │       ├── SkillMatchStrategy.java # 技能匹配策略
│   │   │       ├── ExperienceMatchStrategy.java # 经验匹配策略
│   │   │       ├── ComprehensiveMatchStrategy.java # 综合匹配策略
│   │   │       └── MatchContext.java     # 策略上下文
│   │   ├── persistence/                    # 数据持久化
│   │   │   └── DataPersistenceManager.java # JSON数据管理
│   │   ├── service/                       # 服务层
│   │   │   ├── RecruitmentService.java   # 招聘服务(外观)
│   │   │   └── ai/
│   │   │       ├── AIService.java        # AI服务
│   │   │       └── NLPService.java       # NLP服务
│   │   └── util/                          # 工具类
│   │       ├── ConsoleUI.java            # 控制台美化工具
│   │       └── HtmlReportGenerator.java  # HTML报告生成器
│   └── test/java/com/recruitment/
│       └── RecruitmentSystemTest.java    # 单元测试
├── data/                                  # 数据存储目录(运行时生成)
├── reports/                               # 报告输出目录(运行时生成)
└── pom.xml                                # Maven配置
```

## 技术栈

- **语言**: Java 17
- **构建工具**: Maven
- **测试框架**: JUnit 5
- **工具库**: Lombok

## OOP设计特性

本项目体现了面向对象编程的核心特性：

### 1. 封装 (Encapsulation)
- 所有实体类使用 `private` 属性 + `public` getter/setter
- 敏感信息（如密码）通过专门方法访问

### 2. 继承 (Inheritance)
- `User` (抽象基类) → `JobSeeker`, `Recruiter`, `SystemAdmin`
- 子类继承父类属性和方法，并可重写

### 3. 多态 (Polymorphism)
- `getProfile()` 方法在不同子类有不同实现
- `onLoginSuccess()` 钩子方法可被子类重写

### 4. 抽象 (Abstraction)
- `User` 是抽象类，定义用户的通用行为
- `getProfile()` 是抽象方法，强制子类实现

### 5. 设计模式应用

| 模式 | 类型 | 应用位置 | 说明 |
|------|------|---------|------|
| 单例模式 | 创建型 | AIService, EventManager, SystemConfig | 确保全局唯一实例 |
| 工厂模式 | 创建型 | UserFactory, UserFactoryManager | 封装对象创建逻辑 |
| 策略模式 | 行为型 | MatchStrategy, MatchContext | 匹配算法可动态切换 |
| 观察者模式 | 行为型 | EventManager, Observer | 松耦合事件通知机制 |
| 模板方法 | 行为型 | User.login() | 定义登录流程骨架 |
| 外观模式 | 结构型 | RecruitmentService | 封装复杂子系统 |
| 状态模式 | 行为型 | Application | 管理申请状态转换 |
| 值对象 | 领域驱动 | SalaryRange, Education等 | 不可变对象 |

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.6+

### 编译项目
```bash
cd OOP_PJ
mvn clean compile
```

### 运行主程序
```bash
mvn exec:java -Dexec.mainClass="com.recruitment.Main"
```

或者编译后直接运行：
```bash
mvn package
java -jar target/smart-recruitment-system-1.0.0.jar
```

### 运行测试
```bash
mvn test
```

## 功能演示

运行主程序后，系统会自动执行完整的业务流程演示，包括：

1. **工厂模式创建用户** - 使用工厂模式创建求职者和招聘者
2. **简历创建** - 创建简历并添加教育、工作、技能信息
3. **AI简历分析** - AI分析简历并给出综合评分
4. **职位发布** - 招聘者发布职位
5. **策略模式匹配** - 演示不同匹配策略（技能/经验/综合）
6. **投递申请与AI筛选** - 提交申请并进行AI智能匹配
7. **申请状态时间线** - 查看完整的状态变化历史
8. **AI模拟面试** - 生成面试问题并评估回答
9. **系统统计** - 可视化展示系统数据
10. **设计模式总结** - 表格展示所有应用的设计模式

### 交互式菜单功能

演示结束后，可通过菜单体验：
- 注册求职者/招聘者
- 发布/搜索职位
- 查看系统报告
- **生成HTML可视化报告**
- **保存数据到JSON文件**
- 展示OOP设计特性

## 新增功能

### 📊 HTML报告生成
生成精美的HTML可视化报告，包含：
- 系统统计概览卡片
- 用户列表（带状态标签）
- 职位列表（带申请数量）
- 申请记录（带进度条）

### 💾 数据持久化
JSON格式的数据存储：
- 用户数据 (`users.json`)
- 职位数据 (`jobs.json`)
- 申请数据 (`applications.json`)

### 🎨 控制台美化
- 彩色进度条
- 格式化表格
- 信息框和状态图标

## UML模型

### 类图概览

```
┌─────────────────────────────────────────────────────────────┐
│                        <<abstract>>                         │
│                           User                              │
│  - userId, username, password, email, phone                │
│  + login(), activate(), getProfile()                       │
└─────────────────────────────────────────────────────────────┘
            ▲                   ▲                   ▲
            │                   │                   │
    ┌───────┴──────┐    ┌──────┴───────┐    ┌─────┴──────┐
    │  JobSeeker   │    │   Recruiter  │    │ SystemAdmin │
    │  - resume    │    │  - company   │    │ - permLevel │
    │  - skills    │    │  - jobs      │    │             │
    └──────────────┘    └──────────────┘    └─────────────┘
           │                   │
           │                   │
           ▼                   ▼
    ┌──────────────┐    ┌──────────────┐
    │    Resume    │    │     Job      │
    │  - skills    │    │  - salary    │
    │  - education │    │  - status    │
    └──────────────┘    └──────────────┘
           │                   │
           └─────────┬─────────┘
                     │
                     ▼
              ┌──────────────┐
              │ Application  │
              │  - status    │
              │  - score     │
              └──────────────┘
```

### 设计模式类图

```
┌─────────────────────────────────────────────────────────────┐
│                     工厂模式 (Factory)                       │
├─────────────────────────────────────────────────────────────┤
│  <<interface>>          UserFactoryManager                  │
│   UserFactory    ───────> getFactory(type)                  │
│       ▲                                                     │
│       ├── JobSeekerFactory                                  │
│       ├── RecruiterFactory                                  │
│       └── AdminFactory                                      │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    策略模式 (Strategy)                       │
├─────────────────────────────────────────────────────────────┤
│  <<interface>>           MatchContext                       │
│  MatchStrategy   <─────── setStrategy()                     │
│       ▲                   executeMatch()                    │
│       ├── SkillMatchStrategy                                │
│       ├── ExperienceMatchStrategy                           │
│       └── ComprehensiveMatchStrategy                        │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                   观察者模式 (Observer)                      │
├─────────────────────────────────────────────────────────────┤
│  <<interface>>           EventManager                       │
│    Observer      <─────── subscribe()                       │
│       ▲                   notify()                          │
│       │                                                     │
│  NotificationService                                        │
└─────────────────────────────────────────────────────────────┘
```

## 项目统计

- **Java源文件**: 35+
- **代码行数**: 4000+
- **单元测试**: 20个
- **设计模式**: 8种

## 作者

面向对象技术课程作业

## 许可证

MIT License
