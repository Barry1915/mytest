# 词海 Vocab

一个结合遗忘曲线与 SM-2 间隔重复算法的背单词全栈应用。

- 后端：Spring Boot 3（JWT、JPA、H2、OpenAPI、CSV 导入）
- 前端：React + Vite + Tailwind（React Query、简洁优雅 UI）

## 开发运行

在两个终端分别运行：

```bash
# 后端
cd backend
./mvnw spring-boot:run || mvn spring-boot:run

# 前端
cd frontend
npm i
npm run dev
```

默认 API 地址为 `http://localhost:8080`，前端端口 `5173`。

## 功能
- 账户注册/登录（JWT）
- 单词库检索、建议、加入复习队列
- 复习队列、0-5 评分、基于 SM-2 的排程
- 统计日志留存（可扩展图表）
- CSV 导入单词 `/api/import/csv`

## 数据
- 启动时会导入少量英文基础词汇（`backend/src/main/resources/data/seed_en_basic.csv`）
- 可自行导入 CSV：列为 `lemma,meaning,synonyms,example,phonetic`
