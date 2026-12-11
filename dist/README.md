# 交付包版本清单

APK 不入库，仅在本机 `dist/` 保留备份。本文件记录每个交付包的版本、校验和与标签，便于核对。

| 版本 | versionCode | ABI | 文件 | SHA-256 | 标签 | 备注 |
| ---- | ----------- | --- | ---- | ------- | ---- | ---- |
| 0.1.0 | 1 | arm64-v8a | `zhanglv-expense-0.1.0-arm64-v8a-debug.apk` | `a07988dbc0cecb0a7bc959b225c93a8076626631e0b0d530f541834a46588752` | `v0.1.0` | M0 交付包，debug 签名，20 MB |
| 0.2.0 | 2 | arm64-v8a | `zhanglv-expense-0.2.0-arm64-v8a-debug.apk` | `7113eb10f33fb176f1d4df4c21dfa8f30c93fe2ebe13b82f9bc5834b3aaf7b82` | `v0.2.0` | M1 收尾：自定义分类、删除入口、日期时间录入，debug 签名，20 MB |
| 0.3.0 | 3 | arm64-v8a | `zhanglv-expense-0.3.0-arm64-v8a-debug.apk` | `597905578a11d99811ead13098f58ac27f64450af885a198146873a894511cac` | `v0.3.0` | M2：明细搜索筛选、分类统计、空态修复，debug 签名，约 19.3 MiB |
| 0.4.0 | 4 | arm64-v8a | `zhanglv-expense-0.4.0-arm64-v8a-debug.apk` | `6a5853d85976916e87d60d8fc469105c1cb841ad778257074ca24851840ffa27` | `v0.4.0` | M3：CSV 导出（SAF）、公式注入防护，debug 签名，约 22 MiB |
| 0.5.0 | 5 | arm64-v8a | `zhanglv-expense-0.5.0-arm64-v8a-debug.apk` | `bf34538b4c7c4eed313f5acc52fb60d7898c58a415ea43add32dce0a01738828` | `v0.5.0` | M4：月度预算与超支提示、结余/日均支出统计；应用名「张律记账」+ 自适应图标，Debug 签名有效，约 25 MiB |
| 0.6.0 | 6 | arm64-v8a | `zhanglv-expense-0.6.0-arm64-v8a-debug.apk` | `fb836c50c46cd1949bdaaa16f68c1fb696c2ed8005cf659960df86796aaa5999` | `v0.6.0` | M4.1：日历视图（按天看收支）、月份上限、编辑页日期间距；Debug 签名有效，约 25 MiB |
| 0.7.0 | 7 | arm64-v8a | `zhanglv-expense-0.7.0-arm64-v8a-debug.apk` | `4c4f01a2ab9484e02fa6117f7ff4ab971c48976ffda834816b5569766552ddf8` | `v0.7.0` | M4.2：记账日期仅年月日 + 滚轮选择器，CSV 同步改日期；Debug 签名有效，约 24 MiB |
| 1.0.0 | 8 | arm64-v8a | `zhanglv-expense-1.0.0-arm64-v8a-release.apk` | `9b5788f23b919e1c00c9d0d2bb92124afccca5f605db7fcb1d753b58d9dbe1ff` | `v1.0.0` | M5：正式签名（v2/v3，RSA-2048，证书指纹 533e05f4…）、完整备份/恢复；与旧版证书不同，必须卸载旧版并先导出备份，约 22 MiB |
| 1.0.1 | 9 | arm64-v8a | `zhanglv-expense-1.0.1-arm64-v8a-release.apk` | `9c81eb2f1ae8b69e0b0a6a6c80647f22e8b190e7dc4a22352b5b0b3dc8c2a4c1` | `v1.0.1` | 反馈修复：日期默认显示当前、点击展开滚轮；修复月份导航右箭头状态不刷新；同证书可直接覆盖 1.0.0 |
| 1.0.2 | 10 | arm64-v8a | `zhanglv-expense-1.0.2-arm64-v8a-release.apk` | `d6257e80a3605635dc9588eee1f8c1935357fa7855552cd460209ff1cbbbf7639` | `v1.0.2` | M5.2：统计页内嵌折线图+饼图、控件视觉统一、明细金额右对齐；正式签名 v2/v3，同证书可覆盖 1.0.1；模拟器 x86_64 验收通过，真机未验证 |
| 1.0.3 | 11 | arm64-v8a | `zhanglv-expense-1.0.3-arm64-v8a-release.apk` | `2ff259ff28e9953bdd6268f8e65f6c9a5555f5e6127f4e039ade8c1f01a492c4` | `v1.0.3` | M5.3：顶部导航组件化（方形箭头/返回）、恢复备份体验修复（取消/空备份守卫、恢复后定位最近账目月份）、CSV 时间戳文件名；正式签名 v2/v3，同证书可覆盖 1.0.2；模拟器 x86_64 验收通过，真机未验证 |
| 1.0.4 | 12 | arm64-v8a | `zhanglv-expense-1.0.4-arm64-v8a-release.apk` | `a79f0ffe2718fa10be30adfe6ca08b9610b873a1852c927ad4096e9f20b493ee` | `v1.0.4` | M5.4：明细与日历明细金额改纯 anchors 贴右对齐（修复参差）、年月标题两行化、空备份提示优化；正式签名 v2/v3，同证书可覆盖 1.0.3；模拟器 x86_64 验收通过（含导出→恢复往返），真机未验证 |
| 1.0.5 | 13 | arm64-v8a | `zhanglv-expense-1.0.5-arm64-v8a-release.apk` | `3077db26f50eee15d308f13992184415dccc4c0283e08d52a2fab1a14abd3acd` | `v1.0.5` | M5.5：修复软键盘遮挡保存按钮（manifest adjustResize + 表单可滚动、保存栏固定底部）、保存等主按钮加高至 52dp；正式签名 v2/v3，同证书可覆盖 1.0.4；模拟器 x86_64 验收通过（键盘不收起直接保存），真机未验证 |
| 1.0.6 | 14 | arm64-v8a | `zhanglv-expense-1.0.6-arm64-v8a-release.apk` | `6b3001b6eac90196d6628245a0452b3ec036d7da97accd68ff89178b76f22828` | `v1.0.6` | M5.6：明细按天分组、当月每天消费柱状图、搜索防抖与输入闪烁缓解；正式签名 v2/v3，同证书可覆盖 1.0.5；模拟器完整手势验收未跑完，真机未验证 |
| 1.1.0 | 15 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.1.0-universal-release.apk` | `c4eeac7e0178c694f8382e754d47d0b0c4c235aa18ecc01e832d24b6a00b0de7` | `v1.1.0` | K0–K2：迁移到 Kotlin + Compose + Room 新架构，含记账闭环、分类管理、搜索筛选、分类统计；正式签名 v2/v3（同证书 533e05f4…，可覆盖 1.0.x）；模拟器 x86_64 验收通过，真机未验证 |
| 1.2.0 | 16 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.2.0-universal-release.apk` | `981fd636b9f5efdfc951acf5c52b4c67f0777ed83faac8eb3e76d935180921ba` | `v1.2.0` | K3：月度预算（设置/修改/清除、超支提示）、结余与日均支出、日历视图（每日收支、点选看当天明细、月份上限）；正式签名 v2/v3，可覆盖 1.1.0；模拟器 x86_64 验收通过，真机未验证 |
| 1.3.0 | 17 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.3.0-universal-release.apk` | `170fccccddf7f6f3e2343cb1b7b8e1c452c8527b0417d57bd095a77dee4eba47` | `v1.3.0` | K4：近 6 月收支趋势图、当月每日消费图、支出分类饼图；CSV 导出（UTF-8 BOM、RFC4180、公式注入防护、SAF 保存）；正式签名 v2/v3，可覆盖 1.2.0；模拟器 x86_64 验收通过，真机未验证 |
| 1.4.0 | 18 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.4.0-universal-release.apk` | `bc2d35c8234a1821c16661885f04f2ef197af9411c5c74546dd45cc688ec9efc` | `v1.4.0` | K5：完整备份/恢复（SAF、覆盖前确认、整库事务）、临时导入旧 Qt JSON 备份（按分类名重建、预算兼容）；正式签名 v2/v3，可覆盖 1.3.0；模拟器 x86_64 验收通过（导出/新格式恢复/旧备份导入），真机未验证 |
| 1.5.0 | 19 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.5.0-universal-release.apk` | `489c35e47de49ccd879490896615ff637d01a0b05fa5d5760c8b8c3b34fed12f` | `v1.5.0` | K6：五套主题风格可切换（明日方舟 / 崩坏：星穹铁道 / 绝区零 / 鸣潮 / 原神，默认绝区零），首页 ⋮ →「主题风格」即时换肤并持久化；正式签名 v2/v3，可覆盖 1.4.0；模拟器 x86_64 验收通过（5 套风格 × 7 页、重启保持），真机未验证 |
| 1.6.2 | 22 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.6.2-universal-release.apk` | `36a555d21b42c0b32ca4b30d639adf3ceba3bb1b4a48cfbbc50dc2b7571b5d54` | `v1.6.2` | K7：绝区零风格覆盖记账编辑、分类、备份、日历、统计、图表和主题页；主题体系重构（LedgerControls）与首页改版。正式签名 v2/v3，证书与 1.6.1 一致。29 项单测通过，Android 15 模拟器通过页面走查、保存、统计和主题切换检查。1.6.0 / 1.6.1 为过程构建，未登记。 |
| 1.7.0 | 23 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.7.0-universal-release.apk` | `a9fd63504f275a6fe9bff12113ed7f450fb73a7efd16e4df3538b23969f47c94` | `v1.7.0` | K8：移除临时旧版（Qt）备份导入器，导入统一走新格式；旧格式备份提示「生成器标识不匹配」。正式签名 v2/v3，可覆盖 1.6.2。24 项单测通过，模拟器验证新版导出/恢复往返与旧格式拒绝；真机未验证。 |
| 1.8.0 | 24 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.8.0-universal-release.apk` | `651b452d06fecff31778e035eb41e93fa81821afbec836414d86a47dbd922fb8` | `v1.8.0` | K9：绝区零风格 v2 视觉改版（新色板/橙辅助色、圆角控件、首页重构、全页改造）。正式签名 v2/v3，可覆盖 1.7.0。24 项单测通过，debug 全量走查 + release 冒烟通过；真机未验证。 |
| 1.9.0 | 25 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.9.0-universal-release.apk` | `4b2e6d5b5db49705fb01fe28163c7a14c91f0bfead3b44b72c50d2f452a1c47e` | `v1.9.0` | K10：绝区零组件二轮扩展（邦布图标/REC 胶囊/分段轨道/金属描边）并全页接入。正式签名 v2/v3，可覆盖 1.8.0。24 项单测通过；按指示直接发版（未跑模拟器走查），真机未验证。 |
| 1.10.0 | 26 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.10.0-universal-release.apk` | `5f3e480c3fdfb34b64bebeb3a1f30da8935907127d9a7d6112f4cc82f95acd16` | `v1.10.0` | K11：绝区零「虚空猎手」主题深化（背景图、账本式首页、快捷菜单、邦布吉祥物眨眼动画）；补 ZzzCyan import。正式签名 v2/v3，可覆盖 1.9.0。24 项单测通过；按指示直接发版（未跑模拟器走查），真机未验证。 |
| 1.11.0 | 27 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.11.0-universal-release.apk` | `d6d04ac9c5fde1df26371a0547f4afea98a41bccd833536fc7af1bc5f8b37150` | `v1.11.0` | K12：私密资产模式（assets 表 + Room v2 迁移、三点菜单入口、备份 schema=2 兼容旧备份）；账单页按天浏览；统计能量槽改绝区零渐变 + 流动效果。正式签名 v2/v3，可覆盖 1.10.0。26 项单测通过；模拟器完成迁移与主要链路走查，真机未验证。 |
| 1.12.0 | 28 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.12.0-universal-release.apk` | `c7909b2aa1c5bea440d3be065ec3c94cd4c4b278fd8fe162308a1bd36fa184b5` | `v1.12.0` | K13：私密负债清单与净资产（资产−负债，Room v3 迁移）；满 7 天且 10:00–20:00 时邦布提示更新私密数据；私密模式隐藏底部导航；备份 schema=3 兼容 1/2。正式签名 v2/v3，可覆盖 1.11.0。32 项单测通过；模拟器验证迁移与主要链路，真机未验证。 |
| 1.13.0 | 29 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.13.0-universal-release.apk` | `1f15907e0f2460d614dd8b1346513122adb7719faca308794e9708c93a68bc26` | `v1.13.0` | K14：备份导出加密（AES-256-GCM + PBKDF2，JSON 信封），导入解密并兼容旧明文备份；私密资产/负债随备份。正式签名 v2/v3，可覆盖 1.12.0。38 项单测通过；模拟器完成加密导出/含私密数据恢复/旧备份兼容走查，真机未验证。 |
| 1.14.0 | 30 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.14.0-universal-release.apk` | `b160faa477985d608fb2e9380f88f7ea24a56c94ee14bcf0a73139273d7b7d0e` | `v1.14.0` | K15：语音记账（原生录音 + 云端 STT/LLM 结构化解析、保守本地快速解析省 token、紧凑 Prompt、HTTP 异常受控重试、文字速记兜底、语音设置页），补修中文大数/复杂算术/日期误判导致的静默错账。正式签名 v2/v3，可覆盖 1.13.0。65 项单测通过；模拟器与真机未验证。 |
| 1.15.0 | 31 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.15.0-universal-release.apk` | `3a41f3aacd81d0c8d0dc6f44018d1fd695a7d2d23d2a191ef1039022b22c205b` | `v1.15.0` | K16：多笔语音及文字记账，逐笔核对、编辑、移除和批量保存。正式签名 v2/v3，证书与 1.14.0 一致。68 项 JVM 单测通过，同代码调试包通过模拟器文字速记验收，真机录音与云端拆分待验收。 |
| 1.16.0 | 32 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.16.0-universal-release.apk` | `fcaf72f32f2716bb09e64078852d7b65836a4df6d0541fb500472e9482cd40ae` | `v1.16.0` | K17：本地与大模型解析提示、转写及大模型分项用量和费用。正式签名 v2/v3，证书与 1.15.0 一致。74 项 JVM 测试通过，模拟器覆盖升级和用量记录入口通过，真机真实云端计费待验收。 |
| 1.17.0 | 33 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.17.0-universal-release.apk` | `86f3cda580538fbf1f6470798036083ff26fe66801f35107b5cc1f7526687ddf` | `v1.17.0` | K18：内置 SenseVoiceSmall INT8 普通话离线转写，约 211.6 MB。v2/v3 正式签名，覆盖 1.16.0 验证通过。74 项 JVM 测试通过，模拟器验证 M4A 多笔本地解析，真机待验收。 |
| 1.18.0 | 34 | universal（arm64-v8a / armeabi-v7a / x86 / x86_64） | `zhanglv-expense-1.18.0-universal-release.apk` | `74079c99d15e46f8c05aecbcacb568a1ee7185e17ca4fdf984c5596ec9e4fc68` | `v1.18.0` | K19：账目凭证图片。新建账目不显示附件区，保存后从明细进入已有账目添加；Room v4 + schema=4 备份兼容旧版，图片仅存本机并随加密备份导出。v2/v3 正式签名，可覆盖 1.17.0。75 项 JVM 测试通过，模拟器与真机未验证。 |

> **架构分界**：1.1.0 起为 Kotlin + Jetpack Compose + Room 原生实现，Qt 版冻结在 1.0.6。
> 新架构不读取旧 Qt 账本文件；旧版 JSON 备份的导入在 K5 以临时迁移器提供，导入完成后可移除。
> 覆盖安装后旧账本仍留在沙箱内，但不会被新应用读取。

> x86_64 包仅用于模拟器验收（`build-android-x86_64/android-build/ZhangLvExpense.apk`），不列入交付清单。
>
> **签名分界**：0.1.0–0.7.0 为 Android Debug 公共证书侧载包（需按当时流程用 Debug 配置构建）；
> **1.0.0 起为正式签名包**（Release 构建 + apksigner 用项目私钥签名，v2/v3 方案）。两者证书不同，
> Android 视为不同应用，**必须先卸载旧版再装新版**，旧数据不会自动迁移，须用「备份 → 导出完整备份 / 从备份恢复」搬运。
> 详见 `Doc/RELEASE_SIGNING.md`。密钥库与口令不入库，丢失无法恢复。
