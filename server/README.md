# 云宠物 · 服务器骨架

最小可用后端：两个角色、成长值、成长度、日记。
Node 20 + Express + SQLite（better-sqlite3）。

## 部署

把整个 `server/` 目录传到服务器，然后：

```bash
bash /opt/yunpet-src/deploy.sh
```

脚本会：

1. 复制到 `/opt/yunpet`
2. `npm install`
3. 生成 `.env`（含两个随机 token）
4. 写 systemd 服务并启动
5. 打印 token

## 端口

默认 `8080`。记得在阿里云控制台 → 安全组 → 入方向 → 加 TCP 8080。

## 接口

所有 `/api/*` 需要 `Authorization: Bearer <token>`。

| 方法 | 路径 | 角色 | 说明 |
|---|---|---|---|
| GET | `/health` | 无 | 健康检查 |
| GET | `/api/config` | 无 | 阶段阈值、加分预设 |
| GET | `/api/state` | 两者 | 宠物状态 |
| POST | `/api/points` | keeper | 加分 `{amount, reason}` |
| POST | `/api/feed` | owner | 投喂 `{amount}`（成长值→成长度） |
| GET | `/api/diary` | 两者 | 最近 100 条加分记录 |
| POST | `/api/reset` | keeper | 清空测试数据（需 `ALLOW_RESET=1`） |

## curl 示例

```bash
# 加分
curl -s -X POST http://127.0.0.1:8080/api/points \
  -H "Authorization: Bearer $KEEPER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"amount":10,"reason":"今天早睡了"}'

# 看状态
curl -s http://127.0.0.1:8080/api/state \
  -H "Authorization: Bearer $OWNER_TOKEN"

# 投喂 10
curl -s -X POST http://127.0.0.1:8080/api/feed \
  -H "Authorization: Bearer $OWNER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"amount":10}'
```

## 数据

- 数据库：`/opt/yunpet/data/pet.db`
- 备份：直接复制这个文件即可
- 重置：`ALLOW_RESET=1` 时调 `/api/reset`

## 注意

- 这是测试骨架，token 是静态的；正式版再换登录
- HTTP 明文，仅测试用；正式版上 HTTPS
- 不要把这个端口暴露给不信任的人
