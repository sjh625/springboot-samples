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