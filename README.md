# BPO Business Rules Visualization

网元配置规则解析、DAC 话单关联、指标入库与前端可视化的技术穿刺 Demo。

## 技术栈

- 后端：Spring Boot 3.3.x、JDK 21、Spring Web、Spring Data JPA、H2
- 前端：Vue 3、Vite
- 设计模式：策略模式、责任链/检查器链、Facade、Repository、Gateway

## 业务穿刺范围

1. 读取样例网元配置文件 `backend/src/main/resources/samples/network-elements.conf`。
2. 按解析规则拆分网元块，分类为业务可视化维度。
3. 执行五项配置检查：必填字段、重复网元、指标支持、阈值范围、DAC 绑定，另补区域准入示例。
4. 通过 `DacCdrGateway` 模拟关联 DAC 二方件话单数据库。
5. 将关联后的指标写入 H2 数据库。
6. 通过 Vue 单页页签呈现指标可视化和检查项列表。

## 本地启动

后端：

```bash
cd backend
mvn spring-boot:run
```

前端：

```bash
cd frontend
npm install
npm run dev
```

默认前端访问 `http://localhost:5173`，后端 API 为 `http://localhost:8080/api`。

## 核心 API

- `POST /api/demo/import`：导入样例配置、执行检查、关联 DAC、写入指标。
- `GET /api/config/preview`：查看配置解析结果。
- `GET /api/checks`：查看配置检查问题。
- `GET /api/metrics/summary`：查看指标聚合均值。
- `GET /api/metrics/trend`：查看指标趋势明细。

## 文档

详细软件设计见 [docs/software-design.md](docs/software-design.md)。
