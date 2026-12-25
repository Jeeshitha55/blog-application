package com.example.blog.service;

import com.example.blog.entity.Comment;
import com.example.blog.entity.Post;
import com.example.blog.entity.User;
import com.example.blog.repository.CommentRepository;
import com.example.blog.repository.PostRepository;
import com.example.blog.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public CommentService(
            CommentRepository commentRepository,
            PostRepository postRepository,
            UserRepository userRepository) {

        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    public Comment addComment(Long postId, Comment comment){
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        comment.setPost(post);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null &&
                authentication.isAuthenticated() &&
                !"anonymousUser".equals(authentication.getPrincipal())) {

            User currentUser = userRepository.findByEmail(
                    authentication.getName()
            ).orElseThrow(() -> new RuntimeException("User not found"));

            comment.setSubmittedBy(currentUser);
        }
        return commentRepository.save(comment);
    }

    public Comment getCommentById(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
    }

    @Transactional
    public void updateComment(Long commentId, String newCommentText) {
        Comment existingComment = getCommentById(commentId);
        checkCommentOwnership(existingComment);
        existingComment.setComment(newCommentText);
    }

    public List<Comment> getCommentsByPostId(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId);
    }

    @Transactional
    public void deleteComment(Long commentId) {
        Comment comment = getCommentById(commentId);
        checkCommentOwnership(comment);
        commentRepository.delete(comment);
    }

    public long getCommentCount(Long postId) {
        return commentRepository.countByPost_Id(postId);
    }


    private void checkCommentOwnership(Comment comment) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AccessDeniedException("Please log in first.");
        }
        User currentUser = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() -> new RuntimeException("User not found"));

        if ("ADMIN".equals(currentUser.getRole())) {
            return;
        }

        Post post = comment.getPost();
        User postOwner = post.getCreatedBy();

        if ("AUTHOR".equals(currentUser.getRole()) &&
                postOwner != null &&
                postOwner.getId().equals(currentUser.getId())) {
            return;
        }
        throw new AccessDeniedException(
                "You cannot edit or delete this comment because you are not the owner of the post."
        );
    }

    @Transactional(readOnly = true)
    public void checkCanEditComment(Long commentId) {
        Comment comment = getCommentById(commentId);
        checkCommentOwnership(comment);
    }
}