# Five-Day Key Rewrite Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan day-by-day with checkpoints. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 用 5 天重写长理星球后端最适合实习面试讲的关键部分，恢复 Spring Boot 编码手感，并沉淀可讲项目亮点。

**Architecture:** 不直接大改原业务代码，优先在 `demo` 或新建练习包中重写“最小可运行版本”，再对照原项目实现。每天只打一条主线：认证、缓存点赞、MQ 通知、聊天策略、校务工具/复盘。

**Tech Stack:** Java 21, Spring Boot 3.3.4, Maven, MyBatis-Plus, Redis, RabbitMQ, RocketMQ, WebSocket/Netty, JUnit 5.

## Global Constraints

- 每天只重写一个核心链路，避免贪多。
- 每天至少写 1 个可运行测试或可手动验证接口。
- 每天结束必须产出 3 句话：业务场景、技术方案、可优化点。
- 练习代码优先放在 `demo` 模块，避免破坏现有业务模块。
- 如果当天精力不够，只完成“最小闭环”，不要追求完整复刻。

---

## Day 1: 重写用户登录认证最小闭环

**目标：** 找回 Controller -> Service -> Util -> Redis 的手感，能讲 JWT + refresh token 的认证体系。

**对照原文件：**
- `user-system/src/main/java/com/creamakers/usersystem/controller/AuthController.java`
- `user-system/src/main/java/com/creamakers/usersystem/service/impl/UserAuthServiceImpl.java`
- `user-system/src/main/java/com/creamakers/usersystem/common/interceptor/TokenInterceptor.java`
- `user-system/src/main/java/com/creamakers/usersystem/util/JwtUtil.java`
- `user-system/src/main/java/com/creamakers/usersystem/util/RedisUtil.java`

**重写范围：**
- Create: `demo/src/main/java/com/example/demo/auth/AuthController.java`
- Create: `demo/src/main/java/com/example/demo/auth/AuthService.java`
- Create: `demo/src/main/java/com/example/demo/auth/JwtPracticeUtil.java`
- Create: `demo/src/main/java/com/example/demo/auth/TokenPracticeInterceptor.java`
- Create: `demo/src/test/java/com/example/demo/auth/AuthServiceTest.java`

**接口设计：**
- `POST /practice/auth/login`
- 输入：`username`, `password`, `deviceId`
- 输出：`accessToken`
- 内部：生成 access token + refresh token，refresh token 用 `refresh:{username}:{deviceId}` 作为 key。

**Steps:**

- [ ] Step 1: 先读原认证链路 30 分钟，只画一条链路：登录 -> 生成 token -> Redis 存 refresh token -> 拦截器校验。
- [ ] Step 2: 写 `AuthServiceTest`，先测登录成功会返回 access token。
- [ ] Step 3: 写 `JwtPracticeUtil`，只实现 `generateAccessToken`, `generateRefreshToken`, `getUsername`, `getDeviceId`。
- [ ] Step 4: 写 `AuthService`，用内存 Map 模拟用户，先不接数据库。
- [ ] Step 5: 写 `TokenPracticeInterceptor`，校验 `Authorization: Bearer xxx` 和 Redis refresh token 是否存在。
- [ ] Step 6: 手动调用 `/practice/auth/login`，拿 token 再访问受保护接口。
- [ ] Step 7: 写当天复盘：为什么 access token 短期、refresh token 长期，为什么要按 deviceId 存。

**验收标准：**
- 能跑通登录。
- 能说清楚 token 和 Redis key 的关系。
- 能指出原项目亮点：`TokenInterceptor` 对比 access token 和 refresh token 的时间戳，支持设备维度登录态控制。

**面试话术：**

“认证模块使用 access token + refresh token。access token 负责接口访问，refresh token 按用户名和设备 ID 存 Redis。拦截器解析 Bearer token 后，会校验 Redis 中对应设备的 refresh token 是否存在，避免只靠 JWT 无状态导致无法踢下线。”

---

## Day 2: 重写新鲜事点赞缓存链路

**目标：** 练 Redis Set、计数器、定时回刷 DB，掌握高频写削峰。

**对照原文件：**
- `fresh-system/src/main/java/com/creamakers/fresh/system/service/Impl/LikeServiceImpl.java`
- `fresh-system/src/main/java/com/creamakers/fresh/system/utils/JobServer.java`
- `fresh-system/src/main/java/com/creamakers/fresh/system/constants/RedisKeyConstant.java`
- `fresh-system/src/main/java/com/creamakers/fresh/system/dao/FreshNewsMapper.java`

**重写范围：**
- Create: `demo/src/main/java/com/example/demo/like/LikePracticeService.java`
- Create: `demo/src/main/java/com/example/demo/like/LikePracticeController.java`
- Create: `demo/src/main/java/com/example/demo/like/LikeFlushJob.java`
- Create: `demo/src/test/java/com/example/demo/like/LikePracticeServiceTest.java`

**接口设计：**
- `POST /practice/news/{newsId}/likes/{userId}`
- 第一次调用点赞，再次调用取消点赞。
- Redis key:
  - `practice:news:liked:{newsId}` 存用户 Set。
  - `practice:news:like-count:{newsId}` 存增量点赞数。

**Steps:**

- [ ] Step 1: 对照 `LikeServiceImpl#likeNews`，手写伪代码，不看 IDE 自动补全。
- [ ] Step 2: 写测试：同一个用户第一次点赞后 Set 中存在 userId，计数 +1。
- [ ] Step 3: 写测试：同一个用户再次点赞后 Set 移除 userId，计数 -1。
- [ ] Step 4: 实现 `LikePracticeService#toggleLike(Long newsId, Long userId)`。
- [ ] Step 5: 实现 `LikeFlushJob#flushNewsLikeCount()`，先打印要回刷的数据，不急着接真实 DB。
- [ ] Step 6: 对照原项目，找出 `redisTemplate.keys(...)` 的风险，并写下替代方案 `SCAN`。
- [ ] Step 7: 写当天复盘：为什么点赞不能每次直接 update DB。

**验收标准：**
- 点赞/取消点赞逻辑能通过测试。
- 能说清楚 Redis Set 防重复点赞、Value 计数承接热点写。
- 能主动说出优化：`keys` 会阻塞 Redis，应改成 `SCAN` 或维护待回刷队列。

**面试话术：**

“点赞属于高频写，如果每次都更新数据库，会造成热点行压力。项目里先用 Redis Set 判断用户是否点过赞，再用 Redis 计数记录点赞增量，最后通过定时任务批量回刷数据库，降低数据库写压力。”

---

## Day 3: 重写 RabbitMQ 通知链路

**目标：** 练异步解耦，把“点赞/评论”与“生成通知/推送用户”拆开。

**对照原文件：**
- `fresh-system/src/main/java/com/creamakers/fresh/system/service/Impl/LikeServiceImpl.java`
- `fresh-system/src/main/java/com/creamakers/fresh/system/service/Impl/CommentServiceImpl.java`
- `fresh-system/src/main/java/com/creamakers/fresh/system/utils/MqListener.java`
- `fresh-system/src/main/java/com/creamakers/fresh/system/config/RabbitConfig.java`
- `fresh-system/src/main/java/com/creamakers/fresh/system/utils/WebSocketService.java`

**重写范围：**
- Create: `demo/src/main/java/com/example/demo/notice/NoticeMessage.java`
- Create: `demo/src/main/java/com/example/demo/notice/NoticeProducer.java`
- Create: `demo/src/main/java/com/example/demo/notice/NoticeConsumer.java`
- Create: `demo/src/main/java/com/example/demo/notice/NoticeController.java`

**接口设计：**
- `POST /practice/notices/like/{newsId}`
- Controller 调 Producer。
- Producer 发消息：`receiverId`, `type`, `content`, `bizId`。
- Consumer 收到后打印“保存通知 + 推送用户”。

**Steps:**

- [ ] Step 1: 先不接 RabbitMQ，写 `NoticeProducer` 接口和一个内存实现。
- [ ] Step 2: 写 `NoticeMessage`，字段固定为 `receiverId`, `type`, `content`, `bizId`, `createTime`。
- [ ] Step 3: 写 Controller，调用内存 Producer，确认接口能走通。
- [ ] Step 4: 再替换为 RabbitMQ Producer，发送到 `practice.notice.exchange`。
- [ ] Step 5: 写 RabbitMQ Consumer，监听 `practice.notice.queue`。
- [ ] Step 6: 对照原 `MqListener`，总结它处理了哪些通知类型：评论、回复、点赞、收藏。
- [ ] Step 7: 写当天复盘：MQ 解决了什么问题，失败重试/幂等应该怎么做。

**验收标准：**
- 至少能跑通内存版 Producer/Consumer。
- 如果本地 RabbitMQ 可用，跑通真实消息投递。
- 能说清楚“主流程不等待通知推送”的价值。

**面试话术：**

“新鲜事模块把评论、点赞、收藏后的通知生成异步化。业务服务只负责投递消息，消费者再查询接收人、落库通知并通过 WebSocket 推送。这样主链路更短，也方便后续做失败重试和通知类型扩展。”

---

## Day 4: 重写聊天消息策略工厂

**目标：** 练设计模式，这是全项目最值得面试讲的部分。

**对照原文件：**
- `chat-system/src/main/java/com/hayaizo/chatsystem/common/strategy/AbstractMsgHandler.java`
- `chat-system/src/main/java/com/hayaizo/chatsystem/common/strategy/MsgHandlerFactory.java`
- `chat-system/src/main/java/com/hayaizo/chatsystem/common/strategy/msg/TextMsgHandler.java`
- `chat-system/src/main/java/com/hayaizo/chatsystem/service/Impl/ChatServiceImpl.java`
- `chat-system/src/main/java/com/hayaizo/chatsystem/common/event/listener/MessageSendListener.java`
- `chat-system/src/main/java/com/hayaizo/chatsystem/common/consumer/MsgSendConsumer.java`

**重写范围：**
- Create: `demo/src/main/java/com/example/demo/chat/MessageType.java`
- Create: `demo/src/main/java/com/example/demo/chat/ChatMessageRequest.java`
- Create: `demo/src/main/java/com/example/demo/chat/AbstractPracticeMsgHandler.java`
- Create: `demo/src/main/java/com/example/demo/chat/PracticeMsgHandlerFactory.java`
- Create: `demo/src/main/java/com/example/demo/chat/TextPracticeMsgHandler.java`
- Create: `demo/src/main/java/com/example/demo/chat/ImagePracticeMsgHandler.java`
- Create: `demo/src/main/java/com/example/demo/chat/ChatPracticeService.java`
- Create: `demo/src/test/java/com/example/demo/chat/ChatPracticeServiceTest.java`

**接口设计：**
- `ChatPracticeService#send(ChatMessageRequest request, Long uid)`
- `AbstractPracticeMsgHandler#checkAndSave(ChatMessageRequest request, Long uid)`
- `AbstractPracticeMsgHandler#saveExtra(...)`
- `AbstractPracticeMsgHandler#show(...)`

**Steps:**

- [ ] Step 1: 写 `MessageType`，定义 `TEXT=1`, `IMAGE=2`。
- [ ] Step 2: 写 `PracticeMsgHandlerFactory`，内部用 `ConcurrentHashMap<Integer, AbstractPracticeMsgHandler<?>>`。
- [ ] Step 3: 写抽象类 `AbstractPracticeMsgHandler`，在 `@PostConstruct` 中注册自己。
- [ ] Step 4: 写 `TextPracticeMsgHandler`，实现文本消息保存和展示。
- [ ] Step 5: 写 `ImagePracticeMsgHandler`，实现图片 URL 消息保存和展示。
- [ ] Step 6: 写 `ChatPracticeService#send`，按消息类型取 Handler。
- [ ] Step 7: 写测试：TEXT 消息会进入文本 Handler，IMAGE 消息会进入图片 Handler。
- [ ] Step 8: 对照原 `ChatServiceImpl#sendMsg`，补上“发送后发布事件”的伪代码。
- [ ] Step 9: 写当天复盘：策略模式、模板方法、事件模式分别解决什么问题。

**验收标准：**
- 新增消息类型时不需要改 `ChatPracticeService`。
- 能清楚讲出“工厂 + 策略 + 模板方法”的协作关系。
- 能指出原项目的优化点：事务事件建议从 `BEFORE_COMMIT` 调整为 `AFTER_COMMIT` 或 RocketMQ 事务消息闭环。

**面试话术：**

“聊天模块没有把不同消息类型写成一堆 if/else，而是用消息处理器工厂按类型分发。抽象 Handler 定义消息保存骨架，子类只负责文本、图片等差异逻辑。这样后续新增语音、文件消息时，只需要新增 Handler，不需要改聊天主流程。”

---

## Day 5: 重写校务工具小闭环 + 总复盘

**目标：** 练真实业务集成能力，并把 4 天内容串成完整面试项目。

**对照原文件：**
- `tool-system/src/main/java/com/creamakers/toolsystem/controller/ToolController.java`
- `tool-system/src/main/java/com/creamakers/toolsystem/service/ToolService.java`
- `tool-system/src/main/java/com/creamakers/toolsystem/spiderMethond/GetCookies.java`
- `tool-system/src/main/java/com/creamakers/toolsystem/spiderMethond/GetCourseInfo.java`
- `tool-system/src/main/java/com/creamakers/toolsystem/component/ScheduledTasks.java`

**重写范围：**
- Create: `demo/src/main/java/com/example/demo/tool/CourseQueryController.java`
- Create: `demo/src/main/java/com/example/demo/tool/CourseQueryService.java`
- Create: `demo/src/main/java/com/example/demo/tool/CourseParser.java`
- Create: `demo/src/test/java/com/example/demo/tool/CourseParserTest.java`
- Create: `docs/interview/长理星球-5天重写复盘.md`

**接口设计：**
- `POST /practice/tools/courses/parse`
- 输入：一段简化 HTML。
- 输出：课程名、老师、周次、教室、星期。

**Steps:**

- [ ] Step 1: 从原 `GetCourseInfo` 抽出最小 HTML 片段，写入测试字符串。
- [ ] Step 2: 写 `CourseParserTest`，断言能解析课程名、教师、教室。
- [ ] Step 3: 实现 `CourseParser#parse(String html)`。
- [ ] Step 4: 写 `CourseQueryService`，模拟“登录拿 Cookie -> 拉 HTML -> 解析”的流程。
- [ ] Step 5: 写 Controller，暴露解析接口。
- [ ] Step 6: 看 `ScheduledTasks`，理解作业提醒定时任务和邮件发送。
- [ ] Step 7: 写总复盘文档，必须包含：整体架构、认证链路、点赞缓存、MQ 通知、聊天策略、校务工具、3 个优化点。
- [ ] Step 8: 录一遍 2 分钟项目介绍，卡壳的地方回到文档补。

**验收标准：**
- 能用测试验证 HTML 解析逻辑。
- 能把 5 个模块串成一个完整项目故事。
- 能答出“你负责/学习最深的是哪块”：推荐回答 `fresh-system` + `chat-system`。

**最终面试话术：**

“我用 5 天重新拆解并手写了这个项目的关键链路。第一天重写认证，理解 JWT 和 Redis refresh token；第二天重写点赞缓存，理解高频写削峰；第三天重写 RabbitMQ 通知，理解异步解耦；第四天重写聊天策略工厂，理解设计模式和 RocketMQ 推送链路；第五天重写校务工具解析，并把项目整理成面试复盘。这个过程让我不仅能讲项目用了什么技术，还能讲为什么这么设计，以及如果上线我会怎么优化。”

---

## Daily Rhythm

每天建议 2.5 到 3 小时：

- 20 分钟：读原代码，只读当天目标文件。
- 30 分钟：手写链路图或伪代码。
- 80 分钟：重写最小版本。
- 30 分钟：测试或手动调用。
- 20 分钟：写面试话术和优化点。

## Execution Handoff

Plan complete and saved to `docs/superpowers/plans/2026-07-28-five-day-key-rewrite.md`.

Two execution options:

1. Inline Execution - 每天在当前会话里跟我一起写，我会先让你口述思路，再带你补代码。
2. Guided Review - 你自己先写，我每天帮你 review、提问、补面试话术。

推荐选择 Inline Execution，因为你的目标是恢复编码手感，不是只看答案。
