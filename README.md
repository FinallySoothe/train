# 增肌打卡 App

一个为个人增肌增重计划定制的每日打卡应用：每天打开能看到今日训练待办和六餐清单，训练可在周内推迟（周日硬截止），当剩余天数恰好等于剩余训练次数时强提醒"今天是最后机会"，并支持动作级训练记录、体重曲线追踪。

训练与饮食方案来自 `../增肌增重计划.md`（每周 4 练上下肢分化 + 每日六餐约 2800 千卡，目标 56kg → 65kg）。

## 功能

- **今日页**：提醒横幅（训练日 / 休息日 / 最后机会 / 训练量已不足）、今日训练动作清单（逐组记录重量和次数，自动带出上次记录）、推迟按钮（只能选本周内空闲日期）、六餐打卡与热量统计、本周进度条
- **本周页**：本周 4 次训练的日期与状态（待完成 / 已完成 / 已错过），可向前翻看历史周
- **体重页**：录入体重（同日重复录入自动覆盖）、ECharts 曲线 + 65kg 目标线、阶段里程碑

## 核心业务规则

| 规则 | 说明 |
|---|---|
| 周任务生成 | 每周首次请求时自动生成 4 次训练：上肢A→周二、下肢A→周四、上肢B→周六、下肢B→周日 |
| 过期顺延 | 计划日已过仍未完成的训练，自动顺延到本周最近的空闲日 |
| 推迟边界 | 只能推到「明天 ~ 本周日」且当天没有其他训练的日期，周日是硬截止 |
| 末日提醒 | 剩余可练天数 == 剩余训练次数 → 红色 LAST_CHANCE 警示；小于则提示训练量已注定不足 |
| 错过结算 | 跨周仍未完成的任务自动标记为"已错过"（惰性结算，无定时任务） |

## 技术栈与目录

```
fitness-app/
├── backend/          Spring Boot 3.3 + JPA + MySQL 5.7（Java 21）
│   └── src/main/resources/schema.sql   建库建表 + 24 个动作种子数据
├── frontend/         Vue 3 + Vite 5 + Vant 4 + ECharts + Capacitor 8
│   └── android/      Capacitor 生成的安卓工程
├── fitness.sql       独立建库脚本（与 schema.sql 同内容，供服务器导入）
├── run.sh            服务器启停脚本（start / stop / restart / status）
└── 增肌打卡.apk      安卓安装包（debug 签名）
```

## 本地开发

### 环境要求（本机实际路径）

| 依赖 | 要求 | 本机位置 |
|---|---|---|
| JDK | 21 | `C:\Program Files\Java\jdk-21.0.11`（系统默认 JAVA_HOME 是 JDK 8，必须显式指定） |
| Maven | 3.6.3+ | `D:\apache-maven-3.8.8`（PATH 里的 3.5.0 过旧，不要用） |
| Node | 18+ | 已装 v24 |
| MySQL | 5.7+ | 本机服务 MySQL57，root / Root123. |
| Android SDK | 打 APK 才需要 | `E:\Android`（含 jdk17、build-tools 34/35、platforms 34/36） |

### 初始化数据库（仅首次）

```bash
mysql -uroot -p"Root123." --default-character-set=utf8mb4 < fitness.sql
```

### 启动后端（端口 8081，8080 被本机其他程序占用）

```bash
cd backend
JAVA_HOME="C:\Program Files\Java\jdk-21.0.11" D:/apache-maven-3.8.8/bin/mvn spring-boot:run
```

### 启动前端（端口 5173）

```bash
cd frontend
npm install        # 仅首次
npm run dev
```

浏览器访问 `http://localhost:5173`。注意：`vite.config.js` 里的代理 target 当前指向云端 `47.97.27.181:8081`，要连本地后端就改回 `http://localhost:8081`。

## 服务器部署

1. 服务器装好 MySQL，导入 `fitness.sql`，root 密码设为 `Root123.`（或启动时用参数覆盖）
2. 上传 `backend/target/fitness-backend-1.0.0.jar` 和 `run.sh` 到同一目录
3. 启停：

```bash
sh run.sh start     # 启动并等待接口就绪（失败自动打印日志）
sh run.sh stop      # 优雅停止
sh run.sh restart   # 重启
sh run.sh status    # 状态 + 接口健康检查
```

4. 云防火墙 / 安全组放行 8081 端口
5. 数据库密码不同时不用重新打包：`java -jar fitness-backend-1.0.0.jar --spring.datasource.password=新密码`

重新打 jar：`cd backend && JAVA_HOME=... mvn -DskipTests package`

## 安卓打包

前端代码改动后重新出包：

```bash
cd frontend
npm run build                  # 生产构建（接口自动切到云端地址，见 src/api.js）
npx cap sync android           # 同步到安卓工程
cd android
JAVA_HOME="C:\Program Files\Java\jdk-21.0.11" ANDROID_HOME="E:\Android" ./gradlew assembleDebug
```

产物：`frontend/android/app/build/outputs/apk/debug/app-debug.apk`

踩坑记录：

- `android/local.properties` 里必须写正斜杠 `sdk.dir=E:/Android`，反斜杠会被当转义符导致"卷标语法不正确"
- `AndroidManifest.xml` 的 application 标签已加 `android:usesCleartextTraffic="true"`，否则安卓 9+ 拦截明文 HTTP；将来后端上了 HTTPS 可以去掉
- 接口地址按构建环境自动切换（`src/api.js`）：dev 走 Vite 代理 `/api`，生产构建直连 `http://47.97.27.181:8081/api`

## 后端接口一览

统一返回 `{code, message, data}`，code 0 为成功；单用户无鉴权。

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/dashboard` | 今日待办 + 提醒 + 周进度 + 六餐 + 最新体重（`?date=` 可模拟日期调试提醒） |
| POST | `/api/sessions/{id}/postpone` | 推迟训练，body `{newDate}` |
| POST | `/api/sessions/{id}/complete` | 完成训练，body `{setLogs:[{exerciseId,setNo,weightKg,reps}]}` |
| GET | `/api/sessions/week?weekStart=` | 周视图 |
| PUT | `/api/meals/check` | 六餐打卡，body `{date, mealType, checked}` |
| GET / POST | `/api/weights` | 体重曲线数据 / 录入体重 |

## 待办

- [ ] release 签名 + 混淆（上架应用商店才需要）
- [ ] 后端 HTTPS / 接口鉴权（当前 8081 对公网裸奔，介意可在安全组限制来源 IP）
- [ ] Windows / 手机系统级定时提醒通知
- [ ] 训练历史明细页（渐进超负荷曲线）
