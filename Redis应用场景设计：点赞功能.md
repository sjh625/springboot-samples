# Redis 应用场景设计：点赞功能

## 一、功能描述

### 1.1 业务目标

用户在浏览内容（如文章、评论、动态等）时，可以对感兴趣的内容进行点赞；服务端记录点赞状态，支持取消点赞，并实时展示点赞总数；用户可查看自己是否已点赞，系统可统计热门内容。

### 1.2 功能要点

| 要点       | 说明                                                         |
| ---------- | ------------------------------------------------------------ |
| 点赞/取消  | 用户对同一目标只能点赞一次，再次点击则取消点赞。             |
| 存储设计   | 使用 Redis 的 **Set** 数据结构存储每个资源下的点赞用户 ID 集合，Set 天然保证用户唯一性。 |
| 计数查询   | 通过 `SCARD` 获取集合元素个数，即点赞总数，无需单独维护计数器。 |
| 状态判断   | 通过 `SISMEMBER` 快速判断用户是否已点赞。                    |
| 时效性     | 点赞记录默认长期有效（除非业务要求自动过期，如活动期间），不设 TTL。若需要定时清除，可用 `EXPIRE` 或换用 `Sorted Set`。 |
| 一次性消费 | 无消费概念，点赞是状态变更，可反复切换。                     |

## 二、设计思路

### 2.1 数据类型选取

- 每个资源（用 `resourceType` + `resourceId` 标识）下的所有点赞用户，采用 **Redis Set** 存储用户 ID。
- Set 特点：元素无序、唯一，支持快速添加、删除、判断成员和统计基数，完美契合点赞场景。
- 不选用 Hash 或 String：Hash 虽可存储字段到用户 ID 的映射，但判断和删除需要遍历字段或额外设计；String 无法表达集合关系。

### 2.2 Key 设计

- **前缀常量**：`LikeRedisKey.PREFIX` = `week08:like:`
- **完整 key**：`LikeRedisKey.of(resourceType, resourceId)` → `week08:like:{resourceType}:{resourceId}`
  - `resourceType` 用于区分不同业务对象（如 `article`、`comment`、`reply`）。
  - `resourceId` 是该业务对象的唯一标识（如文章 ID、评论 ID）。
- 同一用户对同一资源只能存在于 Set 中一次，再次点赞为取消操作。

### 2.3 值与时间

| 项目     | 实现                                                         |
| -------- | ------------------------------------------------------------ |
| 值       | Set 的成员为字符串形式的用户 ID（如 `"10001"`）。            |
| 有效时间 | 默认永久有效。若业务需要（如限时活动），可在创建 key 后设置 TTL（如 `EXPIRE key 604800` 保留 7 天）。 |

### 2.4 与整体架构的关系

[客户端] → [LikeController] → [LikeService] → Redis（Set + SCARD + SISMEMBER + SADD/SREM）
↓
[可选] 异步更新数据库中的点赞总数

## 三、实现方法

### 3.1 工程中的类与包

| 说明            | 路径                                                        |
| --------------- | ----------------------------------------------------------- |
| Redis Key 工具  | `src/main/java/top/mqxu/week08/like/LikeRedisKey.java`      |
| 业务服务        | `src/main/java/top/mqxu/week08/like/LikeService.java`       |
| HTTP 接口       | `src/main/java/top/mqxu/week08/like/LikeController.java`    |
| 入参/出参 DTO   | `src/main/java/top/mqxu/week08/like/dto/*.java`             |
| 底层 Redis 封装 | `src/main/java/top/mqxu/week08/util/RedisUtil.java`（复用） |

### 3.2 Redis 操作（`LikeService`）

| 步骤                         | 方法/说明                                                    |
| ---------------------------- | ------------------------------------------------------------ |
| 点赞                         | `redisUtil.sAdd(key, userId)`，返回添加成功的数量（1 或 0）。 |
| 取消点赞                     | `redisUtil.sRemove(key, userId)`，返回移除成功的数量。       |
| 查询点赞总数                 | `redisUtil.sSize(key)`，返回 Set 大小。                      |
| 判断用户是否点赞             | `redisUtil.sIsMember(key, userId)`，返回 `true/false`。      |
| （可选）批量获取用户点赞状态 | 循环调用或使用 pipeline 优化。                               |

对应源码：`LikeService#like`、`#unlike`、`#isLiked`、`#countLikes`。

### 3.3 HTTP 接口

**Controller 基础路径**：`/api/like`（类上加注解 `@RequestMapping`）

| 方法   | 路径               | 请求体                                                       | 成功响应（`ApiResult`）                                      | 异常响应                           |
| ------ | ------------------ | ------------------------------------------------------------ | ------------------------------------------------------------ | ---------------------------------- |
| `POST` | `/api/like/toggle` | `LikeRequest`：`{ "resourceType", "resourceId" }`，同时从认证上下文获取当前用户 ID（演示中通过请求头 `X-User-Id` 模拟） | `data` 为 `LikeToggleResponse`：含 `liked`（操作后是否点赞）和 `totalLikes` | 参数非法：400；资源类型不支持：422 |
| `GET`  | `/api/like/count`  | 请求参数 `resourceType`, `resourceId`                        | `data` 为 `LikeCountResponse`：`{ "totalLikes": number }`    | 同上                               |
| `GET`  | `/api/like/status` | 请求参数 `resourceType`, `resourceId`，用户 ID 从请求头获取  | `data` 为 `LikeStatusResponse`：`{ "liked": boolean }`       | 同上                               |

**说明**：

- `server.port` 以 `application.yml` 为准（沿用 `8888` 或自定义）。
- 联调时完整 URL 示例：`http://localhost:8888/api/like/count?resourceType=article&resourceId=100`

### 3.4 请求/响应 JSON 示例

**点赞/取消**

```http
POST /api/like/toggle
Content-Type: application/json
X-User-Id: 10001

{
  "resourceType": "article",
  "resourceId": "100"
}
```

**点赞后响应**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "liked": true,
    "totalLikes": 42
  }
}
```

**取消点赞后响应**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "liked": false,
    "totalLikes": 41
  }
}
```

**查询点赞总数**

```http
GET /api/like/count?resourceType=article&resourceId=100
```

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "totalLikes": 41
  }
}
```

**查询用户是否点赞**

```http
GET /api/like/status?resourceType=article&resourceId=100
X-User-Id: 10001
```

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "liked": false
  }
}
```

**参数校验失败响应（节选）**

```json
{
  "code": 400,
  "message": "resourceType 不能为空",
  "data": null
}
```

### 3.5 与 `RedisUtil` 的依赖关系

点赞模块依赖 `RedisUtil` 的 Set 能力：`sAdd`、`sRemove`、`sIsMember`、`sSize`。详见 [RedisUtil 使用场景与说明](./RedisUtil使用场景与说明.md) 中「4. Set」。

### 3.6 可选增强

| 方向         | 做法                                                         |
| ------------ | ------------------------------------------------------------ |
| 防重复点击   | 前端限流，后端可配合分布式锁，但 Set 本身保证同一用户不会重复计入。 |
| 点赞排行榜   | 改为使用 **Sorted Set**，score 为点赞时间戳或权重，可查询最新的点赞用户或热门资源。 |
| 异步持久化   | 点赞操作仅写 Redis，另起线程/消息队列异步更新数据库中的点赞计数字段，减少 DB 压力。 |
| 批量状态查询 | 对于分页内容，使用 `pipeline` 或 `RedisUtil.multiGet` 风格一次获取多个资源的点赞状态和计数。 |
| 用户点赞列表 | 可按用户维度存储 `user:likes:{userId}` Set，记录该用户点赞过的资源 ID，用于展示“我的点赞”。（注意数据一致性） |
| 资源热门分页 | 结合 ZSet 存储资源 ID → 点赞数，实现按点赞数排序的热门内容列表。 |

## 四、小结

点赞场景使用 **Redis Set** 存储每个资源下的点赞用户集合，可高效完成点赞/取消、计数和成员判断操作，结构简单、性能优异，并能天然保证不重复点赞。通过合理设计 Key 前缀和业务类型区分，可支持不同业务对象（文章、评论等）复用同一套逻辑。如需更复杂的排序或过期策略，可平滑迁移至 Sorted Set。

## 五、完整源码

### 5.1 `LikeRedisKey.java`

```java
package top.sjh.week08.like;

/**
 * 点赞功能在 Redis 中的 key 规则
 */
public final class LikeRedisKey {

    public static final String PREFIX = "week08:like:";

    private LikeRedisKey() {
    }

    /**
     * 生成存储某资源点赞用户集合的 key
     * @param resourceType 业务类型，如 article, comment
     * @param resourceId   资源 ID
     * @return 完整 Redis key
     */
    public static String of(String resourceType, String resourceId) {
        return PREFIX + resourceType + ":" + resourceId;
    }
}
```

### 5.2 DTO（`top.mqxu.week08.like.dto`）

#### **`ApiResult.java`**（复用短信模块的相同类，若未共用则新建）

```java
package top.sjh.week08.like.dto;

/**
 * 统一 JSON 包装
 */
public record ApiResult<T>(int code, String message, T data) {

    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(0, "success", data);
    }

    public static <T> ApiResult<T> error(int code, String message) {
        return new ApiResult<>(code, message, null);
    }
}
```

#### **`LikeRequest.java`**

```java
package top.sjh.week08.like.dto;

import jakarta.validation.constraints.NotBlank;

public record LikeRequest(
        @NotBlank(message = "resourceType 不能为空")
        String resourceType,
        @NotBlank(message = "resourceId 不能为空")
        String resourceId
) {
}
```

#### **`LikeToggleResponse.java`**

```java
package top.sjh.week08.like.dto;

public record LikeToggleResponse(
        boolean liked,    // 操作后的点赞状态 true=已赞
        long totalLikes   // 操作后该资源的总点赞数
) {
}
```

#### **`LikeCountResponse.java`**

```java
package top.sjh.week08.like.dto;

public record LikeCountResponse(
        long totalLikes
) {
}
```

#### **`LikeStatusResponse.java`**

```java
package top.sjh.week08.like.dto;

public record LikeStatusResponse(
        boolean liked
) {
}
```

### 5.3 `LikeService.java`

```java
package top.sjh.week08.like;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.sjh.week08.util.RedisUtil;

/**
 * 点赞服务：使用 Redis Set 存储每篇资源下的点赞用户 ID
 * <p>
 * 设计说明与 HTTP 约定见项目文档：{@code docs/Redis场景设计-点赞功能.md}
 */
@Service
@RequiredArgsConstructor
public class LikeService {

    private final RedisUtil redisUtil;

    /**
     * 点赞（如果未赞过）
     * @param resourceType 资源类型
     * @param resourceId   资源 ID
     * @param userId       用户 ID
     * @return 操作后是否已点赞（true 表示点赞成功，false 表示已赞过且操作无效）
     */
    public boolean like(String resourceType, String resourceId, String userId) {
        String key = LikeRedisKey.of(resourceType, resourceId);
        Long added = redisUtil.sAdd(key, userId);
        return added != null && added == 1;
    }

    /**
     * 取消点赞（如果已赞过）
     * @param resourceType 资源类型
     * @param resourceId   资源 ID
     * @param userId       用户 ID
     * @return 操作后是否已取消（true 表示取消成功，false 表示未赞过且操作无效）
     */
    public boolean unlike(String resourceType, String resourceId, String userId) {
        String key = LikeRedisKey.of(resourceType, resourceId);
        Long removed = redisUtil.sRemove(key, userId);
        return removed != null && removed == 1;
    }

    /**
     * 点赞或取消点赞（一键切换）
     * @param resourceType 资源类型
     * @param resourceId   资源 ID
     * @param userId       用户 ID
     * @return 操作后的点赞状态（true=已赞，false=未赞）
     */
    public boolean toggle(String resourceType, String resourceId, String userId) {
        String key = LikeRedisKey.of(resourceType, resourceId);
        if (redisUtil.sIsMember(key, userId)) {
            redisUtil.sRemove(key, userId);
            return false;
        } else {
            redisUtil.sAdd(key, userId);
            return true;
        }
    }

    /**
     * 查询资源总点赞数
     * @param resourceType 资源类型
     * @param resourceId   资源 ID
     * @return 点赞总数
     */
    public long countLikes(String resourceType, String resourceId) {
        String key = LikeRedisKey.of(resourceType, resourceId);
        Long size = redisUtil.sSize(key);
        return size == null ? 0L : size;
    }

    /**
     * 判断用户是否已点赞
     * @param resourceType 资源类型
     * @param resourceId   资源 ID
     * @param userId       用户 ID
     * @return true=已点赞
     */
    public boolean isLiked(String resourceType, String resourceId, String userId) {
        String key = LikeRedisKey.of(resourceType, resourceId);
        Boolean member = redisUtil.sIsMember(key, userId);
        return Boolean.TRUE.equals(member);
    }
}
```

### 5.4 `LikeController.java`

```java
package top.sjh.week08.like;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import top.sjh.week08.like.dto.*;

import java.util.stream.Collectors;

/**
 * 点赞 HTTP 接口
 * <p>点赞/取消：POST /api/like/toggle
 * <p>查点赞数：GET /api/like/count
 * <p>查点赞状态：GET /api/like/status
 */
@RestController
@RequestMapping("/api/like")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    /**
     * 切换点赞状态（点赞 -> 取消，取消 -> 点赞）
     * 用户 ID 从请求头 X-User-Id 获取（生产环境应从认证上下文获取）
     */
    @PostMapping("/toggle")
    public ResponseEntity<ApiResult<LikeToggleResponse>> toggle(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody @Valid LikeRequest request) {
        if (userId == null || userId.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResult.error(400, "缺少用户标识 X-User-Id"));
        }
        boolean liked = likeService.toggle(request.resourceType(), request.resourceId(), userId);
        long totalLikes = likeService.countLikes(request.resourceType(), request.resourceId());
        return ResponseEntity.ok(ApiResult.success(new LikeToggleResponse(liked, totalLikes)));
    }

    /**
     * 查询资源点赞总数
     */
    @GetMapping("/count")
    public ApiResult<LikeCountResponse> count(
            @RequestParam String resourceType,
            @RequestParam String resourceId) {
        long total = likeService.countLikes(resourceType, resourceId);
        return ApiResult.success(new LikeCountResponse(total));
    }

    /**
     * 查询当前用户是否已点赞
     */
    @GetMapping("/status")
    public ApiResult<LikeStatusResponse> status(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam String resourceType,
            @RequestParam String resourceId) {
        if (userId == null || userId.isBlank()) {
            return ApiResult.error(400, "缺少用户标识 X-User-Id");
        }
        boolean liked = likeService.isLiked(resourceType, resourceId, userId);
        return ApiResult.success(new LikeStatusResponse(liked));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResult<Void> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ApiResult.error(400, msg.isEmpty() ? "参数不合法" : msg);
    }
}
```

### 5.5 `RedisUtil.java`（复用已有类，无需修改）

> 点赞功能使用其中的 `sAdd`、`sRemove`、`sIsMember`、`sSize` 等方法，原工具类已支持。

### 5.6 `application.yml`（沿用短信模块配置，无需额外修改）

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password:
      timeout: 5000ms
      database: 0
      lettuce:
        pool:
          max-active: 200
          max-wait: -1ms
          max-idle: 10
          min-idle: 0
          time-between-eviction-runs: 60s

server:
  port: 8888
```

