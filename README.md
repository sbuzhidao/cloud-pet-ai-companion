# 云宠物「团子」— AI 情感陪伴双端应用

一套面向异地情侣的 AI 陪伴产品，包含**宠物端**（女生使用）与**饲养员端**（男生使用）两个独立 Android 原生应用。由本人独立完成产品设计、客户端开发、AI 能力集成、服务端部署与双端发布的完整闭环。

## 功能一览

### 🤖 AI 能力
- **多轮人格化对话**：接入大语言模型 API，设计人格化 Prompt 体系，AI 角色"团子"具备稳定性格与情感化回复能力
- **多模态图像理解**：用户上传照片，AI 识别内容并生成贴合情境的回应（穿搭点评、日常分享）
- **长期记忆系统（树洞）**：记录用户与 AI 互动的点点滴滴，对话时召回历史情境，实现"越用越懂你"
- **AI 图像生成管线**：上传真实衣物照片，自动生成统一风格（黑色打底）的分层换装素材

### 🎮 互动玩法
- **宠物养成**：幼年→成年多阶段成长体系，含吃饭、洗澡、玩耍等全套动作序列帧
- **分层换装系统**：头部 / 连衣裙 / 鞋子 / 饰品四层独立叠加搭配
- **情侣协同**：饲养员端可为宠物喂食、送礼、积攒成长值；礼物墙、抽卡、四季成长树等玩法
- **暖心提醒**：接入服务器所在地天气数据，AI 主动暖心提醒

### 🛠 工程特性
- **素材热更新**：素材与逻辑依托自建服务器分发，自动刷新、免下载更新
- **大版本热升级**：应用内下载安装包快捷升级
- **双通道发布**：测试版 / 正式版并行，独立完成版本管理与签名打包

## 版本轨迹

| 端 | 当前正式版 | 测试版累计迭代 |
|---|---|---|
| 宠物端（团子） | v1.1.1 | 70+ 个版本 |
| 饲养员端 | v1.1.0 | 20+ 个版本 |

## 技术栈

`Java/Kotlin` `Android 原生开发` `LLM API 集成` `Prompt Engineering` `多模态模型` `AI 图像生成` `服务端部署与运维` `AI 辅助研发工作流`

## 部分素材展示

### 宠物动作与形态（多阶段成长体系）

| 抱抱 | 吃饭 | 睡觉 | 发呆 |
|---|---|---|---|
| ![抱抱](showcase/action_hug_adult.png) | ![吃饭](showcase/action_eat_adult.png) | ![睡觉](showcase/pose_sleep.png) | ![发呆](showcase/action_daze_adult.png) |

### 节日主题运营（圣诞 / 万圣 / 生日 / 新春）

| 圣诞主题 | 圣诞服装 | 圣诞树 | 万圣节 | 生日 | 新春灯笼 |
|---|---|---|---|---|---|
| ![圣诞](showcase/theme_adult_christmas.png) | ![圣诞服装](showcase/outfit_christmas.png) | ![圣诞树](showcase/prop_christmas_tree.png) | ![万圣](showcase/outfit_halloween.png) | ![生日](showcase/outfit_birthday.png) | ![新春](showcase/prop_spring_lantern.png) |

### 皮肤系统（换装与装扮）

| 星空 | 草莓 | 冬日 |
|---|---|---|
| ![星空](showcase/skin_starry_adult.png) | ![草莓](showcase/skin_strawberry_adult.png) | ![冬日](showcase/skin_winter_adult.png) |

### 生命起点：孵化故事线

| 蛋 | 破壳 | 孵化 |
|---|---|---|
| ![蛋](showcase/egg.png) | ![破壳](showcase/egg_cracked.png) | ![孵化](showcase/egg_hatching.png) |

### 饲养员端：四季成长树与礼物

| 种子 | 春日成年树 | 冬日成年树 | 云灯笼 | 金叶子 |
|---|---|---|---|---|
| ![种子](showcase/tree_seed.png) | ![春树](showcase/tree_spring_adult.png) | ![冬树](showcase/tree_winter_adult.png) | ![云灯笼](showcase/cloudlantern_1.png) | ![金叶子](showcase/leaf_gold.png) |

> 以上均为应用内实际运行素材，全部由 AI 图像生成管线产出（`tools/` 脚本批量生成），通过服务端热更新分发到客户端。

---

> 本项目为个人独立开发产品，目前与女友日常实际使用中。持续迭代中。

## 仓库结构

```
├── android/                    # Android 原生双端客户端（Java）
│   ├── app/                    # 宠物端（团子）：对话、换装、抽卡、礼物墙、树洞记忆
│   │   └── src/main/java/com/yunpet/pet/   # 客户端核心逻辑
│   └── keeper/                 # 饲养员端：喂食、送礼、成长值协同
│       └── src/main/java/com/yunpet/keeper/
├── server/                     # Node.js 服务端（热更新分发 + AI 网关）
│   ├── src/index.js            # 主服务：LLM 对话、图像理解、天气提醒、素材分发
│   ├── persona/tuanzi.md       # 团子 AI 人格卡（Prompt 设计）
│   ├── config/                 # 主动提醒策略配置
│   └── deploy.sh               # 部署脚本（运行时生成 OWNER_TOKEN）
├── tools/                      # AI 素材生成脚本（Python）
│   ├── gen_hot_assets_v2.py    # 换装素材批量生成
│   ├── gen_forest_assets.py    # 森屿苔光主题
│   └── gen_jelly_assets.py     # 琉璃水母主题
└── showcase/                   # 部分素材展示
```

## 安全说明

- 服务端 API 密钥通过环境变量注入（`DEEPSEEK_API_KEY` / `ARK_API_KEY`），不入库
- 客户端示例中的令牌已替换为 `<REDACTED_TOKEN>` 占位符
- 运行数据（对话记忆、用户上传）与素材大包通过服务器热更新分发，不在本仓库
