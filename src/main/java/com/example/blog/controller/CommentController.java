package com.example.blog.controller;

import com.example.blog.entity.Comment;
import com.example.blog.entity.Post;
import com.example.blog.service.CommentService;
import com.example.blog.service.PostService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class CommentController {

    private final CommentService commentService;
    private final PostService postService;

    public CommentController(
            CommentService commentService,
            PostService postService) {

        this.commentService = commentService;
        this.postService = postService;
    }


    @PostMapping("/posts/{postId}/comments")
    public String addComment(
            @PathVariable("postId") Long postId,
            @Valid @ModelAttribute("commentForm") Comment comment,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            Post post = postService.getPostById(postId);
            List<Comment> comments =
                    commentService.getCommentsByPostId(postId);
            model.addAttribute("post", post);
            model.addAttribute("comments", comments);
            model.addAttribute("commentCount",
                    commentService.getCommentCount(postId));
            return "posts/details";
        }
        commentService.addComment(postId, comment);
        return "redirect:/posts/" + postId;
    }


    @PostMapping("/posts/comments/{commentId}/delete")
    public String deleteComment(
            @PathVariable Long commentId,
            @RequestParam Long postId) {
        Comment comment = commentService.getCommentById(commentId);
        if (!comment.getPost().getId().equals(postId)) {
            throw new IllegalArgumentException("Invalid post ID");
        }
        commentService.deleteComment(commentId);
        return "redirect:/posts/" + postId;
    }


@GetMapping("/posts/comments/{commentId}/edit")
public String showEditCommentForm(
        @PathVariable Long commentId,
        Model model) {
    commentService.checkCanEditComment(commentId);
    Comment comment = commentService.getCommentById(commentId);
    model.addAttribute("commentForm", comment);

    return "posts/edit-comment";
}


    @PostMapping("/posts/comments/{commentId}/edit")
    public String updateComment(
            @PathVariable Long commentId,
            @RequestParam("comment") String newCommentText) {

        Comment existingComment =
                commentService.getCommentById(commentId);

        commentService.updateComment(commentId, newCommentText);

        return "redirect:/posts/" + existingComment.getPost().getId();
    }

}


