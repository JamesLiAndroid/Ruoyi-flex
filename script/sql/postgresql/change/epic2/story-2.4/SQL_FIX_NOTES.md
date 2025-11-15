# PostgreSQL SQL 语法修复说明

## 问题描述

### 1. 表结构语法错误
在执行 `001_create_time_period_tables.sql` 时遇到以下错误：
```
ERROR: 语法错误 在 "COMMENT" 或附近的
LINE 18: period_name VARCHAR(100) NOT NULL COMMENT '时段名称（如...
```

### 2. 字典表结构错误
在执行 `002_add_time_period_category_dict.sql` 时遇到以下错误：
```
ERROR: 关系 "sys_dict_type" 的 "status" 字段不存在
LINE 12: status,
```

## 原因分析

### 1. MySQL 与 PostgreSQL 的语法差异
这是 **MySQL 与 PostgreSQL 的语法差异** 导致的：

#### MySQL 语法 (错误)
```sql
CREATE TABLE example (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '名称注释'  -- ❌ PostgreSQL 不支持
);
```

#### PostgreSQL 语法 (正确)
```sql
CREATE TABLE example (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL  -- ✅ 先创建表，不加注释
);

-- 单独添加注释
COMMENT ON COLUMN example.name IS '名称注释';
```

### 2. 字典表结构差异
通过分析发现，ruoyi-flex项目的字典表结构与传统设计不同：

- **sys_dict_type表**: 没有 `status` 字段，字典类型默认都是可用的
- **sys_dict_data表**: 没有 `status` 字段，使用 `is_default` 字段表示是否为默认值
- **必填字段**: 两个表都有 `tenant_id`, `version`, `create_by`, `update_by` 等必填字段

## 修复内容

### 1. 表结构定义语法修复
**修复前 (MySQL风格):**
```sql
period_name VARCHAR(100) NOT NULL COMMENT '时段名称（如：早中晚三班）'
```

**修复后 (PostgreSQL风格):**
```sql
period_name VARCHAR(100) NOT NULL  -- 注释单独添加
```

### 2. 字典表数据插入修复
**修复前 (错误的字段引用):**
```sql
INSERT INTO sys_dict_type (
    dict_name,
    dict_type,
    status,  -- ❌ 该字段不存在
    create_time,
    remark
) VALUES (...);
```

**修复后 (最终解决方案 - 手动指定ID):**
```sql
-- 采用与项目中其他SQL文件相同的方法：手动指定ID
INSERT INTO sys_dict_type (
    dict_id,
    dict_name,
    dict_type,
    tenant_id,
    version,
    create_by,
    create_time,
    update_by,
    update_time,
    remark
) VALUES (
    1000,  -- ✅ 手动指定ID，避免序列依赖问题
    '时段类别',
    'time_period_category',
    ...
);
```

### 3. 可延迟约束定义
**修复前 (错误的索引语法):**
```sql
CREATE UNIQUE INDEX uk_slot_order_num_period_tenant
ON inspection_time_slot(period_id, order_num, tenant_id)
DEFERRABLE INITIALLY DEFERRED;  -- ❌ PostgreSQL不支持
```

**修复后 (正确的约束语法):**
```sql
ALTER TABLE inspection_time_slot
ADD CONSTRAINT uk_slot_order_num_period_tenant
UNIQUE (period_id, order_num, tenant_id)
DEFERRABLE INITIALLY DEFERRED;  -- ✅ PostgreSQL标准语法
```

## 主要语法差异对比

| 功能 | MySQL | PostgreSQL |
|------|--------|------------|
| 字段注释 | `COLUMN TYPE COMMENT 'text'` | `COMMENT ON COLUMN table.column IS 'text'` |
| 表注释 | `CREATE TABLE (...) COMMENT='text'` | `COMMENT ON TABLE table IS 'text'` |
| 自增主键 | `INT AUTO_INCREMENT` | `SERIAL` 或 `BIGSERIAL` |
| 布尔类型 | `TINYINT(1)` | `BOOLEAN` 或 `SMALLINT` |
| 当前时间 | `CURRENT_TIMESTAMP` | `CURRENT_TIMESTAMP` (相同) |
| 可延迟约束 | `UNIQUE KEY (...) DEFERRABLE` | `ALTER TABLE ADD CONSTRAINT ... UNIQUE (...) DEFERRABLE` |
| 字典状态管理 | `status` 字段 | `is_default` 字段或无状态字段 |
| 自增ID插入 | 可省略自增字段 | 必须指定 `nextval('sequence_name')` |

## 验证方法

### 1. 语法检查
```bash
# 检查SQL文件语法 (需要安装postgresql-client)
psql -U postgres -d your_database -c "\i 001_create_time_period_tables.sql"
```

### 2. 查看注释
```sql
-- 查看表注释
\d+ inspection_time_period

-- 查看字段注释
SELECT col_description('inspection_time_period'::regclass, 2);
```

### 3. 字典数据验证
```sql
-- 验证字典类型插入
SELECT * FROM sys_dict_type WHERE dict_type = 'time_period_category';

-- 验证字典数据插入
SELECT * FROM sys_dict_data WHERE dict_type = 'time_period_category' ORDER BY dict_sort;
```

## 最佳实践

1. **分离表结构与注释**: 先创建表结构，再单独添加注释
2. **使用标准语法**: 避免使用数据库特定的扩展语法
3. **版本管理**: 将表结构与注释分离到不同的SQL文件中
4. **测试验证**: 在不同数据库环境中测试SQL脚本
5. **字段验证**: 插入数据前确认表结构，避免引用不存在的字段

## 相关文件
- 修复后的SQL文件:
  - `001_create_time_period_tables.sql` (表结构创建)
  - `002_add_time_period_category_dict.sql` (字典数据插入)
- 修复说明文档: `SQL_FIX_NOTES.md`

### 3. 菜单表数据插入修复
**问题**: `sys_menu`表的`menu_id`字段不能为空
**修复方案**: 采用与字典表相同的方法，手动指定菜单ID

**修复前 (使用序列函数):**
```sql
INSERT INTO sys_menu (
    menu_name,
    parent_id,
    ...
) VALUES (
    '时段定义管理',
    (SELECT currval('sys_menu_menu_id_seq')),  -- ❌ 序列函数可能不存在
    ...
);
```

**修复后 (手动指定ID):**
```sql
INSERT INTO sys_menu (
    menu_id,  -- ✅ 必须指定主键ID
    menu_name,
    parent_id,
    ...
) VALUES (
    2008,  -- ✅ 手动指定ID，避免序列依赖
    '时段定义管理',
    ...
);
```

## 影响范围
此修复确保SQL脚本可以在PostgreSQL数据库中正确执行，避免了以下问题：
1. MySQL特定语法导致的兼容性问题
2. 字典表结构理解错误导致的字段引用问题
3. 可延迟约束语法错误问题
4. 主键ID生成策略差异问题（PostgreSQL中BIGINT vs BIGSERIAL）

修复后的脚本完全符合PostgreSQL语法标准，可以正确创建时段管理相关的数据库结构。