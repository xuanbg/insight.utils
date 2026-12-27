# insight.utils

`insight.utils` 是 Insight 系列项目使用的 Java 17 通用工具库，封装了日常开发中高频使用的基础能力：

- JSON 序列化 / 反序列化
- 日期时间解析与格式化
- Excel 导入、导出、模板生成
- HTTP 请求与类型化响应
- Redis 常用数据结构操作、分布式锁、流水号生成
- AES / 3DES 加解密、Base64 编解码
- 雪花算法 ID、身份证校验
- 统一响应体、分页查询参数
- 富文本清理、金额转换、字符串/集合工具
- MyBatis JSON / 集合字段类型处理器
- 微信 OAuth2 用户信息获取

项目基于 **Java 17**，主要依赖 **Jackson 3**、**Spring Boot / Spring Data Redis**、**Apache POI**、**Apache HttpClient**、**MyBatis**、**Jsoup**。

---

## 目录

- [1. 技术栈与环境](#1-技术栈与环境)
- [2. 引入依赖](#2-引入依赖)
- [3. 包结构](#3-包结构)
- [4. 快速接入](#4-快速接入)
- [5. Json 工具](#5-json-工具)
- [6. DateTime 日期时间](#6-datetime-日期时间)
- [7. Util 通用工具](#7-util-通用工具)
- [8. Base64 编解码](#8-base64-编解码)
- [9. AES / 3DES 加解密](#9-aes--3des-加解密)
- [10. Excel 导入导出](#10-excel-导入导出)
- [11. HTTP 工具](#11-http-工具)
- [12. Redis 工具](#12-redis-工具)
- [13. 统一响应 Reply / ReplyHelper](#13-统一响应-reply--replyhelper)
- [14. 雪花 ID](#14-雪花-id)
- [15. 身份证校验](#15-身份证校验)
- [16. 微信用户信息](#16-微信用户信息)
- [17. MyBatis 类型处理器](#17-mybatis-类型处理器)
- [18. POJO 基类与分页](#18-pojo-基类与分页)
- [19. 注意事项与约定](#19-注意事项与约定)
- [20. 构建与测试](#20-构建与测试)
- [License](#license)

---

## 1. 技术栈与环境

| 项目 | 说明 |
|---|---|
| JDK | 17+ |
| 构建 | Maven |
| JSON | Jackson 3（`tools.jackson.*`） |
| Spring | Spring Framework 7 / Spring Boot 4 |
| Redis | Spring Data Redis 4（`StringRedisTemplate`） |
| Excel | Apache POI 5（xls / xlsx） |
| HTTP | Apache HttpClient 4.5 |
| ORM | MyBatis 3.5 |
| HTML | Jsoup 1.23 |
| 编码 | commons-codec |

> Jackson 3 的 databind 包名为 `tools.jackson.*`；注解仍使用 `com.fasterxml.jackson.annotation.*`。

---

## 2. 引入依赖

```xml
<dependency>
    <groupId>com.insight</groupId>
    <artifactId>utils</artifactId>
    <version>5.0.0</version>
</dependency>
```

如果使用公司内网 Nexus，需要在 `pom.xml` 或 `settings.xml` 中配置仓库：

```xml
<repository>
    <id>release</id>
    <url>https://nexus.i-facture.com/repository/maven-public/</url>
</repository>
```

---

## 3. 包结构

| 包 | 主要类 | 说明 |
|---|---|---|
| `com.insight.utils` | `Json`、`DateTime`、`Util`、`ReplyHelper`、`SnowflakeCreator`、`IDValidator`、`EnvUtil`、`WechatHelper` | 顶层通用工具 |
| `com.insight.utils.common` | `Base64Encryptor`、`ContextHolder`、`JsonConfig`、`MultiDateDeserializer`、`IDGenderConfig` | 公共组件与 Spring 配置 |
| `com.insight.utils.encrypt` | `AesEncryptor`、`Des3Encryptor` | 加解密 |
| `com.insight.utils.excel` | `ExcelHelper`、`ColumnName`、`ExcelVer`、`FieldInfo` | Excel 导入导出 |
| `com.insight.utils.http` | `HttpClient`、`HttpUtil`、`HttpDeleteWithBody` | HTTP 请求 |
| `com.insight.utils.redis` | `KeyOps`、`StringOps`、`HashOps`、`SetOps`、`ZsetOps`、`LockHandler`、`LockParam`、`Generator` | Redis 操作 |
| `com.insight.utils.pojo.base` | `BaseXo`、`Search`、`Reply`、`BusinessException`、`CodeBase`、`DataBase`、`TreeBase`、`JsonTypeHandler`、`ArrayTypeHandler` | 基础 POJO / 分页 / 响应 / MyBatis |
| `com.insight.utils.pojo.auth` | `TokenKey`、`TokenData`、`LoginInfo`、`OpenId`、`InterfaceDto` | 认证相关 |
| `com.insight.utils.pojo.app` | `AppBase`、`FuncInfo`、`ModuleInfo`、`ParameterDto` | 应用/功能/模块 |
| `com.insight.utils.pojo.file` | `File`、`FileDto`、`FileVo`、`Folder` | 文件相关 |
| `com.insight.utils.pojo.message` | `InsightMessage`、`Log`、`Schedule`、`SmsCode` | 消息/日志/短信 |
| `com.insight.utils.pojo.user` | `User`、`UserBase`、`UserDto`、`ContactInfo`、`MemberDto` | 用户模型 |
| `com.insight.utils.pojo.wechat` | `WechatToken`、`WechatUser` | 微信返回模型 |

---

## 4. 快速接入

### 4.1 Spring Boot 扫描

`ContextHolder`、`JsonConfig`、`IDGenderConfig`、`LockHandler`、`Generator`、`EnvUtil` 都是 Spring 组件，需要确保被扫描到：

```java
@SpringBootApplication(scanBasePackages = {
        "com.your.app",
        "com.insight.utils"
})
public class Application {
}
```

### 4.2 Redis

Redis 工具类依赖容器中的 `StringRedisTemplate`：

```java
@Configuration
public class RedisConfig {
    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
        return new StringRedisTemplate(factory);
    }
}
```

> `KeyOps`、`StringOps`、`HashOps`、`SetOps`、`ZsetOps`、`LockHandler` 通过 `KeyOps.redis()` 在首次使用时从 `ContextHolder` 获取 `StringRedisTemplate`，不需要在类加载阶段初始化；请确保首次调用前 Spring 容器已就绪。
> `ContextHolder.clear()` 后缓存会自动失效，再次调用时会按当前上下文重新获取，上下文为空则抛出 `BusinessException`。
> `Generator` 为 Spring 组件，请在业务代码中注入使用；其构造时要从 Redis 加载 `Config:GarbleSet`（无效时会重新生成），初始化阶段需保证 Redis 可用。

### 4.3 雪花 ID

```yaml
snowflake:
  machine-id: 1
```

`machine-id` 取值范围 `0-63`。

### 4.4 AES 密钥

`AesEncryptor` 无参构造从环境变量读取 `AES_KEY`，值为 **Base64 编码的 16/24/32 字节密钥**：

```bash
export AES_KEY="$(openssl rand -base64 16)"
```

### 4.5 MyBatis 类型处理器

如果实体使用 JSON 字段，可按需继承 `JsonTypeHandler` / `ArrayTypeHandler`，见 [第 17 节](#17-mybatis-类型处理器)。

### 4.6 读取配置项 EnvUtil

`EnvUtil` 是 `EnvironmentAware` 组件，可直接读取 `application.yml`、环境变量、启动参数中的配置：

```java
@Service
public class DemoService {

    private final EnvUtil envUtil;

    public DemoService(EnvUtil envUtil) {
        this.envUtil = envUtil;
    }

    public String getUploadDir() {
        return envUtil.getValue("app.upload-dir");
    }
}
```

---

## 5. Json 工具

`com.insight.utils.Json` 基于 Jackson 3，统一使用 `uuuu-MM-dd`、`uuuu-MM-dd HH:mm:ss`、`HH:mm:ss` 格式处理 `LocalDate`、`LocalDateTime`、`LocalTime`。

### 5.1 对象与 JSON

```java
User user = new User();
user.setId(1L);
user.setName("Tom");

String json = Json.toJson(user);
User bean = Json.toBean(json, User.class);
String pretty = Json.toPrettyJson(user);
```

### 5.2 集合、Map

```java
// jsonArray / jsonObject 均为 JSON 字符串
List<User> users = Json.toList(jsonArray, User.class);
Map<String, Object> map = Json.toMap(jsonObject);
TreeMap<String, Object> treeMap = Json.toTreeMap(jsonObject);
Map<String, String> stringMap = Json.toStringValueMap(jsonObject);
```

> `toList` 要求 JSON 以 `[` 开头；`toMap` / `toTreeMap` / `toStringValueMap` 要求以 `{` 开头。
> `toList(Object, Class)` / `toMap(Object)` / `toTreeMap(Object)` / `toStringValueMap(Object)` 会先把对象序列化为 JSON 再解析。
> `toStringValueMap` 适用于扁平对象（如表单参数），嵌套对象/集合请先自行转换。

### 5.3 从对象直接转换

```java
User copy = Json.toBean(source, User.class);
List<User> list = Json.toList(sourceList, User.class);
Map<String, Object> map = Json.toMap(source);
```

### 5.4 Base64 / Token

```java
String base64 = Json.toBase64(user);
User user2 = Json.toBeanFromBase64(base64, User.class);

TokenKey tokenKey = Json.toToken(tokenBase64);
```

### 5.5 读取字段

```java
String name = Json.getValue(json, "name", String.class);
List<String> tags = Json.getListValue(json, "tags", String.class);
Object raw = Json.getValue(json, "name");
```

### 5.6 注意

- `Json.toJson(String)` 会**原样返回字符串**，不会再加引号或转义。这是为了兼容 Redis 中直接存储的字符串值。
- `Json.toBean(json, String.class)` 同样原样返回 `json`。
- 非对象 JSON 传给 `toBean` 时，若解析失败会返回 `null`，不会抛出业务异常；以 `{` 开头的非法 JSON 会抛出 `BusinessException`。

---

## 6. DateTime 日期时间

### 6.1 常量

```java
DateTime.DATE_PATTERN;      // uuuu-MM-dd
DateTime.DATETIME_PATTERN;  // uuuu-MM-dd HH:mm:ss
DateTime.TIME_PATTERN;      // HH:mm:ss
DateTime.DATE_FORMATTER;
DateTime.DATETIME_FORMATTER;
DateTime.TIME_FORMATTER;
```

### 6.2 格式化

```java
String today = DateTime.formatCurrentDate();
String now = DateTime.formatCurrentTime();
String custom = DateTime.formatCurrentTime("uuuuMMddHHmmss");

String date = DateTime.formatDate(LocalDate.now(), "uuuu-MM-dd");
String time = DateTime.formatDateTime(LocalDateTime.now(), "uuuu-MM-dd HH:mm:ss");
String normalized = DateTime.formatDateTime("2026/12/12 10:30");
```

### 6.3 解析

```java
LocalDate date = DateTime.parseDate("2026-12-12");
LocalDate date2 = DateTime.parseDate("2026/12/12", "uuuu/MM/dd");

LocalDateTime time = DateTime.parseDateTime("2026-12-12 10:30:00");
LocalDateTime time2 = DateTime.parseDateTime("2026/12/12 10:30", "uuuu/MM/dd HH:mm");
```

### 6.4 任意格式解析

`autoParseDateTime` 会先把非数字字符统一替换为 `/`，再按内置格式匹配，适合处理前端传来的多种日期格式：

```java
DateTime.autoParseDateTime("2026-12-12 10:30:00");
DateTime.autoParseDateTime("2026/12/12 10:30");
DateTime.autoParseDateTime("2026-12-12T10:30:00");
DateTime.autoParseDate("2026-12-12");
```

### 6.5 日期计算

```java
LocalDate lastWeek = DateTime.getDate(-7);
LocalDateTime after30s = DateTime.getTime(30);

int week = DateTime.getWeek();                 // 0=周日
long days = DateTime.getDiffDays(start, end);
long seconds = DateTime.getDifference(start, end);
long monthDays = DateTime.getCurrentMonthDays();
Long remain = DateTime.getRemainSeconds(endTime);          // 距 endTime 的剩余秒数
LocalDate weekMonday = DateTime.getWeeksOfYeay("2026", 10);  // 2026 年第 10 周的周一
```

> `getWeeksOfYeay` 以包含 1 月 1 日的那一周作为第 1 周，并返回该周周一。因此当 1 月 1 日不是周一时，第 1 周可能从上一年 12 月开始（例如 `getWeeksOfYeay("2023", 1)` 返回 `2022-12-26`）。

---

## 7. Util 通用工具

### 7.1 字符串与集合

```java
Util.isEmpty("");                 // true
Util.isNotEmpty("abc");           // true
Util.isEmpty(List.of());          // true
Util.hasAnyEmpty(list);           // 集合为空或含 null

List<Integer> ints = Util.toIntList("1, 2, 3");
List<Long> longs = Util.toLongList("1,2,3");
List<String> strings = Util.toStringList("a,b,c");

List<List<User>> groups = Util.splitList(users, 100);
```

### 7.2 随机与 UUID

```java
String uuid = Util.uuid();
String code = Util.randomString(6); // 1-8 位纯数字
int random = Util.getRandom(100);   // 0-100
```

### 7.3 命名转换 / 十六进制

```java
Util.camelToUnderScore("userName");   // user_name
Util.underScoreToCamel("user_name");  // userName

byte[] bytes = Util.hexStringToByteArray("0A0B");
String hex = Util.byteArrayToHexString(bytes); // 0A0B
```

### 7.4 金额转换

```java
Util.convertAmountToCn(new BigDecimal("1234.56"));
// 壹仟贰佰叁拾肆元伍角陆分

Util.convertAmountToCn(123456L);      // 参数为分
Util.convertAmountToCn(123456L, 1);   // 到元补整
```

### 7.5 文件与摘要

```java
Long size = Util.getFileSize("/data/a.pdf");
String hash = Util.getFileHash("/data/a.pdf"); // 抛出 IOException / NoSuchAlgorithmException

Util.md5("abc");
Util.sha("abc");   // SHA-256
Util.sha1("abc");
```

### 7.6 富文本

```java
String text = Util.cleanRichText(html); // 仅保留纯文本
String safeHtml = Util.rich2Text(html); // 保留 b/i/u/img/table 等安全标签
```

### 7.7 其他

```java
String id = Util.flushLeft(7, 4); // 0007
Map<String, String> map = Util.fix("a=1&b=2", "&");
String matched = Util.getMatcher("(\\d+)", "abc123", 1); // 123

// 集合判断
boolean duplicate = Util.isDuplicate(list1, list2);
boolean equal = Util.equalIgnoreOrder(list1, list2);

// 数值判断
boolean zero = Util.isZero(new BigDecimal("0"));
boolean positive = Util.isPositive(new BigDecimal("1.2"));
boolean negative = Util.isNegative(new BigDecimal("-1.2"));
Integer min = Util.getMin(3, 1, 2);   // 1
Integer max = Util.getMax(3, 1, 2);   // 3

// 其他
Map<String, String> objectMap = Util.objectToMap(user);
Map<String, Object> single = Util.generateMap("id", 1L);
int count = Util.getCharCount("a,b,c", ','); // 2
List<String> parts = Util.toStringList("a|b|c", "\\|");
```

---

## 8. Base64 编解码

`com.insight.utils.common.Base64Encryptor` 基于 JDK `Base64`。

```java
// 字符串
String encoded = Base64Encryptor.encode("hello");
String decoded = Base64Encryptor.decodeToString(encoded);

// 字节数组
String encodedBytes = Base64Encryptor.encode(bytes);
byte[] decodedBytes = Base64Encryptor.decode(encodedBytes);

// URL 安全
String url = Base64Encryptor.encodeUrl("https://example.com?a=1");
String rawUrl = Base64Encryptor.decodeUrl(url);

// MIME
String mime = Base64Encryptor.encodeMime("...");
String rawMime = Base64Encryptor.decodeMime(mime);
```

### 8.1 Java 对象序列化

```java
String base64 = Base64Encryptor.encode(user);
User user2 = (User) Base64Encryptor.decodeToObject(base64);
```

> 反序列化使用 `ObjectInputFilter` 白名单，仅允许：
> `java.lang.*`、`java.util.*`、`java.time.*`、`java.math.*`、`java.sql.*`、`com.insight.*` 以及数组/基本类型。
> 自定义类如果不在 `com.insight` 包下，需要在白名单中补充。

---

## 9. AES / 3DES 加解密

### 9.1 AesEncryptor（推荐）

`AesEncryptor` 使用 **AES/GCM/NoPadding**，IV 12 字节，Tag 128 位。密文格式为 `Base64(IV + CipherText)`。

```java
// 方式一：从环境变量 AES_KEY 读取（Base64 编码的 16/24/32 字节密钥）
AesEncryptor aes = new AesEncryptor();
String cipher = aes.encrypt("hello");
String plain = aes.decrypt(cipher);

// 方式二：显式传入 Base64 密钥
AesEncryptor aes2 = new AesEncryptor("MDEyMzQ1Njc4OWFiY2RlZg==");
```

生成密钥：

```bash
# 16 字节
export AES_KEY="$(openssl rand -base64 16)"
```

> 注意：`AesEncryptor` 的构造参数是 **Base64 字符串**，不是原始密钥。
> 旧版本中的 `AesUtil` 已删除，新项目请统一使用 `AesEncryptor`。

### 9.2 Des3Encryptor

`Des3Encryptor` 使用 **DESede/ECB/PKCS5Padding**，密钥必须为 **24 字节**。

```java
Des3Encryptor des = new Des3Encryptor("123456789012345678901234");

byte[] cipherBytes = des.encrypt("hello");
String plain = des.decrypt(cipherBytes);

// 字符串形式：Base64 密文
String base64 = java.util.Base64.getEncoder().encodeToString(cipherBytes);
String plain2 = des.decrypt(base64);
```

也可以使用 `encrypt(String transformation, byte[] bytes)` / `decrypt(String transformation, byte[] bytes)` 指定转换模式，但工具类没有额外管理 IV：

```java
byte[] cipher = des.encrypt("DESede/CBC/PKCS5Padding", bytes);
```

> 默认 `DESede/ECB/PKCS5Padding` 可直接往返；若改用 CBC，需要自行生成并保存 IV，并保证加解密使用同一个 IV，否则无法解密。
> 若线上存在旧 DES 密文，需要保留旧实现做一次性迁移，不能直接用 DESede 解密。

---

## 10. Excel 导入导出

`com.insight.utils.excel.ExcelHelper` 支持 `.xls` 与 `.xlsx`，支持继承字段、枚举、`LocalDate`、`LocalTime`、`LocalDateTime`、`Date`、`BigDecimal`、布尔及常见数字类型。

### 10.1 列注解 `@ColumnName`

```java
public class UserRow {

    @ColumnName("用户ID")
    private Long id;

    @ColumnName(value = "姓名", polic = ColumnName.Policy.Required)
    private String name;

    @ColumnName(value = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @ColumnName(value = "内部字段", polic = ColumnName.Policy.Ignorable)
    private String internal;
}
```

`Policy` 说明：

| 策略 | 说明 |
|---|---|
| `None` | 默认，正常导入导出 |
| `Required` | `verifyColumns` 校验时，Sheet 必须包含该列 |
| `Ignorable` | 导出时忽略该字段 |

> 注解属性名是 `polic`（不是 `policy`），与源码保持一致。

> **注意**：`@ColumnName.dateFormat` 的默认值是 `yyyy-MM-dd`。一旦给 `LocalDateTime`、`LocalTime` 等时间字段添加了 `@ColumnName` 却没有显式指定 `dateFormat`，就会用 `yyyy-MM-dd` 覆盖类型默认格式，导出 `LocalTime` 时甚至抛 `UnsupportedTemporalTypeException`。因此时间字段请始终显式写出 `dateFormat`。

### 10.2 导出到文件

```java
List<UserRow> rows = getUserRows();

ExcelHelper helper = new ExcelHelper(); // 默认 xlsx
String path = helper.exportFile("/data/export", "users", rows, "用户列表");
// 返回 /data/export/users.xlsx，目录不存在会自动创建
```

指定版本：

```java
ExcelHelper xls = new ExcelHelper(ExcelVer.XLS);  // .xls
ExcelHelper xlsx = new ExcelHelper(ExcelVer.XLSX); // .xlsx
```

### 10.3 导出到流

```java
// 方式一：先创建 Sheet，再取 ByteArrayOutputStream
helper.createSheet(rows, "用户列表");
ByteArrayOutputStream out = helper.exportStream();
byte[] bytes = out.toByteArray();

// 方式二：exportStream(list, sheetName) 返回的是 OutputStream
OutputStream stream = helper.exportStream(rows, "用户列表");
```

### 10.4 导入

```java
ExcelHelper helper = new ExcelHelper("/data/import/users.xlsx");

// 判断 Sheet 是否存在
boolean exists = helper.sheetIsExist("Sheet1");
boolean exists0 = helper.sheetIsExist(0);

// 校验必需列（按类型上的 @ColumnName(polic = Required)）
if (!helper.verifyColumns(0, UserRow.class)) {
    throw new BusinessException("Excel 缺少必需列");
}

// 也可以直接校验指定列名，多个列名用逗号分隔
boolean ok = helper.verifyColumns(0, "用户ID,姓名");

List<UserRow> rows = helper.importSheet(UserRow.class);

// 也可按 Sheet 名称/下标导入
List<UserRow> sheet2 = helper.importSheet("Sheet2", UserRow.class);
List<UserRow> first = helper.importSheet(0, UserRow.class);
```

也支持字节数组和输入流：

```java
ExcelHelper fromBytes = new ExcelHelper(bytes);
ExcelHelper fromStream = new ExcelHelper(inputStream);
```

### 10.5 生成导入模板

```java
ExcelHelper helper = new ExcelHelper();
helper.createTemplate("用户导入", UserRow.class);
helper.exportFile("/data/template", "user-template");
```

### 10.6 自定义 Sheet

```java
helper.createSheet(rows, "用户列表");
helper.exportFile("/data/export", "users");
```

### 10.7 注意事项

- 导入时，表头会按 `@ColumnName.value()` 或字段名匹配。
- 枚举按文本导入导出，例如 `GREEN`。
- 未加 `@ColumnName` 时，类型默认格式为：`LocalTime` → `HH:mm:ss`，`LocalDate` → `yyyy-MM-dd`，`LocalDateTime` / `Date` → `yyyy-MM-dd HH:mm:ss`。
- 给时间字段加 `@ColumnName` 时务必显式指定 `dateFormat`，否则会使用注解默认值 `yyyy-MM-dd`。
- Excel 数值单元格使用 `double` 存储，超过 `2^53` 的整数或高精度小数可能丢失精度。此类字段建议在 Excel DTO 中使用 `String`，或在业务层自行转换。

---

## 11. HTTP 工具

### 11.1 HttpClient（返回原始字符串/字节）

`HttpClient` 是线程安全的单例封装，默认配置：

- 连接超时：10 秒
- Socket 超时：30 秒
- 从连接池获取连接超时：5 秒
- 不自动重定向
- 每路由最大连接 500，总连接 5000

```java
String body = HttpClient.get("https://api.example.com/users");

Map<String, String> headers = Map.of("Authorization", "Bearer xxx");
String body2 = HttpClient.get(url, headers);
String body3 = HttpClient.get(url, headers, "UTF-8");
```

POST JSON：

```java
String result = HttpClient.postJson("https://api.example.com/users", user);
String result2 = HttpClient.postJson(url, headers, user);
```

POST 表单：

```java
Map<String, String> form = Map.of("username", "tom", "password", "123456");
String result = HttpClient.post("https://api.example.com/login", form);
String result2 = HttpClient.post(url, headers, form, "UTF-8", "UTF-8");
```

上传文件：

```java
String result = HttpClient.postFormData(
        url,
        headers,
        Map.of("name", "合同"),
        "file",
        new File("/data/contract.pdf")
);
```

下载文件：

```java
byte[] bytes = HttpClient.getByteFromUrl("https://example.com/a.png");
```

构造 URL：

```java
SortedMap<String, Object> params = new TreeMap<>();
params.put("q", "java");
params.put("page", 1);
String url = HttpClient.buildUrl("https://api.example.com/search", params);
// https://api.example.com/search?page=1&q=java
```

### 11.2 HttpUtil（返回类型化对象）

`HttpUtil` 会通过 `Json.toBean` 把响应转换为指定类型；响应为纯文本时可传 `String.class`。

```java
User user = HttpUtil.get("https://api.example.com/users/1", User.class);

User created = HttpUtil.post("https://api.example.com/users", user, User.class);

Map<String, String> headers = Map.of("Content-Type", "application/json");
User updated = HttpUtil.put(url, user, headers, User.class);

HttpUtil.delete(url, null, User.class);

// 纯文本响应
String text = HttpUtil.get(url, String.class);
```

`post` 会根据 `Content-Type` 自动选择请求体格式：

- `application/json` 或未设置：JSON
- `multipart/form-data`：表单 + 文本字段
- `application/x-www-form-urlencoded`：URL 编码表单
- 其他 `Content-Type`：当请求体非空时抛出 `BusinessException`，不会静默丢弃请求体

> `Content-Type` 判断大小写不敏感。multipart / urlencoded 请求体必须能转换为 JSON 对象（如 `Map` 或实体对象）。
> `put` / `delete` 默认发送 JSON 请求体。
> `HttpUtil` 复用 `HttpClient.getHttpClient()` 的单例连接池，遵循连接超时 10 秒 / Socket 超时 30 秒 / 连接池获取超时 5 秒，且**不自动跟随 3xx 重定向**。

---

## 12. Redis 工具

所有 Redis 操作基于 `StringRedisTemplate`，值会通过 `Json` 序列化。

### 12.1 KeyOps

```java
KeyOps.hasKey("user:1");
KeyOps.delete("user:1");

long expire = KeyOps.getExpire("user:1"); // 秒，-2 表示不存在
KeyOps.setExpire("user:1", 1, TimeUnit.HOURS);
KeyOps.changeExpire("user:1", -60); // 减少 60 秒

// 执行 Redis Lua 脚本
DefaultRedisScript<Long> script = new DefaultRedisScript<>("return 1", Long.class);
Long result = KeyOps.execute(script, List.of("user:1"), "arg1");
```

> `setExpire` 的时间长度 `<= 0` 时删除该键；`changeExpire` 修改后的剩余时间 `<= 0` 时同样删除该键。

### 12.2 StringOps

```java
StringOps.set("user:1", user);
StringOps.set("user:1", user, 3600L);                 // 秒
StringOps.set("user:1", user, 1L, TimeUnit.HOURS);    // 指定单位

User user = StringOps.get("user:1", User.class);
String raw = StringOps.get("user:1");

Boolean ok = StringOps.setIfAbsent("lock:key", "1", 30); // 30 秒
Boolean ok2 = StringOps.setIfPresent("user:1", user);

Long count = StringOps.increment("counter");
Long ttlCount = StringOps.increment("counter:ttl", 60); // 60 秒过期
```

> `StringOps.set(key, value)` 的 `time` 为 `null`、0 或负数时不设置过期时间；`StringOps.increment(key, ttl)` 的 `ttl` 小于等于 0 时同样不设置过期时间。

### 12.3 HashOps

```java
HashOps.put("user:1", "name", "Tom");
HashOps.put("user:1", "profile", user);

String name = HashOps.get("user:1", "name");
User profile = HashOps.get("user:1", "profile", User.class);

Map<Object, Object> all = HashOps.entries("user:1");
User user = HashOps.entries("user:1", User.class);

List<String> fields = HashOps.keys("user:1");
List<User> values = HashOps.values("user:1", User.class);

HashOps.putAll("user:1", user); // 对象字段逐项写入，嵌套值会序列化为 JSON
HashOps.delete("user:1", "name");
HashOps.increment("user:1", "loginCount");
```

> `HashOps.entries(key)` 会去除字符串值首尾空白，并自动识别以 `{` / `[` 开头且合法的 JSON 对象/数组并反序列化为 `Map` / `List`；非法 JSON 字符串按去除首尾空白后的原字符串保留。`HashOps.entries(key, type)` 与 `HashOps.values(key, type)` 均基于 `HashOps.entries(key)` 的解析结果进行类型转换。

### 12.4 SetOps

```java
SetOps.add("tags", "java");
SetOps.add("tags", "spring");

List<String> tags = SetOps.members("tags");
SetOps.remove("tags", "java");
```

### 12.5 ZsetOps

```java
ZsetOps.add("rank", "Tom");
ZsetOps.incrementScore("rank", "Tom");

List<String> all = ZsetOps.range("rank");
List<String> top10 = ZsetOps.range("rank", 0L, 9L);
List<String> reverseTop10 = ZsetOps.reverseRange("rank", 0L, 9L);

Double score = ZsetOps.score("rank", "Tom");
Long rank = ZsetOps.rank("rank", "Tom");

ZsetOps.remove("rank", "Tom");
```

> `add` / `incrementScore` 内部每次增减 `0.001`，适合做轻量热度排序。
> `range` / `reverseRange` 的 `start`、`end` 与 Redis `ZRANGE` 一致，支持负数下标（如 `end = -1` 表示最后一个元素）；任一参数为 `null` 或非负区间 `start > end` 时返回空列表。

### 12.6 分布式锁 LockHandler

`LockHandler` 是 Spring Bean，请注入使用。

```java
@Autowired
private LockHandler lockHandler;

public void doSomething() {
    LockParam param = new LockParam("order:1");
    if (!lockHandler.tryLock(param)) {
        throw new BusinessException("获取锁失败");
    }

    try {
        // 业务逻辑
    } finally {
        lockHandler.releaseLock(param);
    }
}
```

参数说明：

```java
// timeout: 获取锁超时时间（毫秒）
// tryInterval: 重试间隔（毫秒）
// expire: 锁过期时间（毫秒）
boolean locked = lockHandler.tryLock(param, 3000, 100, 30000);
```

默认值：

- 获取锁超时：3 秒
- 重试间隔：100 毫秒
- 锁过期：30 秒

> `timeout < 0`、`tryInterval <= 0` 或 `expire <= 0` 时抛出 `IllegalArgumentException`；锁名为空或锁值为空时 `tryLock` 返回 `false`。
> `releaseLock` 会忽略 `param` 为空、锁名为空或锁值为空的情况。
> 释放锁使用 Lua 脚本校验 `value`，避免误删其他实例持有的锁。

### 12.7 流水号 Generator

`Generator` 是 Spring 组件，需通过构造器或字段注入后使用：

```java
@Service
public class OrderService {
    private final Generator generator;

    public OrderService(Generator generator) {
        this.generator = generator;
    }

    public String createCode() {
        // 默认加密流水号
        String code = generator.newCode("yyyyMMdd#4", "ORDER");
        // 例：202612120001 的混淆结果

        // 不加密流水号
        String code2 = generator.newCode("yyyyMMdd#6", "ORDER", false);
        // 例：20261212000001

        return code;
    }
}
```

格式说明：

- 日期占位：`yyyy`、`yy`、`MM`、`dd`
- 流水号占位：`#l`，`l` 为流水号位数，范围 **2-8**
- `group` 用于区分不同业务序列
- `isEncrypt` 默认 `true`，会对流水号做混淆

> 格式非法、获取锁失败或流水号达到位数上限时抛出 `BusinessException`。
> 流水号计数器存储在 Redis 的 `CodeGroup:{group}` 中：非加密模式从 `1` 开始递增，加密模式首次随机初始化；达到 `10^l` 上限后抛出“流水号已用尽”。
> 混淆映射存储在 `Config:GarbleSet`，必须是 `00`-`99` 的 100 个不重复值；缺失或不完整时构造 `Generator` 会重新生成并写回 Redis，多实例部署请确保共享同一份配置。

---

## 13. 统一响应 Reply / ReplyHelper

`Reply` 是统一响应体，包含 `code`、`message`、`data`、`option`，并提供 `getSuccess()`。

### 13.1 成功响应

```java
Reply ok = ReplyHelper.success();
Reply ok2 = ReplyHelper.success(data);
Reply ok3 = ReplyHelper.success(data, "操作成功");
Reply ok4 = ReplyHelper.success(data, option);
Reply created = ReplyHelper.created(data); // 201
Reply empty = ReplyHelper.resultIsEmpty();  // 200 + 空数组
```

### 13.2 失败响应

```java
Reply fail = ReplyHelper.fail();
Reply fail2 = ReplyHelper.fail("参数错误");
Reply fail3 = ReplyHelper.fail(430, "无效参数");
Reply error = ReplyHelper.error(requestId);
Reply error2 = ReplyHelper.error(requestId, "服务器繁忙");
```

常用快捷方法：

```java
ReplyHelper.notExist("用户不存在");       // 414
ReplyHelper.accountExist();              // 412
ReplyHelper.invalidAccount();            // 411
ReplyHelper.invalidPassword();           // 420
ReplyHelper.invalidCode();               // 423
ReplyHelper.invalidParam();              // 430
ReplyHelper.invalidPhone();              // 431
ReplyHelper.invalidEmail();              // 432
ReplyHelper.isMultiTenant(data);         // 426
```

### 13.3 读取 data / option

```java
Reply reply = ReplyHelper.success(data);
if (reply.getSuccess()) {
    User user = reply.getBeanFromData(User.class);
    List<User> users = reply.getListFromData(User.class);
    User option = reply.getBeanFromOption(User.class);
}
```

---

## 14. 雪花 ID

`SnowflakeCreator` 生成 64 位有序 ID：

`| 0 | timestamp(41) | machineId(6) | sequence(12) | subId(4) |`

```java
SnowflakeCreator creator = new SnowflakeCreator(1L);
Long id = creator.nextId(0L);
```

- `machineId`：`0-63`
- `subId`：`0-15`
- `nextId` 为 `synchronized`，单实例内线程安全

Spring Boot 中可直接注入：

```java
@Autowired
private SnowflakeCreator snowflakeCreator;

Long id = snowflakeCreator.nextId(1L);
```

配置：

```yaml
snowflake:
  machine-id: 1
```

---

## 15. 身份证校验

```java
IDValidator.isValidIdcard(idcard);         // 自动识别 15/18 位
IDValidator.validate18Idcard(idcard18);    // 仅 18 位
IDValidator.validate15Idcard(idcard15);    // 仅 15 位
String idcard18 = IDValidator.convertIdcarBy15bit(idcard15);
```

校验内容包括：

- 省份代码
- 出生日期合法性
- 18 位校验码

---

## 16. 微信用户信息

```java
WechatUser user = WechatHelper.getUserInfo(code, appId, secret);
```

- `code`：微信授权码
- `appId`：公众号/开放平台 AppID
- `secret`：AppSecret

内部流程：

1. 调用 `sns/oauth2/access_token` 获取 `openid` / `access_token`
2. 调用 `sns/userinfo` 获取用户信息

失败时抛出 `BusinessException`，不会在异常信息中输出 `secret` / `code`。

---

## 17. MyBatis 类型处理器

### 17.1 JSON 字段

`JsonTypeHandler<T>` 把对象序列化为 JSON 字符串写入数据库，读取时反序列化。

```java
public class UserExtJsonTypeHandler extends JsonTypeHandler<UserExt> {
    public UserExtJsonTypeHandler() {
        super(UserExt.class);
    }
}
```

Mapper XML：

```xml
<resultMap id="UserMap" type="com.example.User">
    <result column="ext" property="ext"
            typeHandler="com.example.UserExtJsonTypeHandler"/>
</resultMap>
```

### 17.2 集合字段

`ArrayTypeHandler<T>` 把 `List<T>` 序列化为 JSON 数组。

```java
public class StringListTypeHandler extends ArrayTypeHandler<String> {
    public StringListTypeHandler() {
        super(String.class);
    }
}
```

```xml
<result column="tags" property="tags"
        typeHandler="com.example.StringListTypeHandler"/>
```

> 也可以直接在 MyBatis 配置中注册 TypeHandler，或使用 `@MappedTypes` / `@MappedJdbcTypes` 注解。

---

## 18. POJO 基类与分页

### 18.1 BaseXo

所有 VO/DTO 可继承 `BaseXo`：

```java
public class UserDto extends BaseXo {
    private Long id;
    private String name;
}
```

提供：

```java
User other = dto.convert(User.class);
Map<String, Object> map = dto.toMap();
TreeMap<String, Object> treeMap = dto.toTreeMap();
String json = dto.toString();
```

`BaseXo` 实现了 `Serializable`，可直接用于 Redis / Session 存储。

### 18.2 Search 分页参数

`Search` 继承 `BaseXo`，用于列表查询：

```java
@PostMapping("/users")
public Reply list(@RequestBody Search search) {
    int pageNum = search.getPageNum();
    int pageSize = search.getPageSize();
    int offset = search.getOffset();
    String orderBy = search.getOrderBy();
    // ...
}
```

默认与边界：

| 方法 | 说明 |
|---|---|
| `getPageNum()` | 默认 1，最大 10000 |
| `getPageSize()` | 默认 10，范围 1-10000 |
| `getOffset()` | 优先使用显式 `offset`（>=0），否则 `(pageNum-1)*pageSize` |
| `getOrderBy()` | 默认 `id desc`，支持多字段、`asc/desc`、驼峰转下划线 |

`orderBy` 示例：

```text
createTime desc, id asc  ->  create_time desc, id asc
ID                       ->  id
```

非法 `orderBy` 会回退为 `id desc`。

常用字段：

```java
search.setId(id);
search.setTenantId(tenantId);
search.setOrgId(orgId);
search.setOwnerId(ownerId);
search.setKeyword("java");
search.setStatus(1);
search.setInvalid(false);
search.setStartDate(LocalDate.now().minusDays(7));
search.setEndDate(LocalDate.now());
search.setStringSet(List.of("A", "B"));
search.setLongSet(List.of(1L, 2L));
search.setPageNum(1);
search.setPageSize(20);
search.setOrderBy("createTime desc");
```

---

## 19. 注意事项与约定

1. **Jackson 3 包名**
   - databind：`tools.jackson.*`
   - 注解：`com.fasterxml.jackson.annotation.*`
2. **`Json.toJson(String)` 原样返回**
   - 不会对字符串加引号或转义。
   - 因此 `Json.toBase64(String)` 编码的是原始字符串，不是 JSON 字符串字面量。
3. **Redis 工具依赖 Spring 上下文**
   - `KeyOps`、`StringOps`、`HashOps`、`SetOps`、`ZsetOps`、`LockHandler` 通过 `KeyOps.redis()` 在首次使用时从 `ContextHolder` 获取 `StringRedisTemplate`，不需要在类加载阶段初始化。
   - 请确保首次调用前 Spring 容器已就绪；`ContextHolder.clear()` 后再次调用会按当前上下文重新获取，上下文为空时抛出 `BusinessException`。
   - `Generator` 为 Spring 组件，请在业务代码中注入使用；其构造时需从 Redis 加载乱序码集合，请保证 Redis 可用。
4. **AES 密钥格式**
   - `AesEncryptor` 构造参数是无参环境变量 `AES_KEY` 或显式 Base64 字符串。
   - 密钥解码后必须是 16/24/32 字节。
   - 旧 `AesUtil` 已删除，请迁移到 `AesEncryptor`。
5. **3DES 密钥长度**
   - `Des3Encryptor` 只接受 24 字节密钥。
   - 旧 DES 密文需要单独迁移。
6. **Base64 对象反序列化白名单**
   - 仅允许 `java.lang`、`java.util`、`java.time`、`java.math`、`java.sql`、`com.insight` 包下的类。
   - 自定义类需要扩展白名单。
7. **Excel 精度**
   - Excel 数值单元格本质是 `double`，超过 `2^53` 的整数或高精度小数可能丢失精度。
   - 大整数 ID / 高精度金额建议使用 `String` 字段或业务层转换。
8. **对象输出中的 Long**
   - 如果 Spring Boot 扫描到 `JsonConfig`，全局 Jackson 会把 `Long` / `long` 序列化为字符串，避免前端 JavaScript 精度丢失。
   - 日期统一输出为 `uuuu-MM-dd HH:mm:ss` / `uuuu-MM-dd` / `HH:mm:ss`。
9. **线程安全**
   - 工具类均为无状态静态方法。
   - `KeyOps` 的 `StringRedisTemplate` 缓存按 `ApplicationContext` 隔离，上下文变化时会自动重新获取。
   - `DateTimeFormatter` 常量线程安全。
   - `SnowflakeCreator.nextId` 使用 `synchronized`。

---

## 20. 构建与测试

```bash
# 编译
mvn clean compile

# 安装到本地仓库
mvn clean install

# 运行测试
mvn test
```

项目要求 JDK 17：

```bash
java -version
```

> 单元测试通过 Mockito 模拟 `StringRedisTemplate`，运行 `mvn test` 不需要本地 Redis。

---

## License

请参见项目根目录下的 [LICENSE](LICENSE)。
