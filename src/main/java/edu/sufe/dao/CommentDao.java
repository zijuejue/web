package edu.sufe.dao;

import edu.sufe.bean.CommentBean;
import edu.sufe.bean.CommentLikeBean;

import java.util.List;
import java.util.Optional;

public interface CommentDao {
    List<CommentBean> selectCommentsByCourse(String courseId, String courseType, int offset, int limit);
    Optional<CommentBean> selectCommentById(Long id);
    int insertComment(CommentBean comment);
    int updateComment(CommentBean comment);
    int softDeleteComment(Long id);
    int updateLikeCounters(Long id, int delta);
    Optional<CommentLikeBean> selectCommentLike(Long commentId, Long userId);
    int upsertCommentLike(CommentLikeBean like);
    int softDeleteCommentLike(Long commentId, Long userId);
}
