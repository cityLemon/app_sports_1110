# 运动助手应用 - 项目文档

## 项目概述

运动助手应用是一个基于Android平台的个人运动管理工具，采用现代Android开发技术栈构建。该应用旨在帮助用户记录运动数据、设定健身目标、管理训练计划，并提供详细的统计分析和计时功能。

### 项目特点
- **现代化UI设计**：采用Material Design 3设计语言
- **响应式布局**：适配不同屏幕尺寸和设备
- **本地数据存储**：使用Room数据库持久化用户数据
- **模块化架构**：清晰的MVVM架构设计
- **多语言支持**：支持中英文界面

### 技术栈
- **开发语言**：Kotlin
- **UI框架**：Jetpack Compose
- **数据库**：Room Database
- **架构模式**：MVVM (Model-View-ViewModel)
- **依赖管理**：Gradle Kotlin DSL
- **导航**：Navigation Compose

## 功能模块设计

### 1. 用户认证模块
- **登录功能**：用户账号验证
- **注册功能**：新用户账号创建
- **用户偏好设置**：个性化配置管理

### 2. 运动记录模块
- **添加运动记录**：记录运动类型、时长、距离等
- **运动详情查看**：查看历史运动记录详情
- **数据编辑删除**：管理个人运动数据

### 3. 计时器模块
- **普通计时器**：基础计时功能
- **倒计时训练**：预设时间的倒计时训练
- **距离计时器**：基于距离的计时功能

### 4. 目标管理模块
- **目标设定**：设定运动目标和完成期限
- **进度跟踪**：实时跟踪目标完成情况
- **目标调整**：灵活调整运动目标

### 5. 计划管理模块
- **训练计划创建**：制定个性化训练计划
- **计划执行跟踪**：记录计划执行进度
- **计划调整优化**：根据实际情况调整计划

### 6. 统计分析模块
- **数据可视化**：图表展示运动数据
- **趋势分析**：分析运动习惯和进步趋势
- **成就系统**：展示运动成就和里程碑

## 技术实现方案

### 架构设计

#### MVVM架构模式
```
Model层：数据模型和业务逻辑
├── 实体类 (User, WorkoutRecord, ExerciseGoal, ExercisePlan)
├── 数据访问层 (DAO接口)
└── 数据仓库 (Repository)

View层：UI界面
├── Compose组件
├── 屏幕组件 (Screens)
└── 主题配置

ViewModel层：业务逻辑和状态管理
├── AuthViewModel (认证逻辑)
├── WorkoutViewModel (运动记录管理)
├── ExerciseGoalViewModel (目标管理)
└── ExercisePlanViewModel (计划管理)
```

### 数据库设计

#### Room数据库结构
```kotlin
// 用户表
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Long,
    val username: String,
    val password: String,
    val email: String
)

// 运动记录表
@Entity(tableName = "workout_records")
data class WorkoutRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val workoutType: String,
    val duration: Int,
    val distance: Float,
    val calories: Int,
    val date: Long
)

// 运动目标表
@Entity(tableName = "exercise_goals")
data class ExerciseGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val goalType: String,
    val targetValue: Float,
    val deadline: Long,
    val completed: Boolean
)

// 训练计划表
@Entity(tableName = "exercise_plans")
data class ExercisePlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val planName: String,
    val description: String,
    val exercises: String,
    val schedule: String
)
```

### 依赖配置

#### 主要依赖库
```kotlin
dependencies {
    // AndroidX核心库
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    
    // Compose UI框架
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    
    // 导航
    implementation(libs.androidx.navigation.compose)
    
    // 数据库
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)
    
    // 状态管理
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    
    // 异步处理
    implementation(libs.kotlinx.coroutines.android)
    
    // 数据存储
    implementation(libs.androidx.preference.ktx)
    implementation(libs.androidx.datastore.preferences)
}
```

## 操作手册

### 安装和运行

#### 环境要求
- Android Studio Arctic Fox 或更高版本
- Android SDK 34+
- Java 11
- Gradle 8.0+

#### 构建步骤
1. 克隆项目到本地
2. 使用Android Studio打开项目
3. 等待Gradle同步完成
4. 连接Android设备或启动模拟器
5. 点击运行按钮或使用命令：`./gradlew assembleDebug`

### 使用指南

#### 首次使用
1. **注册账号**：打开应用后点击"注册"按钮
2. **填写信息**：输入用户名、密码和邮箱
3. **登录系统**：使用注册的账号登录

#### 主要功能操作

**运动记录**
1. 点击底部导航栏的"运动"图标
2. 点击"添加运动"按钮
3. 选择运动类型、输入时长和距离
4. 点击"保存"完成记录

**计时器使用**
1. 点击底部导航栏的"计时器"图标
2. 选择计时模式：普通/倒计时/距离计时
3. 设置相关参数
4. 点击"开始"按钮启动计时

**目标管理**
1. 点击底部导航栏的"目标"图标
2. 点击"添加目标"按钮
3. 设定目标类型、数值和截止日期
4. 查看目标完成进度

**统计分析**
1. 点击底部导航栏的"统计"图标
2. 查看各类运动数据的统计图表
3. 分析运动趋势和进步情况

### 故障排除

#### 常见问题

**应用无法安装**
- 检查设备存储空间是否充足
- 确认Android版本符合要求
- 检查安装包签名是否正确

**数据丢失问题**
- 确保应用有存储权限
- 避免强制关闭应用
- 定期备份重要数据

**性能问题**
- 关闭不必要的后台应用
- 清理应用缓存
- 更新到最新版本

## 开发指南

### 代码规范

#### 命名约定
- 类名使用PascalCase：`MainActivity`, `WorkoutViewModel`
- 变量名使用camelCase：`userName`, `workoutDuration`
- 常量使用UPPER_SNAKE_CASE：`MAX_RECORDS`, `DEFAULT_TIMEOUT`

#### 文件组织
```
src/main/java/com/example/app_sports_1110/
├── ui/                          # UI相关
│   ├── screens/                 # 屏幕组件
│   ├── theme/                  # 主题配置
│   └── navigation/             # 导航配置
├── viewmodel/                  # ViewModel层
├── repository/                 # 数据仓库
├── database/                   # 数据库相关
├── model/                      # 数据模型
└── utils/                      # 工具类
```

### 扩展开发

#### 添加新功能
1. 在`model`包中定义数据模型
2. 在`database`包中创建DAO接口
3. 在`repository`包中实现数据仓库
4. 在`viewmodel`包中创建ViewModel
5. 在`ui/screens`包中创建Compose屏幕
6. 在`ui/navigation`包中配置导航路由

#### 自定义主题
修改`ui/theme/Theme.kt`文件中的颜色和字体配置：
```kotlin
val AppTheme = darkColorScheme(
    primary = Color(0xFF6750A4),
    secondary = Color(0xFF625B71),
    tertiary = Color(0xFF7D5260)
)
```

## 版本历史

### v1.0.0 (当前版本)
- 基础用户认证功能
- 运动记录管理
- 计时器功能
- 目标设定和跟踪
- 统计分析图表
- 训练计划管理

## 贡献指南

欢迎为项目贡献代码！请遵循以下步骤：
1. Fork项目仓库
2. 创建功能分支
3. 提交代码变更
4. 编写测试用例
5. 提交Pull Request

## 许可证

本项目采用MIT许可证。详情请查看LICENSE文件。

## 联系方式

如有问题或建议，请联系：
- 项目维护者：开发团队
- 邮箱：support@example.com
- 问题反馈：GitHub Issues

---

*最后更新：2024年1月*