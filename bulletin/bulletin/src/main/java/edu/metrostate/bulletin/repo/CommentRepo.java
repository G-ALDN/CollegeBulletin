package edu.metrostate.bulletin.repo;

import edu.metrostate.bulletin.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepo extends JpaRepository<Comment, Long> {

    // Find all comments for a specific content
    List<Comment> findByContentId(Long contentId);

    // Custom query to get comments with pagination
    @Query("SELECT c FROM Comment c WHERE c.content.id = :contentId ORDER BY c.date DESC")
    List<Comment> findRecentComments(@Param("contentId") Long contentId);

    // Count comments for a content
    long countByContentId(Long contentId);
}
