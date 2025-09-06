package edu.metrostate.bulletin.service;

import edu.metrostate.bulletin.model.Category;
import edu.metrostate.bulletin.model.Comment;
import edu.metrostate.bulletin.model.Content;
import edu.metrostate.bulletin.repo.CategoryRepo;
import edu.metrostate.bulletin.repo.CommentRepo;
import edu.metrostate.bulletin.repo.ContentRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ContentService {
    private ContentRepo contentRepo;
    private CommentRepo commentRepo;
    private CategoryRepo categoryRepo;

    @Autowired
    public ContentService(CategoryRepo categoryRepo, ContentRepo contentRepo, CommentRepo commentRepo) {
        this.categoryRepo = categoryRepo;
        this.contentRepo = contentRepo;
        this.commentRepo = commentRepo;
    }


    public Content getContent(Long id) {
        return contentRepo.findById(id).orElse(null);
    }

    public List<Content> getAllContents() {
        return contentRepo.findAll();
    }

    public Content addContent(Content content) {
        return contentRepo.save(content);
    }

    public Content updateContent(Content content) {
        return contentRepo.save(content);
    }

    public void deleteContent(Long id) {
        contentRepo.deleteById(id);
    }

    public Optional<Content> findById(Long contentId) {
        return contentRepo.findById(contentId);
    }

    public Comment getComment(Long id) {
        return commentRepo.findById(id).orElse(null);
    }

    public List<Comment> getAllComments() {
        return commentRepo.findAll();
    }

    public void addComment(Comment comment) {
        commentRepo.save(comment);
    }

    public void updateComment(Comment comment) {
        commentRepo.save(comment);
    }

    public void deleteComment(Long id) {
        commentRepo.deleteById(id);
    }

    public Category getCategory(Long id) {
        return categoryRepo.findById(id).orElse(null);
    }

    public List<Category> getAllCategories() {
        return categoryRepo.findAll();
    }

    public void addCategory(Category category) {
        categoryRepo.save(category);
    }

    public void updateCategory(Category category) {
        categoryRepo.save(category);
    }

    public void deleteCategory(Long id) {
        categoryRepo.deleteById(id);
    }

}
