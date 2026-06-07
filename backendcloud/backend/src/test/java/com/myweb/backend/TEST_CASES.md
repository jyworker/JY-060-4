# 邮箱验证码注册 + 找回密码 单元测试用例清单

## 一、ErrorCode 异常码测试

| 测试用例编号 | 测试用例名称 | 测试内容 | 预期结果 |
|------------|------------|---------|---------|
| TC-ERR-001 | 异常码值验证 | 验证所有异常码的 code 和 msg 值 | 所有枚举值 code 唯一，msg 不为空 |
| TC-ERR-002 | 异常码唯一性 | 验证所有异常码 code 值不重复 | 无重复 code |

## 二、EmailCodeService 测试

| 测试用例编号 | 测试用例名称 | 测试内容 | 预期结果 |
|------------|------------|---------|---------|
| TC-EMAIL-001 | 发送验证码-成功 | 传入合法邮箱和 type=register | 发送成功，Redis 存储哈希值+盐 |
| TC-EMAIL-002 | 发送验证码-邮箱格式错误 | 传入非法邮箱格式 | 抛出 EMAIL_FORMAT_ERROR 异常 |
| TC-EMAIL-003 | 发送验证码-空邮箱 | 传入空字符串邮箱 | 抛出 EMAIL_FORMAT_ERROR 异常 |
| TC-EMAIL-004 | 发送验证码-邮箱限流60s | 同一邮箱 60s 内连续发送 2 次 | 第 2 次抛出 RATE_LIMIT_EMAIL 异常 |
| TC-EMAIL-005 | 发送验证码-IP限流每小时10次 | 同一 IP 1 小时内发送 11 次 | 第 11 次抛出 RATE_LIMIT_IP 异常 |
| TC-EMAIL-006 | 验证码哈希存储格式 | 发送验证码后检查 Redis 值 | 格式为 `md5hash:salt`，盐长度 8 |
| TC-EMAIL-007 | 验证验证码-成功 | 发送验证码后立即验证正确验证码 | 验证通过，Redis 记录删除（deleteAfterVerify=true） |
| TC-EMAIL-008 | 验证验证码-验证码错误 | 传入错误验证码 | 抛出 EMAIL_CODE_ERROR 异常 |
| TC-EMAIL-009 | 验证验证码-验证码过期 | 发送验证码后等待超过有效期再验证 | 抛出 EMAIL_CODE_EXPIRED 异常 |
| TC-EMAIL-010 | 验证验证码-参数为空 | 邮箱或验证码为空 | 抛出 PARAM_ERROR 异常 |
| TC-EMAIL-011 | 验证码一次性使用 | 验证成功后再次使用同一验证码验证 | 抛出 EMAIL_CODE_EXPIRED 异常 |
| TC-EMAIL-012 | 验证码大小写不敏感 | 验证码为字母组合时（当前为纯数字，保留扩展） | 大小写混合输入也能验证通过 |

## 三、MailService 测试

| 测试用例编号 | 测试用例名称 | 测试内容 | 预期结果 |
|------------|------------|---------|---------|
| TC-MAIL-001 | 发送 HTML 邮件 | 调用 sendHtmlMail 发送邮件 | 邮件发送成功无异常 |
| TC-MAIL-002 | 发送注册验证码邮件 | 调用 sendCodeMail type=register | 邮件主题为"注册验证码"，模板正确 |
| TC-MAIL-003 | 发送重置密码验证码邮件 | 调用 sendCodeMail type=reset | 邮件主题为"重置密码验证码"，模板正确 |
| TC-MAIL-004 | 发送失败异常处理 | SMTP 配置错误时发送邮件 | 抛出 EMAIL_SEND_FAILED 异常 |
| TC-MAIL-005 | 邮件模板变量渲染 | 模板中 {{code}} 变量是否正确渲染 | 验证码正确显示在邮件中 |

## 四、RateLimitAspect 限流切面测试

| 测试用例编号 | 测试用例名称 | 测试内容 | 预期结果 |
|------------|------------|---------|---------|
| TC-RATE-001 | IP 维度限流 | 同一 IP 在限制周期内超过 limit 次数 | 抛出 RATE_LIMIT_IP 异常 |
| TC-RATE-002 | EMAIL 维度限流 | 同一邮箱在限制周期内超过 limit 次数 | 抛出 RATE_LIMIT_EMAIL 异常 |
| TC-RATE-003 | 限流周期自动过期 | 超过 period 时间后重新计数 | 可以正常请求 |
| TC-RATE-004 | 不同 IP 互不影响 | A IP 触发限流，B IP 正常 | B IP 请求正常 |
| TC-RATE-005 | 限流 key 生成规则 | 验证 Redis key 格式 | `rate_limit:{key}:{ip/email}` |

## 五、LoginAttemptService 防爆破测试

| 测试用例编号 | 测试用例名称 | 测试内容 | 预期结果 |
|------------|------------|---------|---------|
| TC-LOGIN-001 | 登录失败计数 | 连续登录失败，检查计数 | 计数递增，Redis 存储正确 |
| TC-LOGIN-002 | 登录成功清除计数 | 登录失败后登录成功 | 计数清零，Redis 记录删除 |
| TC-LOGIN-003 | 达到最大失败次数锁定 | 连续失败 5 次（默认值） | 第 6 次调用 isBlocked 抛出异常 |
| TC-LOGIN-004 | 锁定时间自动过期 | 锁定后超过 lock-minutes 时间 | 可以重新尝试登录 |
| TC-LOGIN-005 | 不同用户互不影响 | A 用户锁定，B 用户正常 | B 用户登录正常 |

## 六、RegisterService 邮箱注册测试

| 测试用例编号 | 测试用例名称 | 测试内容 | 预期结果 |
|------------|------------|---------|---------|
| TC-REG-001 | 邮箱注册-成功 | 传入合法邮箱、验证码、用户名、密码 | 注册成功，用户数据写入数据库，email 字段正确 |
| TC-REG-002 | 邮箱注册-邮箱为空 | email 字段为空 | 返回"邮箱不能为空" |
| TC-REG-003 | 邮箱注册-验证码为空 | code 字段为空 | 返回"验证码不能为空" |
| TC-REG-004 | 邮箱注册-用户名为空 | username 为空 | 返回"用户名不能为空" |
| TC-REG-005 | 邮箱注册-密码为空 | password 为空 | 返回"密码不能为空" |
| TC-REG-006 | 邮箱注册-两次密码不一致 | password != confirmedPassword | 返回"两次密码输入不一致" |
| TC-REG-007 | 邮箱注册-邮箱已存在 | 使用已注册邮箱再次注册 | 返回"邮箱已被注册" |
| TC-REG-008 | 邮箱注册-用户名已存在 | 使用已存在用户名注册 | 返回"用户名已存在" |
| TC-REG-009 | 邮箱注册-验证码错误 | 传入错误验证码 | 返回"验证码错误" |
| TC-REG-010 | 邮箱注册-验证码过期 | 验证码过期后注册 | 返回"验证码已过期" |
| TC-REG-011 | 邮箱注册-用户名长度超限 | username 长度 >= 100 | 返回"用户名长度不能超100" |
| TC-REG-012 | 邮箱注册-密码长度超限 | password 长度 >= 100 | 返回"密码长度不能超过100" |
| TC-REG-013 | 注册后初始化数据 | 注册成功后检查关联表 | user_skin、user_skill、user_using_skill 初始化数据正确 |

## 七、PasswordResetService 找回密码测试

| 测试用例编号 | 测试用例名称 | 测试内容 | 预期结果 |
|------------|------------|---------|---------|
| TC-RESET-001 | 重置密码-成功 | 传入已注册邮箱、正确验证码、新密码 | 重置成功，密码更新为新密码 |
| TC-RESET-002 | 重置密码-邮箱为空 | email 为空 | 返回"邮箱不能为空" |
| TC-RESET-003 | 重置密码-验证码为空 | code 为空 | 返回"验证码不能为空" |
| TC-RESET-004 | 重置密码-新密码为空 | newPassword 为空 | 返回"密码不能为空" |
| TC-RESET-005 | 重置密码-两次密码不一致 | newPassword != confirmedPassword | 返回"两次密码输入不一致" |
| TC-RESET-006 | 重置密码-邮箱未注册 | 使用未注册邮箱重置 | 返回"邮箱未注册" |
| TC-RESET-007 | 重置密码-验证码错误 | 传入错误验证码 | 返回"验证码错误" |
| TC-RESET-008 | 重置密码-验证码过期 | 验证码过期后重置 | 返回"验证码已过期" |
| TC-RESET-009 | 重置密码-密码长度超限 | newPassword 长度 >= 100 | 返回"密码长度不能超过100" |
| TC-RESET-010 | 新密码加密存储 | 重置成功后检查数据库密码 | 密码为 BCrypt 加密格式 |
| TC-RESET-011 | 验证码一次性使用 | 重置成功后再次使用同一验证码 | 返回"验证码已过期" |

## 八、Controller 层集成测试

| 测试用例编号 | 测试用例名称 | 测试内容 | 预期结果 |
|------------|------------|---------|---------|
| TC-API-001 | POST /api/user/email/code | 发送验证码接口 | 返回 success_message=success |
| TC-API-002 | POST /api/user/account/register/email | 邮箱注册接口 | 返回 success_message=success |
| TC-API-003 | POST /api/user/account/password/reset | 重置密码接口 | 返回 success_message=success |
| TC-API-004 | 接口参数校验 | 缺失必要参数 | 返回对应错误信息 |
| TC-API-005 | 异常统一处理 | 服务层抛出 RTException | Controller 捕获并返回错误信息 |

## 九、数据库变更

| 变更项 | SQL 语句 |
|-------|---------|
| user 表增加 email 字段 | `ALTER TABLE user ADD COLUMN email VARCHAR(255) DEFAULT NULL COMMENT '邮箱' AFTER password;` |
| email 字段唯一索引 | `ALTER TABLE user ADD UNIQUE KEY uk_email (email);` |
