# 默认管理员策略

**适用范围**：BE-S03，local/dev/test、staging、production。

## 策略

`V4__admin_auth_schema.sql` 仍会插入本地开发用的默认管理员：

- 用户名：`admin`
- 显示名：`Local Admin`
- 密码：只以 BCrypt hash 形式存在于迁移脚本中

该默认管理员只允许在 `local`、`dev`、`test` profile 中直接启用。`staging` 和 `production` 启动时如果检测到该用户仍启用且密码 hash 仍是迁移脚本中的固定 hash，应用会拒绝启动。

## 环境变量

| 变量 | 默认值 | 用途 |
| --- | --- | --- |
| `DEFAULT_ADMIN_CHECK_ON_STARTUP` | `true` | 是否在启动期执行默认管理员策略检查。生产类环境必须保持开启。 |
| `DEFAULT_ADMIN_ENABLED` | `true` | 设为 `false` 时，启动期会禁用迁移脚本插入的默认 `admin` 用户。 |
| `DEFAULT_ADMIN_USERNAME` | `admin` | 默认管理员用户名。 |
| `DEFAULT_ADMIN_FIXED_PASSWORD_HASH` | 迁移脚本中的 BCrypt hash | 用于识别固定默认密码，不是登录明文密码。 |

## staging/production 准入

进入 staging 或 production 前必须满足以下任一条件：

1. 设置 `DEFAULT_ADMIN_ENABLED=false`，启动期自动禁用默认 `admin` 用户。
2. 在受控迁移或运维流程中轮换 `admin` 密码，使 `admin_users.password_hash` 不再等于固定默认 hash。

禁止通过关闭 `DEFAULT_ADMIN_CHECK_ON_STARTUP` 绕过 staging/production 检查。该开关只用于没有 schema 的测试上下文或一次性诊断。

## 验证

默认管理员策略由后端测试覆盖：

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=DefaultAdminPolicyStartupTests' test
```

覆盖场景：

- `staging` 检测到固定默认管理员时拒绝启动。
- `production` 即使传入历史兼容的 allow flag，也不能启用固定默认管理员。
- `production` 设置 `DEFAULT_ADMIN_ENABLED=false` 后启动，并禁用默认用户。
- `local` 允许保留默认管理员，方便开发。
