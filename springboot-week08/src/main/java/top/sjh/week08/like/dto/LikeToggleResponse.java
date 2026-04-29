package top.sjh.week08.like.dto;

public record LikeToggleResponse(
        boolean liked,    // 操作后的点赞状态 true=已赞
        long totalLikes   // 操作后该资源的总点赞数
) {
}