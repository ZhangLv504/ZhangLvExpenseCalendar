# 语音记账功能设计（K15 · 云端 ASR + LLM 方案）

1.17.0 的端侧转写见[第 13 节](#13-普通话离线语音转写1170)。前 12 节记录 1.14.0–1.16.0 的实现与演进。

| 项 | 值 |
| --- | --- |
| 状态 | **已交付**（`1.14.0` / versionCode 30） |
| 技术路线 | Kotlin + Jetpack Compose + Room（`android-kotlin/`），Qt 路线已冻结 |
| 当前基线 | `feat/kotlin-k15`，K15 / `1.14.0` / versionCode 30 |
| 里程碑 | K15 |
| 版本 | `1.14.0` / versionCode 30 |
| 分支 | `feat/kotlin-k15` |
| 核心方案 | **方案 1**：Android 原生 `MediaRecorder` + OpenAI 兼容云端 STT（`/audio/transcriptions`）+ 云端 LLM（`/chat/completions`）结构化输出 + 「一句话速记弹窗」兜底 |
| 权限策略 | `INTERNET` + `RECORD_AUDIO`（仅点击语音时运行时动态申请） |
| 新增依赖 | **无**（复用 `MediaRecorder`、`HttpURLConnection`、`org.json`、`activity-compose`；Canvas 自绘麦克风图标，不引入 `material-icons-extended`） |
| 数据库变更 | 无；不新增表、不做 Room migration；API 配置存独立 `SharedPreferences`，不写入账本备份 |

> 本文为 K15 交付设计的同步记录；实际交付状态、验收结果与已知限制以 `Doc/PROJECT_PROGRESS.md` 和 `dist/README.md` 为准。

---

## 1. 目标与范围

增加“说出一句自然口语，自动生成一笔账单草稿”的能力。借助云端 ASR 与大模型语义理解，能够直接听懂日常复杂口语，例如：

- “今天午饭 35 块”
- “昨天打车十二块五”
- “昨天跟朋友吃火锅一共 300 我付了一半”
- “刚买两杯瑞幸 32 块 5”
- “报销了上周打车费 68”
- “12 月 3 号超市购物 88.5 元”
- “工资五千”

目标产出是一个可确认的账单草稿（类型、金额分、分类、日期、备注、提示信息）。保存动作继续复用现有 `EditViewModel.save()` → `LedgerRepository.addRecord()`，不另造一套写库逻辑。

本期范围：

1. 从首页和编辑页（新建态）进入语音记账。
2. 原生录音（最长 30 秒）→ 云端 STT 转写文本 → 云端 LLM 结合当前账本分类白名单输出严格 JSON。
3. 纯 Kotlin 解码器校验 JSON 合法性并将金额经 `Money.parse()` 转为 `Long`（分），预填至 `EditScreen`，用户确认后点保存落库。
4. 尚未配置 API Key 或断网/无录音权限时，自动平滑回退到「一句话速记弹窗」（支持输入法自带语音键或直接打字/粘贴文本）。
5. 提供「语音设置」页面配置通用 OpenAI 兼容端点（内置硅基流动 SiliconFlow 推荐预设，密钥仅存本机，不硬编码进仓库，不随账本备份导出）。

不在本期范围：

- 后台常驻唤醒词、连续多轮对话记账、一次说多笔账拆单。
- 自动创建语音里提到但账本里不存在的新分类。
- 识别完成不经确认直接落库（高置信自动保存留待后续按需开启）。

---

## 2. 当前代码链路

现有新增账目链路：

```text
HomeScreen 的「记一笔」
  -> MainActivity NavHost navigate("edit/-1")
  -> EditScreen 创建 EditViewModel
  -> 用户填写 类型 / 金额 / 分类 / 日期 / 备注
  -> EditViewModel.save()
  -> LedgerRepository.addRecord()
  -> Room transactions 表
```

对应核心文件与接口：

- 导航与入口回调：`android-kotlin/app/src/main/java/com/zhanglv/expense/MainActivity.kt`
- 依赖容器：`android-kotlin/app/src/main/java/com/zhanglv/expense/AppContainer.kt`
- 首页入口与 ZZZ 按钮：`android-kotlin/app/src/main/java/com/zhanglv/expense/ui/home/HomeScreen.kt`、`HomeOverview.kt`
- 编辑页字段与状态：`android-kotlin/app/src/main/java/com/zhanglv/expense/ui/edit/EditScreen.kt`、`EditViewModel.kt`
- 账目与分类存取：`android-kotlin/app/src/main/java/com/zhanglv/expense/data/LedgerRepository.kt`、`LedgerDatabase.kt`
- 金额与日期核心：`android-kotlin/app/src/main/java/com/zhanglv/expense/domain/Money.kt`、`DateUtil.kt`
- 清单权限声明：`android-kotlin/app/src/main/AndroidManifest.xml`

结论：只需将录音与云端解析结果转换为 `VoiceDraft` 并注入 `EditViewModel`，现有 `LedgerRepository`、`Room` 与 `Money` 账务红线完全无需改动。

---

## 3. 方案选型（适配荣耀 MagicOS 等国产 ROM）

国内荣耀（MagicOS）等主流国产机型默认不注册标准系统 `RecognizerIntent.ACTION_RECOGNIZE_SPEECH` 服务，单纯依赖系统识别 Intent 会直接报错不可用。用户确认不强制纯离线，因此对比各方案后选择 **方案 1**：

| 方案 | 荣耀真机体验 | 权限 | APK 体积 | 决策 |
| --- | --- | --- | --- | --- |
| **方案 1：原生录音 + 云端 STT + LLM 结构化输出** | 一键录音即识别，复杂口语/算术折半/多义词一次听懂，不依赖系统服务 | `INTERNET` + `RECORD_AUDIO` | 几乎无增重（零重型 SDK） | **采用（K15 主路线）** |
| 方案 2：原生录音 + 云端 STT + 本地规则解析 | 响应较快，但复杂口语（如“一共300付了一半”“两杯奶茶32块5”）易错 | `INTERNET` + `RECORD_AUDIO` | 几乎无增重 | 保留「一句话速记」作断网/无 Key 兜底文本通道，必要时可复用 |
| 系统 `ACTION_RECOGNIZE_SPEECH` | 荣耀等国产 ROM 普遍无此服务，极易直接报错 | 需 `<queries>` | 0 | 不作为主方案 |
| 本地端侧 `sherpa-onnx` | 可离线但需内置几十至上百 MB 模型与 native `.so` | `RECORD_AUDIO` | 增大 50–100 MB+ | 不采用（不强制离线） |

### 3.1 清单声明与隐私口径同步

`AndroidManifest.xml` 当前注释为“应用完全离线：不声明任何权限”。接入方案 1 后必须同步更新权限与注释口径：

- 新增声明：
  ```xml
  <uses-permission android:name="android.permission.INTERNET" />
  <uses-permission android:name="android.permission.RECORD_AUDIO" />
  ```
- 隐私边界说明：**账本数据库（`ledger_v2.db`）与私密资产依然 100% 本地存储；仅当用户主动点击语音记账时，才会在授权后录制短音频并请求用户自主配置的云端 STT/LLM 接口，临时音频识别后立即删除。**

---

## 4. 总体架构与数据流

```text
首页/编辑页「语音记账」按钮
  ├─ 未配置 API Key 或拒绝录音权限 -> 弹出「一句话速记弹窗」（走输入法语音 / 打字）
  │                                  -> 文本直接送入 CloudLlmParser（有 Key 且有网）或原样填备注
  └─ 已配置 Key 且已授录音权限
       -> ZzzVoiceOverlay 弹出（邦布聆听态 + 实时音量波形 + 倒计时/完成/取消）
       -> AudioRecorder（MediaRecorder 录制 temp_voice_*.m4a 到 cacheDir）
       -> 点击完成（或到 30s 自动停录）
       -> CloudSttClient（multipart/form-data 上传至 /audio/transcriptions）
       -> 得到转写文本 rawText
       -> 读取当前账本支出/收入分类列表（含自定义分类）
       -> CloudLlmParser（POST /chat/completions，Prompt 注入今天日期 + 分类白名单）
       -> VoiceJsonDecoder.decode(json, today, categories)  // 纯 Kotlin 校验 + Money.parse 转分
       -> finally 立即删除临时 .m4a 文件
       -> VoiceDraftHolder.submit(draft) -> navigate("edit/-1")
       -> EditViewModel.applyVoiceDraft(draft) -> 用户核对并点「保存」-> LedgerRepository.addRecord()
```

核心设计红线：

1. **金额全链路 `Long`（分）**：要求 LLM 输出十进制元字符串（如 `"35.00"` 或 `"16.25"`），禁止在 Kotlin 侧使用 `Float/Double` 解析，统一经 `Money.parse()` 转为 `Long` 分；若模型返回异常数字或超过两位小数，置 `amountCents = null` 并附带提示。
2. **分类白名单防幻觉**：Prompt 明确传入账本当前全部支出/收入分类名，且 `VoiceJsonDecoder` 严格校验输出分类名必须存在于对应 `TxType` 的账本分类中；不匹配则置 `categoryName = null`，由用户在编辑页手选，绝不自动建分类。
3. **只预填、不直写库**：识别与解析只产出内存态 `VoiceDraft`，用户点「保存」才调用 `LedgerRepository.addRecord()`。
4. **临时音频零残留**：每次录音的文件无论成功、取消、异常或协程取消，都在 `try / finally` 中强制删除。

---

## 5. 详细设计

### 5.1 入口与界面交互

1. **首页入口**：
   - 将当前全宽「记一笔」按钮调整为 **左主按钮（`weight(1f)`，「＋ 记一笔」）+ 右侧固定宽 `58.dp` 的语音麦克风按钮**（Canvas 自绘简洁麦克风矢量图标，不依赖 `material-icons-extended`）。
   - **绝区零主题**：右侧语音按钮采用 `ZzzSurfaceHigh` / `ZzzSignalOrange` 撞色双层硬件按键 + `ZzzTagShape`，与主按钮「记一笔」保持等高对齐；其余 4 套主题保持各自风格按钮圆角与色板。
2. **编辑页入口**：
   - 仅在新建态（`recordId == NEW_RECORD_ID`）时于顶部操作栏或金额输入区右侧提供麦克风小按钮，识别后直接调用当前 `EditViewModel.applyVoiceDraft(draft)` 刷新表单，不重新跳转页面（避免编辑已有账目时误覆盖历史日期）。
3. **录音与解析状态浮层（`VoiceCaptureSheet` / `Dialog`）**：
   - **录音中**：显示计时（`00:04 / 00:30`）、实时振幅动态条（来自 `MediaRecorder.getMaxAmplitude()` 轮询）、绝区零主题下展示 `ZzzBangbooMascot(mood = ZzzBangbooMood.ALERT)` 邦布竖耳聆听态；提供「取消」与「说完了」两个按钮。
   - **识别解析中**：显示阶段文案（「正在转写语音…」→「正在提取账目信息…」），支持取消并中止网络请求。
   - **底部兜底入口**：在录音弹窗内或权限被拒时提供「改用键盘输入 / 速记」切换按钮，可随时切到文本速记框。
4. **设置入口**：
   - 首页右上角快捷菜单（`ZzzQuickMenuPopup` 与普通 `DropdownMenu`）新增 **「语音设置」**（绝区零菜单编号 `04 · VOICE // 语音识别`），进入 `VoiceSettingsScreen`。

### 5.2 语音配置 `VoiceSettings`（安全与灵活性）

新增 `data/VoiceSettings.kt`（独立 `SharedPreferences` 文件 `zhanglv_voice_settings`，挂入 `AppContainer`）：

- **配置字段**：
  - `providerPreset`：预设模板（默认 `SILICONFLOW` 硅基流动，另提供 `OPENAI_COMPAT` 自定义）
  - `sttBaseUrl`（默认 `https://api.siliconflow.cn/v1`）
  - `sttApiKey`（默认空）
  - `sttModel`（默认 `Qwen/Qwen3-ASR-1.7B`；设置页内置备选 `XingChenAGI/XingChenASR-V3.2-Ultra` 多方言模型；**禁止选用仅支持英文的 `XingChenAGI/Xing-Audio4.0-ASR-Preview`**）
  - `llmSameAsStt`（默认 `true`，硅基流动等聚合平台用一个 Key 与 Base URL 即可同时调 STT 与 LLM；设为 `false` 时可单独填写 `llmBaseUrl` / `llmApiKey`）
  - `llmBaseUrl`（默认 `https://api.siliconflow.cn/v1`）
  - `llmApiKey`（默认空）
  - `llmModel`（默认 `Qwen/Qwen3.6-35B-A3B`：35B MoE 每次仅激活 3B，能稳妥处理满减/打折/AA 折半等复杂口语算术；设置页内置快捷切换选项 `Qwen/Qwen3-30B-A3B-Instruct-2507` 纯非思考备选与 `Qwen/Qwen3.5-9B` 极速轻量备选）
- **Token 录入与安全规范**：
  - 用户在 App 内「语音设置」页面粘贴个人 `sk-xxxx` Key，仅保存于手机应用私有 `SharedPreferences`（输入框默认掩码隐藏，提供「清空」按钮）；
  - 所有 Key **严禁写死进源码、配置或资源文件**，也不得出现在聊天记录或提交历史中；
  - `BackupCodec` / 完整备份恢复流程**不读取也不导出 `VoiceSettings`**，避免分享或迁移 JSON 备份时泄露个人 API Key；
  - App 录音/解析时由手机直连用户配置的端点（如 `https://api.siliconflow.cn/v1/...`），在请求头携带 `Authorization: Bearer <token>` 鉴权，**不经过任何第三方中转**；
  - `VoiceSettingsScreen` 提供「一键填入硅基流动推荐模型」与「测试连通性」按钮（请求 `GET {baseUrl}/models` 或轻量校验反馈 Key 是否有效）。

### 5.3 原生录音器 `AudioRecorder`

新增 `speech/AudioRecorder.kt`：

- 参数选择（兼顾荣耀硬件兼容与 STT 体积小、上传快）：
  - `AudioSource.MIC`
  - `OutputFormat.MPEG_4`
  - `AudioEncoder.AAC`
  - `AudioSamplingRate = 16000`、`AudioChannels = 1`、`AudioEncodingBitRate = 32000`（10 秒音频约 40 KB，移动网络下秒传）。
- 生命周期安全：
  - 每次开始录音在 `context.cacheDir` 创建独立文件 `voice_<timestamp>.m4a`；
  - 最长录音时长 `MAX_DURATION_MS = 30_000L`，超时自动触发停止并进入上传；
  - 短于 `600ms` 提示“说话时间太短，请重试”并清理文件；
  - 页面销毁（`DisposableEffect` `onDispose`）或取消时安全调用 `stop()` / `release()` 并删除临时文件，防止麦克风占用泄漏。

### 5.4 云端 STT + LLM 解析管线

新增 `speech/CloudVoiceService.kt`（纯 Kotlin + `java.net.HttpURLConnection` + `org.json`，全部在 `Dispatchers.IO` 执行，设置 `connectTimeout = 10_000`、`readTimeout = 20_000`，支持协程 `CancellationException` 中断与 `disconnect()`）：

1. **第一步：STT 语音转文字（`POST {sttBaseUrl}/audio/transcriptions`）**
   - `Content-Type: multipart/form-data; boundary=...`
   - 表单字段：`model` = `sttModel`，`file` = `voice.m4a`（`audio/mp4`）。
   - 解析响应 JSON 的 `text` 字段；若 `text.isBlank()` 返回 `Failure("未听清语音内容，请重试")`。
2. **第二步：LLM 语义结构化（`POST {llmBaseUrl}/chat/completions`）**
   - 传入参数：`model = llmModel`，`temperature = 0.0`，`enable_thinking = false`（对 `Qwen3.6` / `Qwen3.5` 等推理模型关闭慢思考，保证 1–2 秒内返回；若用户切换其他兼容平台不支持 `enable_thinking` 或 `response_format` 导致 HTTP 400，则自动去掉对应扩展字段回退重试一次），并尽可能附带 `response_format: { "type": "json_object" }`。
   - `system` Prompt 明确约束：
     - 角色：记账助手，只输出单个合法 JSON 对象，不要解释、思考过程或废话；
     - 当前基准日期：`today`（`yyyy-MM-dd` 及星期几）；
     - 可选支出分类白名单：`[餐饮, 交通, ...含用户自定义]`；
     - 可选收入分类白名单：`[工资, 奖金, ...含用户自定义]`；
     - 输出 Schema：
       ```json
       {
         "type": "expense",
         "amount_yuan": "150.00",
         "category": "餐饮",
         "date": "2026-12-06",
         "note": "和朋友吃火锅（AA一半）",
         "warnings": []
       }
       ```
     - 规则要求：
       - 若有复杂口语算术（如满减、打折、AA 平摊、多件单价乘积），必须换算为最终个人实付金额的十进制元字符串并在 `note` 简要说明（例：“火锅一共320券减50三人AA” → `amount_yuan: "90.00"`；“三杯每杯16块半打八折” → `amount_yuan: "39.60"`；“一共300我付了一半” → `amount_yuan: "150.00"`）；
       - 金额不明确或未提及则 `amount_yuan` 置 `null`；
       - 分类必须严格从对应 `type` 的白名单中挑选一个完全一致的名称，不确定则置 `null`；
       - 日期未提及则填今天，提到相对日期（今天/昨天/前天/上周五/明天）折算为 `yyyy-MM-dd`；
       - 口语备注提炼简洁主题，去除无意义语气词。
   - `user` 内容：STT 转写出的 `rawText`。

### 5.5 纯 Kotlin JSON 校验解码器 `VoiceJsonDecoder`

为遵守项目“账务与解析核心可在 JVM 单测独立验证”原则，把响应 JSON 校验与转换抽到纯 Kotlin `domain/`：

- `domain/VoiceDraft.kt`：
  ```kotlin
  data class VoiceDraft(
      val rawText: String,
      val type: TxType = TxType.EXPENSE,
      val amountCents: Long? = null,
      val categoryName: String? = null,
      val date: LocalDate? = null,
      val note: String = "",
      val warnings: List<String> = emptyList()
  )
  ```
- `domain/VoiceJsonDecoder.kt`：
  1. 兼容清洗：剥离模型可能包裹的 ```` ```json ... ``` ```` 代码块与首尾非 JSON 字符。
  2. `type` 解析：仅接受 `"expense"` / `"income"`（不区分大小写），缺省或非法记 warning 并默认 `EXPENSE`。
  3. `amount_yuan` 解析：
     - 支持字符串或 JSON 数值，先转为十进制文本，去除逗号、人民币符号 `¥`/`元`、正号；
     - **严禁经由 `Double`/`Float` 运算**，直接送入 `Money.parse()` 得到 `Long`（分）；
     - 必须 `> 0`，否则置 `amountCents = null` 并加 warning `"未能确定有效金额，请手动输入"`。
  4. `category` 校验：仅当 `category` 非空且存在于 `availableCategories[type]` 精确名称集合中才采纳；否则置 `null` 并加 warning `"未匹配到分类，请手动选择"`。
  5. `date` 校验：调用 `DateUtil.parseDate()`；解析失败置 `null`（编辑页按新建取今天，或保持原日期）；若 `date.isAfter(today)`，保留预填并加 warning `"识别为未来日期（yyyy-MM-dd），请确认"`。
  6. `note` 处理：取 JSON `note`，若为空或金额解析失败则保底附带 `rawText`，避免丢失原话。

### 5.6 草稿传递与 `EditViewModel` 接入

1. **`VoiceDraftHolder`**（放在 `AppContainer` 内）：
   ```kotlin
   class VoiceDraftHolder {
       private var pending: VoiceDraft? = null
       fun submit(draft: VoiceDraft) { pending = draft }
       fun take(): VoiceDraft? = pending.also { pending = null }
   }
   ```
   不用 Navigation 路由参数传草稿，避免引入 `kotlin-parcelize` 或把中文文本塞入 URL 路由。
2. **`EditUiState` & `EditViewModel`**（修复并发竞态与错误提示混用）：
   - `EditUiState` 新增独立提示字段 `val voiceHint: String? = null`（展示识别原文与 `warnings`，不与表单校验红字 `error` 混用，用户改金额/选分类时不会误清语音原话提示）。
   - `EditViewModel` 构造与 `init`：接收可选 `initialVoiceDraft: VoiceDraft?`（来自 `remember(recordId) { draftHolder.take() }`）；当 `recordId <= 0 && initialVoiceDraft != null` 时，**直接走 `applyVoiceDraft(initialVoiceDraft)` 初始化**，不再先启动默认的 `observeCategories(TxType.EXPENSE)`，彻底消除异步回调把选中分类冲回第一项的竞态。
   - `observeCategories(type, preferredName, allowFallbackFirst)`：
     - 手动进编辑页：`allowFallbackFirst = true`（保留现有默认选第一个的行为）；
     - 语音草稿：`allowFallbackFirst = false`，按 `preferredName` 精准匹配选中；若 `preferredName == null` 或未匹配到，强制 `selectedCategoryId = null`，防止错记到默认第一项「餐饮」。

### 5.7 兜底通道：「一句话速记弹窗」

当遇到以下任一情况时，不报错崩溃，提供一键平滑兜底：
- 未填写 API Key；
- 荣耀手机拒绝或未开启录音权限；
- 处于断网/飞行模式或云端超时。

行为设计：
- 弹出轻量速记对话框（绝区零下使用 `LedgerDialog` + `ZzzBangbooMascot`）：
  - **若有 Key 且有网（如无录音权限场景）**：用户用荣耀输入法自带语音输入或打字一句，点「智能解析」直接调 `CloudLlmParser`（跳过 STT，省去音频上传）；
  - **若无 Key 或断网**：直接让用户输入/输入法听写一句话，点「填入编辑页」带 `note = 输入内容` 跳转 `EditScreen`，保障任何极端环境下都能记账。

---

## 6. 错误处理

| 场景 | 处理方式 |
| --- | --- |
| 未配置 API Key | 提示“未配置语音接口，可先使用文字/输入法语音速记，或前往语音设置配置”，自动提供速记弹窗与「去设置」入口 |
| 用户拒绝 `RECORD_AUDIO` 权限 | 提示引导去系统设置开启或改用「一句话速记弹窗」（输入法麦克风），不闪退 |
| 用户取消录音 / 录音不足 0.6s | 清理临时 `.m4a` 文件，停留在当前页，不写库 |
| 录音达到 30s 上限 | 自动停止录音并直接进入识别流程 |
| HTTP 401 / 403（Key 无效） | 明确提示“API Key 无效或无权限，请检查语音设置”，停留在弹窗允许重试或切换速记 |
| HTTP 429 / 5xx / 网络超时 | 提示具体状态或网络异常，清理临时音频，提供“重试”与“填入原文到编辑页”选项 |
| STT 返回空文本 | 提示“未识别到有效语音，请靠近麦克风重试” |
| LLM 返回非标准 JSON / 字段缺失 | `VoiceJsonDecoder` 兜底保留 `rawText` 到 `note`，金额/分类留空并附 `voiceHint` 进入编辑页 |
| 识别后未点保存即返回 / 杀进程 | 草稿仅在内存，Room 与备份零污染 |

---

## 7. 文件清单（预计）

新增：

```text
android-kotlin/app/src/main/java/com/zhanglv/expense/data/VoiceSettings.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/domain/VoiceDraft.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/domain/VoiceJsonDecoder.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/speech/AudioRecorder.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/speech/CloudVoiceService.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/speech/VoiceDraftHolder.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/ui/voice/VoiceCaptureDialog.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/ui/voice/VoiceSettingsScreen.kt
android-kotlin/app/src/test/java/com/zhanglv/expense/domain/VoiceJsonDecoderTest.kt
```

修改：

```text
android-kotlin/app/src/main/AndroidManifest.xml          # 增加 INTERNET + RECORD_AUDIO 权限并更新离线说明注释
android-kotlin/app/src/main/java/com/zhanglv/expense/AppContainer.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/MainActivity.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/ui/home/HomeScreen.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/ui/home/HomeOverview.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/ui/edit/EditScreen.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/ui/edit/EditViewModel.kt
Doc/PROJECT_PROGRESS.md
dist/README.md
```

不修改：

```text
android-kotlin/app/build.gradle.kts                      # 零新增第三方依赖
android-kotlin/app/schemas/                              # 无 Room schema 变化
android-kotlin/app/src/main/java/com/zhanglv/expense/data/LedgerDatabase.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/data/LedgerRepository.kt
android-kotlin/app/src/main/java/com/zhanglv/expense/domain/BackupCodec.kt   # 备份不导出 API Key
```

---

## 8. JVM 单测向量（`VoiceJsonDecoderTest`）

`VoiceJsonDecoder` 保持纯 Kotlin，可在 JVM 直接运行至少覆盖以下用例：

| 测试场景 | 期望结果 |
| --- | --- |
| 标准 JSON（`expense`, `"35.00"`, `"餐饮"`, `"2026-12-07"`, `"午饭"`） | 支出 / `3500L` / `"餐饮"` / `2026-12-07` / 无 warnings |
| 被 ```` ```json ... ``` ```` 代码块包裹的响应 | 正常剥离并解码成功 |
| 金额含 `¥1,234.5` 或数值型 `88.5` | 经 `Money.parse()` 准确转为 `123450L` / `8850L`，不经过浮点计算 |
| 金额超过两位小数（`"12.345"`）或负数/零 | `amountCents == null` + warning |
| LLM 编造了账本中不存在的分类（`"夜宵"`） | `categoryName == null` + warning，不崩溃 |
| 支出类型误配了收入分类名（如 `type="expense", category="工资"`） | `categoryName == null` + warning（按类型隔离校验） |
| 未来日期（`today + 1`） | 保留预填日期 + 未来日期确认 warning |
| 完全非 JSON 乱码响应 | 降级为草稿：`amountCents == null`、`categoryName == null`、`note` 保底保留 `rawText` + warning |

---

## 9. 荣耀真机与模拟器验收清单

构建命令：

```bat
cd d:\AiProjs\TwoProjs\CustomProjs\ZhangLvExpense\android-kotlin
gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

手工验收步骤：

1. **无 Key 兜底**：刚装包未填 Key 时，首页点语音按钮 → 弹出提示与速记框，使用荣耀输入法语音或输入文字点确定 → 正确跳至编辑页并保留备注。
2. **配置与隔离**：右上角菜单进「语音设置」填入 SiliconFlow Key，点击连通性测试通过；到备份页导出一份完整 JSON 备份，核查备份文件内容**不包含** API Key。
3. **正常录音闭环（荣耀真机）**：点语音按钮授 `RECORD_AUDIO` 权限，说“今天午饭 35 块” → 识别并跳至编辑页预填 `支出 / 35.00 / 餐饮 / 今天 / 午饭` + 顶部 `voiceHint` 展示原文 → 点保存入库。
4. **复杂口语与自定义分类**：新建自定义分类“宠物”，说“昨天买猫粮一共两百四我付了一半” → 识别预填 `支出 / 120.00 / 宠物 / 昨天`。
5. **异常与中途取消**：录音时点取消 / 说话不足 0.6s / 编辑页放弃保存 → 均无账目写入、无脏数据、应用 `cacheDir` 下无残留 `.m4a` 临时文件。
6. **编辑页内语音**：新建账目页面中途点麦克风再说一句，表单即时更新；编辑已有账目（`recordId > 0`）不触发误覆盖。

收尾按 `Doc/DEVICE_SAFETY.md` 与 `scripts/device.sh` 执行安装/卸载校验，禁止绕过白名单。

---

## 10. 已知限制与已锁定配置

1. **云端可用性与费用**：STT 与 LLM 效果与延迟（通常 1–2 秒）取决于所选平台与当前网络；用户需自行在「语音设置」填入有效 API Key。
2. **1.14.0 交付包仅做一笔一录**。1.15.0 多笔录入的行为与验收见第 11 节。
3. **已锁定默认配置（可直接按此实现）**：
   - **默认平台与模型**：硅基流动 SiliconFlow（`https://api.siliconflow.cn/v1`），默认 STT **`Qwen/Qwen3-ASR-1.7B`** + 默认 LLM **`Qwen/Qwen3.6-35B-A3B`**（附 `enable_thinking = false`）；设置页内置 `Qwen/Qwen3-30B-A3B-Instruct-2507`、`Qwen/Qwen3.5-9B` 与 `XingChenAGI/XingChenASR-V3.2-Ultra` 快捷选项，并支持用户自定义任何 OpenAI 兼容端点与模型 ID；
   - **录音交互**：默认采用 **点击开始录音 → 点「说完了」结束**（最长 30 秒自动停录，便于单手查看实时振幅与倒计时，且可随时切换「一句话速记弹窗」兜底）。

## 11. 同段语音录入多笔账目

- 首页和新建账目页的麦克风均接收同段录音中的多笔账目，文字速记也使用同一解析流程。边界清楚的常见口语可本地拆分，复杂口语由模型提取按原文排序的账目数组。折扣、AA、单价乘数量按原交易计算实付。
- 一笔结果进入原编辑表单。多笔结果显示录入原文和待确认账目，支持逐笔修改收支、金额、分类、日期和备注，也可移除。点击「保存 N 笔」后校验所选草稿，并在一次 Room 事务内写入。
- 验收时输入「昨天午饭35元，打车20元；今天收到工资5000元」，应得到两笔昨天的支出和一笔今天的收入。移除打车并修改午饭金额，确认只写入保留的两笔。返回取消时账本应无新增。再用「火锅320元，三人AA」核对结果是否为一笔，并进入单笔编辑页。

## 12. 识别路径与单次用量

- 录音显示「正在转写语音…」。拿到文字后先显示「正在尝试本地解析…」，实际发出模型请求时显示「正在调用大模型…」。识别完成后先显示用量，再由「核对 N 笔账单」进入账单草稿。
- 语音转写记录音频时长及接口返回的 token 用量，按元/秒估算。大模型解析记录输入、输出和总 token 数，按元/百万 token 分别计算输入与输出费用。预估金额保留分以下精度。接口缺少用量或单价时显示待定，真实扣费以服务商账单为准。
- 默认参考价来自 [硅基流动官方定价](https://www.siliconflow.cn/pricing)（2026-12-10 核对），限定中国站默认 Qwen3-ASR-1.7B 和 Qwen3.6-35B-A3B。其他接口和模型可在「语音设置 → 费用估算」录入人民币单价。切换地址或模型时，检查新配置的单价。
- 「语音设置 → 用量记录」保留最近 100 次识别，同次录入内的模型重试逐次记录用量，能看到已知合计。用量记录独立于消费流水，已发生的调用在取消草稿时仍会保留。

## 13. 普通话离线语音转写（1.17.0）

- 首页和新建账目继续使用原生录音。应用用 Android `MediaCodec` 将临时 M4A 解码为 PCM，在后台使用 sherpa-onnx 2.0.3 和 SenseVoiceSmall INT8 2024-07-17 转写。识别语言设为 `zh`，开启标点与数字规范化。
- 转写文案为「正在本地转写语音…」。随后按第 11 节的规则解析账单，配置大模型后的复杂账目会发送文本和分类选项。临时录音在转写结束后删除。
- 用量记录保存本地转写模型和录音时长，显示 0 云端 token 与 ¥0.00。大模型解析继续单独记录 token 和费用，旧版云端转写用量仍可查看。
- 语音设置读取旧版实际生效的大模型地址、API Key、模型及自定义单价。原来共用接口时，沿用旧版共用的地址和 Key。
