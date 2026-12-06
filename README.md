# 记账本（MoneyBook）

一款纯本地存储的安卓记账 App，面向日常生活记账。四页结构：明细 / 记账 / 汇总 / 我的。
无网络权限、无账号、无云同步，数据只存在手机本地 SQLite 中。

- 包名：`com.workbuddy.moneybook`
- 版本：1.0.0（versionCode 1）
- 技术栈：Kotlin + Jetpack Compose（Material 3），minSdk 26 / targetSdk 36 / compileSdk 37

![明细页](doc/screenshots/01-明细页.png)

## 功能

**明细页（首页）**
- 按月切换（‹ 2026年12月 ›），顶部显示本月支出、收入、结余
- 设置月度预算后显示预算进度条与「剩余」金额；超支时进度条转为警示色
- 流水按天分组，每天右侧显示当日收入/支出小计
- 点击任意一笔进入编辑，长按可删除

**记账页**
- 支出 / 收入两档切换，金额用自绘数字键盘输入（两位小数、整数最多 8 位）
- 44 个预置分类，全部带 emoji 图标：35 个支出（餐饮、买菜、零食饮料、外卖、交通、打车、加油停车、购物、服饰、美妆护肤、房租房贷、水电燃气、物业、通讯网络、娱乐、电影演出、聚会请客、旅行、住宿、医疗、教育、运动健身、数码、宠物、育儿、长辈孝顺、人情礼金…）、9 个收入（工资、奖金、兼职、理财、红包…）
- 可选日期（Material 3 日期选择器）、可填备注
- 分类图标可在「我的 → 分类管理」里换成 80 个内置 emoji 中的任意一个

**汇总页**
- 支出 / 收入切换 + 按月切换
- 本月合计、笔数、日均（按当月已过天数计算）、最大单笔
- 分类占比环形图 + 图例百分比
- 分类排行榜，带占比进度条

**我的页**
- 账本概览：累计笔数、记账天数、起始月份
- 分类管理：新增 / 改名 / 换图标 / 删除分类
- 月度预算：填 0 表示关闭预算
- 主题外观：跟随系统 / 浅色 / 深色
- 导出备份（JSON）：完整保存分类与全部账目，可再导入恢复
- 导出明细（CSV）：UTF-8 带 BOM，Excel / WPS 直接打开不乱码，金额为纯数字无千分位
- 导入备份（JSON）：支持「合并导入」（追加，可能重复）与「覆盖导入」（先清空再导入）
- 关于软件：版本、功能说明、使用步骤、隐私声明

## 界面

| 记账页 | 汇总页 | 我的页 |
| --- | --- | --- |
| ![](doc/screenshots/02-记账页.png) | ![](doc/screenshots/03-汇总页.png) | ![](doc/screenshots/04-我的页.png) |

首次启动的空态：![](doc/screenshots/06-首次启动空态.png)

## 构建

前置条件：Android Studio（含 JBR 17+）、Android SDK Platform 37 + Build-Tools 36。

```
cd H:\WorkBuddy\手机记账
.\gradlew.bat :app:assembleDebug     # 输出 app\build\outputs\apk\debug\app-debug.apk
.\gradlew.bat :app:assembleRelease   # 输出 app\build\outputs\apk\release\app-release.apk
```

注意 `gradle.properties` 中的 `org.gradle.java.home` 指向 Android Studio 自带的 JBR。
系统 JDK 若是 25/27，AGP 9 工具链会报错，不要改这一行。

AGP 9.1.0 自带 built-in Kotlin 支持，**不要**再应用 `kotlin-android` 插件；Compose 编译器插件为 `org.jetbrains.kotlin.plugin.compose` 2.2.10。

## 签名

`keystore/jizhang.jks`（alias `jizhang`，密码在 `keystore/keystore.properties`，有效期 100 年）。
`app/build.gradle.kts` 会读取该文件，存在时 debug 与 release 都用它签名。

**这个 keystore 要长期保存**：以后升级版本必须用同一份签名，否则手机上无法覆盖安装。
如果想把密码换成自己的，改完 `keystore.properties` 后重新打包即可（已装上旧签名的包需要先卸载）。

## 安装到手机

已打包好的安装包：`记账本_v1.0.0.apk`（约 8 MB，release 签名）。

```
adb install -r 记账本_v1.0.0.apk
```

小米 / Redmi 机型若提示「安装被用户拒绝」，用下面两步绕过：

```
adb push 记账本_v1.0.0.apk /data/local/tmp/mb.apk
adb shell pm install -r -t /data/local/tmp/mb.apk
```

## 数据与备份

- 数据库：`/data/data/com.workbuddy.moneybook/databases/moneybook.db`（SQLite，表 `category` / `tx`）
- 金额一律以「分」(Long) 存储，避免浮点误差
- 备份 JSON 结构：`{ app, version, exportedAt, categories[], transactions[] }`
- 导出的文件默认落在手机 `Download` 目录
- 导入时旧分类 id 会映射到现有分类（`findOrCreateCategory`），换机、重装都能还原

## 代码结构

```
app/src/main/java/com/workbuddy/moneybook/
├─ MainActivity.kt          入口，edge-to-edge + ViewModel 注入
├─ model/Models.kt          数据模型、44 个预置分类、emoji 调色板
├─ data/
│  ├─ LedgerRepository.kt   SQLiteOpenHelper + 全部查询/统计/写入
│  ├─ Backup.kt             JSON 备份解析与 CSV 生成
│  └─ AppPrefs.kt           SharedPreferences（预算、主题）
├─ util/Misc.kt             Money（分↔元、千分位、纯数字）、Dates
├─ ui/
│  ├─ App.kt                页面栈（Page 枚举 + BackHandler）、底部导航（Canvas 手绘图标）
│  ├─ LedgerViewModel.kt    唯一状态源，StateFlow 驱动全部页面
│  ├─ theme/Theme.kt        浅色/深色配色，主色 #2E8B74
│  ├─ components/           Base.kt（卡片、行、按钮）、Charts.kt（环形图、进度条）
│  └─ screens/              Home / EditTx / Stats / Mine / Category / About
```

## 二次开发提示

- 加分类：改 `Models.kt` 的 `DefaultCategories`，或直接在 App 里「分类管理」新增（不动代码）
- 加字段（比如账户、标签）：`LedgerDb.onCreate` 建表 + `onUpgrade` 写迁移，同步改 `Tx` 模型与 `Backup` 的 JSON 读写
- 换主色：`ui/theme/Theme.kt` 里的 `lightColorScheme` / `darkColorScheme`，支出红 `#E2534B`、收入绿 `#2E9E6B` 在 `LedgerColors` 中
- 想加图表：`components/Charts.kt` 里已有环形图与进度条，可复用其 Canvas 绘制方式