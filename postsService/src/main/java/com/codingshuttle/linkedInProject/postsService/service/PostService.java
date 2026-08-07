package com.codingshuttle.linkedInProject.postsService.service;

import com.codingshuttle.linkedInProject.postsService.dto.PostCreateRequestDto;
import com.codingshuttle.linkedInProject.postsService.dto.PostDto;
import com.codingshuttle.linkedInProject.postsService.entity.Post;
import com.codingshuttle.linkedInProject.postsService.repository.PostRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final ModelMapper modelMapper;

    public PostDto createPost(PostCreateRequestDto postCreateRequestDto,Long userId) {
        Post post=new Post();
        post.setContent(postCreateRequestDto.getContent());
        post.setUserId(userId);
        post.setCreatedAt(LocalDateTime.now());
        postRepository.save(post);

        return modelMapper.map(post,PostDto.class);
    }

    public PostDto getPostById(Long id) {
        Post post=postRepository.findById(id)
                .orElseThrow(()-> new EntityNotFoundException("Post not found with id:"+id));
        return modelMapper.map(post,PostDto.class);
    }

    public List<PostDto> getAllPostsOfUser(Long id) {
        List<Post> posts=postRepository.findByUserId(id);
        return posts.stream()
                .map(post->modelMapper.map(post,PostDto.class)).toList();
    }
}
