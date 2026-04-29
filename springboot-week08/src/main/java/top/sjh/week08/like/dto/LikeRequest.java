package top.sjh.week08.like.dto;

import jakarta.validation.constraints.NotBlank;

public record LikeRequest(
        @NotBlank(message = "resourceType 不能为空")
        String resourceType,
        @NotBlank(message = "resourceId 不能为空")
        String resourceId
) {
}