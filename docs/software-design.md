# 网元指标可视化与配置检查微服务软件设计

## 1. 建设目标

本项目用于完成一个可落地的技术穿刺：读取网元配置文件，按多种业务规则解析和分类，再关联 DAC 二方件数据库中的网元话单数据，形成可查询、可聚合、可展示的指标数据。同时，系统需要对网元配置执行五项检查，并把有问题的配置罗列给前端。

真实项目中规则会很多，且会持续变化，因此本设计的重点不是把规则写死，而是搭建可扩展的解析、检查、关联和展示骨架。开发人员可以在本 Demo 上替换真实文件格式、真实 DAC 数据源和真实数据库。

## 2. 业务边界

本微服务负责：

- 网元配置文件读取、解析、归一化。
- 配置解析结果的业务分类。
- 配置检查问题的生成、查询和展示。
- 基于解析结果查询 DAC 话单数据。
- 指标明细、聚合结果入库和查询。
- 向前端提供可视化和检查项接口。

本微服务不负责：

- DAC 二方件数据库的建设和维护。
- 网元配置文件的源头生产。
- 企业统一权限、审计、门户菜单等横切能力。
- 大屏、报表平台、离线数仓的最终形态。

## 3. 总体流程

```mermaid
flowchart LR
    A["网元配置文件"] --> B["配置解析 Parser"]
    B --> C["分类规则 Strategy"]
    C --> D["五项检查 Check Chain"]
    C --> E["DAC Gateway"]
    E --> F["指标加工 Materializer"]
    F --> G["业务数据库"]
    D --> G
    G --> H["Spring Boot REST API"]
    H --> I["Vue 单页页签"]
```

导入流程分为两条结果线：

1. 指标线：配置解析结果关联 DAC 话单，生成指标明细和聚合查询结果。
2. 检查线：同一份解析结果进入检查链，输出问题清单。

两条线共享解析模型，避免解析逻辑在不同功能中重复实现。

## 4. 架构分层

后端包结构：

```text
com.bpo.brv
  api                  REST Controller 和 DTO
  application          用例编排 Facade
  domain.config        配置解析模型和分类规则
  domain.check         检查项接口与五项检查实现
  domain.metric        指标实体
  infrastructure.dac   DAC 二方件数据库访问网关
  infrastructure.persistence 数据库 Repository
```

分层职责：

- `api`：只处理 HTTP 入参出参，不写业务规则。
- `application`：编排“解析 -> 检查 -> 关联 -> 入库”完整用例。
- `domain`：表达业务概念和规则扩展点。
- `infrastructure`：隔离外部数据库、文件、消息队列等技术细节。

真实项目建议保持这个结构，不要让 Controller 直接读取文件、拼 SQL、判断复杂规则。

## 5. 设计模式

### 5.1 策略模式：配置分类

接口：`ConfigClassificationRule`

当前 Demo 有：

- `FiveGClassificationRule`：识别 `gNodeB`，分类为 `5G-{vendor}`。
- `DefaultClassificationRule`：兜底分类为 `{vendor}-{elementType}`。

真实项目新增分类规则时，只需要新增实现类：

```java
@Component
@Order(10)
public class ProvinceVendorClassificationRule implements ConfigClassificationRule {
    public boolean supports(Map<String, String> rawBlock) { ... }
    public String classify(Map<String, String> rawBlock) { ... }
}
```

用 `@Order` 控制优先级，避免多个规则同时命中时结果不确定。

### 5.2 检查器链：五项配置检查

接口：`ConfigCheck`

当前 Demo 已实现：

- `MandatoryFieldCheck`：必填字段检查。
- `DuplicateNeIdCheck`：重复网元 ID 检查。
- `SupportedCounterCheck`：指标白名单检查。
- `ThresholdRangeCheck`：阈值上下限检查。
- `DacBindingCheck`：网元类型与 DAC 表绑定检查。
- `RegionPolicyCheck`：区域准入示例，可在真实项目中替换为第五项或保留为第六项。

真实项目的“五项不同检查”如果已经有明确口径，建议每一项对应一个 `ConfigCheck` 实现类。每个检查类只关注自己的规则，统一输出 `ConfigIssue`。

### 5.3 Gateway：隔离 DAC 二方件数据库

接口：`DacCdrGateway`

Demo 使用 `InMemoryDacCdrGateway` 模拟 DAC 数据。真实项目应新增实现，例如：

- `JdbcDacCdrGateway`：用 `JdbcTemplate` 查询 DAC 二方件库。
- `MyBatisDacCdrGateway`：如果团队统一使用 MyBatis。
- `RemoteDacCdrGateway`：如果 DAC 数据通过服务接口提供。

建议不要在应用服务里拼 DAC SQL。DAC 的表名映射、查询字段、分页策略都放在 Gateway 实现内。

### 5.4 Facade：用例编排

`BusinessRulesFacade` 负责把完整业务流程串起来：

1. 读取配置文件。
2. 调用 Parser 得到 `ParsedNetworkElement`。
3. 调用所有 `ConfigCheck` 得到问题列表。
4. 排除存在 ERROR 的网元。
5. 通过 `DacCdrGateway` 查询话单。
6. 生成 `MetricRecord` 并入库。

Facade 是后续接定时任务、手动上传、消息触发的稳定入口。

## 6. 数据模型

### 6.1 解析模型 ParsedNetworkElement

字段说明：

- `neId`：网元唯一标识。
- `vendor`：厂家。
- `region`：区域。
- `elementType`：网元类型，如 `gNodeB`、`eNodeB`。
- `dacTable`：需要关联的 DAC 话单表。
- `counters`：需要抽取的指标列表。
- `thresholds`：指标阈值配置。
- `raw`：原始配置块，便于规则继续使用。
- `lineNumber`：配置块起始行，便于前端定位问题。
- `category`：分类规则输出的展示维度。

### 6.2 问题模型 ConfigIssue

字段说明：

- `checkCode`：检查项编码。
- `severity`：`ERROR` 或 `WARN`。
- `neId`：问题所属网元。
- `lineNumber`：问题所在配置块起始行。
- `fieldName`：问题字段。
- `message`：面向用户的问题描述。

真实项目建议把问题入库为 `config_issue` 表，并增加 `importBatchId`、`fileName`、`ruleVersion` 字段。

### 6.3 指标模型 MetricRecord

字段说明：

- `neId`：网元 ID。
- `vendor`、`region`、`elementType`、`category`：配置维度。
- `counterName`：指标名。
- `counterValue`：指标值。
- `cdrTime`：话单时间。
- `createdAt`：入库时间。

真实项目建议表结构：

```sql
create table metric_record (
  id bigint primary key,
  import_batch_id varchar(64) not null,
  ne_id varchar(128) not null,
  vendor varchar(64),
  region varchar(64),
  element_type varchar(64),
  category varchar(128),
  counter_name varchar(128) not null,
  counter_value decimal(20,6),
  cdr_time timestamp not null,
  created_at timestamp not null
);
```

常用索引：

- `(import_batch_id)`
- `(ne_id, cdr_time)`
- `(counter_name, category)`
- `(region, vendor, element_type)`

## 7. 接口设计

### 7.1 导入接口

`POST /api/demo/import`

Demo 中读取 classpath 样例文件。真实项目可以扩展为：

- `POST /api/imports`：上传文件并创建导入批次。
- `GET /api/imports/{batchId}`：查询导入状态。
- `GET /api/imports/{batchId}/issues`：查询配置问题。
- `GET /api/imports/{batchId}/metrics/summary`：查询指标聚合。

### 7.2 检查项接口

`GET /api/checks`

返回 `ConfigIssue[]`。前端按 `severity`、`checkCode`、`neId` 筛选即可。

### 7.3 可视化接口

`GET /api/metrics/summary`

按 `counterName + category` 聚合平均值和样本数。

`GET /api/metrics/trend`

返回趋势明细。真实项目需要增加分页、时间范围、区域、厂家、网元类型过滤条件。

## 8. 真实项目落地步骤

### 8.1 替换配置文件读取

Demo 读取 `classpath:samples/network-elements.conf`。真实项目可选：

- 文件上传：Controller 接收 `MultipartFile`，存对象存储或文件服务器。
- 定时扫描：从 SFTP、共享目录、对象存储扫描。
- 消息触发：上游系统推送文件到达事件。

无论入口是哪种，最终都调用同一个应用服务方法：

```java
ImportResult importConfig(InputStream inputStream, ImportCommand command)
```

### 8.2 扩展解析规则

如果真实配置是 INI、XML、JSON、CSV 或私有格式，建议拆成两步：

1. 技术解析：把文件解析成 `rawBlock`。
2. 业务归一：把 `rawBlock` 映射为 `ParsedNetworkElement`。

规则很多时，不建议在一个 Parser 类里堆所有条件。建议拆分：

- `ConfigBlockReader`：只负责切块。
- `FieldNormalizer`：字段别名、枚举值归一。
- `ConfigClassificationRule`：分类。
- `ConfigCheck`：检查。

### 8.3 接入真实 DAC

新增 `JdbcDacCdrGateway`：

```java
@Component
@Profile("prod")
public class JdbcDacCdrGateway implements DacCdrGateway {
    private final JdbcTemplate dacJdbcTemplate;

    public List<DacCdr> findCdrs(ParsedNetworkElement element) {
        // 按 element.dacTable、element.neId、时间范围查询 DAC 话单
    }
}
```

注意事项：

- DAC 表名不能直接拼用户输入，必须来自白名单映射。
- 大批量网元不要逐个查询，应按表分组批量查。
- 需要支持时间窗口，避免全表扫描。
- 查询结果字段名应在 Gateway 内映射成统一 `DacCdr`。

### 8.4 入库与批次

Demo 为简单起见每次导入前清空指标表。真实项目必须引入导入批次：

- `import_batch`：批次状态、文件名、规则版本、开始结束时间。
- `parsed_network_element`：解析后的网元快照。
- `config_issue`：检查问题。
- `metric_record`：指标明细。

导入状态建议：

- `CREATED`
- `PARSING`
- `CHECKING`
- `QUERYING_DAC`
- `PERSISTING`
- `SUCCESS`
- `FAILED`

### 8.5 前端页面

当前 Vue 单页有两个页签：

- 指标可视化：展示解析数量、入库指标数、指标聚合和趋势。
- 配置检查项：展示五项检查问题列表。

真实项目建议增加：

- 批次选择器。
- 文件上传与导入进度。
- 检查项筛选：级别、检查项、区域、厂家、网元。
- 问题导出 Excel。
- 指标筛选：时间范围、指标名、网元类型。
- 图表库：ECharts 或公司统一组件。

## 9. 异常与数据质量策略

建议规则：

- `ERROR`：阻断该网元指标入库，但不阻断整个文件继续处理。
- `WARN`：允许入库，但前端提示。
- 文件级致命错误：无法读取、格式完全不合法、规则版本不兼容，导入批次置为 `FAILED`。
- DAC 查询失败：按表或分片记录错误，支持重试。

Demo 中 `BusinessRulesFacade` 已示范“有 ERROR 的网元不参与指标物化”。

## 10. 测试策略

最低测试覆盖：

- Parser 单元测试：不同配置块、缺失字段、阈值解析。
- Check 单元测试：每个检查项至少覆盖正常和异常。
- Gateway 契约测试：真实 DAC 查询字段映射正确。
- Facade 集成测试：一次导入后指标和问题数量符合预期。
- API 测试：接口状态码和 JSON 结构稳定。
- 前端冒烟测试：导入、页签切换、表格渲染。

## 11. 部署建议

建议生产部署参数：

- JDK 21。
- Spring profile 区分 `dev`、`test`、`prod`。
- 数据库使用 PostgreSQL、MySQL 或公司指定数据库。
- DAC 数据源使用独立连接池，和业务库隔离。
- 导入任务用异步执行器或消息队列削峰。
- 大文件解析使用流式读取，避免一次性读入内存。

## 12. 后续演进

优先级从高到低：

1. 明确真实配置格式和五项检查的正式口径。
2. 引入 `import_batch`，把导入流程批次化。
3. 接真实 DAC 数据源，并做表名白名单。
4. 把规则参数抽成数据库配置或规则版本文件。
5. 前端加入批次、筛选、导出和图表库。
6. 加入权限、审计、操作日志和导入失败重试。
