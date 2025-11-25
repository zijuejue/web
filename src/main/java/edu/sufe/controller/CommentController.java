package edu.sufe.controller;

import edu.sufe.bean.CommentBean;
import edu.sufe.common.PageResponse;
import edu.sufe.common.Result;
import edu.sufe.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    // 1. 获取评论列表
    @GetMapping
    public Result<PageResponse<CommentBean>> list(
            @RequestParam String courseId,
            @RequestParam(defaultValue = "default") String courseType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageResponse<CommentBean> data = commentService.listComments(courseId, courseType, page, size);
        return Result.success(data);
    }

    // 2. 获取评论详情
    @GetMapping("/{id}")
    public Result<CommentBean> detail(@PathVariable Long id) {
        return Result.success(commentService.getCommentDetail(id));
    }

    // 3. 发布评论
    @PostMapping
    public Result<CommentBean> create(@RequestBody CommentBean comment) {
        // 可以在此处从 SecurityContext 获取当前用户ID并注入 comment
        // Long userId = ...
        // comment.setUserId(userId);

        return Result.success(commentService.createComment(comment));
    }

    // 4. 编辑评论
    @PutMapping("/{id}")
    public Result<CommentBean> edit(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {

        // 模拟获取参数，实际应做好类型转换或使用DTO
        Long userId = Long.valueOf(body.get("userId").toString());
        String content = (String) body.get("content");
        String htmlContent = (String) body.get("htmlContent");

        return Result.success(commentService.editComment(id, userId, content, htmlContent));
    }

    // 5. 删除评论
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, @RequestParam Long userId) {
        if (commentService.deleteComment(id, userId)) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    // 6. 点赞/取消点赞
    @PostMapping("/{id}/like")
    public Result<Map<String, Boolean>> like(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        String username = (String) body.get("username");

        boolean isLiked = commentService.toggleLike(id, userId, username);
        return Result.success(Map.of("liked", isLiked));
    }
}