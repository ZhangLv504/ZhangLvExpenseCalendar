# 项目进度与架构契约

> 本文件为项目**唯一事实来源**，由 AI Agent 在每个里程碑交付后自行维护更新。
> 状态口径：`未开始` / `进行中` / `已交付` / `阻塞`。

## 0. 当前状态

| 项         | 当前值                                                       |
| ---------- | ------------------------------------------------------------ |
| 当前里程碑 | **K19 — 已交付**（账目凭证图片：保存后从已有账目添加，随加密备份导出） |
| 当前版本   | `android-kotlin` `1.18.0`（versionCode 34，正式签名）；Qt 侧 `1.0.6` 存档于 `archive/qt` |
| 下一步动作 | 真机复验凭证图片添加/删除/备份恢复，并继续复验 K18 断网/联网语音链路。真机操作遵守第 1.1 节 |

## 1. 环境契约（锁定）

| 项                              | 锁定值                                                       |
| ------------------------------- | ------------------------------------------------------------ |
| 技术栈                          | Kotlin 2.0.21 + Jetpack Compose（BOM 2024.12.01）+ Room 2.6.1；单 Activity + Compose Navigation |
| 构建                            | Gradle（AGP 8.6.0）+ KSP 2.0.21-1.0.28；`:app:assembleRelease` 自动读取 `signing/` 正式签名 |
| JDK                             | `21.0.12.1`（`D:\AiSoftware\jdk-21.0.12.1`），JVM target 17   |
| Android SDK                     | `E:\Software\Android\Sdk`（compileSdk 35）                    |
| minSdk / targetSdk / compileSdk | `26 / 34 / 35`                                               |
| 包名 / 方向 / 语言              | `com.zhanglv.expense` / 竖屏 / 简体中文                      |
| 应用名 / 桌面图标               | `张律记账` / 自适应图标（蓝绿底 + 白色 ¥ 硬币，API 26+）     |
| ABI / 验收设备                  | 交付 universal（arm64-v8a / armeabi-v7a / x86 / x86_64）；验收 Android 15 模拟器 x86_64 |

### 1.1 真机操作安全契约（硬约束）

> 完整红线见 [`Doc/DEVICE_SAFETY.md`](DEVICE_SAFETY.md)，AI 会话约定见 [`Doc/AGENTS.md`](AGENTS.md)。
> 包名基准唯一：`com.zhanglv.expense`。

- 只允许只读或应用沙箱内操作；`fastboot`、解锁 Bootloader、刷 Recovery/ROM、Root、`pm clear`（非本应用）、`rm -rf`、恢复出厂、`sideload`、改系统分区/`settings put` **绝对禁止**。
- 安装/卸载统一走 `scripts/device.sh`（白名单 + 设备唯一性 + 包名校验 + 卸载前后核对），禁止手写 adb 绕过。
- 用户手机只需开「USB 调试」并点一次「允许」；验证完卸载本应用即完全还原，不残留系统改动。
- 已验证：危险命令经白名单全部拦截，`fastboot`/`pm clear`/`rm`/`root`/`sideload`/`settings put`/`install -d`/`am broadcast` 均被拒绝；包名与 ABI 校验分支正确。

## 2. 里程碑规划（由 Agent 细化并追踪）

| 里程碑 | 目标                                                    | 状态   |
| ------ | ------------------------------------------------------- | ------ |
| M0     | 工程骨架、基础页面导航、SQLite 初始化、Android 打包链路 | 已交付 |
| M1     | 核心记账闭环（增删改查、分类、明细列表、本地持久化）    | 已交付（0.2.0） |
| M2     | 明细搜索筛选、月度分类统计                              | 已交付（0.3.0） |
| M3     | CSV 导出（Android SAF，不申请存储权限）                  | 已交付（0.4.0） |
| M4     | 月度预算、结余/日均统计                                 | 已交付（0.5.0） |
| M4.1   | 日历视图（按天看收支）、月份上限、编辑页间距            | 已交付（0.6.0） |
| M4.2   | 记账日期仅年月日、滚轮选择器替代手工输入                | 已交付（0.7.0） |
| M5     | 正式签名、完整备份/恢复、密钥保管与迁移说明             | 已交付（1.0.0） |
| M5.1–M5.5 | 反馈迭代：日期/月份导航、统计图表与控件美化、导航组件化与恢复体验、明细金额对齐与两行年月标题、键盘遮挡保存修复 | 已交付（1.0.1–1.0.5） |

> 说明：M0 搭建骨架时已将核心记账闭环一并实现；0.2.0 补齐 M1 收尾项——分类持久化与自定义管理、
> 编辑页删除入口（确认页）、日期时间手工录入，并在模拟器完成三条链路的交互验收。

### 2.1 Kotlin 新路线里程碑（2026-12-04 起）

> 背景：用户决定弃用 Qt 跨平台路线，改为 Android 原生 **Kotlin + Jetpack Compose + Room**。
> Qt 侧 M0–M5.6 全部**已归档冻结**，不再新增功能、不再产出交付包，仅作回退与对照。
> 新工程位于 `android-kotlin/`，包名与签名证书不变，版本从 `1.1.0` / versionCode 15 起步。

| 里程碑 | 目标                                                                 | 状态   |
| ------ | -------------------------------------------------------------------- | ------ |
| K0     | Gradle 骨架、Room 三表建库、内置分类播种、包名/签名/图标对齐、首页空壳 | 已交付 |
| K1     | 记账闭环：明细列表、新增/编辑/删除、分类管理                          | 已交付 |
| K2     | 搜索筛选、月度汇总、分类统计                                          | 已交付 |
| K3     | 月度预算、结余/日均、日历视图                                          | 已交付 |
| K4     | 三张图表（趋势/每日消费/分类饼）、CSV 导出（SAF）                      | 已交付 |
| K5     | 完整备份/恢复、**临时性旧 JSON 备份导入器**、签名发布、文档同步         | 已交付 |
| K6     | 五套主题风格（方舟 / 崩铁 / 绝区零 / 鸣潮 / 原神）可切换与全页改造      | 已交付（1.5.0） |
| K7     | 绝区零风格全页覆盖、主题体系重构（LedgerControls）、首页改版与系统栏配色 | 已交付（1.6.2） |
| K8     | 移除临时旧版 Qt 备份导入器（`LegacyBackupImporter` 及分支/文案/测试）  | 已交付（1.7.0） |
| K9     | 绝区零风格 v2 视觉改版（新色板、圆角体系、首页/全页重构）               | 已交付（1.8.0） |
| K10    | 绝区零组件二轮扩展（邦布图标、REC 胶囊、分段轨道、金属/硬件描边）与全页接入 | 已交付（1.9.0） |
| K11    | 绝区零「虚空猎手」主题深化（首页账本重构、背景图、邦布吉祥物、快捷菜单） | 已交付（1.10.0） |
| K12    | 私密资产模式（三点菜单入口、存款/财产记录）、账单页按天浏览、统计能量槽渐变流动 | 已交付（1.11.0） |
| K13    | 私密负债与净资产（资产−负债）、7 天更新提醒（10:00–20:00）、私密模式隐藏底部导航 | 已交付（1.12.0） |
| K14    | 备份加密导出/解密导入（含私密数据），兼容旧版明文备份 | 已交付（1.13.0） |
| K15    | 语音记账（原生录音 + 云端 STT/LLM 结构化解析、保守本地快速解析省 token、紧凑 Prompt、异常受控重试、文字速记兜底、语音设置页） | 已交付（1.14.0） |
| K16    | 同段语音及文字识别多笔账目，支持逐笔编辑、移除和事务化批量保存 | 已交付（1.15.0） |
| K17    | 识别路径提示、转写和大模型分项用量与预估费用、最近 100 次本地记录 | 已交付（1.16.0） |
| K18    | 内置 SenseVoiceSmall INT8，普通话离线转写，复杂账目按配置调用大模型 | 已交付（1.17.0） |
| K19    | 账目凭证图片（保存后从已有账目添加，Room v4 / 备份 schema=4，图片仅存本机） | 已交付（1.18.0） |

#### 新路线设计决策（已锁定）

- 金额全链路 `Long`（分），禁止 `Float/Double`；UI 只消费元字符串或整数分。
- 日期以 `epochDay` 存储（`LocalDate.toEpochDay`），不再用毫秒时间戳。
- 分类改为外键引用（`transactions.category_id` → `categories.id`，`ON DELETE RESTRICT` 实现「被引用不可删」）。
- 依赖注入使用手写 `AppContainer`（不引入 Hilt）；图表使用 Compose `Canvas` 自绘；单 Activity。
- **全新账本**：不检测、不读取、不迁移旧 Qt 账本文件；新库文件名 `ledger_v2.db`。
- 备份格式重新定义为 `schema=1`（全新语义）；旧版 1.0.6 的 JSON 备份曾由 K5 的**临时导入器**读取，该模块已在 K8 移除（旧 Qt 备份不再支持导入）。
- **发包策略（2026-12-05 起）**：每个 K 阶段结束递增版本号并出正式签名包，归档 `dist/` + 更新 `dist/README.md` + 打附注标签。
  - K2 = `1.1.0`（versionCode 15，已交付）
  - K3 = `1.2.0`（versionCode 16）
  - K4 = `1.3.0`（versionCode 17）
  - K5 = `1.4.0`（versionCode 18）
  - K6 = `1.5.0`（versionCode 19）
  - K7 = `1.6.2`（versionCode 22；1.6.0 / 1.6.1 为过程构建，未登记标签）
  - K8 = `1.7.0`（versionCode 23）
  - K9 = `1.8.0`（versionCode 24）
  - K10 = `1.9.0`（versionCode 25）
  - K11 = `1.10.0`（versionCode 26）
  - K12 = `1.11.0`（versionCode 27）
  - K13 = `1.12.0`（versionCode 28）
  - K14 = `1.13.0`（versionCode 29）
  - K15 = `1.14.0`（versionCode 30）
  - K16 = `1.15.0`（versionCode 31）
  - K17 = `1.16.0`（versionCode 32）
  - K18 = `1.17.0`（versionCode 33）
  - K19 = `1.18.0`（versionCode 34）
  - 版本号在 `android-kotlin/app/build.gradle.kts` 的 `versionCode` / `versionName` 修改，构建命令 `gradlew.bat :app:assembleRelease`（签名自动取自 `signing/`）。
- **仓库分支约定（2026-12-05 起）**：
  - `main`：**已清空**，不再存放任何代码（提交 `b7eb774`）。
  - `archive/qt`：Qt 版完整存档，停在最后一个 Qt 提交 `0a727b1`（1.0.6 / versionCode 14）。
  - `feat/kotlin-k<N>`：Kotlin 新架构各阶段分支。K6–K14 位于 `feat/kotlin-theme`，K15–K19 使用各自的阶段分支。
  - 后续每个 K 阶段从上一阶段分支新建 `feat/kotlin-k<N>`，推该分支，不直接推 `main`。

#### K0 验收（1.1.0 / versionCode 15）

- 构建：`gradlew.bat :app:testDebugUnitTest :app:assembleDebug` 通过，产出 `app/build/outputs/apk/debug/app-debug.apk`。
- 单测：`MoneyTest` 6 项 + `DateUtilTest` 6 项，共 12 项全过（金额边界、溢出、闰年、跨年、严格日期格式）。
- Room：schema v1 已导出到 `app/schemas/`；建库时 `onCreate` 播种 15 个内置分类（支出 9 / 收入 6）。
- 启动自检日志（tag `ZhangLv`）：输出分类与账目条数。
- 未验证：模拟器安装与覆盖安装 1.0.6 的实机行为本轮未执行。

#### K1 实现（记账闭环，代码完成）

本轮新增/改动：

- `TransactionDao`：月度账目查询（JOIN 分类名，按日期与创建时间倒序）、按 id 查询、新增、更新、删除、分类引用计数。
- `CategoryDao`：分类列表观察、按 id/名称查询、新增、删除、排序号最大值、总数。
- `LedgerRepository`：账目增改删与分类增删，统一校验（金额 > 0、分类存在且类型匹配、分类名非空不重名、内置分类不可删、被引用分类不可删），删除分类在 `withTransaction` 内完成。
- 首页：月度前后导航（不允许超过系统当前月）、当月收支汇总、按天分组明细（每天小计）、空态文案、右下角「记一笔」、右上角「分类」入口；点击明细进入编辑。
- 记一笔/编辑页：收支切换、金额输入（Decimal 键盘，最多两位小数）、分类 Chips、Material3 日期选择器（仅年月日）、备注、固定底部保存按钮；编辑态额外提供删除与二次确认。
- 分类管理页：支出/收入切换、内置分类标记「内置」、新增自定义分类、自定义分类删除与二次确认。
- 导航：Navigation Compose，单 Activity，路由 `home` / `edit/{recordId}` / `categories`。

验收：

- 构建：`gradlew.bat :app:testDebugUnitTest :app:assembleDebug` 通过，调试包约 9.4 MB。
- 单测：`MoneyTest` 6 项 + `DateUtilTest` 6 项，共 12 项全过（本轮未新增单测）。

#### K1 模拟器验收（Android 15 / x86_64 / versionCode 15，全部通过）

安装：`scripts/device.sh install` 校验包名与 ABI 通过（x86_64），覆盖安装成功。

| 验收项 | 结果 |
| --- | --- |
| 首页渲染 | 标题「张律记账」、2026年12月、收支 0.00/0.00、空态文案与「记一笔」「分类」入口正常 |
| 新增支出 | 餐饮 12.34 保存成功，首页支出 12.34、明细 -12.34、日分组小计「支 12.34」 |
| 键盘遮挡 | 金额输入时软键盘弹出，底部保存按钮固定在键盘上方，完整可见可点 |
| 新增收入 | 收入类型 + 工资 + 5000 保存成功，收入 5000.00、+5000.00，日小计「收 5000.00」 |
| 编辑 | 餐饮金额 12.34 → 20.00，保存后首页支出变为 20.00，收入不受影响 |
| 删除 | 编辑页「删除」→ 二次确认 → 返回首页，支出归 0.00，仅剩工资一笔 |
| 分类管理 | 9 个支出内置分类均标「内置」且无删除入口；新增自定义「Pet」成功并带删除图标；删除自定义分类成功 |
| 分类引用约束 | 用「Pet」记一笔后再删该分类，页面提示「该分类已被账目使用，不可删除」，分类保留 |
| 月份导航 | 上一月切到 2026年11月（空账本 + 空态文案）；下一月回到 2026年12月数据恢复；当前月时右箭头为禁用灰态 |
| 持久化 | `am force-stop` 后重新启动，账目与分类全部保留 |

收尾：验收后在模拟器上执行 `scripts/device.sh uninstall`，已确认 `com.zhanglv.expense` 无残留；模拟器已关闭。

已知限制：`input text` 无法注入中文，自定义分类验收使用 ASCII 名称「Pet」；真机与 Room instrumented 约束测试仍未执行。

#### K2 实现（搜索筛选 + 月度汇总 + 分类统计）

本轮新增/改动：

- `TransactionDao`：新增 `observeByMonthFiltered`（类型 -1 表示全部；关键词在分类名与备注做 LIKE 包含匹配，`ESCAPE '\'`）与 `observeCategoryStats`（按分类 `SUM/COUNT`，金额降序、分类名升序）。
- `LedgerRepository`：`observeMonthFiltered` 在 Kotlin 侧转义 `%`、`_`、`\` 通配符；`observeCategoryStats` 计算整数四舍五入占比（与 Qt 版 `(金额*100 + 合计/2)/合计` 口径一致）。
- 首页：新增搜索框（带清空按钮）、全部/支出/收入筛选芯片；关键词 260ms 防抖（`mapLatest + delay`）；汇总仍按整月未筛选数据计算，列表按筛选结果；筛选无结果时显示「没有符合条件的账目」，整月无账目时保留原空态文案。
- 统计页：新增路由 `stats/{year}/{month}`，支出/收入切换、本月合计与笔数、分类金额/占比/笔数进度条；金额与占比全部在 Kotlin 侧以整数分算好。
- 首页顶栏新增「统计」入口，按当前浏览月份打开统计页。

#### K2 验收（Android 15 / x86_64 / versionCode 15）

- 构建：`gradlew.bat :app:testDebugUnitTest :app:assembleDebug` 通过；单测 12 项全过（未新增用例）。

| 验收项 | 结果 |
| --- | --- |
| 造数 | 餐饮 100（备注 coffees）、交通 50（备注 bus）、工资 1000，共 3 笔 |
| 月度汇总 | 收入 1000.00、支出 150.00，日分组小计「收 1000.00 支 150.00」 |
| 关键词搜索 | 输入 `cof` 后仅剩餐饮 -100.00；顶栏汇总仍为整月 1000.00 / 150.00 |
| 类型筛选 | 搜索词与收入筛选叠加时显示「没有符合条件的账目」；清空搜索后收入筛选仅显示工资 +1000.00 |
| 分类统计（支出） | 本月支出 150.00 共 2 笔；餐饮 100.00 占比 67%、交通 50.00 占比 33%，按金额降序，进度条与占比一致 |
| 分类统计（收入） | 本月收入 1000.00 共 1 笔；工资 1000.00 占比 100% |

收尾：验收后已 `scripts/device.sh uninstall` 并确认无残留，模拟器已关闭。

#### K2 交付包（1.1.0 / versionCode 15）

- 文件：`dist/zhanglv-expense-1.1.0-universal-release.apk`（6.96 MB，含 arm64-v8a / armeabi-v7a / x86 / x86_64）
- 签名：正式 keystore，v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.0.x
- SHA-256：`c4eeac7e0178c694f8382e754d47d0b0c4c235aa18ecc01e832d24b6a00b0de7`
- 标签：`v1.1.0`
- 冒烟：模拟器安装并启动正常，首页与空账本渲染正常（正式包与 debug 包代码一致，K2 功能验收在 debug 包上完成）

#### K3 实现（月度预算 + 结余/日均 + 日历）

本轮新增/改动：

- `BudgetDao`：按 `(year, month, type)` 读取/覆盖/删除预算；`LedgerDatabase` 暴露 `budgetDao()`。
- `LedgerRepository`：`observeBudget` / `setBudget`（金额须 > 0）/ `clearBudget`。
- 统计页：新增预算卡片（设置/修改/清除、进度条、剩余或「已超支」提示），新增「本月结余」「日均支出」两个指标卡；进度百分比可 >100% 且超支时进度条转红。
- 结余 = 收入 − 支出（可为负）；日均支出 = 当月支出 ÷ 当月天数（整数分截断），与 Qt 版口径一致。
- 新增日历页 `calendar/{year}/{month}`：周一为第一列、格内显示每日收入/支出、点选日期查看当天明细与当天小计、月份前后导航（不允许超过当前月）。
- 首页顶栏新增「日历」入口，与「统计」「分类」并列。

#### K3 验收（Android 15 / x86_64 / versionCode 16）

- 构建：`gradlew.bat :app:testDebugUnitTest :app:assembleDebug` 通过；单测 12 项全过（未新增用例）。

| 验收项 | 结果 |
| --- | --- |
| 预算设置 | 支出 100 时设置预算 200 → 显示「剩余 100.00（已用 50%）」，进度条 50% |
| 预算超支 | 再记一笔交通 150 → 支出 250，预算卡显示「已超支 50.00」、进度条转红 |
| 结余/日均 | 结余 -250.00；日均 8.06（25000 分 ÷ 31 天 = 806 分），与旧版整数截断一致 |
| 预算清除 | 点击「清除预算」→ 恢复「未设置」，入口变回「设置预算」 |
| 日历网格 | 2026-12-01 为周二，网格正确从周一列起排；12月4日格内显示 -250.00 |
| 当天明细 | 点选 4 日 → 高亮、显示「收 0.00 · 支 250.00」、交通 -150.00 与餐饮 -100.00 两条 |
| 月份导航 | 上一月切到 2026年11月（11-01 为周日，网格正确、无金额、提示点击日期）；当前月右箭头禁用 |

#### K3 交付包（1.2.0 / versionCode 16）

- 文件：`dist/zhanglv-expense-1.2.0-universal-release.apk`（6.99 MB，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.1.0
- SHA-256：`981fd636b9f5efdfc951acf5c52b4c67f0777ed83faac8eb3e76d935180921ba`
- 标签：`v1.2.0`；分支：`feat/kotlin-k3`
- 冒烟：正式包在模拟器安装、启动正常；验收后已卸载并关闭模拟器

#### K4 实现（图表 + CSV 导出）

- `TransactionDao` 新增 `observeRange`（区间轻量行）与 `queryRange`（一次性导出用联表查询）；`LedgerRepository` 新增 `observeMonthSeries`（近 N 月收支）与 `queryMonthRecords`。
- 新图表页 `charts/{year}/{month}`，Compose Canvas 自绘三张图：近 6 月收支柱状图、当月每日消费柱状图、本月支出分类环形图（含图例与占比）。
- `CsvExporter`（纯 Kotlin）：UTF-8 BOM、CRLF、RFC4180 转义、分类/备注公式注入防护（前置单引号），金额恒为正、收支由类型列区分；5 条 JVM 单测。
- 统计页顶栏新增「图表」「导出」；导出走 SAF `CreateDocument`，不申请存储权限，默认文件名 `zhanglv-<年>-<月>.csv`。

#### K4 验收（Android 15 / x86_64 / versionCode 17）

- 构建：`gradlew.bat :app:testDebugUnitTest :app:assembleDebug` 通过；单测 **17 项全过**（新增 CsvExporterTest 5 项）。
- 图表：近 6 月柱状图仅 12 月有收入/支出双柱，7–11 月为空；每日消费柱落在当日；分类环形图 100% 餐饮，图例与金额正确。
- CSV：导出后从 `/sdcard/Download` 拉回验证，内容为

```
日期,类型,分类,金额(元),备注
2026-12-05,支出,餐饮,100.00,
2026-12-05,收入,工资,500.00,
```

- 导出成功后在页内提示「已导出 2026年12月 明细」。

#### K4 交付包（1.3.0 / versionCode 17）

- 文件：`dist/zhanglv-expense-1.3.0-universal-release.apk`（7.01 MB，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.2.0
- SHA-256：`170fccccddf7f6f3e2343cb1b7b8e1c452c8527b0417d57bd095a77dee4eba47`
- 标签：`v1.3.0`；分支：`feat/kotlin-k4`
- 冒烟：正式包安装、启动、空账本首页正常；验收后已卸载并关闭模拟器

#### K5 实现（完整备份/恢复 + 旧备份临时导入）

- 新增 `domain/BackupData.kt` 与 `domain/BackupCodec.kt`：定义 `schema=1` 新备份格式（`format=zhanglv-expense-backup`、`generator=kotlin`），金额为整数分、日期为 `epochDay`，导出/解析严格校验格式、版本、字段范围、分类引用与重复项，失败抛「备份文件无效：…」。
- 新增 `data/legacy/LegacyBackupImporter.kt`（**临时模块，导入完成后可整体删除**）：识别旧 Qt 备份（同 format/schema、无 `generator`；金额与 id 为字符串、分类仅名称），按 `(type, name)` 匹配或新建分类，`createdMs` 按本地时区折算 `epochDay`，旧预算 0 忽略。
- `LedgerRepository` 新增 `exportBackup()` / `importBackup(data)`：恢复在 `withTransaction` 内先清空 transactions → budgets → categories，再按 categories → transactions → budgets 顺序插入并保留原 id；任何失败整体回滚。
- 三个 DAO 各新增 `getAllOnce()` / `insertAll()` / `deleteAll()`。
- 新增备份页 `backup`（首页 ⋮ → 备份与恢复）：导出用 SAF `CreateDocument("application/json")`，默认文件名 `zhanglv-backup-yyyyMMdd-HHmm.json`；导入用 `OpenDocument`，自动识别新旧格式，恢复前弹确认框显示「分类 X 个 · 账目 Y 笔 · 预算 Z 条」与覆盖警告；全程不申请存储权限。
- 单测：新增 `BackupCodecTest` 5 项、`LegacyBackupImporterTest` 5 项，合计 **27 项全过**；为在 JVM 测试中使用 `org.json` 增加 `testImplementation("org.json:json:20231013")`，并在 `settings.gradle.kts` 增加阿里云 Maven Central 镜像解决 TLS 握手失败。

#### K5 验收（Android 15 / x86_64 / versionCode 18）

- 构建：`gradlew.bat :app:testDebugUnitTest :app:assembleRelease` 通过；单测 **27 项全过**。
- 导出：备份页导出成功，文件 1.36 kB，内容含 `generator=kotlin`、15 个分类、2 笔账目、`budgets=[]`。
- 新格式恢复：选择导出文件后确认框显示「分类 15 个 · 账目 2 笔 · 预算 0 条」；确认恢复后首页由 3 笔/支出 150.00 变为 2 笔（工资 +500.00、餐饮 -100.00），覆盖行为正确。
- 旧版 Qt 备份导入：确认框标题「恢复旧版备份？」、统计「分类 2 个 · 账目 2 笔 · 预算 1 条」；恢复后首页 12月04日 分组显示 工资 +88.88 / 餐饮 -12.34（备注「旧备份」），统计页预算显示 50.00、剩余 37.66（已用 24%），分类按名称重建正确。
- 正式包冒烟：安装 1.4.0（versionCode 18）启动正常、空账本首页正确；验收后已 `scripts/device.sh uninstall` 并关闭模拟器。

#### K5 交付包（1.4.0 / versionCode 18）

- 文件：`dist/zhanglv-expense-1.4.0-universal-release.apk`（7,037,790 字节，含 4 个 ABI）
- 签名：v2 + v3 通过（v1 关闭），证书 SHA-256 `533e05f4…`，可覆盖 1.3.0
- SHA-256：`bc2d35c8234a1821c16661885f04f2ef197af9411c5c74546dd45cc688ec9efc`
- 标签：`v1.4.0`；分支：`feat/kotlin-k5`
- 冒烟：正式包安装、启动正常；验收后已卸载并关闭模拟器

#### K6 实现（五套主题风格可切换）

- 新增主题层 `ui/theme/`：
  - `AppThemeStyle`：五套风格枚举（`arknights` / `star_rail` / `zenless` / `wuthering` / `genshin`），默认 `ZENLESS`；每套绑定色板、形状尺寸与字阶。
  - `ThemePalette`：六个基础角色 + 按下色 + 辅助强调，全部取自各自风格 skill 的色板；其余 Material3 角色按派生规则计算（`surfaceVariant`、`outlineVariant`、`primaryContainer`、`secondary`、容器色族），图表 8 色由主色 ±40° 色相、错误色、辅助色、边界色等派生，不引入风格外的臆造品牌色；明暗由风格自身决定，不跟随系统。
  - `ThemeMetrics` / `ThemeShapes`：间距基线、控件内边距、按钮高度、形状（单切角 / 胶囊 / 圆角）、卡片圆角与切角、描边粗细、按下压缩比例；`topEndCutShape` 只切右上角，文字基线与热区保持水平。
  - `ThemeTypography`：标题/正文字族与字重，全部使用系统字体回退（`Serif` / `SansSerif`），不引入字体文件；金额统一等宽（`AmountTextStyle`）。
  - `ZhangLvTheme(style, decorEnabled)`：把风格映射到 `MaterialTheme` 的 colorScheme / typography / shapes，并通过 CompositionLocal 暴露风格、色板、尺寸与装饰开关。
- 新增共用组件 `ui/theme/components/`：`AppScaffold`、`HeaderAction`、`PrimaryButton`、`SecondaryButton`、`ThemeChip`（贴纸 / 侧边条+勾 / 短弧节点 / 下划线 / 书签边）、`SurfaceCard`、`MetricCard`、`AmountText`、`DayHeader`、`EmptyState`、`ThemeTextField`、`ThemeAlertDialog`、`ThemeProgressBar`、`themeChartColors()`、`ThemeBackdrop`（格线刻线 / 金色轨道 / 拼贴网点 / 声纹 / 山脊线，仅页头与空态，可通过 `LocalDecorEnabled` 关闭）。
- 新增 `data/AppSettings`（SharedPreferences `zhanglv_settings` / `theme_style`，对外 `StateFlow<AppThemeStyle>`），挂入 `AppContainer`；`MainActivity` 在 `NavHost` 外层读取风格，切换后已入栈页面同步换肤，不重建 Activity。
- 新增主题页路由 `theme`（`ThemeScreen`）：首页 ⋮ 菜单顺序改为「主题风格 / 分类管理 / 备份与恢复」；5 个选项带 4 色预览、风格名与关键词、当前项选中标记，点选立即生效并写盘。
- 7 个页面全部改用共用组件：首页（月份 + 净额 + 收支两卡 + 主操作「记一笔」进页头区）、记一笔/编辑、统计、图表、日历、分类管理、备份与恢复；`HomeUiState` 新增 `balanceText`（本月净额）。
- 启动窗口底色固定为默认风格背景 `#171519`（`values` 与 `values-night` 一致），避免冷启动白闪。
- 数据层、金额 `Long`（分）口径、路由参数、SAF 流程、备份格式与 27 项单测均未改动。

#### K6 验收（Android 15 / x86_64 / versionCode 19）

- 构建：`gradlew.bat :app:testDebugUnitTest :app:assembleRelease` 通过；单测 **27 项全过**（未新增用例）。
- 安装：`scripts/device.sh install` 校验包名 / versionCode 19 / versionName 1.5.0 / ABI x86_64 通过。
- 默认风格：首次启动即为绝区零（深色、酸绿斜切主按钮、贴纸筛选、网点装饰）。
- 主题页：5 项齐全，色板预览与选中标记正确；菜单顺序正确。
- 五套风格切换：绝区零 → 原神 → 明日方舟 → 崩坏：星穹铁道 → 鸣潮 逐一切换即时生效，主按钮形状、筛选表达、分组头、装饰层与配色各不相同且与各自 skill 一致。
- 记账闭环：键盘弹出状态下直接点「保存」成功入库（餐饮 12.34），首页净额 -12.34、支出 12.34、按天分组头与金额右对齐等宽正常。
- 页面覆盖：统计（合计 / 预算 / 结余 / 日均 / 分类占比）、图表（三张图取主题色）、日历（网格与格内金额）、分类管理（内置标记 + 底部主按钮）、备份与恢复（两张操作卡）均已截图核对。
- 持久化：`am force-stop` 后重启，主题保持为最后一次选择（鸣潮）。
- 修复记录：首轮发现选中芯片下划线撑满整行导致其余芯片被挤出（改为 `IntrinsicSize.Max` 约束并锁定单行）；初版 `IntrinsicSize.Min` 会让中文按单字竖排，已改。
- 收尾：验收后卸载本应用并关闭模拟器；真机未验证。

#### K6 交付包（1.5.0 / versionCode 19）

- 文件：`dist/zhanglv-expense-1.5.0-universal-release.apk`（7,070,462 字节，含 4 个 ABI）
- 签名：v2 + v3 通过（v1 关闭），证书 SHA-256 `533e05f4…`，可覆盖 1.4.0
- SHA-256：`489c35e47de49ccd879490896615ff637d01a0b05fa5d5760c8b8c3b34fed12f`
- 标签：`v1.5.0`；分支：`feat/kotlin-theme`

#### K7 实现（绝区零风格全页覆盖 + 主题体系重构 + 首页改版）

- 主题体系重构：`AppThemeStyle` 五套风格直接内置完整色板并驱动 `ZhangLvTheme(style)` 映射 Material3 colorScheme 与 Shapes（含切角形状），经 CompositionLocal 下发；删除 K6 的 `ThemePalette` / `ThemeMetrics` / `ThemeShapes` / `ThemeTypography` / `ZhangLvTheme` 与 `ThemeBackdrop` / `ThemeComponents` 旧实现，改用 `LedgerControls` 共享控件库（主/次按钮、卡片、输入、空态等）。
- 绝区零风格覆盖：记账编辑、分类、备份、日历、统计、图表与主题页统一改用新主题控件与配色（默认绝区零）。
- 首页改版：新增 `HomeOverview` 概览区与 `ZzzShapes` 绝区零风格锯齿形状；`HomeScreen` 重构、`HomeViewModel` 同步调整。
- 系统状态栏/导航栏颜色与图标明暗随主题切换（`MainActivity.applySystemBarColors`）。
- 主题页改为 `current` + `onSelect` 回调；新增两张主题背景图资源（`theme_journal_hills` / `theme_street_print`，`drawable-nodpi`）。
- 新增 `AppThemeStyleTest` 2 项（缺省/未知 id 回退绝区零、历史主题 id 可解析），单测累计 **29 项**。
- 版本升至 1.6.2（versionCode 22）；Compose BOM 升至 2024.12.01。数据层与备份格式未改动。

#### K7 验收（Android 15 / x86_64 / versionCode 22）

- 构建：`:app:testDebugUnitTest :app:assembleRelease` 通过；单测 **29 项全过**（含新增 2 项主题映射用例）。
- 模拟器：页面走查、保存、统计与主题切换检查通过（默认绝区零风格，覆盖记账编辑 / 分类 / 备份 / 日历 / 统计 / 图表 / 主题页）。
- 签名：正式签名 v2/v3，证书与 1.6.1 一致（SHA-256 `533e05f4…`，可覆盖 1.5.0）。
- 真机未验证。

#### K7 交付包（1.6.2 / versionCode 22）

- 文件：`dist/zhanglv-expense-1.6.2-universal-release.apk`（universal，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`
- SHA-256：`36a555d21b42c0b32ca4b30d639adf3ceba3bb1b4a48cfbbc50dc2b7571b5d54`
- 标签：`v1.6.2`；分支：`feat/kotlin-theme`
- 备注：1.6.0 / 1.6.1 为过程构建，仅本机 `dist/` 留档，未登记标签。

#### K8 实现（移除旧版备份导入器）

- 删除 `data/legacy/LegacyBackupImporter.kt` 及对应 5 项单测（`LegacyBackupImporterTest`）。
- `BackupViewModel` 移除 `pendingLegacy` 状态与新旧格式自动识别分支，导入统一走 `BackupCodec.parse`。
- 备份页文案去掉「也支持导入旧版（Qt）备份文件」；恢复确认框去掉旧版专用标题与说明。
- 旧格式文件导入现在统一报「备份文件无效：生成器标识不匹配」，不会触碰现有数据。
- 版本升至 1.7.0（versionCode 23）。

#### K8 验收（Android 15 / x86_64 / versionCode 23）

- 构建：`:app:testDebugUnitTest :app:assembleRelease` 通过；单测 **24 项全过**（原 29 项中移除旧导入器 5 项）。
- 新版备份往返：导出（默认名 `zhanglv-backup-yyyyMMdd-HHmm.json`）→ 提示「备份已导出」；导入同一文件 → 确认框「分类 15 个 · 账目 0 笔 · 预算 0 条」→「已恢复：账目 0 笔、分类 15 个、预算 0 条」。
- 旧格式备份（Qt 1.0.x JSON）：导入被拒绝，提示「备份文件无效：生成器标识不匹配」，页面与数据无变化。
- 备份页文案与确认框已更新（无旧版相关条目）。
- 验收后已 `scripts/device.sh uninstall` 卸载，无残留；真机未验证。

#### K8 交付包（1.7.0 / versionCode 23）

- 文件：`dist/zhanglv-expense-1.7.0-universal-release.apk`（10,623,154 字节，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.6.2
- SHA-256：`a9fd63504f275a6fe9bff12113ed7f450fb73a7efd16e4df3538b23969f47c94`
- 标签：`v1.7.0`；分支：`feat/kotlin-theme`

#### K9 实现（绝区零风格 v2 视觉改版）

- 色板更新：绝区零改为更深底色（`#0C0C0F` / `#1A1A1F`）+ 橙色辅助色（`#FF6600`），错误色 `#FF453A`，描述改为「新艾利都 · 潮流机能」。
- 形状体系：绝区零由切角改为圆角 12/16/22；启动窗口背景固定 `#0C0C0F`（`values` 与 `values-night` 一致）。
- 首页重构：结余卡内嵌月份导航、收入/支出胶囊、最近流水分组头、搜索入口、胶囊「记一笔」。
- `LedgerControls` 与 `ZzzShapes` 重做，统计/图表/日历/分类管理/备份与恢复/主题风格全页改造为 v2 圆角风格。
- 数据层、备份格式、路由与 24 项单测均未改动。

#### K9 验收（Android 15 / x86_64 / versionCode 24）

- 构建：`:app:testDebugUnitTest :app:assembleRelease` 通过；单测 **24 项全过**（无领域层改动，用例未调整）。
- 模拟器（debug 全量走查）：首页 v2、记一笔（键盘弹出直接保存 12.34 成功，首页结余与支出联动）、账单、统计（合计/预算/结余/日均/分类占比数值正确）、日历（5 号高亮与当天明细）、分类管理、备份与恢复、主题切换（绝区零 → 明日方舟 → 绝区零 即时换肤）均正常。
- 正式包冒烟：安装 1.8.0（versionCode 24）启动正常；验收后已 `scripts/device.sh uninstall` 卸载，无残留。
- 真机未验证。

#### K9 交付包（1.8.0 / versionCode 24）

- 文件：`dist/zhanglv-expense-1.8.0-universal-release.apk`（10,639,562 字节，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.7.0
- SHA-256：`651b452d06fecff31778e035eb41e93fa81821afbec836414d86a47dbd922fb8`
- 标签：`v1.8.0`；分支：`feat/kotlin-theme`

#### K10 实现（绝区零组件二轮扩展与全页接入）

- `LedgerControls` 新增：`ZzzBangbooIcon`（邦布图标）、`ZzzRecPill`（REC 胶囊）、`ZzzEmptyState`（空态）、`ZzzSegmentedRail`（分段轨道切换），以及金属/硬件描边（`zzzHardwareBorder` / `ZzzBorderMetal` / `ZzzBorderHard`）与信号橙圆点（`ZzzSignalOrange`）。
- `ZzzShapes` 扩展硬件风形状；首页、图表、统计、日历、分类管理、记一笔/编辑、备份与恢复、主题风格页全部接入新组件。
- 数据层、备份格式与 24 项单测均未改动。

#### K10 验收（versionCode 25）

- 构建：`:app:testDebugUnitTest :app:assembleRelease` 通过；单测 **24 项全过**（无领域层改动，用例未调整）。
- 按用户指示本轮「直接编译并发版」，未跑模拟器走查；正式包签名 v2/v3 校验通过。
- 真机：未验证（复验时一并确认 v2.1 组件视觉效果）。

#### K10 交付包（1.9.0 / versionCode 25）

- 文件：`dist/zhanglv-expense-1.9.0-universal-release.apk`（10,655,946 字节，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.8.0
- SHA-256：`4b2e6d5b5db49705fb01fe28163c7a14c91f0bfead3b44b72c50d2f452a1c47e`
- 标签：`v1.9.0`；分支：`feat/kotlin-theme`

#### K11 实现（绝区零「虚空猎手」主题深化）

- 新增背景图资源 `zzz_void_hunter_sunbringer.png`（`drawable-nodpi`）。
- 首页重构为「虚空猎手账本」：背景图 `ZzzVoidHunterBackdrop`、账本式页头 `ZzzVoidHunterLedgerHeader`、三点菜单（`ZzzThreeDotMenuButton`）与快捷菜单弹层（`ZzzQuickMenuPopup` / `ZzzMenuActionRow`）、账目行 `RecordRow`。
- 邦布吉祥物：`ZzzBangbooMascot`（眨眼动画 `rememberZzzBangbooBlink`、耳部/面屏 Canvas 绘制）、`ZzzBangbooSpeechPill` 气泡；`ZzzBangbooIcon` 支持开心/警戒/担忧三态配色。
- 统计页配合新组件调整。
- 修复：更新代码在 `LedgerControls` 引用了 `ZzzCyan` 但缺少 import，release 编译失败；已补 `import com.zhanglv.expense.ui.home.ZzzCyan`（仅此一处，逻辑未改）。
- 数据层、备份格式与 24 项单测均未改动。

#### K11 验收（versionCode 26）

- 构建：`:app:testDebugUnitTest :app:assembleRelease` 通过（首轮 release 因缺 `ZzzCyan` import 失败，补齐后通过）；单测 **24 项全过**。
- 按用户指示本轮「直接编译并发版」，未跑模拟器走查；正式包签名 v2/v3 校验通过。
- 真机：未验证。

#### K11 交付包（1.10.0 / versionCode 26）

- 文件：`dist/zhanglv-expense-1.10.0-universal-release.apk`（11,229,654 字节，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.9.0
- SHA-256：`5f3e480c3fdfb34b64bebeb3a1f30da8935907127d9a7d6112f4cc82f95acd16`
- 标签：`v1.10.0`；分支：`feat/kotlin-theme`

#### K12 实现（私密资产模式 + 账单按天 + 渐变能量槽）

- **私密资产模式**：
  - 新增 `assets` 表（`id / label / amount_cents / note / created_ms / updated_ms`），Room 升到 v2 并提供 `MIGRATION_1_2`（仅建新表，不触碰既有账目）。
  - `AssetDao` / `AssetEntity` / `AssetRecord` / `AssetsViewModel`：资产列表、合计、增删改；名称必填、金额为整数分且不得为负。
  - `ui/assets/AssetsScreen.kt`：私密首页（私密模式横幅、资产总额卡、资产清单、添加/编辑/删除对话框），跟随当前主题风格。
  - 入口：绝区零快捷菜单第 04 项「私密模式」与其它主题的 ⋮ 下拉菜单；再次点击可退出，页内也有「退出」。私密模式不写盘，重启应用自动回到普通首页。
  - 私密资产并入完整备份：备份格式升为 `schema=2`，`assets` 数组必填；仍可读取 `schema=1` 旧备份（资产视为空）。
- **账单页按天浏览**：`HomeViewModel` 新增 `ledgerDay` / `canGoNextDay` / `ledgerState`，`LedgerRepository.observeDayFiltered` 复用单日区间查询；账单页头部改为日期胶囊（前一天/后一天，不超过今天），列表显示当日合计与当日流水，搜索与类型筛选继续生效；统计/日历入口跟随正在浏览的那一天所属月份。
- **绝区零能量槽**：`ZzzProgressBar` 去掉红色警戒斜纹填充，改为荧绿→青→信号橙三色横向渐变（相位循环流动）+ 高光斜纹滚动 + 进度生长动画；超支时仅改用橙系渐变与橙色描边。
- 新增 `BackupCodecTest` 2 项（schema=1 兼容、资产金额为负拒绝），并把资产往返加入既有用例；单测累计 **26 项**。

#### K12 验收（Android 15 / x86_64 / versionCode 27）

- 构建：`:app:testDebugUnitTest :app:assembleRelease` 通过；单测 **26 项全过**（BackupCodec 7 / CsvExporter 5 / DateUtil 6 / Money 6 / AppThemeStyle 2）。
- **数据库迁移**：模拟器先安装 1.10.0（versionCode 26）并启动建库，再覆盖安装 1.11.0；启动日志「账本就绪：分类 15 条，账目 0 笔」，无 Room 校验异常/崩溃，旧数据保留。
- **私密模式**：三点菜单第 04 项进入；首页显示私密横幅、总额 ¥0.00；添加资产 `Bank / 12345.67` 后总额 ¥12,345.67、清单 1 项；退出入口正常。
- **账单按天**：账单页显示 `2026.12.06 周日` 与「当日流水」；前一天切到 `2026.12.05 周六`；后一天回到 12.06 且不可超过今天。
- **统计能量槽**：录入支出 88.88 后，统计页显示餐饮 88.88 / 占比 100% / 1 笔，渐变能量槽正常渲染。
- 收尾：`scripts/device.sh uninstall` 卸载并确认无残留，模拟器已关闭；真机未验证。

#### K12 交付包（1.11.0 / versionCode 27）

- 文件：`dist/zhanglv-expense-1.11.0-universal-release.apk`（11,262,422 字节，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.10.0
- SHA-256：`d6d04ac9c5fde1df26371a0547f4afea98a41bccd833536fc7af1bc5f8b37150`
- 标签：`v1.11.0`；分支：`feat/kotlin-theme`

#### K13 实现（私密负债 + 净资产 + 7 天提醒 + 隐藏底栏）

- **私密负债**：`assets` 表新增 `kind`（0 资产 / 1 负债，`DEFAULT 0`），Room 升到 v3 并提供 `MIGRATION_2_3`（`ALTER TABLE` 加列，既有记录全部视为资产）。
  - 新增 `AssetKind` 枚举；`AssetRecord` / `BackupAsset` 带类型；`LedgerRepository` 的 `addAsset` / `updateAsset` 接收类型。
  - 私密页分为「资产清单」「负债清单」两段，各自有列表与「添加资产」/「添加负债」按钮；负债金额以负号展示。
  - **净资产 = 资产合计 − 负债合计**（可为负）：总额卡显示净资产，并分别列出资产与负债合计。
- **7 天更新提醒**：新增纯 Kotlin 规则 `PrivateUpdateReminder`（距最近一次私密记录更新满 7 天，且当前时间在 10:00–20:00 之间才提醒；窗口外恢复原语句）。`HomeViewModel` 每秒级时间流（60s 刷新）结合 `assets.updated_ms` 最大值输出 `privateUpdateReminder`，非私密首页的邦布气泡在命中时显示「请更新私密资产数据」并切换警戒表情。从未添加过私密记录时不提醒。
- **私密模式隐藏底栏**：进入私密模式后完全不渲染底部导航（首页 / 账单 / 统计 / 日历），退出后恢复；进入私密模式时会重置到首页，返回键也可退出。
- 备份格式升为 `schema=3`（私密记录带 `kind`），继续兼容读取 `schema=1`（无私密数据）与 `schema=2`（全部视为资产）的旧备份。
- 单测新增 `PrivateUpdateReminderTest` 4 项、`BackupCodecTest` 扩充到 9 项，累计 **32 项**。

#### K13 验收（Android 15 / x86_64 / versionCode 28）

- 构建：`:app:testDebugUnitTest :app:assembleRelease` 通过；单测 **32 项全过**（BackupCodec 9 / CsvExporter 5 / DateUtil 6 / Money 6 / PrivateUpdateReminder 4 / AppThemeStyle 2）。
- **数据库迁移**：先在 1.11.0（versionCode 27）私密模式添加资产 `OldAsset / 100.00`，再覆盖安装 1.12.0；启动无 Room 异常，旧记录仍在「资产清单」且显示为资产。
- **负债与净资产**：添加负债 `Loan / 30.00` 后，总额卡显示 `¥70.00`（资产 `¥100.00` − 负债 `¥30.00`），负债行显示 `−¥30.00`，两段清单各 1 项。
- **隐藏底栏**：私密模式下 uiautomator 层级中无「首页 / 账单 / 统计 / 日历」节点；点击「退出」后底部导航恢复。
- **7 天提醒**：时间窗口与 7 天间隔逻辑由 `PrivateUpdateReminderTest` 4 项覆盖（从未更新 / 满 7 天 / 不足 7 天 / 09:59、10:00、19:59、20:00 边界）；模拟器未改系统时间，未做可视化走查。
- 收尾：`scripts/device.sh uninstall` 卸载并确认无残留，模拟器已关闭；真机未验证。

#### K13 交付包（1.12.0 / versionCode 28）

- 文件：`dist/zhanglv-expense-1.12.0-universal-release.apk`（11,262,422 字节，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.11.0
- SHA-256：`c7909b2aa1c5bea440d3be065ec3c94cd4c4b278fd8fe162308a1bd36fa184b5`
- 标签：`v1.12.0`；分支：`feat/kotlin-theme`

#### K14 实现（备份加密导出 / 解密导入）

- 新增 `domain/BackupCipher`：AES-256-GCM + PBKDF2WithHmacSHA256（随机 16 字节盐、12 字节 IV、100k 次迭代），输出 JSON 信封（`format=zhanglv-expense-backup-encrypted`、`version=1`、`kdf`、`iterations`、`salt`、`iv`、`payload`）。解密时严格校验信封参数与 GCM 认证标签，损坏/篡改统一报「备份文件无效：解密失败…」。
- 备份导出（`BackupScreen`）：先由 `BackupCodec.build` 生成完整明文（账目、分类、预算、私密资产/��债），再经 `BackupCipher.encrypt` 写入 SAF 目标文件。
- 备份导入（`BackupViewModel`）：识别加密信封先解密再交给 `BackupCodec.parse`；旧版明文备份仍可直接导入（向后兼容）。
- 私密数据（资产/负债）本来就在 `exportBackup`/`importBackup` 的范围内，本轮确认其随加密备份一起导出/恢复。
- 说明：应用离线且无账号体系，密钥由内置口令派生，属于**防窥/防误读的轻量加密**，不宣称能抵抗专业攻击；如后续需要用户密码，可在此基础上替换口令来源。
- 新增 `BackupCipherTest` 6 项（往返、随机盐、密文不含明文、篡改拒绝、非信封拒绝、含私密记录的完整备份往返），单测累计 **38 项**。

#### K14 验收（Android 15 / x86_64 / versionCode 29）

- 构建：`:app:testDebugUnitTest :app:assembleRelease` 通过；单测 **38 项全过**（BackupCipher 6 / BackupCodec 9 / CsvExporter 5 / DateUtil 6 / Money 6 / PrivateUpdateReminder 4 / AppThemeStyle 2）。
- **加密导出**：私密模式先添加资产 `Bank / 500.00`，再从备份页导出；文件 1,846 字节，内容��加密信封（含 salt/iv/payload），不含任何明文账目或私密数据。
- **解密导入**：选择该文件后确认框显示「分类 15 个 · 账目 0 笔 · 预算 0 条 · 私密资产 1 项」，确认恢复后回到私密模式仍为 `Bank / ¥500.00`，证明私密数据完整往返。
- **旧备份兼容**：选择旧版明文备份，确认框正常弹出（私密资产 0 项），随后取消、未改动数据。
- 收尾：`scripts/device.sh uninstall` 卸载并确认无残留，模拟器已关闭；真机未验证。

#### K14 交付包（1.13.0 / versionCode 29）

- 文件：`dist/zhanglv-expense-1.13.0-universal-release.apk`（11,278,810 字节，含 4 个 ABI）
- 签名：v2 + v3 通过，证书 SHA-256 `533e05f4…`，可覆盖 1.12.0
- SHA-256：`1f15907e0f2460d614dd8b1346513122adb7719faca308794e9708c93a68bc26`
- 标签：`v1.13.0`；分支：`feat/kotlin-theme`

## 3. 架构与目录

```
ZhangLvExpense/
├── android-kotlin/              # Kotlin + Jetpack Compose + Room 原生实现（现役）
│   ├── app/src/main/java/com/zhanglv/expense/
│   │   ├── MainActivity.kt      # 单 Activity：Compose NavHost、主题注入、系统栏着色
│   │   ├── AppContainer.kt      # 手写 DI：LedgerDatabase / LedgerRepository / AppSettings
│   │   ├── data/                # Room 四实体 + 四 DAO、LedgerRepository、AppSettings
│   │   ├── domain/              # Money（Long 分）/ DateUtil（epochDay）/ BackupCodec / CsvExporter 等纯 Kotlin 逻辑
│   │   └── ui/                  # Compose 页面：home / edit / stats / charts / calendar / category / backup / theme / assets
│   ├── app/src/test/            # JVM 单测（金额/日期/备份/加密/CSV/主题映射/私密提醒，38 项）
│   └── app/schemas/             # Room schema 导出（v1、v2、v3）
├── scripts/device.sh            # 真机/模拟器安全操作封装（白名单；ui 动作仅限 emulator-*）
├── signing/                     # 正式签名密钥库与口令（不入库，见 Doc/RELEASE_SIGNING.md）
├── Doc/                         # 需求、进度契约、安全契约、签名与迁移说明
└── dist/                        # 交付 APK（不入库）+ README.md 版本清单
```

### 表结构

`transactions`：id、type(0支出/1收入)、amount_cents(INTEGER，单位分)、category_id（外键 → categories.id，`ON DELETE RESTRICT` 实现「被引用不可删」）、note、date_epoch_day（`LocalDate.toEpochDay`）、created_ms；索引 `date_epoch_day`、`category_id`。

`categories`：id、type(0支出/1收入)、name、builtin(0/1)、sort_order，唯一约束 `UNIQUE(type, name)`。首次建库播种内置分类；自定义分类不可与同类型重名。

`budgets`：year、month、type(0支出/1收入)、amount_cents(INTEGER，单位分)，主键 `(year, month, type)`。金额全链路 `Long`（分），UI 只消费元字符串或整数分，禁止浮点。

`assets`（v2 新增、v3 加类型，私密模式专用）：id、kind（0 资产 / 1 负债）、label（名称）、amount_cents(INTEGER，单位分)、note、created_ms、updated_ms。仅由私密模式读写，不参与账目统计；净资产 = 资产合计 − 负债合计，随完整备份导出/恢复。

## 4. 验收结果

### 4.K19 / 1.18.0

- 构建命令：`cd android-kotlin && ./gradlew.bat :app:testDebugUnitTest :app:assembleRelease`。75 项 JVM 测试通过，0 失败、0 跳过；覆盖备份 schema=4 凭证图片往返、旧备份兼容与既有语音/账务测试。
- Room 从 v3 迁移到 v4，新增 `tx_attachments` 表与 `MIGRATION_3_4`；备份 schema 升为 4，兼容 schema=1/2/3。凭证图片以 JPEG 形式复制到应用私有 `files/receipts/`，Room 只存元数据，不长期保存相册 `content://` URI。
- 交互：新建账目不显示凭证区；保存后从明细进入已有账目才显示“凭证图片”，支持添加、缩略图、删除。删除账目时清理附件记录与本地文件；恢复备份时先落盘图片再在单事务内重建数据表，失败清理已写文件。
- 正式包 `dist/zhanglv-expense-1.18.0-universal-release.apk`，versionCode 34，四 ABI，211,570,905 字节。SHA-256 为 `74079c99d15e46f8c05aecbcacb568a1ee7185e17ca4fdf984c5596ec9e4fc68`。v2/v3 签名校验通过，证书 SHA-256 `533e05f46ca8969eb648d06973ebb1cbf4354fb122c54d9f7a3aea64ea911ee2`，与 1.17.0 一致。
- 模拟器与真机未执行凭证图片手工验收；建议复验：新建账目无附件区 → 保存后从明细进入添加图片 → 删除图片 → 删除账目清理文件 → 加密备份导出/恢复后图片仍在。

### 4.K18 / 1.17.0

- 在仓库根目录运行 `./scripts/prepare-sensevoice.ps1`，再在 `android-kotlin/` 执行 `gradlew.bat --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease`。74 项 JVM 测试通过，覆盖无 Key 的本地拆分、旧版云端用量读写、复杂文本的模拟大模型接口和重试计费。
- 同证书正式包在 Android 15 x86_64 模拟器覆盖 1.16.0，检查无 Key 的录音授权、录音界面、语音设置及用量记录入口。临时验收包使用同一套解码与识别代码，输入普通话 M4A 样例，转写为「午饭35元，打车20元。」，本地解析为 3500 分与 2000 分。核对转写用量、无云端调用及临时文件清理。该次模拟器冷启动转写约 15.6 秒。
- 正式包 `dist/zhanglv-expense-1.17.0-universal-release.apk`，versionCode 33，四 ABI，211,550,649 字节。SHA-256 为 `86f3cda580538fbf1f6470798036083ff26fe66801f35107b5cc1f7526687ddf`。v2/v3 签名校验通过，证书与 1.16.0 一致，包内模型与词表的 SHA-256 已核对。
- 真机验收先断网说「午饭35元，打车20元」，核对「本地转写」「本地解析」「¥0.00」以及两笔待确认草稿。再联网说「上周五午饭35元」，核对大模型解析、分项 token 和费用。真机麦克风、端侧耗时及真实云端计费待验收。

### 4.K17 / 1.16.0

- 在 `android-kotlin/` 执行 `gradlew.bat --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease` 成功。74 项 JVM 测试通过，覆盖解析路径、分项计费、缺失用量、重试记录和本地记录序列化。云端路径使用本地模拟接口。
- Android 15 x86_64 模拟器验证正式包从 1.15.0 覆盖升级、启动、打开语音设置及用量记录页。识别完成页和真实云端扣费待真机验收。
- 正式 APK 为 `dist/zhanglv-expense-1.16.0-universal-release.apk`，包名 `com.zhanglv.expense`，versionCode 32，ABI 为 arm64-v8a、armeabi-v7a、x86、x86_64，SHA-256 为 `fcaf72f32f2716bb09e64078852d7b65836a4df6d0541fb500472e9482cd40ae`。v2/v3 签名验证通过，证书与 1.15.0 一致。
- 真机验收时先说「午饭 35 元，打车 20 元」，核对本地解析及转写费用；再说「上周五午饭 35 元」，核对大模型解析、输入输出 token 和两项预估费用。取消草稿后，确认「语音设置 → 用量记录」仍能查看本次用量。

### 4.K16 / 1.15.0

- 在 `android-kotlin/` 执行 `gradlew.bat --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease` 成功。Gradle 复用的 JVM 报告为 68 项通过，0 失败、0 跳过。
- Android 15 x86_64 模拟器用同代码的调试包验证文字速记拆成三笔、移除一笔后保存两笔、重启后保留已保存账目，以及取消整批草稿无新增。
- 正式包为 `dist/zhanglv-expense-1.15.0-universal-release.apk`，包名 `com.zhanglv.expense`，versionCode 31，ABI 为 arm64-v8a、armeabi-v7a、x86、x86_64。SHA-256 为 `3a41f3aacd81d0c8d0dc6f44018d1fd695a7d2d23d2a191ef1039022b22c205b`。
- `apksigner` 验证 v2/v3 通过，证书与 1.14.0 一致，具备覆盖安装条件。正式包的设备覆盖安装、真机录音、云端转写及复杂口语拆分待验收。验收样例见 [语音记账设计](VOICE_EXPENSE_DESIGN.md#11-同段语音录入多笔账目)。

### 4.K15 / 1.14.0

#### 桌面单测（JVM）
- 构建命令：`cd android-kotlin && ./gradlew.bat :app:testDebugUnitTest :app:assembleRelease`
- 65 项单测通过，0 失败、0 跳过；覆盖 `VoiceFastParser`、`VoiceJsonDecoder`、`LlmRetryPolicy` 以及既有金额/日期/备份/主题测试。
- 关键回归：中文大数进位、非金额中文词误提取、复杂算术/复杂日期安全回退 LLM、`hints.date` 不污染、发红包收支方向、紧凑 schema 解码、HTTP 瞬时故障受控重试。

#### Release 构建与签名
- `:app:assembleRelease` 通过；正式签名配置来自 `signing/keystore.properties` + `zhanglv-release.jks`。
- `apksigner verify --verbose --print-certs`：`Verifies`，v2/v3 = true，v1 = false；证书 SHA-256 `533e05f46ca8969eb648d06973ebb1cbf4354fb122c54d9f7a3aea64ea911ee2`，与既有正式包一致。
- `aapt dump badging`：`com.zhanglv.expense`，versionCode `30`，versionName `1.14.0`，ABI `arm64-v8a / armeabi-v7a / x86 / x86_64`。
- 交付包：`dist/zhanglv-expense-1.14.0-universal-release.apk`，SHA-256 `b160faa477985d608fb2e9380f88f7ea24a56c94ee14bcf0a73139273d7b7d0e`，可覆盖 1.13.0。

#### 验收状态与已知限制
- 模拟器走查与真机验证：未执行；云端 STT/LLM Key 需用户在「语音设置」中自行配置。
- 云端繁忙（HTTP 503）、限流、费用与模型效果取决于用户所选平台；客户端仅对 429/5xx/网络超时做一次受控重试。
- 建议手工验收：配置 SiliconFlow Key → “测试连接”显示 `STT + LLM` → 说“今天午饭35块”应本地直出草稿 → 说“上周五三杯每杯16块半打八折”应交给 LLM 正确折算 → 遇到 503 后可用“重试解析 / 按原文填入 / 改用打字”恢复。

### 4.0 M5.6 / 1.0.6（历史，Qt 版已冻结）

> 用户反馈：明细按天显示、统计图增加当月每天消费、输入时闪烁。

#### 本轮改动
- `TransactionModel` 新增 `dayText` / `dayLabel` 角色；明细 ListView 按天分组，显示日期与当天收入/支出汇总，明细行不再重复显示日期。
- `AppController` 新增 `monthDailyExpenseSeries()`，以整数分返回当月每日支出；统计页与独立图表页新增「当月每天消费」柱状图，可点选查看当日金额。
- 搜索框输入改 260ms 防抖，去掉输入框焦点边框动画和背景切换，记账页背景改不透明，减少软键盘弹出时的一闪。
- `scripts/device.sh` 增加受限 push 子命令，仅允许推送到 `/sdcard/Download` 用于验收素材。

#### 验收
- 桌面：QML AOT 编译通过，离屏运行无 QML 错误；ctest 5 套件全过。
- 离屏预览：按天分组头与每日消费柱状图渲染正常。
- 模拟器（x86_64 / 1.0.6 验收包）：安装启动正常，首页无异常；跨天恢复的自造备份 JSON 格式不合法被应用正确拒绝，未污染账本。
- arm64 交付包 `dist/zhanglv-expense-1.0.6-arm64-v8a-release.apk`（正式签名，v2/v3 通过，证书指纹 `533e05f4…`，同证书可覆盖 1.0.0–1.0.5）。
- 真机：未验证；模拟器完整手势验收本轮未跑完。

### 4.0.1 M5.5 / 1.0.5（历史）

> 用户真机反馈：①记一笔保存失败；②保存按钮太矮。模拟器复现确认：软键盘弹出后窗口未随键盘缩放，「保存」按钮被键盘完全遮住，用户点到的是键盘——这就是"保存失败"的根因（保存逻辑本身正常，键盘收起时保存成功）。

#### 根因与改动
- `android/AndroidManifest.xml` 的 QtActivity 增加 `android:windowSoftInputMode="adjustResize"`：键盘弹出时窗口缩放，页面内容随之上移。
- 记一笔/编辑页重构：表单字段区（含日期滚轮展开区）改为 Flickable 可滚动；红色错误提示与「删除/保存」操作栏移出滚动区、固定在页面底部——键盘弹出时保存按钮始终可见可点。
- `PrimaryButton` 统一加高：implicitHeight 40→52、字号 16（保存、选择文件并恢复、确认删除等按钮同步变高）。
- 版本升至 1.0.5（versionCode 13）。

#### 验收
- 桌面：QML 编译通过；ctest 5 套件全过。
- 模拟器（Android 15 / x86_64 / 1.0.5 正式签名验收包，versionCode 13，证书 SHA-256 `533e05f4…`）：
  - 键盘弹出时：窗口缩到键盘上方（dumpsys insets 确认 IME 顶边 y=1633），52dp 保存按钮完整可见；键盘不收起直接点「保存」→ 账目入库（-1.23）并回到主界面。
  - 键盘收起时：保存同样正常（-45.67 验证）。
  - 日期滚轮展开区在滚动表单内正常显示。
- arm64 交付包 `dist/zhanglv-expense-1.0.5-arm64-v8a-release.apk`（正式签名，v2/v3 通过，证书指纹 `533e05f4…`，同证书可覆盖 1.0.0–1.0.4）。
- 验收后已通过 `scripts/device.sh uninstall` 卸载本应用，无残留。
- 真机：未验证（用户可安装交付包复验）。

### 4.0.2 M5.4 / 1.0.4（历史）

> 用户真机反馈两点：①明细列表金额没有对齐、顶部「2026年12月」挤压两侧箭头；②导入备份提示「备份中没有账目」。经排查：①为布局缺陷（见下）；②为用户选中了旧版空账本导出的备份（722B = 15 个分类 + 0 笔账目），应用按设计拦截、未破坏数据；本轮完善提示文案并实测了「导出→恢复」完整往返。

#### 根因与改动
- **金额参差根因**：明细 delegate 采用 `RowLayout` + 嵌套 `ColumnLayout`（`Layout.fillWidth`）+ 金额 `Label`（`Layout.preferredWidth: 104`）。Qt 6.8 在该组合下不会把剩余宽度分配给嵌套布局列（实测其最大宽度被限制为 implicitWidth，桌面与 Android 均可复现），金额列随备注长短漂移：备注短的 `-6.00` 偏左、备注长者贴右，右边缘实测参差 47–57px。修复：明细行与日历当天明细改为**纯 anchors 布局**（金额 Label 固定 104/96 宽、`anchors.right` 贴行右缘，中间 Column 以 left/right anchors 填充），不再依赖嵌套 Layout 的 fillWidth。
- **顶部标题**：单行 18sp「2026年12月」超出页头分配宽度、溢出压住两侧方形箭头。改为两行 13sp 加粗（年份在上、月份在下），主界面与日历页同步；日历页左侧翻月按钮由文本「‹」统一为方形箭头组件。
- **空备份提示**：文案改为「该备份没有账目（导出时账本为空），未替换当前账本」，拦截逻辑不变。
- 版本升至 1.0.4（versionCode 12）。

#### 验收
- 桌面：QML 编译通过；ctest 5 套件全过；桌面窗口实测两行标题与金额右对齐正常。
- 模拟器（Android 15 / x86_64 / 1.0.4 正式签名验收包，versionCode 12，证书 SHA-256 `533e05f4…`）：
  - 明细列表（混合 -6.00 / -19.30 / -13.52 / -1234.56 / +0.01，备注长度不一）：五个金额右边缘完全一致（实测同为 ~1019px 列；修复前为 772/814/861 参差）。
  - 日历页：两行年月标题、方形翻月箭头；当天明细五行金额右对齐。
  - 分类统计页：分类行金额与占比列对齐正常（该页用平铺 Label 的 fillWidth，不受影响）。
  - 备份往返：导出「已备份 5 笔账目、4 个分类、0 项预算」→ 恢复同一文件「已恢复 5 笔账目，已定位到最近账目月份」，数据完整；验证「导入失败」实为选中旧空备份，且新提示文案生效。
  - 环境已知项：SwiftShader 斜切瑕疵依旧；同证书覆盖安装（-r）保留数据。
- arm64 交付包 `dist/zhanglv-expense-1.0.4-arm64-v8a-release.apk`（正式签名，v2/v3 通过，证书指纹 `533e05f4…`，同证书可覆盖 1.0.0–1.0.3）。
- 验收后已通过 `scripts/device.sh uninstall` 卸载本应用，无残留。
- 真机：未验证（用户可安装交付包复验）。

### 4.0.3 M5.3 / 1.0.3（历史）

> 用户反馈驱动：继续打磨顶部导航（返回/箭头按钮视觉与交互一致性），并修复恢复备份流程中的三处误判。本轮不改账务逻辑与数据库结构，桌面单测沿用既有覆盖。

#### 本轮改动
- `Main.qml` 顶部栏重构为可复用组件并应用到全部页面页头：`SquareArrowButton`（36×36 圆角描边方形按钮，Canvas 折线箭头，左右方向复用）、`SquareBack`（箭头 + 「返回」）、`AppHeaderRow`、`HeaderLabel`；筛选下拉框指示器同步改为 Canvas 三角形。方向箭头不再依赖字体字形，避免不同渲染环境下的字形差异。
- `AppController::importFullBackup` 三处修复：①系统选择器取消时返回非空消息（原返回空串会被 QML 误判为恢复成功并连退两层页面）；②账目为空的备份拒绝导入并提示「备份中没有账目，未替换当前账本」，不再清空当前账本；③恢复成功后清空类型筛选与搜索关键字，并自动跳转到备份中最近一笔账目所在月份（原停留在当前月，易出现"已导入但看不到数据"）。
- `exportMonthCsv` 默认文件名改为 `掌律记账-yyyyMMdd-HH.csv`（原按年月命名，同月多次导出会互相覆盖）。
- 版本升至 1.0.3（versionCode 11）。

#### 验收
- 桌面：QML 编译通过，ctest 5 套件全过（tst_money / tst_database / tst_datetime / tst_csv / tst_backup）。注意：本机 ctest 需把 `E:\Software\Qt\6.8.3\mingw_64\bin` 与 `mingw1310_64\bin` 加入 PATH，否则全部套件以 0xc0000139（DLL 入口点缺失）失败——属环境问题，非代码问题。
- 模拟器（Android 15 / x86_64 / 1.0.3 正式签名验收包，versionCode 11，证书 SHA-256 `533e05f4…`）：
  - 取消恢复：确认页拉起系统文件选择器后按返回，提示「已取消恢复」并停留在确认页（修复前会误退两页）。
  - 空备份守卫：导入账目为空的 JSON，提示「备份中没有账目，未替换当前账本」，当前账本保持不变。
  - 成功恢复：导入含 2026-08 两笔账目（餐饮 -56.00 / 工资 +1000.00）的备份，提示「已恢复 2 笔账目，已定位到最近账目月份」，自动回主界面并跳转 2026年8月，收入 1000.00 / 支出 56.00，筛选重置为「全部」。
  - 持久化：force-stop 重启后回翻至 8 月，账目完整；方形月份箭头（新样式）来回翻月正常。
  - 记一笔页新头部（方形返回）与表单正常，恢复后的「餐饮」分类可选。
  - 环境已知项：SwiftShader 软渲染斜切瑕疵依旧（真机 GPU 不受影响）；系统文件选择器对刚打开过的文件会重排序到前面（自动化定位需先截图确认布局）。
- arm64 交付包 `dist/zhanglv-expense-1.0.3-arm64-v8a-release.apk`（正式签名，v2/v3 通过，证书指纹 `533e05f4…`，同证书可覆盖 1.0.0–1.0.2）。
- aapt：包名 `com.zhanglv.expense` / versionCode 11 / versionName 1.0.3 / minSdk 26 / targetSdk 34 / arm64-v8a。
- 验收后已通过 `scripts/device.sh uninstall` 卸载本应用，无残留。
- 真机：未验证。

### 4.0.4 M5.2 / 1.0.2（历史）

> 用户反馈：统计只有分类横条、明细金额不对齐、整体控件不够漂亮；要求增加月份总额折线图与消费分类饼图、把图表直接放进分类统计页，并改进 UI 控件质感。

#### 本轮改动
- `AppController` 新增 `monthTotalsSeries(6)`，分类统计返回 `amountCents`（整数分），QML 仅用整数分做图形坐标，金额文本仍由 C++ 格式化为元。
- 分类统计页内嵌「近 6 个月总额折线图」+「当月分类占比环形饼图」；页面改 Flickable 可滚动，跟随支出/收入切换；独立图表页保留。
- 明细与分类列表金额统一固定宽度右对齐。
- 全面控件风格化：统一主题色/渐变背景、圆角卡片、单选钮、输入框、下拉框（弹层）、按钮、滚轮、列表项、顶部栏按钮按压反馈；金额语义色不变。

#### 验收
- 桌面：QML AOT 编译通过，离屏启动无 QML 错误；ctest 5 套件全过。
- 模拟器（Android 15 / x86_64 / 1.0.2 正式签名验收包）：录入两笔支出 `-56.00` / `-128.50`，明细右边界对齐通过；分类统计页折线图与饼图渲染通过，滚动后图例与分类横条可见；切换「收入统计」后标题、折线图、饼图空态联动正确；日历页选中态与当天明细通过。验收后已通过 `scripts/device.sh uninstall` 卸载本应用，无残留。
- arm64 交付包 `dist/zhanglv-expense-1.0.2-arm64-v8a-release.apk`（正式签名，v2/v3 通过，证书指纹 `533e05f4…`，同证书可覆盖 1.0.0/1.0.1）。
- aapt：包名 `com.zhanglv.expense` / versionCode 10 / versionName 1.0.2 / minSdk 26 / targetSdk 34 / arm64-v8a。
- 真机：未验证。

### 4.0.5 M5.1 / 1.0.1（历史）

> 用户查看模拟器后的三条反馈：模拟器渲染问题、日期默认显示当前而非一直展开滚轮、顶部年月只能变小不能变大。

#### 根因与修复
- **月份导航缺陷**：`canGoNextMonth()` 原为 `Q_INVOKABLE` 方法，QML 的 `enabled: app.canGoNextMonth()` 绑定无法追踪方法内部读取的 C++ 成员，只在组件创建时求值一次——初始在 11 月求值为 false，切到 10 月后仍是 false，导致「›」永远禁用。改为 `Q_PROPERTY(bool canGoNextMonth READ canGoNextMonth NOTIFY monthChanged)`，QML 用属性形式 `app.canGoNextMonth`，月份变化自动刷新。
- **日期交互**：编辑页日期区默认只显示所选日期文本按钮（如 `2026-11-29`），点击后展开年/月/日滚轮，再点收起；显示文本内联绑定三个选择值，滚动时实时更新。
- **模拟器渲染**：梯形斜切为 SwiftShader 软件栅格化对 Qt Quick Controls 背景矩形的渲染缺陷，真机 arm64 GPU 不受影响，属模拟器环境问题，不在 App 代码层修复。

#### 验收
- 桌面：ctest 5 套件全过；QML 编译无错误。
- 模拟器（Android 15, x86_64, 1.0.1 正式签名包）：日期区默认显示 `2026-11-29`、点击展开三列滚轮（2026/11/29）通过；月份 11月→10月→11月 来回切换通过。
- arm64 交付包 `dist/zhanglv-expense-1.0.1-arm64-v8a-release.apk`，apksigner v2/v3 通过，同证书可覆盖 1.0.0；真机未验证。

### 4.0.6 M5 / 1.0.0（历史）

> 正式签名与发布打磨：从 Debug 公共证书切换到项目自持正式证书，并补齐跨签名数据迁移能力。

#### 核心改动
- 新增正式 keystore（`signing/zhanglv-release.jks`，PKCS12/RSA-2048/10000 天），证书 SHA-256 `533e05f4…`；密钥库与口令不入库，保管规则见 `Doc/RELEASE_SIGNING.md`。
- 正式包为 Release 构建产物 + `apksigner` 签名（v2/v3 方案）；`android:debuggable` 缺省为 false，权限仅动态接收器权限，应用名/图标正确。
- 新增 `Backup` 核心模块：账目+分类+预算的 JSON 完整备份/恢复，金额以“分”的整数字符串存储，严格校验格式/字段/版本，整体事务恢复，失败回滚。
- `Database` 新增 `exportAll` / `importAll`；`AppController` 新增 `exportFullBackup` / `importFullBackup`（SAF）；QML 主界面新增「备份」入口与恢复二次确认页。
- 版本升至 1.0.0（versionCode 8）；与旧版证书不同，必须卸载旧版并先导出备份。

#### 桌面单测
- CTest 5 套件全过；新增 `tst_backup` 8 项：往返、亿元金额精度、坏 JSON、格式/版本不符、非法字段、数据库往返、重复分类导致整体回滚。

#### Android 构建与验收
- arm64-v8a Release 签名包：`dist/zhanglv-expense-1.0.0-arm64-v8a-release.apk`，apksigner 验证 v2/v3 通过，证书指纹与正式 keystore 一致。
- 模拟器验收（Android 15, x86_64, -gpu swiftshader）：正式包冷启动正常、主界面「备份」入口可见、完整备份页布局与红色风险提示正确；「导出完整备份」拉起系统 SAF 保存选择器且默认文件名正确（张律记账-完整备份-20261128）。恢复确认页与导出文件落盘未实测（SwiftShader 渲染偏移导致点击定位困难、应用偶发退出）；恢复解析/事务回滚由 tst_backup 覆盖，核心记账链路在 0.7.0 模拟器已完整验收，本次代码变更未涉及账目流程。真机未验证。

### 4.0.7 M4.2 / 0.7.0（历史）

> 用户反馈：记一笔的日期只要年月日，且要能选择而不是手工输入。

#### 核心改动
- `DateTimeUtil` 新增严格 `yyyy-MM-dd` 解析/格式化（旧 `yyyy-MM-dd HH:mm` 接口仅保留兼容历史数据）；新增账目取所选日期本地 00:00，历史含时分数据仍按本地日期归属，读时只显示年月日。
- `AppController` 的新增/编辑/回显/日历明细 dateText 统一为 `yyyy-MM-dd`；明细列表 `timeText` 改为 `MM-dd`；CSV 表头改为「日期」且只输出年月日。
- 记一笔/编辑页移除日期输入框，改为年/月/日三个 Tumbler 滚轮选择器：默认今天，编辑时按记录回填；年份 2000..今年，当月最大到今天，关闭循环滚动，避免 2026 下方回到 2000。

#### 桌面单测
- CTest 4 套件全过；`tst_datetime` 新增 date-only 解析（含零填充严格校验、非法日期）、格式化与往返共 16 项；`tst_csv` 更新表头与"无时分"断言。

#### Android 构建
- arm64-v8a Debug 包：`dist/zhanglv-expense-0.7.0-arm64-v8a-debug.apk`（SHA-256 见 dist/README.md）
- aapt 校验：versionCode 7 / versionName 0.7.0 / 应用名「张律记账」/ 自适应图标；apksigner 签名有效（Android Debug，证书与可真机侧载包一致）

#### 模拟器验收（Android 15, x86_64, -gpu swiftshader）
- 记一笔页日期区显示年/月/日三个滚轮，默认 2026/11/28（今天），关闭循环后当前年/月/日下方为空白而非回到 2000/1/1
- 滚动日滚轮选到 27，输入支出 12.34 保存：明细显示「餐饮 -12.34 / 11-27」（无时分），当月支出汇总 12.34
- 编辑该账目回填 2026/11/27（非今天），金额 12.34 正确；force-stop 重启后记录仍在
- 日历页 27 号显示 -12.34；点击 27 号后汇总条「收 0.00 支 12.34」、当天明细日期「2026-11-27」（无时分）
- 已知模拟器 SwiftShader 偶发 `hwuiTask` SIGABRT（页面切换时），属图形栈问题；本次在重启后完成全部链路验收，无 QML 错误

### 4.1 M4.1 / 0.6.0（历史）

> 用户手机实测反馈驱动：时间不超过当前月、点击看某天收支、编辑页日期栏上方加间距。

#### 桌面单测
- CTest：4 套件全过，`tst_database` 新增「每日汇总与按日查询」用例（当天多笔汇总、时间倒序、空日/无效日拒绝），合计 75 项

#### Android 构建
- arm64-v8a：Debug 配置签名包 `dist/zhanglv-expense-0.6.0-arm64-v8a-debug.apk`（SHA-256 见 dist/README.md）
- aapt 校验：versionCode 6 / versionName 0.6.0 / 应用名「张律记账」/ 图标 / arm64-v8a；apksigner 签名有效

#### 模拟器验收（Android 15, x86_64）
- 主界面新增「日历」入口；日历页显示当月网格（日~六列头、日期数字、有账目日期显示红色支出/绿色收入小计）
- 默认选中今天并高亮；点击其它日期后选中框与下方汇总条同步更新
- 记一笔「支出 餐饮 12.34」后，26 号格子显示 `-12.34`，汇总条「收 0.00 支 12.34」，当天列表显示「餐饮 -12.34 / 2026-11-26 08:42」
- 「›」下月按钮在当月为灰色禁用（`canGoNextMonth()`），无法翻到未来月份
- 编辑页「日期时间」栏上方已加间距；无 QML 错误/FATAL

### 4.2 M4 / 0.5.0

#### 桌面单测（mingw_64，Qt Test）
- `tst_money`：31 / `tst_database`：19（新增预算 CRUD、近 N 月趋势归属）/ `tst_datetime`：17 / `tst_csv`：7 项全部通过
- CTest：`100% tests passed, 0 tests failed out of 4`（合计 74 项）

#### Android 构建
- arm64-v8a：Debug 配置（自动 Android Debug 签名）侧载包 `dist/zhanglv-expense-0.5.0-arm64-v8a-debug.apk`（约 25 MiB，SHA-256 见 dist/README.md）；apksigner 校验通过，证书指纹与可在真机安装的同类包一致
- **签名修复**：此前 M0~M4 交付包误用 Release 构建产出（unsigned），真机安装被拒（`apksigner verify` 报 `DOES NOT VERIFY`）；0.5.0 交付包改用 Debug 构建，已修复真机侧载
- **应用身份**：`android:label` 由硬编码「掌律记账」改为 `@string/app_name` = 「张律记账」；新增自适应启动图标（蓝绿底 + 白色 ¥ 硬币）；按离线定位移除模板注入的 INTERNET/存储权限（借鉴 ZhangLvKGe 的 `tools:node="remove"` 写法，仅借鉴思路，未改动其项目文件）。用户实测新包装机成功。
- x86_64：Debug，模拟器验收包
- aapt 校验：包名 `com.zhanglv.expense` / versionCode 5 / versionName 0.5.0 / 对应 ABI

#### 模拟器验收（Android 15, x86_64, -gpu swiftshader）
- 分类统计页新增「结余」「日均支出」指标、月度预算卡片（进度条/提示/设置输入），布局无重叠（首轮发现 hint 与输入框重叠，已调整卡片高度与行序修复并复测通过）
- 预算金额运算全部在 C++ 以 int64 分完成（`budgetInfo` 返回预算文本/提示/超支标志/整数百分比），QML 不做浮点金额运算，遵守红线
- 缺陷修复：近 N 月趋势测试因共享 fixture 遗留数据导致汇总断言失败，改用独立账本实例后通过
- 模拟器 SwiftShader 在交互过程中偶发 hwuiTask SIGABRT 与 adb 连接抖动，属图形栈/连接层问题；预算设置完整 UI 交互未能在此环境稳定跑完，其数据层由 tst_database 2 项新测试覆盖
- 无 QML 错误/FATAL（应用启动与统计页加载阶段）

### 4.3 M3 / 0.4.0

#### 桌面单测（mingw_64，Qt Test）
- `tst_money`：31 / `tst_database`：17 / `tst_datetime`：17 / `tst_csv`：7 项全部通过
- CTest：`100% tests passed, 0 tests failed out of 4`（合计 72 项）
- CSV 单测覆盖：UTF-8 BOM、表头、RFC4180 逗号/引号/换行转义、`=+-@` 公式注入防护、金额列不做防护、亿元级金额精度、空列表

#### Android 构建
- arm64-v8a：Release + debug 签名侧载包 `dist/zhanglv-expense-0.4.0-arm64-v8a-debug.apk`（约 22 MiB，SHA-256 见 dist/README.md）；体积较 0.3.0 +2.7 MiB，来自引入 QtWidgets（QFileDialog 的 Android 原生 SAF 支持）
- x86_64：Debug，模拟器验收包
- aapt 校验：包名 `com.zhanglv.expense` / versionCode 4 / versionName 0.4.0 / 对应 ABI
- 权限：不申请任何存储权限；`ACTION_CREATE_DOCUMENT` 由用户授予临时写权限

#### 模拟器验收（Android 15, x86_64, -gpu swiftshader）
- 主界面新增「导出」按钮；点击后 logcat 出现 `com.android.documentsui.picker.PickActivity`，确认 SAF 原生文件选择器启动
- 系统选择器默认文件名「掌律记账-2026-11.csv」，中文正常，位置为 Downloads，蓝色 SAVE 按钮正常
- 点击 SAVE 后文件真实落盘：`/sdcard/Download/掌律记账-2026-11.csv`（50 字节）
- 拉取文件校验：`BOM=EF-BB-BF`（UTF-8 BOM 正确），内容为 `日期时间,类型,分类,金额(元),备注`（中文表头无乱码）
- 卸载/重装走 `scripts/device.sh` 闭环通过，卸载后确认清除
- 无 QML 错误/FATAL（模拟器 SwiftShader 偶发 hwui SIGABRT 为已知图形栈问题，重启模拟器后稳定）

### 4.4 M2 / 0.3.0

#### 桌面单测（mingw_64，Qt Test）
- `tst_money`：31 项通过（边界金额、两位小数、负值、非法格式、溢出、往返转换）
- `tst_database`：17 项通过（在 M1 基础上新增类型/分类/关键字组合筛选、LIKE 通配符转义、月度分类汇总与跨月归属）
- `tst_datetime`：17 项通过（合法/非法格式、空串、往返转换、跨月跨年、闰年 2/29）
- CTest：`100% tests passed, 0 tests failed out of 3`（合计 65 项）

#### Android 构建
- arm64-v8a：Release + debug 签名侧载包 `dist/zhanglv-expense-0.3.0-arm64-v8a-debug.apk`（约 19.3 MiB，SHA-256 见 dist/README.md）
- x86_64：Debug，模拟器验收包（`build-android-x86_64`）
- aapt 校验：包名 `com.zhanglv.expense` / versionCode 3 / versionName 0.3.0 / minSdk 26 / targetSdk 34 / 竖屏 / arm64-v8a；apksigner 校验签名有效（Android Debug 证书）

#### 模拟器验收（Android 15, x86_64, -gpu swiftshader）
- 类型筛选：选「支出」仅显示 2 条支出、选「收入」仅显示 1 条收入；顶部月度汇总不受筛选影响
- 关键字搜索：`lunch` 命中备注仅剩餐饮 1 条；无结果时显示「没有符合条件的账目」
- 分类统计页：支出合计 30.00 / 共 2 笔，餐饮 20.00（67%）、交通 10.00（33%）；收入合计 5000.00 / 共 1 笔，工资 100%
- 交互回归：记一笔（支出/收入切换、分类选择、备注）、编辑页回填、删除确认页闭环均正常
- 缺陷修复：空态文案被列表内容层遮挡（0.2.0 遗留，`app.model.count` 在 QAbstractListModel 上不存在）；为 TransactionModel 补 `count` 属性，并将空态标签改为列表容器内的独立叠加层，验证通过
- logcat 无 QML 错误/FATAL

### 4.5 M1 / 0.2.0（历史）

#### 桌面单测（mingw_64，Qt Test）
- `tst_money`：31 项通过（边界金额、两位小数、负值、非法格式、溢出、往返转换）
- `tst_database`：14 项通过（建表幂等、增删改查、跨月边界、月度汇总、空账本、事务回滚、亿元级金额、分类播种/自定义增删/删除守卫）
- `tst_datetime`：17 项通过（合法/非法格式、空串、往返转换、跨月跨年、闰年 2/29）
- CTest：`100% tests passed, 0 tests failed out of 3`（合计 62 项）

#### Android 构建
- arm64-v8a：Release，交付包 `dist/zhanglv-expense-0.2.0-arm64-v8a-debug.apk`（20 MB，SHA-256 见 dist/README.md）
- x86_64：Debug，模拟器验收包（`build-android-x86_64`）
- aapt 校验：包名 `com.zhanglv.expense` / versionCode 2 / versionName 0.2.0 / minSdk 26 / targetSdk 34 / 竖屏 / 对应 ABI

#### 模拟器验收（Android 15, x86_64, -gpu swiftshader）
- 安装：`scripts/device.sh install`（设备唯一性 + 包名 + ABI 校验通过）；冷启动无崩溃，logcat 无 QML 错误/FATAL
- 分类管理：支出内置 9 类、收入内置 6 类正常显示；新增自定义分类 TestCat 成功；内置分类“删除”按钮禁用；重名新增被拒并提示“分类已存在”；删除自定义分类成功
- 日期时间：记一笔手工录入 `2026-11-20 09:15`，保存后明细时间显示正确、支出汇总 12.34
- 编辑迁月：金额改为 20.00、日期改为 `2026-10-20 09:15` 后，11 月汇总归零、10 月出现 -20.00（跨月归属正确）
- 删除：编辑页“删除”→ 确认页“确认删除”后回到明细页，10 月汇总归零
- 持久化：新增账目 5.00 与自定义分类 PersistCat 后 force-stop 重启，账目与分类均保留（SQLite 真实落盘）
- 自动化工具：`scripts/device.sh` 新增 `start/stop/shot/ui`；`ui`（tap/swipe/text/key）硬校验设备序列号为 `emulator-*`，真机一律拒绝

### 4.6 M0 / 0.1.0（历史）

#### 桌面单测（mingw_64，Qt Test）
- `tst_money`：31 项通过（边界金额、两位小数、负值、非法格式、溢出、往返转换）
- `tst_database`：11 项通过（建表幂等、增删改查、跨月边界、月度汇总、空账本、事务回滚拒绝非法数据、亿元级金额精度）
- CTest：`100% tests passed, 0 tests failed out of 2`

#### Android 构建
- arm64-v8a：Release，交付包 `dist/zhanglv-expense-0.1.0-arm64-v8a-debug.apk`（20 MB，SHA-256 见 dist/README.md）
- x86_64：Debug，模拟器验收包
- aapt 校验：包名 `com.zhanglv.expense` / versionCode 1 / versionName 0.1.0 / minSdk 26 / targetSdk 34 / 应用名「掌律记账」/ 竖屏 / 对应 ABI

#### 模拟器验收（Android 15, x86_64, -gpu swiftshader）
- 冷启动无崩溃，Qt/QML 加载正常，无运行时错误
- UI：月度导航、收支汇总卡、明细列表、记一笔按钮正常渲染
- 闭环：记一笔「支出 餐饮 12.34」→ 保存返回 → 支出汇总更新为 12.34、明细出现 -12.34
- 持久化：force-stop 后重启，账目仍在（SQLite 真实落盘）
- 非法金额（格式错误）被拒绝并提示，不落库

### 4.7 已知限制
- 模拟器 SwiftShader 软件渲染下，部分 Qt Quick Controls 控件（ToolBar/Button/ComboBox 背景）出现梯形斜切视觉瑕疵；属模拟器图形栈渲染问题，arm64 真机交付包不受影响。
- 应用使用 Basic 样式以保证低配设备渲染稳定。
- **构建配置红线（签名分界）**：0.7.0 及以前为 Debug 公共证书；1.0.0 起为 Release 构建 + `apksigner` 正式签名。不可混用：Debug 包与正式包证书不同，无法覆盖升级。
- 正式密钥库需用户长期离线保管，详见 `Doc/RELEASE_SIGNING.md`；丢失后无法为已安装用户发布升级。
- 旧版迁移必须走「备份 → 导出完整备份 / 从备份恢复」，CSV 导出不含分类与预算。
- 1.0.3 已知小项：CSV 导出文件名与 QML 窗口标题仍使用旧前缀「掌律记账」（应用显示名为「张律记账」），不影响功能，计划下一版统一。

## 5. 变更日志

- **K19 / 1.18.0（2026-12-11）**：新增账目凭证图片。新建账目不显示附件区，保存后从明细进入已有账目添加；Room v4 新增 `tx_attachments`，备份 schema=4 可随加密备份导出图片并兼容旧版。图片经 SAF 选择后压缩存入应用私有目录，删除账目时级联清理。75 项 JVM 单测通过；正式签名包 `dist/zhanglv-expense-1.18.0-universal-release.apk`（versionCode 34，v2/v3，可覆盖 1.17.0）；模拟器与真机未验证。
- **K18 / 1.17.0（2026-12-11）**：内置普通话端侧转写和标点，复杂账目仍可交给云端大模型。74 项 JVM 测试通过，模拟器通过覆盖安装与普通话 M4A 多笔解析。
- **K17 / 1.16.0（2026-12-10）**：显示实际解析渠道，识别结束后分项展示并记录语音转写与大模型用量、预估费用。74 项 JVM 单测通过，正式包通过模拟器覆盖安装和用量入口走查。
- **K16 / 1.15.0（2026-12-10）**：一次语音或文字输入可生成多笔账单，确认页支持逐笔修改和移除，整批通过 Room 事务保存。正式签名包 versionCode 31，68 项 JVM 测试通过，同代码调试包通过模拟器文字速记保存和取消验收。
- **K15 / 1.14.0（2026-12-09）**：新增语音记账（原生录音 + OpenAI 兼容云端 STT/LLM，用户自配 Key，密钥仅存本机且不入备份）；本地保守快速解析覆盖高频口语以省 token，复杂/歧义表达回退紧凑 Prompt；修复中文大数、非金额词、复杂算术、日期污染、发红包方向等静默错账问题；LLM 瞬时故障受控重试并保留原文恢复；文字速记兜底与语音设置页补齐。65 项单测全过；正式签名包 `dist/zhanglv-expense-1.14.0-universal-release.apk`（versionCode 30，v2/v3，可覆盖 1.13.0）；模拟器与真机未验证。
- **K14 / 1.13.0（2026-12-06）**：备份导出统一加密（AES-256-GCM + PBKDF2WithHmacSHA256，JSON 信封），导入自动解密并兼容旧版明文备份；私密资产/负债随完整备份导出与恢复。单测 38 项全过；模拟器完成加密导出、含私密数据的解密恢复与旧备份兼容走查；正式签名包 `dist/zhanglv-expense-1.13.0-universal-release.apk`（versionCode 29，v2/v3，可覆盖 1.12.0）；真机未验证。
- **K13 / 1.12.0（2026-12-06）**：私密模式新增负债清单与净资产（资产 − 负债），`assets.kind` 加列并迁移到 Room v3；非私密首页邦布每满 7 天且在 10:00–20:00 提示「请更新私密资产数据」，窗口外恢复原语句；私密模式下隐藏底部导航；备份格式升为 schema=3 并兼容 schema=1/2。单测 32 项全过；模拟器验证 1.11.0→1.12.0 迁移、负债/净资产与底栏隐藏；正式签名包 `dist/zhanglv-expense-1.12.0-universal-release.apk`（versionCode 28，v2/v3，可覆盖 1.11.0）；真机未验证。
- **K12 / 1.11.0（2026-12-06）**：新增私密资产模式（`assets` 表 + Room v1→v2 迁移、三点菜单入口、资产增删改、备份 schema=2 且兼容旧 schema=1）；账单页改为按天浏览（前一天/后一天、当日合计、搜索筛选、统计/日历跟随日期）；`ZzzProgressBar` 去掉红色警戒填充，改为绝区零三色渐变 + 流动高光 + 生长动画。单测 26 项全过；模拟器完成 1.10.0→1.11.0 覆盖升级迁移验证、私密资产、按天账单与统计能量槽走查；正式签名包 `dist/zhanglv-expense-1.11.0-universal-release.apk`（versionCode 27，v2/v3，可覆盖 1.10.0）；真机未验证。
- **K11 / 1.10.0（2026-12-06）**：绝区零「虚空猎手」主题深化（背景图、账本式首页、三点菜单与快捷菜单弹层、邦布吉祥物眨眼动画与气泡、三态邦布图标）；统计页配合调整；补 `ZzzCyan` import 修复 release 编译失败；单测 24 项全过；按指示直接编译发版（未跑模拟器走查）；正式签名包 `dist/zhanglv-expense-1.10.0-universal-release.apk`（versionCode 26，v2/v3，可覆盖 1.9.0）；真机未验证。
- **K10 / 1.9.0（2026-12-05）**：绝区零组件二轮扩展（邦布图标、REC 胶囊、空态、分段轨道、金属/硬件描边、信号橙圆点）并全页接入；单测 24 项全过；按指示直接编译发版（未跑模拟器走查）；正式签名包 `dist/zhanglv-expense-1.9.0-universal-release.apk`（versionCode 25，v2/v3，可覆盖 1.8.0）；真机未验证。
- **K9 / 1.8.0（2026-12-05）**：绝区零风格 v2 视觉改版（新色板与橙色辅助色、圆角 12/16/22 形状体系、启动背景 `#0C0C0F`）；首页重构（结余卡内嵌月份导航、收支胶囊、搜索入口）与全部页面 v2 化；单测 24 项全过；模拟器 debug 全量走查 + release 冒烟通过；正式签名包 `dist/zhanglv-expense-1.8.0-universal-release.apk`（versionCode 24，v2/v3，可覆盖 1.7.0）；真机未验证。
- **K8 / 1.7.0（2026-12-05）**：移除临时旧版 Qt 备份导入器（`LegacyBackupImporter` 及 5 项单测、`pendingLegacy` 状态与新旧格式自动识别分支、备份页旧版文案）；旧格式备份导入统一报「备份文件无效：生成器标识不匹配」；单测 24 项全过；模拟器验证新版备份导出/恢复往返与旧格式拒绝；正式签名包 `dist/zhanglv-expense-1.7.0-universal-release.apk`（versionCode 23，v2/v3）；真机未验证。
- **K7 / 1.6.2（2026-12-05）**：绝区零风格覆盖记账编辑 / 分类 / 备份 / 日历 / 统计 / 图表 / 主题页；主题体系重构（`AppThemeStyle` 五套风格直连 Material3 配色与形状，删除 K6 旧主题层，新增 `LedgerControls` 共享控件库）；首页改版（`HomeOverview` 概览区、`ZzzShapes` 锯齿形状、两张背景图资源）；系统状态栏/导航栏随主题着色；新增 `AppThemeStyleTest` 2 项（累计 29 项全过）；模拟器 x86_64 页面走查/保存/统计/主题切换通过；正式签名包 `dist/zhanglv-expense-1.6.2-universal-release.apk`（versionCode 22，v2/v3）；真机未验证。
- **K6 / 1.5.0（2026-12-05）**：新增五套可切换主题风格（明日方舟 / 崩坏：星穹铁道 / 绝区零 / 鸣潮 / 原神，默认绝区零），色板、形状、字阶与装饰全部依据各自风格 skill；新增主题层（`AppThemeStyle` / `ThemePalette` / `ThemeMetrics` / `ThemeTypography` / `ZhangLvTheme`）、共用组件层与 `AppSettings`（SharedPreferences 持久化）；首页 ⋮ 新增「主题风格」入口与 `theme` 路由；7 个页面全部改造；单测 27 项全过；模拟器 x86_64 验收通过（5 套风格、7 页覆盖、重启保持、键盘不收起直接保存）；正式签名包 `dist/zhanglv-expense-1.5.0-universal-release.apk`（versionCode 19，v2/v3）；真机未验证。
- **K5 / 1.4.0（2026-12-05）**：Kotlin 新架构完整备份/恢复（`schema=1` JSON、SAF 导入导出、覆盖前确认与整库事务）；新增临时旧 Qt JSON 备份导入器（按分类名重建、预算兼容）；新增 `BackupCodecTest`/`LegacyBackupImporterTest` 共 10 项单测（累计 27 项全过）；模拟器 x86_64 验证导出、新格式覆盖恢复、旧备份导入与预算恢复；正式签名包 `dist/zhanglv-expense-1.4.0-universal-release.apk`（versionCode 18，v2/v3）已生成并冒烟；真机未验证。
- **M5.6 / 1.0.6（2026-12-04）**：明细按天分组并显示当天收支汇总；统计页与图表页新增当月每天消费柱状图；搜索输入防抖、去掉输入框焦点动画、记账页背景改不透明以减少闪烁；桌面 5 套件全过，arm64 正式签名包已生成并验证；模拟器完整手势验收未跑完，真机未验证。
- **M5.5 / 1.0.5（2026-12-03）**：修复软键盘遮挡「保存」按钮导致的"保存失败"（manifest 加 adjustResize；记一笔/编辑页表单改可滚动，错误提示与保存栏固定底部）；保存等主按钮加高至 52dp/16sp；桌面 5 套件全过，模拟器 x86_64 验证键盘不收起直接保存成功，arm64 正式签名包已生成并验证；真机未验证。
- **M5.4 / 1.0.4（2026-12-03）**：修复明细与日历当天明细的金额参差（delegate 改纯 anchors，金额列固定宽贴右；根因：嵌套 ColumnLayout 的 fillWidth 在 Qt 6.8 被限制为 implicitWidth）；主界面与日历页年月标题改两行（年上/月下），日历翻月按钮统一为方形箭头；空备份提示改为「该备份没有账目（导出时账本为空）」并实测导出→恢复完整往返；桌面 5 套件全过，模拟器 x86_64 验收通过，arm64 正式签名包已生成并验证；真机未验证。
- **M5.3 / 1.0.3（2026-12-03）**：顶部导航组件化（Canvas 方向箭头、方形返回按钮、统一页头，覆盖全部页面）；修复恢复备份三处体验缺陷（取消误判成功、空备份清空账本、恢复后停留在空月份）；CSV 导出默认文件名改为时间戳防覆盖；桌面 5 套件全过，模拟器 x86_64 验收通过（取消/空备份/成功恢复+月份定位/重启持久化/记一笔页），arm64 正式签名包已生成并验证；真机未验证。
- **M5.2 / 1.0.2（2026-12-01）**：新增近 6 个月总额折线图与当月分类占比饼图并内嵌统计页；统一控件视觉（单选钮/输入框/下拉框/按钮/滚轮/列表项）；修复明细金额右对齐。桌面 5 套件全过，模拟器 x86_64 验收通过（金额对齐、折线图/饼图、收入切换、日历），arm64 正式签名包已生成并验证；真机未验证。
- **M5.1 / 1.0.1（2026-11-29）**：按用户模拟器反馈修复两处交互——日期默认显示当前、点击才展开滚轮；月份导航右箭头绑定改为 Q_PROPERTY 以随月份刷新，恢复 10月↔11月 来回切换。桌面 5 套件全过，模拟器两项交互验证通过，arm64 同证书覆盖包已生成。
- **M5 / 1.0.0（2026-11-28）**：切到正式签名（keystore + apksigner v2/v3），新增完整备份/恢复（账目+分类+预算）与二次确认，补齐密钥保管和跨签名迁移文档；桌面 5 套件全过，arm64 Release 签名包已生成并验证。
- **M4.2 / 0.7.0（2026-11-28）**：按用户反馈把记账日期改为只保存/展示年月日，记一笔与编辑页用年/月/日滚轮选择器替代手工输入（上限今年/今天、不循环）；CSV 表头与内容同步改为日期；桌面 4 套件全过 + 模拟器记一笔/编辑回填/持久化/日历链路验收通过，arm64 Debug 交付包已生成。
- **M4.1 / 0.6.0（2026-11-26）**：按用户手机实测反馈新增日历视图（当月网格、每天收支小计、点击某天看当天明细），月份导航不超过当前月，编辑页日期栏上方加间距；Database 新增 `monthDailySummary`/`queryByDate`，tst_database 增加每日汇总用例；模拟器完整验收通过。
- **M4 / 0.5.0（2026-11-26）**：新增 budgets 表与预算 CRUD（upsert/清除/跨月隔离），统计页增加月度预算卡片（进度条/剩余/超支提示）、结余与日均支出指标；`budgetInfo` 在 C++ 以 int64 分完成所有金额运算；修复预算卡片布局重叠与趋势测试共享数据污染；桌面 74 项单测 + 模拟器统计页加载/布局验收通过（预算设置完整 UI 交互受模拟器图形栈限制未跑完，数据层由单测覆盖）。
- **M3 / 0.4.0（2026-11-26）**：新增 CsvExporter（UTF-8 BOM / RFC4180 转义 / 公式注入防护）与 7 项单测；引入 QtWidgets，用 QFileDialog 的 Android 原生 SAF（ACTION_CREATE_DOCUMENT）+ QFile 写 content:// URI 实现导出，不申请存储权限；主界面加导出按钮与轻提示；桌面 72 项单测 + 模拟器 SAF 导出落盘校验通过。
- **M2 / 0.3.0（2026-11-25）**：明细页新增类型筛选与关键字搜索（分类/备注，LIKE 通配符转义）；新增月度分类统计页（按分类汇总、笔数、占比条）；修复空态文案不显示的遗留缺陷（TransactionModel 补 count、空态独立叠加层）；桌面 65 项单测 + 模拟器筛选/统计/交互回归通过。
- **M1 / 0.2.0（2026-11-25）**：分类持久化（`categories` 表 + 内置播种 + 自定义增删与删除守卫）；新增 DateTimeUtil 支持记一笔/编辑时手工录入日期时间；编辑页补删除入口与独立确认页；`scripts/device.sh` 增加模拟器 UI 自动化（仅 emulator-*）；桌面 62 项单测 + 模拟器三条链路验收通过。
- **M0 / 0.1.0（2026-11-25）**：搭建 Qt 6.8.3 + QML + C++17 + CMake + SQLite 工程骨架；实现 int64_t 分金额引擎与事务化 SQLite 核心层；完成竖屏记账 UI 闭环与双 ABI 打包链路；桌面 42 项单测 + 模拟器验收通过。
