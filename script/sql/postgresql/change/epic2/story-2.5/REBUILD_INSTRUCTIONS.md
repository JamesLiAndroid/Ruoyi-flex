# MapStruct 映射器重新生成说明

## 问题原因

添加 remark 字段后，MapStruct 生成的映射器代码没有包含 remark 字段的映射逻辑。
当前生成的映射器缺少：
```java
inspectionCycleVo.setRemark( arg0.getRemark() );
```

## 临时解决方案（已实施）

在 `InspectionCycleServiceImpl.convertToVo()` 方法中添加手动映射：
```java
if (vo != null && cycle != null) {
    vo.setRemark(cycle.getRemark());
}
```

## 永久解决方案（推荐）

### 在 IDEA 中重新编译项目

1. **方式一：Rebuild Project（推荐）**
   - 点击菜单：Build → Rebuild Project
   - 等待编译完成（约1-2分钟）
   - MapStruct 会自动重新生成所有映射器代码

2. **方式二：Maven Clean Install**
   - 打开 Maven 工具窗口
   - 展开项目 → Lifecycle
   - 双击 clean，然后双击 install
   - 或者在 Terminal 中执行：
     ```bash
     mvn clean install -DskipTests
     ```

3. **验证生成结果**
   - 检查文件：
     ```
     ruoyi-modules/ruoyi-inspection/target/generated-sources/annotations/
     com/ruoyi/inspection/domain/InspectionCycleToInspectionCycleVoMapperImpl.java
     ```
   - 确认包含以下代码：
     ```java
     inspectionCycleVo.setRemark( arg0.getRemark() );
     ```

4. **重启后端服务**
   - 停止当前运行的 RuoYiApplication
   - 重新启动应用

5. **测试功能**
   - 访问周期管理页面
   - 点击详情按钮
   - 确认备注信息正确显示

## 注意事项

- MapStruct 在编译时生成映射代码，添加新字段后必须重新编译
- 推荐使用 IDEA 的 Rebuild Project 功能，比 Maven 命令更可靠
- 如果重新编译后问题仍存在，请检查：
  1. Entity、BO、VO 三个类中的 remark 字段是否都有 @Column 注解
  2. @AutoMapper 注解是否正确配置
  3. 清理并重新导入 Maven 依赖

## 相关文件

- Entity: `ruoyi-modules/ruoyi-inspection/src/main/java/com/ruoyi/inspection/domain/InspectionCycle.java`
- BO: `ruoyi-modules/ruoyi-inspection/src/main/java/com/ruoyi/inspection/domain/bo/InspectionCycleBo.java`
- VO: `ruoyi-modules/ruoyi-inspection/src/main/java/com/ruoyi/inspection/domain/vo/InspectionCycleVo.java`
- Service: `ruoyi-modules/ruoyi-inspection/src/main/java/com/ruoyi/inspection/service/impl/InspectionCycleServiceImpl.java`
- 生成的映射器: `target/generated-sources/annotations/.../InspectionCycleToInspectionCycleVoMapperImpl.java`
