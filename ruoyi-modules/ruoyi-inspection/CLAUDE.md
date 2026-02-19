[根目录](../../../CLAUDE.md) > [ruoyi-flex](../../CLAUDE.md) > [ruoyi-modules](../CLAUDE.md) > **ruoyi-inspection**

---

# 巡检管理模块 (ruoyi-inspection)

> 最后更新：2026-02-16

## 变更记录 (Changelog)

### 2026-02-16
- 初始化模块文档

---

## 模块职责

巡检管理模块是设备巡检管理系统的核心业务模块，负责：
- 巡检点管理（CRUD、导入导出、二维码生成）
- 巡查项目管理（状态型、数值型、文本型）
- 时段定义与巡检周期管理（5种周期类型）
- 巡检路线管理（点位绑定、顺序配置）
- 任务生成引擎（自动/手动生成）
- 停检管理（路线/点位级别）
- 巡检记录管理（记录查询、明细导出）

---

## 入口与启动

**模块类型**：业务模块（被 ruoyi-admin 依赖）

**依赖声明**：
```xml
<!-- ruoyi-admin/pom.xml -->
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>ruoyi-inspection</artifactId>
</dependency>
```

**包结构**：
```
com.ruoyi.inspection
├── controller/          # REST API控制器
├── service/            # 业务逻辑层
│   └── impl/          # 服务实现
├── mapper/            # MyBatis-Flex Mapper
├── domain/            # 实体类
│   ├── bo/           # 业务对象（请求参数）
│   ├── vo/           # 视图对象（响应数据）
│   ├── config/       # 周期配置类
│   └── excel/        # Excel导入导出DTO
├── util/             # 工具类
└── config/           # 配置类
```

---

## 对外接口

### 核心Controller

| Controller | 路径前缀 | 职责 |
|-----------|---------|------|
| InspectionPointController | /inspection/point | 巡检点管理 |
| InspectionItemController | /inspection/item | 巡查项目管理 |
| InspectionTimeSlotController | /inspection/timeslot | 时段定义管理 |
| InspectionCycleController | /inspection/cycle | 巡检周期管理 |
| InspectionRouteController | /inspection/route | 巡检路线管理 |
| InspectionTaskController | /inspection/task | 巡检任务管理 |
| RouteLockController | /inspection/lock | 停检管理 |
| InspectionRecordController | /inspection/record | 巡检记录管理 |

### 关键API示例

**1. 巡检点管理**
```java
// 查询巡检点列表
GET /inspection/point/list

// 新增巡检点
POST /inspection/point

// 批量导入巡检点
POST /inspection/point/import

// 生成二维码（批量）
POST /inspection/point/qrcode/batch
```

**2. 任务生成**
```java
// 手动生成任务（预估）
POST /inspection/task/estimate

// 手动生成任务（执行）
POST /inspection/task/generate

// 查询任务列表
GET /inspection/task/list
```

**3. 巡检记录**
```java
// 提交巡检记录
POST /inspection/record

// 查询巡检记录列表
GET /inspection/record/list

// 查询巡检记录明细
GET /inspection/record/{id}
```

---

## 关键依赖与配置

### Maven依赖

```xml
<!-- 核心依赖 -->
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>ruoyi-common-core</artifactId>
</dependency>

<!-- ZXing 二维码生成 -->
<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>core</artifactId>
    <version>3.5.0</version>
</dependency>

<!-- PDFBox PDF生成 -->
<dependency>
    <groupId>org.apache.pdfbox</groupId>
    <artifactId>pdfbox</artifactId>
    <version>2.0.27</version>
</dependency>
```

### 配置项

**任务生成配置**（TaskGenerationConfig.java）：
- 批量生成任务的批次大小
- 任务生成超时时间
- 并发控制参数

**周期类型**：
- DAILY：每几天
- WEEKLY：每几周
- MONTHLY：每几月
- YEARLY：每年（定期）
- ADHOC：临时

---

## 数据模型

### 核心实体

| 实体类 | 表名 | 职责 |
|-------|------|------|
| InspectionPoint | inspection_point | 巡检点 |
| InspectionItem | inspection_item | 巡查项目 |
| InspectionTimeSlot | inspection_time_slot | 时段定义 |
| InspectionCycle | inspection_cycle | 巡检周期 |
| InspectionRoute | inspection_route | 巡检路线 |
| InspectionRoutePoint | inspection_route_point | 路线点位关联 |
| InspectionTask | inspection_task | 巡检任务 |
| InspectionRecord | inspection_record | 巡检记录 |
| InspectionItemResult | inspection_item_result | 巡查项目结果 |

### 关键字段说明

**InspectionPoint（巡检点）**：
- point_code：点位编号（唯一）
- card_id：NFC卡ID
- qrcode_content：二维码内容
- dept_id：所属部门（数据隔离）

**InspectionCycle（巡检周期）**：
- cycle_type：周期类型（DAILY/WEEKLY/MONTHLY/YEARLY/ADHOC）
- cycle_config：周期配置（JSON格式）
- time_slot_ids：关联时段ID列表

**InspectionTask（巡检任务）**：
- route_id：关联路线
- task_date：任务日期
- time_slot_id：关联时段
- status：任务状态（待执行/已完成/已跳过）

---

## 测试与质量

### 单元测试
- 位置：`src/test/java/`（待补充）
- 覆盖率目标：核心业务逻辑 ≥ 70%

### 关键测试场景
1. 周期匹配算法测试（DailyCycleConfig、WeeklyCycleConfig等）
2. 任务生成逻辑测试（跨天时段、停检过滤）
3. 数据权限测试（部门隔离）
4. 二维码生成测试（批量生成、PDF导出）

### 代码质量
- 使用Lombok简化代码
- Controller层统一返回R<T>
- Service层使用接口+实现分离
- Mapper层使用MyBatis-Flex注解

---

## 常见问题 (FAQ)

### Q1: 如何添加新的周期类型？
A:
1. 在 `domain/config/` 下创建新的周期配置类，继承 `CycleConfigJson`
2. 实现 `matches(LocalDate date)` 方法
3. 在 `CycleMatchService` 中注册新类型

### Q2: 任务生成逻辑在哪里？
A: `InspectionTaskServiceImpl.generateTasks()` 方法，核心流程：
1. 查询所有启用的路线和周期
2. 遍历日期范围，匹配周期规则
3. 过滤停检路线/点位
4. 批量插入任务

### Q3: 如何实现数据权限隔离？
A: 基于 `dept_id` 字段，在Mapper层使用MyBatis-Flex的数据权限拦截器，自动过滤非本部门数据。

### Q4: 二维码内容格式是什么？
A: JSON格式：`{"pointCode":"P001","pointName":"设备A","cardId":"123456"}`

---

## 相关文件清单

### Controller层（8个）
- InspectionPointController.java
- InspectionItemController.java
- InspectionTimeSlotController.java
- InspectionCycleController.java
- InspectionRouteController.java
- InspectionTaskController.java
- RouteLockController.java
- InspectionRecordController.java

### Service层（核心）
- IInspectionPointService.java / InspectionPointServiceImpl.java
- IInspectionTaskService.java / InspectionTaskServiceImpl.java
- IInspectionRecordService.java / InspectionRecordServiceImpl.java
- CycleMatchService.java（周期匹配服务）
- IRouteLockService.java / RouteLockServiceImpl.java

### 工具类
- QrcodeUtils.java（二维码生成）
- PdfTemplateUtils.java（PDF模板生成）
- InspectionPointImportValidator.java（导入校验）
- TimeSlotValidator.java（时段校验）
- InspectionItemValidator.java（巡查项目校验）

### 配置类
- TaskGenerationConfig.java（任务生成配置）
- DailyCycleConfig.java（每几天周期）
- WeeklyCycleConfig.java（每几周周期）
- MonthlyCycleConfig.java（每几月周期）
- YearlyCycleConfig.java（每年周期）
- AdHocCycleConfig.java（临时周期）

---

## 开发指引

### 添加新接口
1. 在对应Controller中添加方法，使用 `@PostMapping` 或 `@GetMapping`
2. 定义Bo（请求参数）和Vo（响应数据）
3. 在Service层实现业务逻辑
4. 在Mapper层添加数据库操作

### 修改数据模型
1. 修改实体类（domain/）
2. 更新数据库DDL脚本
3. 更新Mapper接口
4. 更新Service层逻辑

### 调试技巧
- 使用 `@Slf4j` 注解打印日志
- 在 `application.yml` 中开启SQL日志：`mybatis-flex.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl`
- 使用Postman测试API

---

## 相关文档

- [数据库设计](../../../docs/3.architecture/shard/database-schema/)
- [后端组件设计](../../../docs/3.architecture/shard/backend-components/)
- [用户故事 - Epic2（巡检配置）](../../../docs/4.userStory/epic2/)
- [用户故事 - Epic3（任务生成）](../../../docs/4.userStory/epic3/)
