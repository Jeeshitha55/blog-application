package com.example.blog.service;

import com.example.blog.entity.Post;
import com.example.blog.repository.PostRepository;
import org.springframework.stereotype.Service;
import com.example.blog.entity.Tags;
import com.example.blog.repository.TagsRepository;

import java.util.*;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.blog.specification.PostSpecification;
import com.example.blog.entity.User;
import com.example.blog.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;



import java.time.LocalDateTime;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final TagsRepository tagsRepository;
    private final UserRepository userRepository;
    public PostService(PostRepository postRepository,TagsRepository tagsRepository,UserRepository userRepository) {
        this.postRepository = postRepository;
        this.tagsRepository=tagsRepository;
        this.userRepository = userRepository;
    }


    @Transactional
    public Post createPost(Post post) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getPrincipal().equals("anonymousUser")) {
            throw new IllegalStateException(
                    "You must log in to create a post"
            );
        }

        User currentUser =
                userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->  new RuntimeException("User not found") );

        post.setCreatedBy(currentUser);

        if ("AUTHOR".equals(currentUser.getRole())) {
            post.setAuthor(currentUser.getName());
        }

        post.setPublishedAt(LocalDateTime.now());
        post.setIsPublished(true);
        if (post.getContent() != null) {
            String content = post.getContent();
            if (content.length() > 200) {
                post.setExcerpt(content.substring(0, 200) + "...");
            } else {
                post.setExcerpt(content);
            }
        }
        Set<Tags> tags = processTags(post.getTagNames());
        post.setTags(tags);
        return postRepository.save(post);
    }


//    public List<Post> getAllPosts() {
//        return postRepository.findAll();
//    }
    public Post getPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
    }

    @Transactional
    public Post updatePost(Long id, Post updatedPost) {
        Post existingPost = getPostById(id);
        checkPostOwnership(existingPost);
        existingPost.setTitle(updatedPost.getTitle());

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );
        if ("AUTHOR".equals(currentUser.getRole())) {
            existingPost.setAuthor(currentUser.getName());
        } else {
            existingPost.setAuthor(updatedPost.getAuthor());
        }

        existingPost.setContent(updatedPost.getContent());
        String content = updatedPost.getContent();
        if (content != null) {
            if (content.length() > 200) {
                existingPost.setExcerpt(content.substring(0, 200) + "...");
            } else {
                existingPost.setExcerpt(content);
            }
        }
        Set<Tags> tags = processTags(updatedPost.getTagNames());
        existingPost.setTags(tags);
        return postRepository.save(existingPost);
    }

    public void deletePost(Long id) {
        Post post = getPostById(id);
        checkPostOwnership(post);
        postRepository.delete(post);
    }

    private Set<Tags> processTags(String tagNames) {
        Set<Tags> tags = new HashSet<>();
        if (tagNames == null || tagNames.isBlank()) {
            return tags;
        }
        String[] names = tagNames.split(",");
        for (String name : names) {
            String tagName = name.trim();
            if (tagName.isEmpty()) {
                continue;
            }
            Tags tag = tagsRepository.findByNameIgnoreCase(tagName)
                    .orElseGet(() -> {
                        Tags newTag = new Tags();
                        newTag.setName(tagName);
                        return tagsRepository.save(newTag);
                    });
            tags.add(tag);
        }
        return tags;
    }


//    public Page<Post> getAllPosts(Pageable pageable) {
//        return postRepository.findAll(pageable);
//    }
    
    public Page<Post> filterPosts(
            String keyword,
            String author,
            List<Long> tagIds,
            LocalDateTime startDate,
            LocalDateTime endDate,
          //  String filterType,
            Pageable pageable) {

        return postRepository.findAll(
                PostSpecification.filterPosts(
                        keyword,
                        author,
                        tagIds,
                        startDate,
                        endDate
                      //  filterType
                ),
                pageable
        );
    }


    public List<Tags> getAllTags() {
        return tagsRepository.findAll();
    }

    private void checkPostOwnership(Post post) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getPrincipal().equals("anonymousUser")) {

            throw new AccessDeniedException("Please log in first");
        }
        User currentUser = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );
        if ("ADMIN".equals(currentUser.getRole())) {
            return;
        }
        if ("AUTHOR".equals(currentUser.getRole())
                && post.getCreatedBy() != null
                && post.getCreatedBy().getId().equals(currentUser.getId())) {
            return;
        }

        throw new AccessDeniedException(
                "You are not allowed to manage this post"
        );
    }

    public Post getPostForEditing(Long id) {
        Post post = getPostById(id);
        checkPostOwnership(post);
        return post;
    }
}
