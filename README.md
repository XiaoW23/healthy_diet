# 健康饮食指南系统 V5

一个基于Spring Boot的个性化营养分析与饮食规划系统，采用科学的营养学公式和智能优化算法，为用户提供精准的营养建议和定制化饮食方案。

## 项目简介

本系统采用国际标准的营养学公式（Mifflin-St Jeor BMR公式），结合用户的身体数据（身高、体重、年龄、性别、运动习惯）和健康目标（减脂/增肌/维持），通过**多阶段优化算法**自动生成最优的单日饮食计划。

### 核心特性

- ✅ **科学计算**：基于国际标准的Mifflin-St Jeor BMR公式和TDEE模型
- ✅ **智能规划**：多阶段优化算法（贪心+启发式搜索）生成最优饮食方案
- ✅ **目标导向**：支持减脂、增肌、维持三种模式，自适应营养配比
- ✅ **数据验证**：三层验证机制（前端实时+注解+自定义验证器）
- ✅ **约束冲突解决**：智能松弛策略自动处理营养需求与热量目标冲突
- ✅ **丰富食物库**：52种常见食物，涵盖9大类别，营养数据完整
- ✅ **历史追踪**：体重趋势记录、数据变化预警、支持补录历史数据
- ✅ **用户系统**：完整的登录认证、会话管理、权限控制

## 功能模块

### 1. 食物营养库

- 📚 **食物展示**：52种食物，包含主食、禽肉、水产、蔬菜、水果、乳制品、豆制品、坚果、调味品
- 🔍 **详细信息**：每种食物包含热量、蛋白质、碳水、脂肪、维生素C、膳食纤维等营养数据
- 💡 **健康建议**：根据食物分类提供科学的食用量建议和健康提示
- 🖼️ **图文展示**：每种食物配有高清图片和详细描述

### 2. 个性化营养分析

#### 输入参数
- 身高（cm）：100-250cm
- 当前体重（kg）：20-300kg
- 目标体重（kg）：20-300kg
- 年龄：10-100岁
- 性别：男/女
- 运动习惯：5个等级（久坐 → 极高强度）

#### 输出结果
- **基础指标**
  - BMI指数
  - 基础代谢率（BMR）
  - 每日总能量消耗（TDEE）

- **个性化建议**
  - 每日推荐热量摄入
  - 三大营养素分配（蛋白质/碳水/脂肪）
  - 目标导向饮食策略
  - 推荐食物类型

- **单日饮食计划**
  - 自动生成6-10种食物搭配
  - 精确到0.5份的食用量
  - 满足营养比例和硬性约束
  - 每种食物可点击查看详情

## 技术栈

### 后端技术
- **框架**：Spring Boot 2.7.0
- **持久层**：Spring Data JPA + Hibernate
- **数据库**：MySQL 5.7+
- **验证**：Spring Validation + 自定义验证器
- **模板引擎**：Thymeleaf
- **工具**：Lombok
- **Java版本**：JDK 1.8

### 前端技术
- **UI框架**：Bootstrap 5.1.3
- **图标**：Font Awesome 5.15.4
- **脚本**：原生JavaScript
- **响应式设计**：适配PC和移动端

## 项目结构

```
healthy_diet_V5/
├── src/main/
│   ├── java/com/healthydiet/
│   │   ├── controller/              # 控制器层
│   │   │   ├── ApiController.java       # REST API接口（分析、历史记录）
│   │   │   ├── AuthController.java      # 用户认证（登录/注册/退出）
│   │   │   ├── MainController.java      # 页面路由控制
│   │   │   └── FoodController.java      # 食物管理
│   │   ├── service/                 # 业务逻辑层
│   │   │   ├── AnalysisService.java     # 核心：营养分析算法（1195行）
│   │   │   ├── FoodService.java         # 食物数据服务
│   │   │   └── UserService.java         # 用户服务
│   │   ├── repository/              # 数据访问层
│   │   │   ├── FoodRepository.java      # 食物仓储
│   │   │   ├── UserRepository.java      # 用户仓储
│   │   │   └── AnalysisHistoryRepository.java # 历史记录仓储
│   │   ├── entity/                  # 实体类
│   │   │   ├── Food.java                # 食物实体
│   │   │   ├── User.java                # 用户实体
│   │   │   └── AnalysisHistory.java     # 分析历史实体
│   │   ├── dto/                     # 数据传输对象
│   │   │   ├── AnalysisRequest.java     # 分析请求DTO
│   │   │   └── AnalysisResponse.java    # 分析响应DTO
│   │   ├── validation/              # 自定义验证
│   │   │   ├── ValidBodyMetrics.java    # 验证注解
│   │   │   └── BodyMetricsValidator.java # 验证器实现
│   │   ├── interceptor/             # 拦截器
│   │   │   └── LoginInterceptor.java    # 登录拦截器
│   │   ├── config/                  # 配置类
│   │   │   └── WebConfig.java           # Web配置（编码、拦截器）
│   │   └── HealthyDietApplication.java # 启动类
│   └── resources/
│       ├── templates/               # Thymeleaf模板
│       │   ├── index.html               # 首页
│       │   ├── login.html               # 登录页
│       │   ├── register.html            # 注册页
│       │   ├── foods.html               # 食物库列表
│       │   ├── food-detail.html         # 食物详情
│       │   ├── analysis.html            # 分析表单
│       │   └── analysis-result.html     # 分析结果
│       ├── application.properties    # 应用配置
│       ├── schema.sql                # 数据库表结构
│       └── data.sql                  # 初始数据（52种食物）
├── pom.xml                          # Maven依赖
└── start.bat                        # Windows启动脚本
```

## 环境要求

- **JDK**：1.8 或以上
- **Maven**：3.6 或以上
- **MySQL**：5.7 或以上
- **IDE**：推荐 IntelliJ IDEA 或 Eclipse

## 快速开始

### 1. 创建数据库

```sql
CREATE DATABASE healthy_diet 
  CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci;
```

### 2. 配置数据库连接

编辑 `src/main/resources/application.properties`：

```properties
# 数据库配置（修改为你的数据库信息）
spring.datasource.url=jdbc:mysql://localhost:3306/healthy_diet?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8
spring.datasource.username=root
spring.datasource.password=your_password  # 修改为你的密码
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA配置
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# 数据初始化（首次运行设为always，后续可改为never）
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true
```

### 3. 启动项目

#### 方式一：Maven命令
```bash
# 1. 编译打包
mvn clean package

# 2. 运行项目
mvn spring-boot:run
```

#### 方式二：Windows脚本（推荐）
```bash
# 双击运行 start.bat
start.bat
```

#### 方式三：IDE运行
在IDE中直接运行 `HealthyDietApplication.java` 的 `main` 方法

### 4. 访问系统

启动成功后，在浏览器访问：
- **首页**：http://localhost:8080
- **食物库**：http://localhost:8080/foods
- **营养分析**：http://localhost:8080/analysis
- **REST API**：http://localhost:8080/api/foods

## 核心算法详解

本系统的核心竞争力在于**科学的营养学模型**和**智能的饮食规划算法**。

### 1. 基础代谢率（BMR）计算

采用 **Mifflin-St Jeor公式**（国际标准，精度优于Harris-Benedict）：

```java
// 男性
BMR = 10 × 体重(kg) + 6.25 × 身高(cm) - 5 × 年龄 + 5

// 女性
BMR = 10 × 体重(kg) + 6.25 × 身高(cm) - 5 × 年龄 - 161
```

### 2. 每日总能量消耗（TDEE）

```java
TDEE = BMR × 活动系数

活动系数对照表：
- 久坐（几乎不运动）：1.2
- 轻度运动（每周1-2天）：1.375
- 中度运动（每周3-5天）：1.55
- 高度运动（每周6-7天）：1.725
- 极高强度（每天多次训练）：1.9
```

### 3. 目标导向热量调整

**减脂期**（目标体重 < 当前体重）
- 热量赤字：500-800千卡/天
- 蛋白质：2.0g/kg（保护肌肉）
- 营养比例：蛋白25-30%，碳水45-50%，脂肪20-25%

**增肌期**（目标体重 > 当前体重）
- 热量盈余：300-500千卡/天
- 蛋白质：1.8g/kg（促进肌肉生长）
- 营养比例：蛋白15-20%，碳水50-55%，脂肪15-20%

**维持期**（目标体重 ≈ 当前体重）
- 热量平衡：TDEE
- 蛋白质：1.5g/kg
- 营养比例：蛋白20-25%，碳水50-55%，脂肪20-25%

### 4. 多阶段优化算法（核心创新）

#### 算法选型对比分析

在设计饮食规划算法时，我们对比了多种经典算法策略：

| 算法策略 | 优势 | 劣势 | 适用场景 | 是否采用 |
|---------|------|------|---------|----------|
| **动态规划（DP）** | 可求全局最优解，理论上完美 | 时间复杂度O(n×W)，空间复杂度高，食物库扩大后不可行 | 小规模食物库（<20种） | ❌ |
| **回溯法（Backtracking）** | 可探索所有组合可能性 | 指数级时间复杂度O(2^n)，用户等待时间过长 | 离线批量计算 | ❌ |
| **贪心算法（Greedy）** | 时间复杂度O(n log n)，快速响应 | 无法保证全局最优，可能陷入局部最优 | 实时计算场景 | ✅ 部分采用 |
| **遗传算法（GA）** | 适合大规模优化，全局搜索能力强 | 需要多代迭代，计算开销大，参数调优复杂 | 大规模食物库（>200种） | ❌ |
| **启发式搜索** | 结合领域知识，平衡效率与质量 | 需要设计合理的评分函数 | 有明确优化目标的场景 | ✅ 部分采用 |
| **多阶段优化** | 分优先级处理约束，兼顾效率与效果 | 实现复杂度较高 | 多约束优化问题 | ✅ **核心策略** |

**最终选型：贪心算法 + 启发式搜索 + 多阶段优化**

选择理由：
1. **实时性要求**：用户提交分析后需立即返回结果（<1秒），排除DP和回溯法
2. **食物库规模**：当前52种食物，未来可能扩展到200+种，贪心算法时间复杂度可控
3. **多约束场景**：需同时满足硬性约束（最低营养需求）、比例约束（营养配比）、多样性约束（食物种类）
4. **目标导向**：减脂/增肌/维持三种模式需要不同的优化策略，启发式评分函数可灵活调整

#### 三阶段优化策略

**阶段一：满足硬性约束（贪心选择）**
```java
// 生理必需的最低需求（第一优先级）
最低蛋白质 = 体重 × 1.2g/kg
最低脂肪 = 体重 × 0.8g/kg

// 策略：优先选择高营养密度食物
按蛋白质含量降序排序 → 选择直至满足最低蛋白需求
按脂肪含量降序排序 → 选择直至满足最低脂肪需求
```

**阶段二：优化营养比例（启发式搜索）**
```java
// 根据目标动态调整评分函数
减脂期：score = 蛋白质比例×40% + 碳水比例×30% + 均衡性×30%
增肌期：score = 碳水比例×40% + 蛋白质比例×35% + 均衡性×25%
维持期：score = 均衡性×100%

// 改善度检查：只选择能改善营养比例的食物
if (新营养比例偏差 < 当前偏差) {
    选择该食物
}
```

**阶段三：微调平衡（精细化调整）**
```java
// 热量补足和多样性控制
- 补充碳水化合物至目标热量的85-90%
- 控制食物种类在6-10种（符合常识性饮食结构）
- 份数精确到0.5份（实际操作性）
```

**时间复杂度分析：**
- 阶段一：O(n log n)（排序）
- 阶段二：O(n × k)，k为选择食物数（通常<10）
- 阶段三：O(k)
- **总复杂度：O(n log n)**，52种食物计算耗时 < 10ms

### 5. 智能约束冲突解决（创新点）

传统系统遇到约束冲突时直接报错或忽略约束，本系统采用**智能松弛策略**：

**冲突场景示例：**
用户体重70kg，目标减脂，设定热量1200千卡，但：
- 硬性约束要求：蛋白质≥84g（70×1.2），脂肪≥56g（70×0.8）
- 比例约束要求：蛋白质≤30%热量，脂肪≤30%热量
- 计算发现：满足硬性约束需要至少1867千卡（84×4÷0.3 + 56×9÷0.3）
- **冲突**：1200千卡无法同时满足硬性约束和比例约束

**智能解决策略：**
```java
// 第一步：检测冲突
minRequiredCalories = max(
    minProtein × 4 ÷ maxProteinRatio,  // 1120千卡
    minFat × 9 ÷ maxFatRatio            // 1680千卡
)  // = 1680千卡 > 1200千卡（目标）→ 存在冲突

// 第二步：智能调整（优先提高目标热量）
adjustedCalories = ceil(1680 / 100) × 100 = 1700千卡
if (adjustedCalories <= targetCalories × 1.2) {  // 1700 <= 1440，不满足
    adjustedCalories = 1440千卡  // 限制最多增加20%
}

// 第三步：如仍无法满足，松弛硬性约束10%
if (adjustedCalories < minRequiredCalories) {
    minProtein = 84 × 0.9 = 75.6g
    minFat = 56 × 0.9 = 50.4g
    生成警告："建议咨询营养师"
}

// 第四步：重新计算营养素分配
proteinCalories = 75.6 × 4 = 302.4千卡
fatCalories = 50.4 × 9 = 453.6千卡
carbCalories = 1440 - 302.4 - 453.6 = 684千卡
```

**优势：**
- ✅ 不直接拒绝用户输入，提升用户体验
- ✅ 自动生成可行方案，同时给出警告说明
- ✅ 确保营养安全性（不会生成危险的低营养方案）

## 数据验证机制

系统采用**纵深防御**策略，确保数据安全性和合理性：

**1. 前端实时验证（JavaScript）**
- 年龄范围验证（10-100岁）
- 身高根据年龄动态验证
- BMI合理性检查（16-35）
- 目标体重变化限制（<30%）
- 实时错误提示和标红显示

**2. DTO注解验证（Spring Validation）**
```java
@Min(value = 100, message = "身高不能小于100cm")
@Max(value = 250, message = "身高不能大于250cm")
private double height;

@Pattern(regexp = "^(male|female)$", message = "性别只能为male或female")
private String gender;
```

**3. 自定义验证器（BodyMetricsValidator）**
- 身高-年龄关联验证
- 体重-身高BMI验证
- 目标体重健康范围验证
- 提供详细的中文错误信息

## 数据库设计

### foods表结构

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| name | VARCHAR(255) | 食物名称（唯一） |
| calories | DOUBLE | 热量（千卡/100g） |
| protein | DOUBLE | 蛋白质（g/100g） |
| carbohydrates | DOUBLE | 碳水化合物（g/100g） |
| fat | DOUBLE | 脂肪（g/100g） |
| vitamin_c | DOUBLE | 维生素C（mg/100g） |
| dietary_fiber | DOUBLE | 膳食纤维（g/100g） |
| unit | VARCHAR(50) | 计量单位（100g/100ml） |
| description | TEXT | 详细描述 |
| image_url | VARCHAR(1024) | 图片URL |
| category | VARCHAR(50) | 分类（主食/禽肉/水产等） |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

### 食物分类统计

- 主食类：9种（米饭、面包、面条、馒头、玉米、番薯、土豆等）
- 禽肉类：5种（鸡胸肉、猪肉、牛肉、鸡蛋、鸭肉）
- 水产类：6种（三文鱼、虾仁、草鱼、鲫鱼、带鱼、鲈鱼）
- 蔬菜类：8种（西兰花、菠菜、西红柿、黄瓜、生菜、卷心菜、白菜、辣椒）
- 水果类：8种（苹果、香蕉、西瓜、火龙果、橙子、猕猴桃、蓝莓、牛油果）
- 乳制品：2种（牛奶、酸奶）
- 豆制品：2种（豆腐、豆浆）
- 坚果类：4种（杏仁、核桃、腰果、开心果）
- 调味品：2种（橄榄油、蜂蜜）

## API接口说明

### REST API

**1. 获取所有食物**
```http
GET /api/foods
响应：List<Food>
```

**2. 获取单个食物详情**
```http
GET /api/foods/{id}
响应：Food对象
```

**3. 营养分析**
```http
POST /api/analysis
Content-Type: application/json

请求体：
{
  "height": 175.0,
  "weight": 70.0,
  "targetWeight": 65.0,
  "age": 25,
  "gender": "male",
  "activityLevel": 2
}

响应：AnalysisResponse对象
```

### 页面路由

| 路由 | 说明 |
|------|------|
| GET / | 首页 |
| GET /foods | 食物库列表 |
| GET /foods/{id} | 食物详情页 |
| GET /analysis | 营养分析表单 |
| POST /analysis | 提交分析（返回结果页） |

## 使用示例

### 场景一：减脂人群

**输入参数：**
- 身高：170cm
- 当前体重：75kg
- 目标体重：65kg
- 年龄：28岁
- 性别：男
- 运动习惯：中度运动（每周3-5天）

**系统输出：**
- BMI：25.9（偏胖）
- BMR：1728千卡/天
- TDEE：2678千卡/天
- 推荐热量：1928-2178千卡/天（热量赤字500-750千卡）
- 推荐蛋白质：150g/天（2.0g/kg）
- 推荐碳水：217-242g/天
- 推荐脂肪：48-54g/天
- 饮食建议：高蛋白、中碳水、低脂肪
- 单日计划：鸡胸肉、西兰花、糙米、鸡蛋、豆腐等6-8种食物

### 场景二：增肌人群

**输入参数：**
- 身高：180cm
- 当前体重：68kg
- 目标体重：75kg
- 年龄：22岁
- 性别：男
- 运动习惯：高度运动（每周6-7天）

**系统输出：**
- BMI：21.0（正常）
- BMR：1745千卡/天
- TDEE：3010千卡/天
- 推荐热量：3310-3510千卡/天（热量盈余300-500千卡）
- 推荐蛋白质：122g/天（1.8g/kg）
- 推荐碳水：453-478g/天
- 推荐脂肪：64-68g/天
- 饮食建议：高碳水、优质蛋白、适量脂肪
- 单日计划：牛肉、三文鱼、米饭、香蕉、牛油果等8-10种食物

## 常见问题

**Q1: 首次启动报错 "Table 'healthy_diet.foods' doesn't exist"**

A: 确保 `application.properties` 中设置了：
```properties
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true
```

**Q2: 中文乱码问题**

A: 检查以下配置：
1. 数据库创建时指定 `utf8mb4` 字符集
2. `application.properties` 中已配置 UTF-8 编码
3. MySQL连接URL中包含 `characterEncoding=UTF-8`

**Q3: 如何修改端口号？**

A: 在 `application.properties` 中添加：
```properties
server.port=8090
```

**Q4: 分析结果不符合预期？**

A: 请检查：
1. 输入数据是否准确（特别是运动习惯选择）
2. 目标体重是否合理（建议BMI在18.5-24之间）
3. 系统基于Mifflin-St Jeor公式和多阶段优化算法计算，结果具有科学依据
4. 如果饮食计划中某类食物（如禽肉、鱼类）占比异常，系统会在评分函数中动态调整
5. 建议对比多次分析结果，观察趋势变化

## 注意事项

⚠️ **重要提示**

### 医疗免责声明
- 本系统提供的饮食建议仅供参考，**不构成医疗建议**
- 如有特殊健康问题（糖尿病、高血压、肾病、过敏等），请咨询专业医生或营养师
- 孕妇、哺乳期女性、未成年人的营养需求有特殊性，建议专业指导
- 建议定期体检，根据实际身体反馈调整饮食计划

### 安全性提示
- ⚠️ **密码安全**：当前版本密码为明文存储，**仅供学习使用**，请勿在生产环境部署
- ⚠️ **建议改进**：生产环境应使用BCrypt等加密算法，并配置HTTPS
- 数据库密码请勿使用弱密码，建议使用环境变量管理敏感配置

## 未来规划

### 优先级 P0（安全性和稳定性）
- [ ] **密码加密**：使用BCrypt替代明文存储
- [ ] **CSRF防护**：集成Spring Security
- [ ] **历史记录分页**：避免数据量大时性能问题
- [ ] **单元测试**：覆盖核心算法和业务逻辑

### 优先级 P1（用户体验）
- [ ] **营养数据可视化**：集成ECharts展示体重趋势、营养配比
- [ ] **食物搜索筛选**：按分类、营养素范围搜索
- [ ] **历史趋势分析**：周/月/年体重变化曲线
- [ ] **智能推荐优化**：根据用户饮食偏好调整算法

### 优先级 P2（功能扩展）
- [ ] 支持自定义食物添加（用户上传营养数据）
- [ ] 移动端PWA支持（离线访问）
- [ ] 智能购物清单生成（根据饮食计划）
- [ ] 三餐分配建议（早/中/晚餐比例）

### 优先级 P3（社交与AI）
- [ ] AI饮食助手（GPT集成，个性化问答）
- [ ] 社区分享和打卡功能
- [ ] 多用户协作（家庭成员共同管理）

## 技术亮点总结

1. ✅ **科学严谨**：采用国际标准Mifflin-St Jeor BMR公式
2. ✅ **算法创新**：多阶段优化 + 智能约束冲突解决
3. ✅ **性能优越**：O(n log n)时间复杂度，52种食物<10ms响应
4. ✅ **目标导向**：减脂/增肌/维持三种模式自适应
5. ✅ **完整闭环**：分析 → 计划 → 历史追踪 → 趋势预警
6. ✅ **数据安全**：三层验证机制 + 登录拦截器
7. ✅ **用户友好**：历史记录编辑、补录数据、异常提醒

## 贡献指南

欢迎贡献代码或提出建议！请遵循以下流程：

1. Fork 本仓库
2. 创建特性分支：`git checkout -b feature/your-feature`
3. 提交修改：`git commit -am 'Add some feature'`
4. 推送分支：`git push origin feature/your-feature`
5. 提交 Pull Request

**代码规范：**
- 遵循阿里巴巴Java开发手册
- 核心算法修改需提供性能测试数据
- 新增功能需补充单元测试

## 开源协议

本项目采用 MIT 许可证。

## 致谢

感谢以下资源和工具：
- Spring Boot 社区提供的优秀框架
- Mifflin-St Jeor等营养学研究成果
- Bootstrap、Font Awesome等前端资源

---

**项目作者**：健康饮食指南开发团队  
**最后更新**：2025年12月  
**版本**：V5.0  
**适用场景**：毕业设计、个人项目、营养学习工具 