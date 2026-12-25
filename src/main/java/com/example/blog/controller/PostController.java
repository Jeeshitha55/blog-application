package com.example.blog.controller;

import com.example.blog.entity.Post;
import com.example.blog.service.PostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;
import com.example.blog.entity.Tags;
import com.example.blog.service.CommentService;
import com.example.blog.entity.Comment;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


@Controller
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;
    private final CommentService commentService;
    public PostController(PostService postService,CommentService commentService) {
        this.postService = postService;
        this.commentService=commentService;
    }

    @GetMapping("/new")
    public String showCreatePostForm(Model model) {
        model.addAttribute("post", new Post());
        return "posts/create";
    }

    @PostMapping
    public String createPost(@Valid @ModelAttribute Post post, BindingResult result,
                             Model model) {
        if (result.hasErrors()) {
            return "posts/create";
        }
        postService.createPost(post);
        return "redirect:/posts";
    }

    @GetMapping
    public String getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) List<Long> tagIds,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "AND") String filterType,
            Model model) {


        Sort sorting = switch (sort) {
            case "oldest" -> Sort.by("publishedAt").ascending();
            default -> Sort.by("publishedAt").descending();
        };

        Pageable pageable = PageRequest.of(page, size, sorting);



        LocalDateTime start = null;
        LocalDateTime end = null;

        // startDate is a String received from the browser.
        if (startDate != null && !startDate.isBlank()) {
            start = LocalDate.parse(startDate).atStartOfDay();
        }

        if (endDate != null && !endDate.isBlank()) {
            end = LocalDate.parse(endDate).atTime(LocalTime.MAX);
        }

        Page<Post> postPage = postService.filterPosts(
                keyword,
                author,
                tagIds,
                start,
                end,
                filterType,
                pageable
        );


        List<Post> posts = postPage.getContent();

        Map<Long, Long> commentCounts = new HashMap<>();

        for (Post post : posts) {
            commentCounts.put(post.getId(),
                    commentService.getCommentCount(post.getId()));
        }
        model.addAttribute("posts", posts);
        model.addAttribute("commentCounts", commentCounts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", postPage.getTotalPages());
        model.addAttribute("totalItems", postPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("author", author);
        model.addAttribute("sort", sort);
        model.addAttribute("tagIds", tagIds);
        model.addAttribute("allTags", postService.getAllTags());
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "posts/list";
    }


    @GetMapping("/{id}")
    public String getPostById(@PathVariable Long id, Model model) {

        Post post = postService.getPostById(id);

        List<Comment> comments=commentService.getCommentsByPostId(id);
        long commentCount = commentService.getCommentCount(id);

        model.addAttribute("post", post);
        model.addAttribute("comments",comments);
        model.addAttribute("commentForm", new Comment());
        model.addAttribute("commentCount", commentCount);

        return "posts/details";
    }


    @GetMapping("/{id}/edit")
    public String showEditPostForm(
            @PathVariable Long id,
            Model model) {

        try {
            Post post = postService.getPostForEditing(id);

            StringBuilder tagNames = new StringBuilder();
            for (Tags tag : post.getTags()) {
                if (tagNames.length() > 0) {
                    tagNames.append(", ");
                }
                tagNames.append(tag.getName());
            }

            post.setTagNames(tagNames.toString());

            model.addAttribute("post", post);
            return "posts/edit";
        } catch (AccessDeniedException exception) {

            model.addAttribute("message",
                    "You cannot edit this post because you are not the owner. "
                            + "Only the owner or an administrator can edit it.");
            return "access-denied";
        }
    }

    //update existing post
    @PostMapping("/{id}/edit")
    public String updatePost(
            @PathVariable Long id,
             @ModelAttribute  Post post){
        postService.updatePost(id, post);
        return "redirect:/posts/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deletePost(
            @PathVariable Long id,
            Model model) {
        try {
            postService.deletePost(id);
            return "redirect:/posts";
        } catch (AccessDeniedException exception) {

            model.addAttribute("message",
                    "You cannot delete this post because you are not the owner. "
                            + "Only the owner or an administrator can delete it.");
            return "access-denied";
        }
    }
}