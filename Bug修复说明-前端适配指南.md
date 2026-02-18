# Bug 修复说明 - 前端适配指南

## 更新时间
2026-02-18 23:30（最新，第二轮修复）

---

## 第一轮修复（2026-02-18 上午）

### Bug 1: 分页 total 永远为 0
**影响接口**：
- `GET /api/attraction/list` - 景点列表
- `GET /api/favorite/{userId}/list` - 用户收藏列表

**修复内容**：后端添加了 MyBatis-Plus 分页插件配置

**前端是否需要修改**：不需要

**修复效果**：
```json
// 修复前
{ "data": { "records": [...], "total": 0 } }

// 修复后
{ "data": { "records": [...], "total": 51 } }
```

---

### Bug 2: 城市名称 N+1 查询（性能）
**影响接口**：`GET /api/attraction/list`

**修复内容**：城市名称从 N 次单独查询改为 1 次批量查询

**前端是否需要修改**：不需要（接口更快了，格式不变）

---

### Bug 3: 应用启动失败
**修复内容**：添加了缺失的 Maven 依赖

**前端是否需要修改**：不需要

---

### Bug 4: 城市详情缺少景点列表
**影响接口**：`GET /api/city/{cityId}`

**修复内容**：`CityResponse` 新增了 `attractions` 字段（返回前 20 个景点）

**前端是否需要修改**：需要（如城市详情页需展示景点列表）

**修复后响应格式**：
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "cityName": "北京",
    "province": "北京市",
    "description": "中国首都，历史文化名城",
    "coverImage": "https://picsum.photos/600/400?random=1",
    "hotScore": 100,
    "attractionCount": 13,
    "attractions": [
      {
        "id": 25,
        "cityId": 1,
        "cityName": "北京",
        "name": "颐和园",
        "description": "清代皇家园林",
        "images": ["https://example.com/img.jpg"],
        "tags": ["history", "scenery"],
        "rating": 4.8,
        "address": "北京市海淀区",
        "openingHours": "06:30-18:00",
        "ticketPrice": "30元",
        "viewCount": 150,
        "collectCount": 45,
        "commentCount": 30,
        "isFavorited": false
      }
    ]
  }
}
```

**前端适配代码（Vue 3）**：
```vue
<template>
  <div>
    <h1>{{ cityInfo.cityName }}</h1>
    <p>{{ cityInfo.description }}</p>

    <!-- 城市下的景点列表 -->
    <div v-if="cityInfo.attractions && cityInfo.attractions.length > 0">
      <h2>热门景点</h2>
      <div v-for="attraction in cityInfo.attractions" :key="attraction.id"
           @click="$router.push(`/attraction/${attraction.id}`)">
        <img :src="attraction.images[0]" :alt="attraction.name" />
        <h3>{{ attraction.name }}</h3>
        <span>评分：{{ attraction.rating }}</span>
        <span v-for="tag in attraction.tags" :key="tag">{{ tag }}</span>
      </div>

      <button v-if="cityInfo.attractionCount > 20"
              @click="$router.push(`/attraction/list?cityId=${cityInfo.id}`)">
        查看全部 {{ cityInfo.attractionCount }} 个景点
      </button>
    </div>
  </div>
</template>
```

---

## 第二轮修复（2026-02-18 晚上，第二部分功能审查）

### Bug 5: @PathVariable 缺少显式参数名（致命 Bug）
**影响接口**（修复前全部返回 500）：
- `GET /api/city/{cityId}` - 城市详情
- `GET /api/user/info/{userId}` - 获取用户信息
- `PUT /api/user/info/{userId}` - 更新用户信息
- `GET /api/user/preference/{userId}` - 获取用户偏好
- `POST /api/user/preference/{userId}` - 设置用户偏好
- `GET /api/user/preference/{userId}/exists` - 检查是否设置偏好
- `POST /api/favorite/{userId}` - 收藏景点
- `DELETE /api/favorite/{userId}/{favoriteId}` - 取消收藏
- `DELETE /api/favorite/{userId}/attraction/{attractionId}` - 按景点取消收藏
- `GET /api/favorite/{userId}/list` - 收藏列表
- `GET /api/favorite/{userId}/check/{attractionId}` - 检查是否已收藏

**错误现象**：
```json
{
  "code": 500,
  "message": "Name for argument of type [java.lang.Long] not specified...",
  "data": null
}
```

**根本原因**：Spring Boot 3.x + Java 21 不再自动推断 `@PathVariable` 参数名，必须显式写明，例如 `@PathVariable("userId")`

**修复内容**：修复了 4 个 Controller 中所有 `@PathVariable` 注解

**前端是否需要修改**：不需要（路径格式完全不变，修复的是服务端 Bug）

---

### Bug 6: 景点列表收藏状态 N+1 查询（性能）
**影响接口**（传 userId 时）：
- `GET /api/attraction/list?userId={userId}`
- `GET /api/attraction/recommend?userId={userId}`
- `GET /api/attraction/{id}/similar?userId={userId}`

**修复内容**：
- 修复前：对每个景点单独查询收藏状态（10 条 = 10 次 SQL）
- 修复后：一次批量查询所有景点收藏状态（10 条 = 1 次 SQL）

**前端是否需要修改**：不需要（数据格式不变，接口更快了）

---

### Bug 7: 分页 size 参数无限制
**影响接口**：`GET /api/attraction/list`

**错误现象**：传 `size=-1` 时返回全部 51 条记录，没有分页

**修复内容**：强制限制 `page >= 1`，`size` 范围 1-100，超出范围自动重置为默认值（page=1，size=10）

**前端是否需要修改**：建议检查

**注意事项**：
```javascript
// 不允许的写法（会被静默修正为 size=10）
await api.getAttractions({ size: -1 });
await api.getAttractions({ size: 9999 });

// 正确写法（每页最多 100 条）
await api.getAttractions({ page: 1, size: 20 });
```

---

### Bug 8: 景点详情返回旧的浏览次数
**影响接口**：`GET /api/attraction/{attractionId}`

**修复内容**：将增加浏览次数的操作调整到查询之前执行

**前端是否需要修改**：建议了解此变化

**说明**：
- 修复前：返回的 `viewCount` 是本次访问前的旧值（数据库已+1但返回的还是旧值）
- 修复后：返回的 `viewCount` 包含本次访问（与数据库一致）
- 影响：前端展示的浏览数会比修复前多 1，属于数据修正，无需处理

---

## 接口变更对比总表

| 接口 | 初始状态 | 当前状态 | 前端影响 |
|------|---------|---------|---------|
| `GET /api/city/hot` | 正常 | 正常 | 无影响 |
| `GET /api/city/search` | 正常 | 正常 | 无影响 |
| `GET /api/city/list` | 正常 | 正常 | 无影响 |
| `GET /api/city/{cityId}` | 500 报错 + 缺少 attractions | 正常，含 attractions | 需适配 attractions 字段展示 |
| `GET /api/attraction/list` | total=0 | total 正确，size 限制 1-100 | 不要传越界 size |
| `GET /api/attraction/{id}` | 正常 | viewCount 含本次访问 | viewCount 值会比之前多 1 |
| `GET /api/attraction/recommend` | 正常 | 更快（批量查收藏） | 无影响 |
| `GET /api/attraction/hot` | 正常 | 正常 | 无影响 |
| `GET /api/attraction/{id}/similar` | 正常 | 更快（批量查收藏） | 无影响 |
| `GET /api/user/info/{userId}` | 500 报错 | 正常 | 自动修复，无需改动 |
| `PUT /api/user/info/{userId}` | 500 报错 | 正常 | 自动修复，无需改动 |
| `GET /api/user/preference/{userId}` | 500 报错 | 正常 | 自动修复，无需改动 |
| `POST /api/user/preference/{userId}` | 500 报错 | 正常 | 自动修复，无需改动 |
| `GET /api/user/preference/{userId}/exists` | 500 报错 | 正常 | 自动修复，无需改动 |
| `POST /api/favorite/{userId}` | 500 报错 | 正常 | 自动修复，无需改动 |
| `DELETE /api/favorite/{userId}/{favoriteId}` | 500 报错 | 正常 | 自动修复，无需改动 |
| `DELETE /api/favorite/{userId}/attraction/{attractionId}` | 500 报错 | 正常 | 自动修复，无需改动 |
| `GET /api/favorite/{userId}/list` | 500 报错 | 正常 | 自动修复，无需改动 |
| `GET /api/favorite/{userId}/check/{attractionId}` | 500 报错 | 正常 | 自动修复，无需改动 |

---

## 前端需要主动改动的事项（汇总）

### 1. 城市详情页 - 展示 attractions 字段
`GET /api/city/{cityId}` 新增 `attractions` 数组（最多 20 个），参考上方代码示例。

### 2. 景点列表分页 - 勿传越界 size
`size` 有效范围 **1-100**，超出会被静默修正为 10，请勿依赖越界值获取全部数据。

### 3. 景点浏览数（轻微影响）
`viewCount` 现在包含本次访问，数值会比之前多 1，属于正常的数据修正，无需处理。

---

## 问题排查指南

### 某接口返回 500
1. 检查 URL 路径是否正确
2. 检查路径参数类型（如 userId 必须是数字）
3. 打开浏览器 F12 → Network，查看响应 body 中的 `message` 字段

### 景点列表显示"共 0 条"
1. 强制刷新（Ctrl+Shift+R）
2. 在浏览器控制台执行验证：
```javascript
fetch('http://localhost:8080/api/attraction/list?page=1&size=10')
  .then(r => r.json())
  .then(d => console.log('total:', d.data.total));
// 应输出: total: 51
```

### 城市详情页还是 500 报错
已在第二轮修复，请确认后端已重启。在浏览器控制台执行验证：
```javascript
fetch('http://localhost:8080/api/city/1')
  .then(r => r.json())
  .then(d => console.log(d.code, d.data?.cityName));
// 应输出: 200 北京
```

---

---

## 第三轮修复（2026-02-19）

> 本轮修复针对 `Bug问题搜集.md` 中记录的三个控制台报错，后端已完成修复，其中 Bug 2 和 Bug 3 需要前端配合修改。

---

### Bug 1：进入个人中心后"获取收藏列表失败：系统异常，请稍后重试"

**报错位置**：`Profile.vue:481`

**性质：后端 Bug（已修复，前端无需改动）**

**根本原因**：

Spring Boot 3.2 起做了一项重大变更：**不再自动从字节码推断方法参数名**（移除了 `LocalVariableTableParameterNameDiscoverer`）。这意味着 `@RequestParam`、`@PathVariable` 等注解如果不显式写 `name` 或 `value`，Spring 就不知道应该绑定哪个请求参数，从而抛出：

```
java.lang.IllegalArgumentException: Name for argument of type [int] not specified,
and parameter name information not found in class file either.
```

问题代码（`FavoriteController.java`）：
```java
// 修复前：@RequestParam 没有写参数名
@RequestParam(defaultValue = "1") int page,
@RequestParam(defaultValue = "10") int size
```

**修复后**：
```java
// 修复后：显式指定 name
@RequestParam(name = "page", defaultValue = "1") int page,
@RequestParam(name = "size", defaultValue = "10") int size
```

**验证结果**：
```json
// 修复前：GET /api/favorite/10/list  → 500
{ "code": 500, "message": "系统异常，请稍后重试" }

// 修复后：GET /api/favorite/10/list  → 200
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 5,
        "userId": 10,
        "attractionId": 2,
        "attractionName": "Great Wall",
        "attractionImage": "https://example.com/wall.jpg",
        "cityName": "北京",
        "createdTime": "2026-02-19T00:31:37"
      }
    ],
    "total": 1, "size": 10, "current": 1, "pages": 1
  }
}
```

---

### Bug 2：城市页面报错 `attraction.tags?.split is not a function`

**报错位置**：`CityAttractions.vue:143`，进入城市页面、点击偏好标签、切换排序时触发

**性质：前端 Bug（需要前端修改）**

**根本原因**：

后端 `AttractionResponse` 中 `tags` 字段类型是 `List<String>`，序列化为 JSON 时是一个**数组**，例如：
```json
"tags": ["历史文化", "自然风光", "古迹遗址"]
```

但前端代码把 `tags` 当成**逗号分隔的字符串**来处理，调用了 `.split()` 方法，数组没有 `.split` 方法，所以报错。

**后端返回数据示例**（已验证）：
```json
{
  "id": 30,
  "name": "长城",
  "tags": ["历史文化", "自然风光", "古迹遗址"],   ← 这是数组，不是字符串
  "rating": 4.90,
  "viewCount": 0,
  "collectCount": 0,
  "commentCount": 0
}
```

**前端需要修改的位置**：`CityAttractions.vue` 第 143 行附近

```javascript
// 修改前（错误）：把 tags 当字符串，调用 split
attraction.tags?.split(',')

// 修改后（正确）：tags 已经是数组，直接使用
attraction.tags   // 直接用，无需 split

// 如果需要展示，直接遍历数组
attraction.tags?.join('、')          // 连接成字符串展示
attraction.tags?.includes('美食')    // 判断是否包含某标签
```

**总结**：把所有 `attraction.tags.split(...)` 或 `attraction.tags?.split(...)` 改为直接使用 `attraction.tags`（它已经是 `string[]` 数组）。

---

### Bug 3：进入景点详情页报错 `Cannot read properties of undefined (reading 'toString')`

**报错位置**：`AttractionDetail.vue:282`，`formatCount` 函数

**性质：前端 Bug 为主（需要前端修改）+ 后端已同步加固**

**根本原因**：

Vue 组件在异步数据加载完成**之前**就开始渲染模板，此时 `attraction` 对象为空（`undefined` 或 `{}`），`attraction.viewCount` / `attraction.collectCount` / `attraction.commentCount` 都是 `undefined`。`formatCount(undefined)` 内部调用 `undefined.toString()` 时报错。

**前端需要修改的位置**：`AttractionDetail.vue`

方案一（推荐）：在 `formatCount` 函数内做防御性判断
```javascript
// 修改前（错误）：直接调用 toString，不处理 undefined/null
formatCount(value) {
  return value.toString()   // ← value 为 undefined 时崩溃
}

// 修改后（正确）：增加空值保护
formatCount(value) {
  if (value === undefined || value === null) return '0'
  return value.toString()
}
```

方案二：在模板中添加 `v-if` 加载守卫，数据未加载完成前不渲染依赖数据的部分
```html
<!-- 修改前 -->
<div>{{ formatCount(attraction.viewCount) }}</div>

<!-- 修改后 -->
<div v-if="attraction">{{ formatCount(attraction.viewCount) }}</div>
```

**后端同步修复内容**（已完成，保障数据健壮性）：
- `increaseViewCount` 方法：对 `viewCount` 为 null 的情况做了空值保护，避免 NPE
- `convertToResponse` 方法：`viewCount`、`collectCount`、`commentCount` 为 null 时统一默认为 `0` 再返回

所以即使数据库中存在历史脏数据（count 字段为 null），接口现在也会返回 `0` 而不是 `null`。

**后端接口返回示例**（已验证，count 字段全部为数字）：
```json
{
  "id": 2,
  "name": "Great Wall",
  "viewCount": 2,     ← 整数，不会是 null
  "collectCount": 0,  ← 整数，不会是 null
  "commentCount": 0   ← 整数，不会是 null
}
```

---

## 前端修改清单（本轮）

| 文件 | 修改内容 | 优先级 |
|------|---------|--------|
| `CityAttractions.vue` | 将 `tags?.split(...)` 改为直接使用 `tags` 数组 | 高（页面崩溃） |
| `AttractionDetail.vue` | `formatCount` 函数增加 `undefined/null` 保护 | 高（页面崩溃） |
| `Profile.vue` | 无需修改，后端已修复 | — |

---

## 联系方式

遇到问题请提供：
1. 浏览器控制台截图（F12 → Console）
2. 网络请求响应数据（F12 → Network → 点击请求 → Response）
3. 具体的操作步骤和预期结果
