package com.codingshuttle.linkedInProject.postsService.controller;

import com.codingshuttle.linkedInProject.postsService.auth.AuthContextHolder;
import com.codingshuttle.linkedInProject.postsService.client.UploaderServiceClient;
import com.codingshuttle.linkedInProject.postsService.dto.PostCreateRequestDto;
import com.codingshuttle.linkedInProject.postsService.dto.PostCreateResponseDto;
import com.codingshuttle.linkedInProject.postsService.dto.PostDto;
import com.codingshuttle.linkedInProject.postsService.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
@RestController
@RequiredArgsConstructor
@RequestMapping("/core")
public class PostController {

    private final PostService postService;
    private final UploaderServiceClient uploaderServiceClient;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostCreateResponseDto> createPost(@RequestPart("post") PostCreateRequestDto postCreateRequestDto,
                                                            @RequestPart(value = "file", required = false) MultipartFile file){
        String url = null;
        if (file != null && !file.isEmpty()) {
            url = uploaderServiceClient.uploadFile(file);
        }
        PostDto content = postService.createPost(postCreateRequestDto, AuthContextHolder.getCurrentUserId(), url);
        PostCreateResponseDto postCreateResponseDto = PostCreateResponseDto.builder()
                .content(content.getContent())
                .url(content.getImageUrl())
                .build();
        return new ResponseEntity<>(postCreateResponseDto, HttpStatus.CREATED);
    }

    @GetMapping("/{post_id}")
    public ResponseEntity<PostDto> getPostById(@PathVariable Long post_id){
        return new ResponseEntity<>(postService.getPostById(post_id),HttpStatus.OK);
    }

    @GetMapping("users/{userId}/allPosts")
    public ResponseEntity<List<PostDto>> getAllPostsOfUser(@PathVariable Long userId){
        return new ResponseEntity<>(postService.getAllPostsOfUser(userId),HttpStatus.OK);
    }
}
