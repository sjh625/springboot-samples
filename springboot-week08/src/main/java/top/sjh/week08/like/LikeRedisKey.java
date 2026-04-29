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
