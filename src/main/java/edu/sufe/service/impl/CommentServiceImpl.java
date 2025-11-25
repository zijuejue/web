package edu.sufe.service.impl;

import edu.sufe.bean.CommentBean;
import edu.sufe.bean.CommentLikeBean;
import edu.sufe.common.BusinessException;
import edu.sufe.common.PageResponse;
import edu.sufe.common.ResultCode;
import edu.sufe.dao.CommentDao;
import edu.sufe.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentDao commentDao;

    @Override
    public PageResponse<CommentBean> listComments(String courseId, String courseType, int page, int size) {
        int offset = (page - 1) * size;
        List<CommentBean> list = commentDao.selectCommentsByCourse(courseId, courseType, offset, size);

        // 简单的 hasMore 判断：如果取回的条数等于 limit，则假设还有下一页
        boolean hasMore = list.size() == size;

        return new PageResponse<>(list, page, size, hasMore);
    }

    @Override
    public CommentBean getCommentDetail(Long id) {
        return commentDao.selectCommentById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "评论不存在或已被删除"));
    }

    @Override
    @Transactional
    public CommentBean createComment(CommentBean comment) {
        // 1. 基础参数校验
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_VALID_ERROR, "评论内容不能为空");
        }

        // 2. 初始化默认值
        comment.setLikeCount(0);
        comment.setReplyCount(0);
        comment.setPinned(false);
        comment.setDeleted(false);

        // 3. 插入数据库
        int rows = commentDao.insertComment(comment);
        if (rows <= 0) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "评论发布失败");
        }

        // 注意：由于Dao层 insertComment 返回的是 int 而不是 KeyHolder，
        // 这里返回的 comment 对象中 id 仍然为 null。
        // 如果需要返回 ID，需要修改 Dao 层逻辑。
        return comment;
    }

    @Override
    @Transactional
    public CommentBean editComment(Long id, Long userId, String content, String htmlContent) {
        // 1. 查询并校验权限
        CommentBean existing = getCommentDetail(id);
        if (!existing.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权修改此评论");
        }

        // 2. 更新内容
        existing.setContent(content);
        existing.setHtmlContent(htmlContent);

        int rows = commentDao.updateComment(existing);
        if (rows <= 0) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "更新评论失败");
        }
        return existing;
    }

    @Override
    @Transactional
    public boolean deleteComment(Long id, Long userId) {
        // 1. 查询并校验权限
        CommentBean existing = getCommentDetail(id);

        // 假设 userId 为 1 的是管理员，或者必须是本人
        boolean isAdmin = (userId == 1L);
        if (!existing.getUserId().equals(userId) && !isAdmin) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权删除此评论");
        }

        return commentDao.softDeleteComment(id) > 0;
    }

    @Override
    @Transactional
    public boolean toggleLike(Long id, Long userId, String username) {
        // 1. 确认评论存在
        getCommentDetail(id);

        // 2. 查询点赞记录
        Optional<CommentLikeBean> likeOp = commentDao.selectCommentLike(id, userId);

        if (likeOp.isPresent()) {
            // 已点赞 -> 取消
            commentDao.softDeleteCommentLike(id, userId);
            commentDao.updateLikeCounters(id, -1);
            return false; // 当前状态：未点赞
        } else {
            // 未点赞 -> 新增/更新
            CommentLikeBean like = CommentLikeBean.builder()
                    .commentId(id)
                    .userId(userId)
                    .username(username)
                    .liked(true)
                    .build();
            commentDao.upsertCommentLike(like);
            commentDao.updateLikeCounters(id, 1);
            return true; // 当前状态：已点赞
        }
    }
}