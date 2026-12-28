# Agent 入行学习路线：用苍穹外卖练应用开发

> 配套执行清单：[70 天每日学习计划](./plans.md)。先按约两周完成[黑马点评核心训练](../pro3-dp/plans/README.md)，再开始 Agent Day 01。主项目：[pro2-cq/backend](../pro2-cq/backend/README.md)。
>
> 参考了苍穹外卖 Java 源码、尚硅谷大模型技术资料 Word 目录、6 张学习路线截图和岗位样例。尚硅谷网盘内部视频与源码尚未读取，选课建议基于目录，不代表对课程质量的评价。

**建议走「全栈开发 + AI Agent 应用工程师」路线，而不是从头转行成为大模型算法工程师。**

先用一周找回旧项目的 Python 和 DeepSeek 调用能力。随后用商家接单练工具和审批，用顾客点餐练约束和追问，用经营周报验证多 Agent 有没有实际收益。三个场景共用一个后端，不重新开发外卖系统。

## 一、哪些能力已有，哪些值得自己做？

### 根据你的起点取舍

- **前端已有扎实基础：** 跳过 Vue 基础和通用聊天模板。把时间放在断流恢复、工具执行状态、一次性确认卡、周报进度和证据查看上。
- **苍穹外卖已学完：** 沿用现有交易规则。Python 负责组织工具，不重新实现订单状态流转。先保证原管理端脱离 Agent 也能手工办事。
- **黑马点评准备学：** 原计划列了 16 个学习日。若按两周切换，先把前 10 天的核心内容练熟，余下时间做复盘。探店、Feed、GEO、签到等可以后补；若希望全做，按原日程顺延。两种选择都不占下面的 70 天。
- **Python 和模型用过但忘了不少：** 用“先预测结果、跑一次、关掉参考实现重写、换一个需求再测”检验掌握程度。旧项目只证明接触过，不替代今天的独立验收。

### 旧项目当作对照，不另开一轮课程

旧代码根目录 `D:\workspace\le`，笔记在 `le-dictionary\weeks`。以下路径相对旧代码根目录：

- [流式对话](file:///D:/workspace/le/week1_chat_stream/backend/routers/chat.py) 与 `routers/extract.py`：第 1 周复习异步响应、结构化提取。能独立处理空输入、网络超时和客户端断开后，就不用再刷基础教程。
- [工具循环](file:///D:/workspace/le/week1_chat_stream/backend/routers/tools_chat.py) 与 `tools.py`：第 2 周看天气工具如何注册、按调用 ID 回填、达到轮次限制后停止。合上代码，用外卖订单从头写一次。第 5 周再把这段循环拆成可测试的执行器。
- [RAG 入库](file:///D:/workspace/le/week7_rag/backend/ingest.py) 与 [向量检索](file:///D:/workspace/le/week7_rag/backend/services/vectorstore.py)：第 4 周对照 `week7_rag` 中已有的 Chroma、切分和 Top-K。旧入库元数据是来源和片段序号，检索按问题取近邻；这次补角色、生效版本、无答案处理与量化评测。
- 配置失效时先用模拟响应跑本地测试，不为恢复旧环境耽误一周。保留真实接口联调的待办，明确标记实际跑过什么。

### 把黑马点评的知识带进来

- 登录续期与 TTL → 按员工隔离会话，确认记录设置有效期。过期和“一次性使用”是两件事。
- 缓存一致性 → 菜单可以缓存，但执行前仍要查最新业务状态。模型记忆里的售价不是结算依据。
- 一人一单、条件更新和分布式锁 → 重复确认、两个员工同时接单。先用已有数据库条件更新保证合法流转，只有确有跨实例协调需求时才考虑锁。
- Redis Stream → 只读周报异步执行。测试消费者中断、消息再次投递、结果去重。不要为了展示消息队列把即时查单也改成异步。

### 现有工程与新增工作的边界

**现有后端能提供什么：**

- `sky-common` 的 `Result<T>` 约定 `code=1` 成功；`sky-pojo` 有业务实体、请求 DTO 和响应 VO；`sky-server` 负责接口、业务规则和数据访问。
- [WebMvcConfiguration](../pro2-cq/backend/sky-server/src/main/java/com/sky/config/WebMvcConfiguration.java) 分开注册员工和顾客的 JWT 拦截器。管理端 `/admin/**` 和用户端 `/user/**` 有不同的身份上下文，登录等放行路径以该配置为准。
- 菜品、口味、套餐、分类、购物车和订单接口已经存在。Redis 缓存菜单，管理端有来单、催单 WebSocket 通知。
- 订单统计、工作台、营业额、用户增长和销量排行能提供真实业务接口。测试库没数据就自己造小样本，不等真实订单。

**需要你自己设计的部分：** Python Agent 服务、工具封装、会话与角色隔离、执行预算、确认记录、知识库和评测。这些是计划中的能力，不是后端已经实现的功能。先回答六个问题：

1. 怎么让大模型理解用户意图。
2. 怎么让大模型调用现有业务系统。
3. 怎么让大模型完成复杂的多步骤任务。
4. 怎么约束大模型，避免它乱操作。
5. 怎么判断 Agent 到底好不好用。
6. 怎么把 Agent 做成一个可以交付的产品。

## 二、现在企业招聘到底需要什么？

以下是讨论时看到的岗位样例。招聘页面会更新，几个岗位不能代表整个市场，但能帮助区分应用开发、平台研发和模型算法的要求。

### [阿里巴巴 · AI 店小蜜应用研发工程师](https://talent.alibaba.com/off-campus/position-detail?positionId=100011560043)

样例更新于 2026 年 12 月 14 日，要求涉及：

- Java / Python，以及 Spring Boot、MyBatis、缓存、并发等后端工程能力。
- Agent、RAG、工具调用、上下文管理和长期记忆。
- 智能客服、电商导购、商品咨询、订单与售后等业务落地。

### [阿里巴巴 · Agent 平台研发工程师](https://talent.alibaba.com/off-campus/position-detail?positionId=100046520001)

- Agent Runtime、工具调用、权限控制、上下文工程和 Agent 编排。
- Trace 链路追踪、自动化评测、失败归因。
- 成本、延迟与稳定性优化。

### [阿里妈妈 · Agent Infra 研发工程师](https://talent.alibaba.com/off-campus/position-detail?positionId=100058220003)

- Agent Loop、工作流、工具与 Skill、MCP、记忆管理。
- 状态持久化、超时重试、幂等、故障恢复。
- 多智能体协作、评测与回归测试等更深入的工程能力。

### [美团 · AI 搜索与 Agent 算法工程师](https://zhaopin.meituan.com/web/position/detail?jobUnionId=4989992265)

除了 Agent 工程，还涉及 PyTorch、SFT、强化学习、模型后训练和算法优化。这是另一条准备路线。

**当前以第一个岗位的能力要求为目标，逐渐向第二个靠拢。第三个作为进阶方向，第四个暂时不要作为主攻方向。** 岗位还有经验和学历要求，个人项目能证明实践能力，但不能等同于正式工作经历。

## 三、Agent 到底要学哪些知识？

### S 级：必须掌握，能够独立实现

#### 1. 大模型应用基础

- Token 与上下文窗口、System Prompt、User Message、Temperature。
- 结构化输出、Function Calling、流式输出 SSE。
- Embedding、模型调用成本、幻觉产生的原因、常见模型的能力差异。

不要求你推导 Transformer 数学公式，但要理解模型为什么会出现这些行为。

#### 2. Agent Loop（智能体执行循环）

例如店员说：

> 帮我看看还有几单没接，再看看第二笔点了什么。

Agent 需要：

1. 识别「待接单」是 `status=2`，不是待付款。
2. 查询统计或带总数的待接单列表。统计只能给数量，不能确定“第二笔”。
3. 有上次展示过的列表就沿用其顺序；没有就先明确本次列表。不足两笔时停止并解释。
4. 以展示列表中的 `id` 查详情，返回模型需要的菜品、金额和状态，不提供手机号和地址。
5. 模型根据结果答复；若订单已被同事接走，说明最新状态，不偷偷换成另一笔。

模型不断根据工具返回结果决定下一步，程序负责执行、校验和停止。

**建议在学习 LangChain 之前，先不用任何 Agent 框架，自己手写一次 Agent Loop。** 否则很容易出现框架会用，但是不知道底层发生了什么的情况。

#### 3. Tool Calling（工具调用）

重点学习工具定义与描述、JSON Schema、参数校验、工具注册与选择、执行、并行调用、失败处理和工具权限控制。

把 Java 接口包装成按任务命名的工具，例如 `order_counts`、`list_orders`、`order_detail`。不要做一个让模型自由指定 URL、HTTP 方法和员工身份的万能工具。第一版只开放读操作，写操作走单独的审批和执行逻辑。

#### 4. RAG（检索增强生成）

必须学，但不需要一开始就研究几十种 RAG 变体。

- 文档解析、Chunk 文档切分、Embedding 向量化、向量数据库。
- 相似度检索、BM25 关键词检索、混合检索、Rerank 重排序。
- 引用溯源、检索效果评估。

特别要理解一个区别：

- 「现在还有几个待接单？」——调用业务接口，不查向量库。
- 「门店对配送超时有什么说明？」——查有来源、版本和适用角色的门店文档。
- 「这单已经接了，还能拒单吗？」——查实时状态，引用员工手册解释拒单和取消，最终允许执行什么由 Java 决定。

#### 5. Context Engineering（上下文工程）

不能只停留在 Prompt Engineering。要理解哪些信息应该提供给模型、哪些不应该，历史对话怎么管理，工具返回大量数据怎么办，上下文超长怎么压缩，短期记忆与长期记忆有什么区别，如何隔离不同用户的记忆。

Prompt Engineering 更关注怎么说，而 Context Engineering 还要解决**模型在什么时间应该知道什么**。

#### 6. Harness Engineering

理解围绕模型的执行控制、工具管理、上下文、状态、人工介入、故障恢复、结果验证和可观测性。第四节单独展开。

#### 7. Agent 评测与可观测性

这是截图中提到了、但需要进一步提高优先级的部分。

- Trace 链路追踪、工具调用记录、Token 消耗统计、响应延迟。
- 任务成功率、工具选择准确率、Bad Case 分析、自动化回归测试。
- LLM-as-a-Judge：辅助判断开放式回答。接单后的状态、是否误停菜品、点餐小计等确定性结果用代码验证。

没有评测，你就无法判断修改 Prompt、切换框架、增加 Agent 之后到底有没有变好。

### A 级：必须理解，至少实践一次

- LangChain、LangGraph、MCP、Skills。
- ReAct、Plan and Execute、Reflection。
- Human-in-the-loop（人工介入）、Checkpoint（状态检查点）。
- Multi-Agent、异步任务、长任务恢复、Docker 部署。

不用每一个都单独做项目，要融入主项目。多 Agent 放在单 Agent 做可靠之后。

### B 级：有时间再深入

- DeepAgents、Agent 自进化、GraphRAG、知识图谱、A2A 协议。
- GUI Agent、浏览器 Agent、Coding Agent、沙箱执行环境。
- Agent 中台、开源 Agent 框架源码。

### C 级：现阶段直接跳过

- 传统机器学习全套课程、深度学习数学推导、手写 Transformer、完整 NLP 体系。
- PyTorch 模型训练、LoRA 微调实战、SFT、DPO、PPO、GRPO、Agentic RL。
- CUDA 编程、分布式模型训练、大量前沿论文。

这些知识有价值，但对你当前求职方向的投入产出比不高。如果未来转模型训练或算法岗，再系统补齐。

## 四、Harness 到底是什么？为什么这么重要？

你可以把大模型理解成一个能力很强，但是不一定可靠的员工。它可能忘记之前做了什么、调错接口、反复执行同一个任务、没有完成任务却说完成了，或者遇到错误不知道怎么恢复。

Harness 就是围绕模型搭建的一整套执行和约束系统。它不是某一个具体框架，也不是一种新的提示词。

**模型提供智能，Harness 负责让这种智能能够可靠地完成任务。**

以门店工作台为例，员工说：

> 刚才第二单接了吧。

如果前端恰好收到新订单，列表顺序就可能变化。假设刚才显示的是 A、B，现在变成 C、A、B，员工说的是 B，不是 A。这个场景可以练完整的执行控制：

- **先锁定指代。** 记住原展示列表的有序 ID，找不到或有歧义就追问。根据 B 的主键查最新状态。
- **再申请确认。** 展示对应订单号、菜品、金额和动作。服务端把一次确认绑定到员工、动作、目标、参数和有效期；换单、改动作要重新确认。
- **最后执行。** 在确认有效、员工有权限且订单仍待接时调用接单。模型只能提议，不能代替员工按下确认。
- **结果未知先核对。** 接单请求超时后查操作记录和最新订单。如果只能证明“订单已被接走”，就不能说“是我接的”。不要凭空认领或盲重试。

解决这些问题的机制，就构成了 Harness 的重要部分。

1. **执行控制**：最大循环次数、超时、预算限制。
2. **工具管理**：工具注册、参数校验、权限限制。
3. **上下文管理**：记忆、压缩、按需加载。
4. **状态管理**：任务状态、持久化、中断恢复。
5. **人工介入**：敏感操作确认、审批。
6. **容错机制**：重试、幂等、失败恢复。
7. **结果验证**：检查任务是否真正完成。
8. **可观测性**：日志、Trace、评测。

之前学的 Java 事务、权限、异常处理、Redis、日志，在这里都能用上。

### 读懂三处已有约束，避免重复造轮子

1. [OrderServiceImpl](../pro2-cq/backend/sky-server/src/main/java/com/sky/service/impl/OrderServiceImpl.java) 的 `confirm()` 检查待接单，`updateOrThrow()` 使用旧状态作为更新条件。另一员工先操作时，后来的请求不能覆盖结果。这个机制不等于助手已经有一次性审批或请求幂等记录。
2. `rejection()` 只针对待接单；商家 `cancel()` 还允许已接单和派送中。当前本地代码只改支付状态模拟退款，不代表外部资金已经到账。订单 `status` 和支付 `payStatus` 分开判断。
3. [DishServiceImpl.startOrStop](../pro2-cq/backend/sky-server/src/main/java/com/sky/service/impl/DishServiceImpl.java) 停售前检查起售套餐引用，成功后清理 `dishCache`。被拒绝时如实告诉员工原因，不能为了完成任务自动把关联套餐也停掉。

## 五、多 Agent 怎么学？有必要吗？

有必要学，但不要一开始就做。多个 Agent 会引入额外的 Token 成本、响应延迟、信息丢失、重复执行、状态同步和错误定位问题。先区分三种做法。

### Workflow：固定工作流

接单的目标选择、状态校验、人工确认、执行和回查有固定顺序。让程序规定顺序，模型只处理不确定的表达。

### Single Agent：单智能体

商家可能查菜品、订单或操作手册。一个 Agent 可以按需选多个工具。顾客点餐则使用独立的用户侧工具集，不能借用商家权限。

### Multi-Agent：多智能体

运营人员提出：

> 上个完整周的营业额为什么比前一周低？客单价和热销榜有什么变化？

可以尝试拆成：

- 协调者：统一两个完整周的起止日期，分派调查并核对证据。
- 订单分析员：调查营业额、完成单量、完成率、客单价以及异常日期。
- 菜单分析员：独立查询两周的销量 Top 10，对比份数和榜单变化。

两个子任务都只读，不共享无关上下文。若需要新增用户趋势，再引入用户统计工具，不必再创建一个角色。如果只是固定查询几张报表，直接并行请求并用代码计算就够了。

重点理解四种模式：Supervisor（主管分派）、Router（路由分发）、Orchestrator-Workers（协调者与执行者）、Evaluator-Optimizer（评估与改进）。先不用学十几种模式。

推荐阅读 Anthropic 的一手实践：

- [如何构建有效的 Agent](https://www.anthropic.com/research/building-effective-agents)
- [多 Agent 研究系统的设计实践](https://www.anthropic.com/research/multi-agent-research-system)
- [如何评测 AI Agent](https://www.anthropic.com/research/demystifying-evals-for-ai-agents)

## 六、尚硅谷的资料，哪些最值得看？

你的 Word 资料已经很丰富，没必要继续大量囤课。以下按课程名筛选，具体内容以下载后的实际目录为准。

### 第一梯队：重点学习

技术课程：

- 《Python基础》——选择性学习，两套任选一套。
- 《LangChain》
- 《LangGraph》
- 《企业级Agent应用与Skills开发实战》
- 《MCP&Skills串讲》
- 《AgentHarness串讲》
- 《评估 & 部署 & 链路追踪 & 压测》

项目课程按练习顺序选读：

- **《点餐智能体（中奎老师）》或《智能点餐系统（金老师）》**：先看两套目录，挑一套能帮你处理预算、口味和多轮推荐的。只取点餐部分，不重写 Java 后端。
- **《掌柜智库》**：对照员工手册、顾客政策和检索评测；与 All in RAG 选一个主资料。
- **《电商小二（harness+智能体 新版）》**：对照单 Agent、工具和执行约束。
- **《掌柜问数》**：做运营分析时参考自然语言问数。
- **《电商运营助手（harness+多智能体 新版）》**：对照任务分派、独立调查与汇总。

如果只能选三个项目，选一套点餐课、《电商小二》和《电商运营助手》。每看一段就问：能用到哪一个外卖接口？能验证哪个失败场景？两者都回答不上来就暂时跳过。

### 第二梯队：按需学习

- 《智能客服系统（3.0）》
- 《深度搜索》
- 《工程调研助手（LoopEngineering）》
- 《Harness&DeepAgents&智数归因项目（多智能体）》
- 《ITS多智能体》
- 《舆情分析系统（多智能体）》
- 《智能体中台》
- 《电商图谱》

等主项目完成以后，选择性地看。若想练与餐饮无关的长任务，工程调研助手可作为后续独立项目的参考。

### 第三梯队：暂时跳过

基础课程：

- MySQL、Git、Linux、Docker 全套课程。已有基础，缺什么查什么。
- NumPy & Pandas 全套、机器学习、深度学习、两套 NLP、强化学习、大模型微调、多模态。

项目课程：

- 智图寻宝、地址对齐、智选新闻、AI 智教、智医助手。
- 另一套内容重复的点餐课、智服在线 1.0、智能客服系统 2.0。

同类型的课程没有必要反复刷。

## 七、网上学习路线，哪些值得借鉴？

### 1. LangChain、LangGraph 不要花太多时间

认同控制学习时间。但截图里说企业真正开发用这两个的不多，这个说法过于绝对，没有必要据此放弃框架。

- LangChain：2～3 天掌握核心使用。
- LangGraph：4～6 天掌握核心机制。
- 后面在项目里逐渐深入，重点是框架解决了什么问题，而不是背 API。

参考：[LangChain Agents](https://docs.langchain.com/oss/python/langchain/agents)、[LangGraph 概览](https://docs.langchain.com/oss/python/langgraph/overview)、[Deep Agents 概览](https://docs.langchain.com/oss/python/deepagents/overview)。

### 2. Hello Agents、All in RAG

目前建议看，但不要从头到尾全部看完。

- Hello Agents：重点看 Agent 原理、ReAct、工具调用、记忆。
- All in RAG：重点看检索、切分、召回、重排序、评估。

用来填补理论知识，遇到问题回去查。

### 3. Hermes Agent、DeepSeek Harness、pi

值得研究，但现在直接读大型开源项目源码，效率可能不高。建议自己实现一个基础 Harness 之后，再带着问题去看：

- 它的 Agent Loop 写在哪里？
- 它怎么管理工具？
- 它怎么压缩上下文？
- 它怎么管理 Skills？
- 它怎么恢复中断的任务？

一次只追一条执行链路，不要试图通读整个仓库。

### 4. TradingAgents

暂时跳过。金融交易业务与你现有经验关联不大，可以等学习多 Agent 协作时再作为参考。

### 5. Agent 评测

值得重点学习，而且应该从项目第一周就开始积累测试案例。截图推荐的《深入理解 AI Agent：设计原理与工程实践》可以重点阅读评估相关章节。Stanford CS329Z、CMU 11-768 和论文暂时不必全部刷。

### 6. Agent 前沿研究

Harness 自进化、多 Agent 信用分配、道义推理、GUI Agent、Agentic RL 等，现阶段全部放到后面。不要因为每天都有新名词出现，就不断改变学习路线。

## 八、Python 和 Java 到底应该选哪个？

结合你的背景，推荐 **现有 Vue 管理端 + Java Spring Boot + Python FastAPI**。先手写循环，需要暂停恢复时再加 LangGraph。

- `pro2-cq/project-sky-admin-vue-ts`：复用订单、菜品和统计页。新增聊天侧栏、确认界面和周报解释。区分聊天进度与原来来单、催单通知。
- `pro2-cq/backend/sky-server`：员工和顾客身份校验、订单流转、菜品与套餐规则、数据库事务。服务端审批是后续新增功能。
- `pro2-cq/backend/agent-service`（计划新增）：独立 Python 服务，自己管理虚拟环境与依赖，不加入 `pom.xml`。工具调用 Java 的业务能力，不直接修改订单表。
- MySQL：原有业务数据；审批记录、任务检查点按需要单独持久化。
- Redis：了解现有 `dishCache`、`setmealCache` 的失效逻辑。菜单缓存和 Agent 会话不能混为一谈。
- 向量数据库：选一个即可，不要同时学好几个。

建议从一个命令行脚本、一份模拟数据、一个订单工具文件开始。后面按实际需要再拆 `tools/`、`harness/`、`workflows/`、`rag/`、`evals/`、`agents/`，不要把第一周花在搭空目录上。

建议管理端入口先经 Java 员工鉴权，再调用内部 Python 服务。工具调用必须保留原请求的权限边界，不能让模型自己声明用户或角色。没有可用的微信测试环境时，顾客端用独立的命令行样例，标注模拟数据，不需要改登录逻辑。

Python 不用像零基础学生一样把 172 集全部看完，重点补：

- 基本语法、列表、字典、函数、类、装饰器。
- 类型注解、异常处理、虚拟环境与依赖管理。
- Pydantic、asyncio、async/await、FastAPI、HTTP 请求、pytest。

目标是能够独立写服务和调试代码。如果后续明确只投 Java AI 应用岗位，再补 Spring AI 或 LangChain4j，不建议现在同时学习三套 AI 框架。

## 九、一个餐饮系统，三个可演示的场景

这里列的是已有 Java 路由，便于从自然语言需求定位代码。聊天入口、工具和审批流程要自己新增。先完成商家主线，再扩展另外两个场景。

### 场景一：智能商家助手（主线）

从 [管理端 OrderController](../pro2-cq/backend/sky-server/src/main/java/com/sky/controller/admin/OrderController.java) 开始，每接一个接口就设计一条会失败的用例。

- 「现在还有几单没接？」用 `GET /admin/order/statistics` 取 `toBeConfirmed`。这是状态计数，不能当作今天的新增订单量。
- 「列出待接单。」用 `GET /admin/order/conditionSearch?status=2&page=1&pageSize=5`，区分分页总数和本页记录。`OrdersPageQueryDTO` 的 `number` 是订单号。
- 「第二笔点了什么？」用 `GET /admin/order/details/{id}` 查展示列表里的主键，读取菜品摘要。不要把顾客地址等无关信息交给模型。
- 「接这一单。」先展示确认卡，服务端确认后调用 `PUT /admin/order/confirm`。`PUT /admin/order/rejection` 是拒单，要求明确目标和原因；`PUT /admin/order/cancel` 是另一种操作。第一版只接通单笔接单。
- 「把鱼香肉丝停售。」可先用 `GET /admin/dish/page` 查候选，`GET /admin/dish/{id}` 核实状态。演练 `POST /admin/dish/status/0?id=…` 的确认和失败提示。只操作隔离测试数据。

**面试重点：** 在来新单、另一个店员先处理、接口响应丢失等情况下，如何保证不接错、不重复执行、不虚报成功？演示一次业务拒绝比只展示成功对话更能说明设计能力。

### 场景二：顾客点餐推荐（只读练习）

> 两个人吃，80 元以内，不吃辣。有没有套餐？再换成 60 元以内的。

- `GET /user/dish/list?categoryId=…`：查看分类里的菜品及口味，跟读 `DishServiceImpl.listWithFlavor()`。
- `GET /user/setmeal/list?categoryId=…` 与 `GET /user/setmeal/dish/{id}`：查套餐和包含的菜，跟读 [SetmealServiceImpl](../pro2-cq/backend/sky-server/src/main/java/com/sky/service/impl/SetmealServiceImpl.java)。
- 模型提取约束、推荐组合，程序校验候选是否仍在售、份数和小计。套餐按套餐价计算一次。没有可靠口味数据时向用户说明，不保证某道菜一定不辣。
- 以后扩展到购物车时，才考虑 `GET /user/shoppingCart/list`、`POST /user/shoppingCart/add`。确认添加不等于授权提交订单，更不等于授权支付。

**面试重点：** 用户追问时保留了哪些条件？为什么金额交给程序核算？哪些按照实时菜单判断，哪些从门店知识库找？

### 场景三：智能经营分析助手（进阶）

从 [ReportController](../pro2-cq/backend/sky-server/src/main/java/com/sky/controller/admin/ReportController.java)、[ReportServiceImpl](../pro2-cq/backend/sky-server/src/main/java/com/sky/service/impl/ReportServiceImpl.java) 和 [ReportMapper.xml](../pro2-cq/backend/sky-server/src/main/resources/mapper/ReportMapper.xml) 对齐口径。

- `GET /admin/workspace/businessData`：今日工作台。比较历史区间要用 `/admin/report` 下的接口，传 `begin`、`end`。
- `GET /admin/report/turnoverStatistics`：按 `order_time` 归日，只计 `status=5` 的已完成订单金额，不是支付流水。
- `GET /admin/report/ordersStatistics`：全部订单、有效订单和完成率。周客单价用同期营业额除以完成单量，不能把每天的客单价简单平均。
- `GET /admin/report/userStatistics`：新增与累计用户。累计数不能按天相加；新注册人数也不等于实际下单人数。
- `GET /admin/report/top10`：按已完成订单明细名称汇总销售份数，不能直接当收入排行；掉出榜单不等于销量变成 0。

**如何回答「上周为什么少卖了」？** 先确认指标和日期，用代码拆解为完成单量与客单价的变化，再看热销榜有没有同步变化。把可核实的事实、可能的解释和缺少的数据分开写。没有客流与历史停售记录，不能断言是流量减少或原料不足。

最重要的是做一次对比实验：同一个任务，分别使用固定工作流、单 Agent、多 Agent 完成，比较正确率、耗时和成本。

**能够解释为什么最终选择某种方案，比单纯在简历上写「使用多智能体架构」更有说服力。**

## 十、点评之后的十周：什么时间打开哪份资料？

每周只看能解答当前问题的部分。下面的链接可直接跳到对应周；旧笔记的周次不是新日程。

1. [Day 01～07｜恢复独立开发](./plans.md#w1)：旧笔记 01～04、《Python基础》按需查、DeepSeek 与 FastAPI 文档。合上旧代码重写流式服务。
2. [Day 08～14｜手写 Agent Loop](./plans.md#w2)：旧笔记 05～06、Hello Agents、企业级 Agent 课的工具部分。接入真实测试接口，保留 10 条用例。
3. [Day 15～21｜框架与上下文](./plans.md#w3)：《LangChain》《LangGraph》及一套点餐课。比较手写版和框架版，解决新单插入后的指代问题。
4. [Day 22～28｜门店 RAG](./plans.md#w4)：旧笔记 07～09、《掌柜智库》或 All in RAG。用 15 道题分别测检索和回答。
5. [Day 29～35｜Mini Harness](./plans.md#w5)：《AgentHarness串讲》《电商小二》。自己实现注册、钩子、预算、超时和长结果管理。
6. [Day 36～42｜可靠执行](./plans.md#w6)：《LangGraph》的中断与恢复、点评的并发和 Stream。确认接单、处理冲突，模拟异步任务重启。
7. [Day 43～49｜MCP 与 Skills](./plans.md#w7)：《MCP&Skills串讲》《企业级Agent应用与Skills开发实战》。两个客户端复用只读工具，按需加载点餐与异常处理流程，选一个开源项目追一条链。
8. [Day 50～56｜评测与部署](./plans.md#w8)：《评估 & 部署 & 链路追踪 & 压测》、旧笔记 10～11。30 条端到端题分开发集和保留集；验证助手停机后仍能手动操作。
9. [Day 57～63｜经营分析](./plans.md#w9)：《掌柜问数》《电商运营助手》。对齐指标，做固定报表、单 Agent 和分工调查三种实现。
10. [Day 64～70｜交付和面试](./plans.md#w10)：按需查《智数归因》、旧笔记 11～12。交付异步周报、12 道对照题、README、演示和两段项目介绍。

**每天 3 小时：** 30 分钟理论、30 分钟源码、90 分钟独立编码、30 分钟测试和口述。70 天约 210 小时，不含点评。每周最后一天闭卷加需求、定位一次失败，做完再对照。数字是学习目标，不是已有成绩。

**时间不够时：** 先减第二套同类课程、额外框架、界面美化和扩展工具。不要减掉自己写循环、执行前校验、失败恢复和回归测试。前一周实操没过就顺延，不靠复制代码赶进度。

## 十一、关于你说自己缺项目经验

现在最应该避免的，是把「缺少项目经验」理解成「做的项目数量太少」。

跟着视频做五个项目，不一定比自己深入做一个项目更有价值。真正的项目经验来自这些过程：

1. 第一次设计方案。
2. 实现以后发现不合理。
3. 遇到真实的失败案例。
4. 定位问题。
5. 修改架构。
6. 对比修改前后的效果。
7. 交给其他人使用。
8. 根据反馈继续迭代。

可以找几个朋友在测试环境扮演店员和顾客，只告诉他们目标，不教标准问法。记录「刚才第二单」「再便宜点」「这菜怎么还在套餐里」这类真实表达，先补用例再改代码。

**把 `pro2-cq` 作为一个持续迭代的个人项目。** 作品集里区分苍穹外卖已有能力和你新增的 Agent 能力；用一次接单冲突的修复、一次多 Agent 的对照实验说明你的贡献。不要把三个功能写成三段独立工作经历。

AI 可以解释陌生 API、生成测试样例、审查你写的代码。执行循环、工具校验、检索、审批流和多 Agent 分派，先自己写最小版，再让 AI 提意见。第二天换一道题复现，比收藏完整答案更能说明你已掌握。

先把一个 Agent 做可靠，再考虑怎么让多个 Agent 协作。
