# 社交旅游推荐系统 - API 接口文档

## 📌 基础信息

- **项目名称**：社交旅游推荐系统
- **后端地址**：`http://localhost:8080`
- **接口前缀**：`/api`
- **数据格式**：`application/json`
- **字符编码**：`UTF-8`

---

## 🔐 认证说明

### Token 使用规范
- 登录成功后，后端返回 JWT Token
- 需要认证的接口，在请求头中携带：`Authorization: Bearer {token}`
- Token 有效期：7 天
- Token 过期后需要重新登录

---

## 📦 统一响应格式

所有接口返回统一的 JSON 格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 响应字段说明

| 字段名 | 类型 | 说明 |
|--------|------|------|
| code | Integer | 响应码（200-成功，400-参数错误，500-业务异常） |
| message | String | 响应消息 |
| data | Object | 响应数据（可为 null） |

---

## 一、用户管理模块

### 1.1 用户注册

**接口描述**：新用户注册账号

- **URL**：`/api/user/register`
- **请求方式**：`POST`
- **是否需要认证**：❌ 否

#### 请求参数

```json
{
  "username": "testuser",
  "password": "123456",
  "email": "test@example.com",
  "phone": "13800138000",
  "nickname": "测试用户"
}
```

| 参数名 | 类型 | 必填 | 说明 | 校验规则 |
|--------|------|------|------|----------|
| username | String | ✅ | 用户名 | 3-20位字母、数字、下划线 |
| password | String | ✅ | 密码 | 6-20位 |
| email | String | ⚠️ | 邮箱 | 符合邮箱格式（email/phone 至少一个） |
| phone | String | ⚠️ | 手机号 | 11位中国大陆手机号（email/phone 至少一个） |
| nickname | String | ❌ | 昵称 | 可选，为空则默认为用户名 |

#### 成功响应示例

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "phone": "13800138000",
    "nickname": "测试用户",
    "avatar": null,
    "gender": 0,
    "signature": null,
    "status": 1,
    "createdTime": "2026-02-12 20:30:00",
    "updatedTime": "2026-02-12 20:30:00"
  }
}
```

#### 错误响应示例

```json
{
  "code": 500,
  "message": "用户名已存在",
  "data": null
}
```

#### 可能的错误消息

- `用户名不能为空`
- `用户名必须是3-20位字母、数字或下划线`
- `密码不能为空`
- `密码长度必须为6-20位`
- `邮箱格式不正确`
- `手机号格式不正确`
- `用户名已存在`
- `邮箱已被注册`
- `手机号已被注册`
- `邮箱和手机号至少需要提供一个`

---

### 1.2 用户登录

**接口描述**：用户登录获取 Token

- **URL**：`/api/user/login`
- **请求方式**：`POST`
- **是否需要认证**：❌ 否

#### 请求参数

```json
{
  "account": "testuser",
  "password": "123456"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| account | String | ✅ | 账号（可以是用户名/邮箱/手机号） |
| password | String | ✅ | 密码 |

#### 成功响应示例

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInVzZXJuYW1lIjoidGVzdHVzZXIiLCJzdWIiOiJ0ZXN0dXNlciIsImlhdCI6MTcwNzc0NDAwMCwiZXhwIjoxNzA4MzQ4ODAwfQ.xxxxx",
    "userId": 1,
    "username": "testuser",
    "nickname": "测试用户",
    "avatar": null
  }
}
```

#### 响应数据字段说明

| 字段名 | 类型 | 说明 |
|--------|------|------|
| token | String | JWT Token（用于后续请求认证） |
| userId | Long | 用户ID |
| username | String | 用户名 |
| nickname | String | 昵称 |
| avatar | String | 头像URL |

#### 错误响应示例

```json
{
  "code": 500,
  "message": "账号或密码错误",
  "data": null
}
```

#### 可能的错误消息

- `账号不能为空`
- `密码不能为空`
- `账号或密码错误`
- `账号已被禁用，请联系管理员`

---

### 1.3 获取用户信息

**接口描述**：根据用户ID获取用户详细信息

- **URL**：`/api/user/info/{userId}`
- **请求方式**：`GET`
- **是否需要认证**：✅ 是（后续添加拦截器后启用）

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | ✅ | 用户ID |

#### 请求示例

```
GET /api/user/info/1
```

#### 成功响应示例

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "phone": "13800138000",
    "nickname": "测试用户",
    "avatar": "https://example.com/avatar.jpg",
    "gender": 1,
    "signature": "热爱旅行的Z世代",
    "status": 1,
    "createdTime": "2026-02-12 20:30:00",
    "updatedTime": "2026-02-12 21:00:00"
  }
}
```

#### 响应数据字段说明

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 用户ID |
| username | String | 用户名 |
| email | String | 邮箱 |
| phone | String | 手机号（已脱敏，如：138****0000） |
| nickname | String | 昵称 |
| avatar | String | 头像URL |
| gender | Integer | 性别（0-未知，1-男，2-女） |
| signature | String | 个性签名 |
| status | Integer | 状态（0-禁用，1-正常） |
| createdTime | String | 注册时间 |

#### 错误响应示例

```json
{
  "code": 500,
  "message": "用户不存在",
  "data": null
}
```

---

### 1.4 更新用户信息

**接口描述**：更新当前用户的个人信息（支持修改昵称、头像、性别、个性签名）

- **URL**：`/api/user/info/{userId}`
- **请求方式**：`PUT`
- **是否需要认证**：✅ 是（后续添加拦截器后启用）

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | ✅ | 用户ID |

#### 请求参数

```json
{
  "nickname": "更新后的昵称",
  "avatar": "https://example.com/new-avatar.jpg",
  "gender": 1,
  "signature": "更新后的个性签名"
}
```

| 参数名 | 类型 | 必填 | 说明 | 校验规则 |
|--------|------|------|------|----------|
| nickname | String | ❌ | 昵称 | 1-50个字符 |
| avatar | String | ❌ | 头像URL | 最多500个字符 |
| gender | Integer | ❌ | 性别 | 0-未知，1-男，2-女 |
| signature | String | ❌ | 个性签名 | 最多200个字符 |

**说明**：所有字段都是可选的，只会更新传入的字段，未传入的字段不会被修改。

#### 成功响应示例

```json
{
  "code": 200,
  "message": "更新个人信息成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "phone": "138****0000",
    "nickname": "更新后的昵称",
    "avatar": "https://example.com/new-avatar.jpg",
    "gender": 1,
    "signature": "更新后的个性签名",
    "status": 1,
    "createdTime": "2026-02-12 20:30:00"
  }
}
```

#### 错误响应示例

```json
{
  "code": 500,
  "message": "用户不存在",
  "data": null
}
```

#### 可能的错误消息

- `用户不存在`
- `昵称长度必须在1-50个字符之间`
- `头像URL长度不能超过500个字符`
- `性别值必须为0、1或2`
- `个性签名长度不能超过200个字符`
- `更新用户信息失败`

---

### 1.5 退出登录

**接口描述**：用户退出登录

- **URL**：`/api/user/logout`
- **请求方式**：`POST`
- **是否需要认证**：✅ 是

#### 说明

前端只需清除本地存储的 Token 即可，后端返回成功消息。

#### 成功响应示例

```json
{
  "code": 200,
  "message": "退出登录成功",
  "data": null
}
```

---

### 1.6 用户偏好设置

**接口描述**：设置和管理用户的兴趣偏好标签，用于个性化推荐

- **URL**：`POST /api/user/preference/{userId}`
- **请求方式**：`POST`
- **是否需要认证**：✅ 是（后续添加拦截器后启用）

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | ✅ | 用户ID |

#### 请求参数

```json
{
  "preferenceType": "attraction_tag",
  "preferenceValues": ["爬山", "风景", "美食", "历史", "购物"]
}
```

| 参数名 | 类型 | 必填 | 说明 | 校验规则 |
|--------|------|------|------|----------|
| preferenceType | String | ❌ | 偏好类型 | 默认为"attraction_tag" |
| preferenceValues | Array | ✅ | 偏好标签列表 | 1-20个标签 |

**说明**：设置偏好为覆盖式更新，会删除旧的偏好并保存新的偏好。

#### 成功响应示例

```json
{
  "code": 200,
  "message": "设置偏好成功",
  "data": {
    "preferenceType": "attraction_tag",
    "preferenceValues": ["爬山", "风景", "美食", "历史", "购物"]
  }
}
```

#### 获取用户偏好

- **URL**：`GET /api/user/preference/{userId}`
- **请求方式**：`GET`

**成功响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "preferenceType": "attraction_tag",
    "preferenceValues": ["爬山", "风景", "美食", "历史", "购物"]
  }
}
```

#### 检查是否已设置偏好

- **URL**：`GET /api/user/preference/{userId}/exists`
- **请求方式**：`GET`

**成功响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": true
}
```

---

### 1.7 用户收藏管理

**接口描述**：管理用户收藏的景点

#### 1. 收藏景点

- **URL**：`POST /api/favorite/{userId}`
- **请求方式**：`POST`
- **是否需要认证**：✅ 是

**请求参数**：

```json
{
  "attractionId": 1
}
```

**成功响应示例**：

```json
{
  "code": 200,
  "message": "收藏成功",
  "data": {
    "id": 1,
    "userId": 6,
    "attractionId": 1,
    "createdTime": "2026-02-16 19:58:18"
  }
}
```

**错误响应**：

```json
{
  "code": 500,
  "message": "该景点已被收藏",
  "data": null
}
```

#### 2. 取消收藏（通过收藏ID）

- **URL**：`DELETE /api/favorite/{userId}/{favoriteId}`
- **请求方式**：`DELETE`
- **是否需要认证**：✅ 是

**成功响应示例**：

```json
{
  "code": 200,
  "message": "取消收藏成功",
  "data": null
}
```

#### 3. 取消收藏（通过景点ID）

- **URL**：`DELETE /api/favorite/{userId}/attraction/{attractionId}`
- **请求方式**：`DELETE`
- **是否需要认证**：✅ 是

**成功响应示例**：

```json
{
  "code": 200,
  "message": "取消收藏成功",
  "data": null
}
```

#### 4. 获取收藏列表（分页）

- **URL**：`GET /api/favorite/{userId}/list`
- **请求方式**：`GET`
- **是否需要认证**：✅ 是

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 | 默认值 |
|--------|------|------|------|--------|
| page | Integer | ❌ | 页码 | 1 |
| size | Integer | ❌ | 每页数量 | 10 |

**成功响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "userId": 6,
        "attractionId": 1,
        "attractionName": "Forbidden City",
        "attractionImage": "https://example.com/palace.jpg",
        "cityName": "北京",
        "createdTime": "2026-02-16 19:58:18"
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

#### 5. 检查是否已收藏

- **URL**：`GET /api/favorite/{userId}/check/{attractionId}`
- **请求方式**：`GET`
- **是否需要认证**：✅ 是

**成功响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": true
}
```

---

## 二、城市与景点模块

### 2.1 获取热门城市列表

**接口描述**：获取热门城市列表（按热度分数排序）

- **URL**：`GET /api/city/hot`
- **请求方式**：`GET`
- **是否需要认证**：❌ 否

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 默认值 |
|--------|------|------|------|--------|
| limit | Integer | ❌ | 返回数量 | 10 |

**请求示例**：
```
GET /api/city/hot?limit=5
```

**成功响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "cityName": "北京",
      "province": "北京市",
      "description": "中国首都，历史文化名城",
      "coverImage": null,
      "hotScore": 100,
      "attractionCount": 2
    }
  ]
}
```

---

### 2.2 搜索城市

**接口描述**：根据关键词搜索城市（支持城市名和省份模糊匹配）

- **URL**：`GET /api/city/search`
- **请求方式**：`GET`
- **是否需要认证**：❌ 否

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| keyword | String | ✅ | 搜索关键词 |

**请求示例**：
```
GET /api/city/search?keyword=北京
```

**成功响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "cityName": "北京",
      "province": "北京市",
      "description": "中国首都，历史文化名城",
      "coverImage": null,
      "hotScore": 100,
      "attractionCount": 2
    }
  ]
}
```

---

### 2.3 获取城市详情

**接口描述**：获取指定城市的详细信息，同时返回该城市前 20 个景点

- **URL**：`GET /api/city/{cityId}`
- **请求方式**：`GET`
- **是否需要认证**：❌ 否

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cityId | Long | ✅ | 城市ID |

**请求示例**：
```
GET /api/city/1
```

**成功响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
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
        "rating": 4.80,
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

**响应字段说明**：

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 城市ID |
| cityName | String | 城市名称 |
| province | String | 省份 |
| description | String | 城市描述 |
| coverImage | String | 城市封面图URL |
| hotScore | Integer | 热度分数 |
| attractionCount | Integer | 该城市景点总数 |
| attractions | Array | 该城市景点列表（最多返回 20 个），景点字段见 2.5 节 |

**错误响应**：
```json
{ "code": 500, "message": "城市不存在", "data": null }
```

---

### 2.4 获取所有城市列表

**接口描述**：获取所有城市列表（按热度排序，最多100个）

- **URL**：`GET /api/city/list`
- **请求方式**：`GET`
- **是否需要认证**：❌ 否

**成功响应示例**：与热门城市接口格式相同

---

### 2.5 查询景点列表（分页、筛选、排序）

**接口描述**：查询景点列表，支持按城市筛选、关键词搜索、标签筛选、多种排序方式

- **URL**：`GET /api/attraction/list`
- **请求方式**：`GET`
- **是否需要认证**：❌ 否（登录用户会返回收藏状态）

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 默认值 | 限制 |
|--------|------|------|------|--------|------|
| cityId | Long | ❌ | 城市ID（筛选） | - | - |
| keyword | String | ❌ | 关键词（搜索名称或描述） | - | - |
| tags | String | ❌ | 标签（筛选，多个标签重复参数传递） | - | - |
| sortBy | String | ❌ | 排序字段（rating/collectCount/viewCount） | - | - |
| sortOrder | String | ❌ | 排序方向（asc/desc） | desc | - |
| page | Integer | ❌ | 页码 | 1 | 最小值：1，小于 1 自动修正为 1 |
| size | Integer | ❌ | 每页数量 | 10 | 范围：1-100，超出范围自动修正为 10 |
| userId | Long | ❌ | 用户ID（用于返回收藏状态） | - | - |

**多标签筛选示例**：
```
GET /api/attraction/list?tags=history&tags=culture&cityId=1
```

**请求示例**：
```
GET /api/attraction/list?cityId=1&tags=history&sortBy=rating&sortOrder=desc&page=1&size=10&userId=6
```

**成功响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 2,
        "cityId": 1,
        "cityName": "北京",
        "name": "Great Wall",
        "description": "One of the Seven Wonders of the World",
        "images": ["https://example.com/wall.jpg"],
        "tags": ["history", "scenery"],
        "rating": 4.90,
        "address": "Beijing",
        "openingHours": null,
        "ticketPrice": null,
        "viewCount": 0,
        "collectCount": 0,
        "commentCount": 0,
        "isFavorited": false
      }
    ],
    "total": 2,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 2.6 获取景点详情

**接口描述**：获取景点详细信息，并自动增加浏览次数

- **URL**：`GET /api/attraction/{attractionId}`
- **请求方式**：`GET`
- **是否需要认证**：❌ 否（登录用户会返回收藏状态）

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| attractionId | Long | ✅ | 景点ID |

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | ❌ | 用户ID（用于返回收藏状态） |

**请求示例**：
```
GET /api/attraction/1?userId=6
```

**成功响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "cityId": 1,
    "cityName": "北京",
    "name": "Forbidden City",
    "description": "Imperial Palace of Ming and Qing Dynasties",
    "images": ["https://example.com/palace.jpg"],
    "tags": ["history", "culture"],
    "rating": 4.80,
    "address": "Beijing",
    "openingHours": null,
    "ticketPrice": null,
    "viewCount": 1,
    "collectCount": 0,
    "commentCount": 0,
    "isFavorited": true
  }
}
```

**说明**：每次访问该接口，景点的浏览次数（viewCount）会自动 +1，返回的 `viewCount` 已包含本次访问。

---

### 2.7 基于偏好的智能推荐

**接口描述**：根据用户偏好标签推荐景点，未登录或无偏好时返回热门景点

- **URL**：`GET /api/attraction/recommend`
- **请求方式**：`GET`
- **是否需要认证**：❌ 否（登录用户传 userId 可获得个性化推荐）

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 默认值 |
|--------|------|------|------|--------|
| userId | Long | ❌ | 用户ID（有则按偏好推荐，无则按热度推荐） | - |
| cityId | Long | ❌ | 城市ID（限定推荐范围，为空则全站推荐） | - |
| limit | Integer | ❌ | 返回数量 | 10 |

**请求示例**：
```
GET /api/attraction/recommend?userId=1&cityId=1&limit=10
```

**成功响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "cityId": 1,
      "cityName": "北京",
      "name": "故宫",
      "images": ["https://example.com/palace.jpg"],
      "tags": ["history", "culture"],
      "rating": 4.80,
      "collectCount": 1000,
      "isFavorited": true
    }
  ]
}
```

**推荐逻辑说明**：
1. 若 `userId` 有值：读取该用户的偏好标签，匹配包含这些标签的景点，按收藏数+评分+浏览数排序
2. 若匹配结果不足 `limit` 条：自动补充热门景点
3. 若 `userId` 为空或用户无偏好：直接返回热门景点

---

### 2.8 热门景点排行榜

**接口描述**：按收藏数、评论数、评分、浏览数综合排序的热门景点榜单

- **URL**：`GET /api/attraction/hot`
- **请求方式**：`GET`
- **是否需要认证**：❌ 否

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 默认值 |
|--------|------|------|------|--------|
| cityId | Long | ❌ | 城市ID（为空则全站排行） | - |
| limit | Integer | ❌ | 返回数量 | 10 |

**请求示例**：
```
GET /api/attraction/hot?cityId=1&limit=10
```

**成功响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 2,
      "cityId": 1,
      "cityName": "北京",
      "name": "长城",
      "images": ["https://example.com/wall.jpg"],
      "tags": ["history", "scenery"],
      "rating": 4.90,
      "collectCount": 2000,
      "commentCount": 500,
      "viewCount": 10000,
      "isFavorited": false
    }
  ]
}
```

**排序规则**：收藏数 > 评论数 > 评分 > 浏览数（依次降序）

---

### 2.9 相似景点推荐

**接口描述**：根据景点标签相似度推荐相关景点，优先同城市，标签越相似排越前

- **URL**：`GET /api/attraction/{attractionId}/similar`
- **请求方式**：`GET`
- **是否需要认证**：❌ 否（登录用户传 userId 可获得收藏状态）

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| attractionId | Long | ✅ | 景点ID |

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 默认值 |
|--------|------|------|------|--------|
| limit | Integer | ❌ | 返回数量 | 10 |
| userId | Long | ❌ | 用户ID（用于返回收藏状态） | - |

**请求示例**：
```
GET /api/attraction/1/similar?limit=6&userId=1
```

**成功响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 25,
      "cityId": 1,
      "cityName": "北京",
      "name": "颐和园",
      "images": ["https://example.com/summer_palace.jpg"],
      "tags": ["history", "scenery"],
      "rating": 4.80,
      "collectCount": 800,
      "isFavorited": false
    }
  ]
}
```

**相似度规则**：
1. 标签匹配（OR 关系，共同标签越多的越靠前）
2. 同城市优先
3. 同城市不足 `limit` 时，补充其他城市的相似景点
4. 若原景点无标签，返回同城市的热门景点

**错误响应**：
```json
{ "code": 500, "message": "景点不存在", "data": null }
```

---

## 🔜 三、社交互动模块（待开发）

### 3.1 评论相关接口（规划中）

- `POST /api/comment/add` - 发表评论
- `GET /api/comment/list` - 获取评论列表
- `POST /api/comment/reply` - 回复评论
- `DELETE /api/comment/{id}` - 删除评论
- `POST /api/comment/like` - 点赞评论

### 3.2 收藏相关接口（规划中）

- `POST /api/favorite/add` - 收藏景点
- `DELETE /api/favorite/{id}` - 取消收藏
- `GET /api/favorite/list` - 获取收藏列表

### 3.3 足迹相关接口（规划中）

- `POST /api/footprint/add` - 添加足迹
- `GET /api/footprint/list` - 获取足迹列表
- `DELETE /api/footprint/{id}` - 删除足迹

---

## 🔜 四、后台管理模块（待开发）

### 4.1 景点管理接口（规划中）

- `POST /api/admin/attraction/add` - 新增景点
- `PUT /api/admin/attraction/update` - 更新景点
- `DELETE /api/admin/attraction/{id}` - 删除景点
- `POST /api/admin/attraction/import` - 批量导入景点

### 4.2 用户管理接口（规划中）

- `GET /api/admin/user/list` - 获取用户列表
- `PUT /api/admin/user/status` - 修改用户状态（禁用/启用）

### 4.3 统计分析接口（规划中）

- `GET /api/admin/statistics/overview` - 数据概览
- `GET /api/admin/statistics/trend` - 数据趋势

---

## 📊 错误码说明

| 错误码 | 说明 | 处理建议 |
|--------|------|----------|
| 200 | 操作成功 | - |
| 400 | 参数校验失败 | 检查请求参数格式和必填项 |
| 401 | 未认证 | Token 缺失或无效，需要重新登录 |
| 403 | 无权限 | 当前用户无权访问该资源 |
| 404 | 资源不存在 | 请求的资源不存在 |
| 500 | 业务异常或系统异常 | 根据 message 提示处理 |

---

## 🧪 测试步骤

### 1. 启动后端服务

```bash
cd d:\travel
mvn spring-boot:run
```

### 2. 测试注册接口

**Postman/Apifox 配置：**

```
POST http://localhost:8080/api/user/register
Content-Type: application/json

{
  "username": "testuser001",
  "password": "123456",
  "email": "testuser001@example.com",
  "phone": "13900000001",
  "nickname": "测试用户001"
}
```

### 3. 测试登录接口

```
POST http://localhost:8080/api/user/login
Content-Type: application/json

{
  "account": "testuser001",
  "password": "123456"
}
```

**保存响应中的 token，用于后续请求**

### 4. 测试获取用户信息

```
GET http://localhost:8080/api/user/info/1
Authorization: Bearer {刚才获取的token}
```

---

## 📝 注意事项

1. **数据库配置**：确保 MySQL 已启动，并执行了 `sql/init.sql` 初始化脚本
2. **跨域处理**：后端已配置 CORS，前端可直接调用
3. **密码安全**：密码使用 BCrypt 加密，不会明文存储
4. **Token 管理**：前端需妥善保管 Token，建议存储在 localStorage
5. **错误处理**：根据返回的 `code` 和 `message` 进行友好的错误提示

---

## 🔄 版本更新日志

### v1.0.0 (2026-02-12)
- ✅ 完成用户注册功能
- ✅ 完成用户登录功能（JWT Token）
- ✅ 完成获取用户信息功能
- ✅ 完成退出登录功能
- ✅ 统一响应格式封装
- ✅ 全局异常处理
- ✅ 参数校验

### v1.1.0 (2026-02-16)
- ✅ 完成个人信息管理功能（1.2功能）
  - ✅ 查看个人信息（返回UserInfoResponse，手机号脱敏）
  - ✅ 编辑个人信息（昵称、头像、性别、个性签名）
  - ✅ 创建UserUpdateRequest DTO用于接收更新请求
  - ✅ 更新API接口文档

### v1.2.0 (2026-02-16)
- ✅ 完成用户偏好设置功能（1.3功能）
  - ✅ 设置用户偏好标签（覆盖式更新）
  - ✅ 获取用户偏好标签
  - ✅ 检查用户是否已设置偏好
  - ✅ 创建UserPreference实体类和相关DTO
  - ✅ 创建UserPreferenceMapper、Service和Controller
- ✅ 完成用户收藏管理功能（1.4功能）
  - ✅ 收藏景点（防重复收藏）
  - ✅ 取消收藏（通过收藏ID或景点ID）
  - ✅ 获取收藏列表（分页，关联查询景点和城市信息）
  - ✅ 检查是否已收藏
  - ✅ 创建Favorite实体类和相关DTO
  - ✅ 创建FavoriteMapper、Service和Controller
- ✅ 新增测试景点数据（5个测试景点）
- ✅ 全部接口测试通过
- ✅ 更新API接口文档

### v1.3.0 (2026-02-17)
- ✅ 完成城市搜索与选择功能（2.1功能）
  - ✅ 获取热门城市列表（按热度排序，带景点数量）
  - ✅ 搜索城市（支持城市名和省份模糊匹配）
  - ✅ 获取城市详情（带景点数量统计）
  - ✅ 获取所有城市列表
  - ✅ 创建City实体类和CityResponse DTO
  - ✅ 创建CityMapper、Service和Controller
- ✅ 完成景点列表与筛选功能（2.2功能）
  - ✅ 查询景点列表（分页显示）
  - ✅ 按城市ID筛选景点
  - ✅ 关键词搜索（名称或描述）
  - ✅ 按标签筛选景点
  - ✅ 多种排序方式（评分、收藏数、浏览数）
  - ✅ 获取景点详情（自动增加浏览次数）
  - ✅ 支持显示用户收藏状态
  - ✅ JSON字段自动解析为List（images、tags）
  - ✅ 关联查询城市名称
  - ✅ 创建Attraction实体类和相关DTO
  - ✅ 创建AttractionMapper、Service和Controller
- ✅ 全部接口测试通过
- ✅ 更新API接口文档

### v1.4.0 (2026-02-18)
- 完成基于偏好的智能推荐（2.3 功能）
  - `GET /api/attraction/recommend` - 登录用户按偏好标签推荐，未登录按热度推荐
  - 偏好不足时自动补充热门景点
- 完成热门景点排行榜（2.5 功能）
  - `GET /api/attraction/hot` - 支持全站或按城市，综合收藏数/评论数/评分/浏览数排序
- 完成相似景点推荐（2.6 功能）
  - `GET /api/attraction/{id}/similar` - 基于标签相似度，优先同城市
- Bug 修复（第二轮）：
  - 修复 `@PathVariable` 缺少显式参数名导致全部路径变量接口 500 报错
  - 修复景点列表收藏状态 N+1 查询（改为批量查询）
  - 修复分页 size 参数无限制（现限制 1-100）
  - 修复景点详情 viewCount 返回旧值（先增加再查询）
- 城市详情接口（`GET /api/city/{cityId}`）新增 `attractions` 字段（返回前 20 个景点）
- 全部接口测试通过

### 待开发功能
- ✅ 社交互动模块（评论、点赞、足迹、私信）
- ⏳ 后台管理模块
- ⏳ JWT 拦截器（接口鉴权，当前通过路径参数传递 userId）

---

## 三、社交互动模块

### 3.1 景点评论

#### 发表评论 / 回复评论

- **URL**：`POST /api/comment/{userId}`
- **说明**：登录用户发表评论或回复，`parentId` 为 0 或不传表示一级评论，否则为回复

**请求参数（Path）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 是 | 当前登录用户ID |

**请求体（Body）：**

```json
{
  "attractionId": 51,
  "content": "这里真的非常棒，强烈推荐！",
  "parentId": 0
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| attractionId | Long | 是 | 景点ID |
| content | String | 是 | 评论内容，最长500字 |
| parentId | Long | 否 | 父评论ID，0或不传=一级评论 |

**响应示例：**

```json
{
  "code": 200,
  "message": "评论发表成功",
  "data": {
    "id": 1,
    "userId": 1,
    "userNickname": "测试用户",
    "userAvatar": null,
    "attractionId": 51,
    "content": "这里真的非常棒，强烈推荐！",
    "parentId": 0,
    "likes": 0,
    "isLiked": false,
    "createdTime": "2026-02-19 19:10:15",
    "replies": null
  }
}
```

---

#### 获取景点评论列表

- **URL**：`GET /api/comment/attraction/{attractionId}`
- **说明**：分页获取景点一级评论，每条评论自动附带所有子回复

**请求参数（Path）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| attractionId | Long | 是 | 景点ID |

**请求参数（Query）：**

| 参数 | 类型 | 必填 | 默认 | 说明 |
|------|------|------|------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |
| sortBy | String | 否 | time | 排序：`time`=按时间，`likes`=按热度 |
| userId | Long | 否 | - | 当前登录用户ID（用于返回 isLiked 状态） |

**响应示例：**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 2,
        "userId": 2,
        "userNickname": "测试用户",
        "content": "Totally agree, scenery is amazing!",
        "parentId": 0,
        "likes": 0,
        "isLiked": false,
        "createdTime": "2026-02-19 19:10:15",
        "replies": [
          {
            "id": 3,
            "userId": 2,
            "content": "Yes, completely agree with you!",
            "parentId": 2,
            "likes": 0,
            "isLiked": false,
            "createdTime": "2026-02-19 19:10:16"
          }
        ]
      }
    ],
    "total": 2,
    "size": 10,
    "current": 1
  }
}
```

---

#### 删除评论

- **URL**：`DELETE /api/comment/{userId}/{commentId}`
- **说明**：只能删除自己发布的评论，同时更新景点评论计数

| 参数 | 类型 | 说明 |
|------|------|------|
| userId | Long | 当前用户ID |
| commentId | Long | 评论ID |

---

### 3.2 评论点赞

#### 点赞 / 取消点赞（切换）

- **URL**：`POST /api/comment-like/{userId}/{commentId}`
- **说明**：幂等切换：已点赞则取消，未点赞则点赞；同步更新评论的 `likes` 计数

**响应示例（点赞成功）：**

```json
{
  "code": 200,
  "message": "点赞成功",
  "data": true
}
```

**响应示例（取消点赞）：**

```json
{
  "code": 200,
  "message": "已取消点赞",
  "data": false
}
```

---

#### 查询是否已点赞

- **URL**：`GET /api/comment-like/{userId}/{commentId}/check`

```json
{
  "code": 200,
  "message": "操作成功",
  "data": true
}
```

---

### 3.3 旅游足迹

#### 添加足迹

- **URL**：`POST /api/footprint/{userId}`

**请求体：**

```json
{
  "attractionId": 47,
  "visitDate": "2026-02-01",
  "notes": "震撼人心！",
  "isPublic": 1
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| attractionId | Long | 是 | 景点ID |
| visitDate | String | 否 | 访问日期，格式 `yyyy-MM-dd`，默认今天 |
| notes | String | 否 | 足迹备注 |
| isPublic | int | 否 | 是否公开：1=公开（默认），0=私密 |

---

#### 查询本人足迹列表（含私密）

- **URL**：`GET /api/footprint/{userId}/my?page=1&size=10`
- **说明**：查询自己的全部足迹，包含私密记录

---

#### 查询用户公开足迹（他人可见）

- **URL**：`GET /api/footprint/public/{targetUserId}?page=1&size=10`
- **说明**：只返回 `is_public=1` 的足迹

---

#### 删除足迹

- **URL**：`DELETE /api/footprint/{userId}/{footprintId}`
- **说明**：只能删除自己的足迹

---

### 3.4 私信功能

#### 发送私信

- **URL**：`POST /api/message/{senderId}`

**请求体：**

```json
{
  "receiverId": 2,
  "content": "你好，一起去杭州西湖吧！"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| receiverId | Long | 是 | 接收者用户ID（不能是自己） |
| content | String | 是 | 消息内容，最长1000字 |

---

#### 获取会话消息记录

- **URL**：`GET /api/message/{userId}/conversation/{otherId}?page=1&size=20`
- **说明**：获取两人之间的消息记录（按时间升序），同时将对方发来的未读消息标记为已读

---

#### 获取会话列表

- **URL**：`GET /api/message/{userId}/conversations`
- **说明**：返回当前用户所有会话的摘要列表，包含最新消息和未读数

**响应示例：**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "otherUserId": 2,
      "otherUserNickname": "测试用户",
      "otherUserAvatar": null,
      "lastMessage": "Sure! West Lake is amazing!",
      "lastMessageTime": "2026-02-19 19:10:20",
      "unreadCount": 1
    }
  ]
}
```

---

#### 获取未读消息总数

- **URL**：`GET /api/message/{userId}/unread/count`

```json
{
  "code": 200,
  "message": "操作成功",
  "data": 3
}
```

---

## 四、后台管理模块 `/api/admin`

> 所有后台管理接口统一前缀 `/api/admin`，实际部署时可在网关层加鉴权拦截，仅允许管理员角色访问。

---

### 4.1 景点数据管理

#### 新增景点

- **接口**：`POST /api/admin/attraction`
- **描述**：后台新增一条景点记录
- **请求体**：

```json
{
  "cityId": 1,
  "name": "示例景点",
  "description": "景点详细描述",
  "images": ["https://example.com/img1.jpg", "https://example.com/img2.jpg"],
  "tags": ["自然风光", "亲子"],
  "rating": 4.5,
  "address": "XX省XX市XX路1号",
  "openingHours": "09:00-18:00",
  "ticketPrice": "成人80元，儿童免费"
}
```

- **响应示例**：

```json
{
  "code": 200,
  "message": "景点新增成功",
  "data": {
    "id": 101,
    "cityId": 1,
    "cityName": "北京",
    "name": "示例景点",
    "description": "景点详细描述",
    "images": ["https://example.com/img1.jpg"],
    "tags": ["自然风光", "亲子"],
    "rating": 4.5,
    "address": "XX省XX市XX路1号",
    "openingHours": "09:00-18:00",
    "ticketPrice": "成人80元，儿童免费",
    "viewCount": 0,
    "collectCount": 0,
    "commentCount": 0,
    "isFavorited": false
  }
}
```

---

#### 编辑景点

- **接口**：`PUT /api/admin/attraction/{attractionId}`
- **描述**：修改景点信息，只更新请求体中非 null 的字段
- **路径参数**：`attractionId` - 景点ID
- **请求体**：同新增景点（所有字段均为可选）
- **响应**：返回更新后的景点完整信息，结构同新增响应

---

#### 删除景点

- **接口**：`DELETE /api/admin/attraction/{attractionId}`
- **描述**：逻辑删除景点（`deleted=1`，前台不再展示）
- **路径参数**：`attractionId` - 景点ID
- **响应示例**：

```json
{
  "code": 200,
  "message": "景点删除成功",
  "data": null
}
```

---

### 4.2 城市数据管理

#### 新增城市

- **接口**：`POST /api/admin/city`
- **描述**：后台新增一条城市记录
- **请求体**：

```json
{
  "cityName": "成都",
  "province": "四川省",
  "description": "天府之国",
  "coverImage": "https://example.com/chengdu.jpg",
  "hotScore": 90
}
```

- **响应示例**：

```json
{
  "code": 200,
  "message": "城市新增成功",
  "data": {
    "id": 10,
    "cityName": "成都",
    "province": "四川省",
    "description": "天府之国",
    "coverImage": "https://example.com/chengdu.jpg",
    "hotScore": 90,
    "attractionCount": 0
  }
}
```

---

#### 编辑城市

- **接口**：`PUT /api/admin/city/{cityId}`
- **描述**：修改城市信息，只更新请求体中非 null 的字段；若修改名称，会校验新名称是否已存在
- **路径参数**：`cityId` - 城市ID
- **请求体**：同新增城市（所有字段均为可选）

---

#### 删除城市

- **接口**：`DELETE /api/admin/city/{cityId}`
- **描述**：逻辑删除城市；若该城市下还有景点，则拒绝删除并返回错误提示
- **路径参数**：`cityId` - 城市ID

---

### 4.3 用户管理

#### 用户列表

- **接口**：`GET /api/admin/user/list`
- **描述**：分页查询所有注册用户，支持关键词搜索（用户名/昵称/邮箱/手机号）和状态筛选
- **请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | String | 否 | 模糊匹配用户名/昵称/邮箱/手机号 |
| status | Integer | 否 | 0-禁用，1-正常，不传则查全部 |
| page | Integer | 否 | 页码，默认1 |
| size | Integer | 否 | 每页条数，默认10 |

- **响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "username": "alice",
        "nickname": "Alice",
        "avatar": null,
        "email": "alice@example.com",
        "phone": "138****8888",
        "gender": 0,
        "status": 1,
        "createdTime": "2026-01-01T10:00:00",
        "commentCount": 5,
        "favoriteCount": 12
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

---

#### 修改用户状态（启用/禁用）

- **接口**：`PUT /api/admin/user/{userId}/status?status=0|1`
- **描述**：启用（1）或禁用（0）指定用户；被禁用用户登录时将收到"账号已被禁用"提示
- **路径参数**：`userId` - 用户ID
- **查询参数**：`status` - 0 禁用，1 启用
- **响应示例**：

```json
{
  "code": 200,
  "message": "用户已禁用",
  "data": null
}
```

---

#### 查询用户行为统计

- **接口**：`GET /api/admin/user/{userId}/stats`
- **描述**：查询某用户的评论数、收藏数等概要信息
- **路径参数**：`userId` - 用户ID
- **响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "alice",
    "nickname": "Alice",
    "status": 1,
    "createdTime": "2026-01-01T10:00:00",
    "commentCount": 5,
    "favoriteCount": 12
  }
}
```

---

### 4.4 评论审核

#### 评论列表

- **接口**：`GET /api/admin/comment/list`
- **描述**：分页查询全站评论，含用户昵称、头像和景点名称，支持多维度筛选
- **请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| attractionId | Long | 否 | 按景点筛选 |
| userId | Long | 否 | 按用户筛选 |
| keyword | String | 否 | 评论内容关键词 |
| page | Integer | 否 | 页码，默认1 |
| size | Integer | 否 | 每页条数，默认10 |

- **响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 10,
        "userId": 1,
        "userNickname": "Alice",
        "userAvatar": null,
        "attractionId": 51,
        "attractionName": "故宫博物院",
        "content": "非常壮观！",
        "parentId": 0,
        "likes": 3,
        "createdTime": "2026-02-01T14:30:00"
      }
    ],
    "total": 200,
    "size": 10,
    "current": 1,
    "pages": 20
  }
}
```

---

#### 删除评论（管理员）

- **接口**：`DELETE /api/admin/comment/{commentId}`
- **描述**：管理员强制删除任意评论（逻辑删除），无需校验评论归属，同步更新景点评论计数
- **路径参数**：`commentId` - 评论ID
- **响应示例**：

```json
{
  "code": 200,
  "message": "评论已删除",
  "data": null
}
```

---

### 4.5 数据统计与分析

#### 综合统计

- **接口**：`GET /api/admin/statistics`
- **描述**：返回系统核心统计指标、热门排行榜和近7天趋势数据，一次请求获取仪表盘所需全部数据
- **响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "totalUsers": 1024,
    "totalAttractions": 320,
    "totalComments": 4800,
    "totalFavorites": 9600,
    "hotAttractions": [
      {
        "id": 51,
        "name": "故宫博物院",
        "cityName": "北京",
        "collectCount": 500,
        "commentCount": 300,
        "rating": 4.9
      }
    ],
    "hotCities": [
      {
        "id": 1,
        "cityName": "北京",
        "hotScore": 100,
        "attractionCount": 45
      }
    ],
    "trend": [
      { "date": "2026-02-13", "newUsers": 5, "newComments": 20, "newFavorites": 35 },
      { "date": "2026-02-14", "newUsers": 8, "newComments": 30, "newFavorites": 50 },
      { "date": "2026-02-19", "newUsers": 12, "newComments": 45, "newFavorites": 70 }
    ]
  }
}
```

---

## 📞 联系方式

如有问题，请联系开发团队。
