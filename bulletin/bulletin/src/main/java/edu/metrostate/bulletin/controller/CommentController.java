package edu.metrostate.bulletin.controller;

import edu.metrostate.bulletin.model.Comment;
import edu.metrostate.bulletin.model.CommentDto;
import edu.metrostate.bulletin.model.Content;
import edu.metrostate.bulletin.service.CommentService;
import edu.metrostate.bulletin.service.ContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequestMapping("/api/v1/comments")
public class CommentController {

    private final CommentService commentService;
    private final ContentService contentService;

    @Autowired
    public CommentController(CommentService commentService, ContentService contentService) {
        this.commentService = commentService;
        this.contentService = contentService;
    }

    @PostMapping
    public ResponseEntity<Comment> addComment(
            @RequestBody CommentDto commentDto) {

        Content content = contentService.getContent(commentDto.getContentId());
        Comment comment = new Comment(commentDto.getText(), commentDto.getAuthor(), content);

        return ok(commentService.addComment(comment));
    }

    @GetMapping("/content/{contentId}")
    public ResponseEntity<List<Comment>> getCommentsForContent(@PathVariable Long contentId) {
        return ok(commentService.getCommentsByContentId(contentId));
    }
    @GetMapping("")
    public ResponseEntity<List<Comment>> getAllComments() {
        return ok(commentService.getAllComments());
    }

    @PutMapping("/content/{commentId}")
    public ResponseEntity<Void> updateComment(@RequestBody Comment updatedComment, @PathVariable Long commentId) {
        Comment oldComment = commentService.getCommentById(commentId);
        Content content = oldComment.getContent();
        Comment newComment = new Comment(updatedComment.getText(), oldComment.getAuthor(), content);
        content.updateComment(oldComment, newComment);
        commentService.updateComment(newComment);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/content/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.noContent().build();
    }
}
