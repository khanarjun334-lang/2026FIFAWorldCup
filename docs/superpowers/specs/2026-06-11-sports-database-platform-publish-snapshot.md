# 赛事数据库平台：发布快照与回滚设计

**版本**：v1.0  
**依赖文档**：
- `2026-06-11-sports-database-platform-prd.md`
- `2026-06-11-sports-database-platform-database-schema.md`
- `2026-06-11-sports-database-platform-api-spec.md`
- `2026-06-11-sports-database-platform-tech-architecture.md`

**用途**：补充发布、快照、回滚与历史版本保留机制，确保前台可恢复到可审计的历史状态。

---

## 1. 问题说明

仅依赖 `publication_records` 不足以支撑可靠回滚，因为它只记录发布行为，不保存可直接恢复的内容快照。

回滚需要满足：
- 能恢复历史实体内容
- 能保留完整不可变历史记录
- 能追溯每次发布对应的事实和证据
- 能按发布批次恢复前台展示状态

---

## 2. 新增快照模型

### 2.1 `publication_snapshots` 发布快照表

#### 说明
保存某次发布批次中，前台实际读取的不可变 JSON 快照。

#### 字段
- `id` bigint / varchar PK
- `publication_batch_id` varchar(100) NOT NULL
- `entity_type` varchar(50) NOT NULL
- `entity_id` varchar(100) NOT NULL
- `snapshot_json` json NOT NULL
- `snapshot_hash` varchar(128) NOT NULL
- `source_fact_id` bigint nullable
- `source_version` int nullable
- `is_current` boolean default false
- `created_at` datetime
- `updated_at` datetime

#### 索引建议
- `idx_publication_snapshots_batch(publication_batch_id)`
- `idx_publication_snapshots_entity(entity_type, entity_id)`
- `idx_publication_snapshots_hash(snapshot_hash)`
- `idx_publication_snapshots_current(is_current)`

---

## 3. 发布批次模型

### 3.1 发布批次含义
一个发布批次表示一次完整的审核通过后上线动作，可能包含多个实体快照。

### 3.2 建议字段
发布记录表中的 `publication_batch_id` 应与快照表关联，确保：
- 一次发布可对应多个实体
- 前台切换的是“当前批次”
- 回滚只需要切回目标批次

---

## 4. 回滚机制

### 4.1 回滚原则
- 回滚不是修改原始发布内容
- 回滚是将某个历史批次重新标记为当前批次
- 不删除快照，只改变当前指向

### 4.2 回滚步骤
1. 管理员选择目标发布批次
2. 系统检查快照完整性
3. 将目标批次设为当前
4. 将原当前批次标记为历史
5. 前台读取新当前快照

### 4.3 回滚限制
若目标批次缺少关键实体快照，则不允许回滚。

---

## 5. 前台读取原则

前台接口只读取：
- 当前有效发布批次
- 当前有效快照

前台不得直接读取：
- 审核中事实
- 冲突中的事实
- 临时生成但未发布的分析结果

---

## 6. 数据保留建议

### 6.1 永久保留
- 发布快照
- 发布批次记录
- 审计日志

### 6.2 可归档
- 过期采集临时数据
- 已完成任务的中间中间态数据

---

## 7. 与现有表的关系

- `publication_records` 记录发布动作
- `publication_snapshots` 记录发布内容
- `facts` 记录业务事实
- `evidences` 记录证据
- `review_tasks` 记录审核过程

---

## 8. 总结

发布快照是回滚能力的核心补充。只有把发布内容固化为不可变快照，平台才能真正满足“发布可追溯、回滚可恢复、历史可审计”的工程要求。
