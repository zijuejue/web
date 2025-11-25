package edu.sufe.service;

import edu.sufe.bean.CommentBean;
import edu.sufe.common.PageResponse;

public interface CommentService {
    // 列表查询
    PageResponse<CommentBean> listComments(String courseId, String courseType, int page, int size);

    // 详情
    CommentBean getCommentDetail(Long id);

    // 创建评论/回复
    CommentBean createComment(CommentBean comment);

    // 编辑
    CommentBean editComment(Long id, Long userId, String content, String htmlContent);

    // 删除
    boolean deleteComment(Long id, Long userId);

    // 点赞/取消点赞
    boolean toggleLike(Long id, Long userId, String username);
}