package edu.metrostate.bulletin.service;

import edu.metrostate.bulletin.model.Comment;
import edu.metrostate.bulletin.model.Content;
import edu.metrostate.bulletin.repo.CommentRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepo commentRepo;

    @Autowired
    public CommentService(CommentRepo commentRepo) {
        this.commentRepo = commentRepo;
    }

    public Comment addComment(Comment comment) {
        return commentRepo.save(comment);
    }

    public List<Comment> getCommentsByContentId(Long contentId) {
        return commentRepo.findByContentId(contentId);
    }

    public Comment getCommentById(Long commentId) {
        return commentRepo.findById(commentId).orElse(null);
    }

    public List<Comment> getAllComments() {
        return commentRepo.findAll();
    }

    public void deleteComment(Long commentId) {
        commentRepo.deleteById(commentId);
    }

    public long countCommentsByContentId(Long contentId) {
        return commentRepo.countByContentId(contentId);
    }

    public void updateComment(Comment comment) { commentRepo.save(comment); }
}
