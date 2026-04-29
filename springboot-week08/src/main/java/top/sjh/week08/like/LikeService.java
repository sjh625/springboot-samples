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