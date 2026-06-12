# 赛事数据库平台：角色 × 资源 × 动作审批矩阵

**版本**：v1.0  
**依赖文档**：
- `2026-06-11-sports-database-platform-security-observability.md`
- `2026-06-11-sports-database-platform-database-schema.md`
- `2026-06-11-sports-database-platform-api-spec.md`

**用途**：将权限模型从角色列表升级为角色 × 资源 × 动作矩阵，并定义发布/回滚等强审批约束。

---

## 1. 目标

1. 明确谁能做什么。
2. 明确哪些动作需要二次确认或 maker-checker。
3. 明确哪些动作必须落审计记录。
4. 明确发布和回滚的审批链路。

---

## 2. 角色定义

- `SUPER_ADMIN`：超级管理员
- `OPS_ADMIN`：运营管理员
- `REVIEWER`：审核员
- `EDITOR`：数据编辑
- `VIEWER`：只读观察者

---

## 3. 资源定义

- `competition`
- `team`
- `player`
- `match`
- `fact`
- `evidence`
- `review_task`
- `publication`
- `source`
- `rule`
- `sync_job`
- `audit_log`

---

## 4. 动作定义

- `create`
- `read`
- `update`
- `delete`
- `approve`
- `reject`
- `request_evidence`
- `publish`
- `rollback`
- `configure`
- `run`
- `replay`
- `view_audit`

---

## 5. 审批矩阵

| 角色 | 资源 | 动作 | 是否允许 | 备注 |
|---|---|---:|---:|---|
| SUPER_ADMIN | 全部 | 全部 | 是 | 可做最终审批 |
| OPS_ADMIN | competition/team/player/source/rule | create/update/read/configure | 是 | 规则与来源配置需审计 |
| OPS_ADMIN | publication | publish/rollback | 是 | 需要 maker-checker 二次确认 |
| REVIEWER | fact/evidence/review_task | read/approve/reject/request_evidence | 是 | 仅审核动作 |
| EDITOR | competition/team/player/match/fact/evidence | create/update/read | 是 | 不能发布 |
| VIEWER | competition/team/player/match/publication | read | 是 | 只读 |
| REVIEWER | publication | rollback | 否 | 回滚必须由 OPS_ADMIN 或 SUPER_ADMIN 执行 |
| EDITOR | source/rule | configure | 否 | 配置权限隔离 |
| VIEWER | audit_log | view_audit | 否 | 默认不可看审计详情 |

---

## 6. 强审批约束

### 6.1 发布
发布必须满足：
1. 审核通过
2. 发布人提交
3. 二次确认人确认
4. 写入审计日志
5. 生成发布批次与快照

### 6.2 回滚
回滚必须满足：
1. 选择目标发布批次
2. 校验快照完整性
3. 二次确认
4. 写入审计日志
5. 前台切换当前批次

### 6.3 规则变更
规则变更必须：
- 写审计日志
- 记录变更前后规则内容
- 由 OPS_ADMIN 或 SUPER_ADMIN 执行

---

## 7. 数据库支持建议

建议在以下表增加审批关联字段：
- `publication_records.approval_record_id`
- `audit_logs.request_id`
- `audit_logs.trace_id`
- `review_tasks.decision`
- `review_tasks.assigned_to`

---

## 8. 结论

后续权限实现不应只停留在“角色能不能访问接口”，而应落实到资源和动作粒度，尤其是发布、回滚和规则配置必须有强审批和审计链路。
