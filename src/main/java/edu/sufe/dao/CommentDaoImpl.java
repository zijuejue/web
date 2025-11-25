package edu.sufe.dao;

import edu.sufe.bean.CommentBean;
import edu.sufe.bean.CommentLikeBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("commentDaoImpl")
public class CommentDaoImpl implements CommentDao {
    private static final BeanPropertyRowMapper<CommentBean> COMMENT_ROW_MAPPER =
            new BeanPropertyRowMapper<>(CommentBean.class);
    private static final BeanPropertyRowMapper<CommentLikeBean> LIKE_ROW_MAPPER =
            new BeanPropertyRowMapper<>(CommentLikeBean.class);
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<CommentBean> selectCommentsByCourse(String courseId, String courseType, int offset, int limit) {
        String sql = """
            SELECT *
            FROM comment
            WHERE course_id = ? AND course_type = ? AND deleted = 0
            ORDER BY pinned DESC, created_at DESC
            LIMIT ? OFFSET ?
            """;
        return jdbcTemplate.query(sql, COMMENT_ROW_MAPPER, courseId, courseType, limit, offset);
    }

    @Override
    public Optional<CommentBean> selectCommentById(Long id) {
        String sql = "SELECT * FROM comment WHERE id = ? AND deleted = 0";
        return jdbcTemplate.query(sql, COMMENT_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public int insertComment(CommentBean comment) {
        String sql = """
            INSERT INTO comment (course_id, course_type, user_id, username, anonymous, parent_id,
                                 content, html_content, like_count, reply_count, pinned, deleted,
                                 client_temp_id, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
            """;
        return jdbcTemplate.update(sql,
                comment.getCourseId(), comment.getCourseType(), comment.getUserId(), comment.getUsername(),
                comment.getAnonymous(), comment.getParentId(), comment.getContent(), comment.getHtmlContent(),
                comment.getLikeCount(), comment.getReplyCount(), comment.getPinned(), comment.getDeleted(),
                comment.getClientTempId());
    }

    @Override
    public int updateComment(CommentBean comment) {
        String sql = """
            UPDATE comment
            SET content = ?, html_content = ?, pinned = ?, updated_at = NOW()
            WHERE id = ? AND deleted = 0
            """;
        return jdbcTemplate.update(sql,
                comment.getContent(), comment.getHtmlContent(), comment.getPinned(), comment.getId());
    }

    @Override
    public int softDeleteComment(Long id) {
        String sql = "UPDATE comment SET deleted = 1, updated_at = NOW() WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    @Override
    public int updateLikeCounters(Long id, int delta) {
        String sql = "UPDATE comment SET like_count = like_count + ?, updated_at = NOW() WHERE id = ? AND deleted = 0";
        return jdbcTemplate.update(sql, delta, id);
    }

    @Override
    public Optional<CommentLikeBean> selectCommentLike(Long commentId, Long userId) {
        String sql = "SELECT * FROM comment_like WHERE comment_id = ? AND user_id = ? AND liked = 1";
        return jdbcTemplate.query(sql, LIKE_ROW_MAPPER, commentId, userId).stream().findFirst();
    }

    @Override
    public int upsertCommentLike(CommentLikeBean like) {
        String sql = """
            INSERT INTO comment_like (comment_id, user_id, username, liked, created_at, updated_at)
            VALUES (?, ?, ?, 1, NOW(), NOW())
            ON DUPLICATE KEY UPDATE liked = VALUES(liked), updated_at = NOW()
            """;
        return jdbcTemplate.update(sql, like.getCommentId(), like.getUserId(), like.getUsername());
    }

    @Override
    public int softDeleteCommentLike(Long commentId, Long userId) {
        String sql = "UPDATE comment_like SET liked = 0, updated_at = NOW() WHERE comment_id = ? AND user_id = ?";
        return jdbcTemplate.update(sql, commentId, userId);
    }
}
