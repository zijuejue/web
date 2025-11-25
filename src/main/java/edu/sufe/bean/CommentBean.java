package edu.sufe.bean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentBean implements Serializable {
    private Long id;
    private String courseId;
    private String courseType;
    private Long userId;
    private String username;
    private Boolean anonymous;
    private Long parentId;
    private String content;
    private String htmlContent;
    private Integer likeCount;
    private Integer replyCount;
    private Boolean pinned;
    private Boolean deleted;
    private String clientTempId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
