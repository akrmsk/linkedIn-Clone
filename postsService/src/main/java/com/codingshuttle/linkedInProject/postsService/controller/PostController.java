package com.codingshuttle.linkedInProject.postsService.controller;

import com.codingshuttle.linkedInProject.postsService.auth.AuthContextHolder;
import com.codingshuttle.linkedInProject.postsService.dto.PostCreateRequestDto;
import com.codingshuttle.linkedInProject.postsService.dto.PostDto;
import com.codingshuttle.linkedInProject.postsService.service.PostService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequiredArgsConstructor
@RequestMapping("/core")
public class PostController {

    private final PostService postService;
    private final ModelMapper modelMapper;


    @PostMapping
    public ResponseEntity<PostDto> createPost(@RequestBody PostCreateRequestDto postCreateRequestDto,Long userId){
        return new ResponseEntity<>(postService.createPost(postCreateRequestDto,1L), HttpStatus.CREATED);
    }

    @GetMapping("/{post_id}")
    public ResponseEntity<PostDto> getPostById(@PathVariable Long post_id){
        Long userId= AuthContextHolder.getCurrentUserId();
        return new ResponseEntity<>(postService.getPostById(post_id),HttpStatus.OK);
    }

    @GetMapping("users/{userId}/allPosts")
    public ResponseEntity<List<PostDto>> getAllPostsOfUser(@PathVariable Long userId){
        return new ResponseEntity<>(postService.getAllPostsOfUser(userId),HttpStatus.OK);
    }
}
