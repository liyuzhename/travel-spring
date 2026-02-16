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

## 🔜 二、城市与景点模块（待开发）

### 2.1 城市相关接口（规划中）

- `GET /api/city/list` - 获取城市列表
- `GET /api/city/hot` - 获取热门城市
- `GET /api/city/{id}` - 获取城市详情
- `GET /api/city/search?keyword=北京` - 搜索城市

### 2.2 景点相关接口（规划中）

- `GET /api/attraction/list` - 获取景点列表（分页）
- `GET /api/attraction/{id}` - 获取景点详情
- `GET /api/attraction/recommend` - 个性化推荐景点
- `GET /api/attraction/hot` - 热门景点排行榜
- `GET /api/attraction/similar/{id}` - 相似景点推荐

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

### 待开发功能
- ⏳ 城市与景点推荐模块
- ⏳ 社交互动模块
- ⏳ 后台管理模块
- ⏳ JWT 拦截器（接口鉴权）

---

## 📞 联系方式

如有问题，请联系开发团队。
