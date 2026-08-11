package com.codingshuttle.linkedInProject.postsService.service;

import com.codingshuttle.linkedInProject.postsService.auth.AuthContextHolder;
import com.codingshuttle.linkedInProject.postsService.dto.PostCreateRequestDto;
import com.codingshuttle.linkedInProject.postsService.dto.PostDto;
import com.codingshuttle.linkedInProject.postsService.entity.Post;
import com.codingshuttle.linkedInProject.postsService.event.PostCreatedEvent;
import com.codingshuttle.linkedInProject.postsService.repository.PostRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final ModelMapper modelMapper;
    private final KafkaTemplate<Long,PostCreatedEvent> postCreatedEventKafkaTemplate;


    public PostDto createPost(PostCreateRequestDto postCreateRequestDto,Long userId, String imageUrl) {
        Post post=new Post();
        post.setContent(postCreateRequestDto.getContent());
        post.setUserId(userId);
        post.setCreatedAt(LocalDateTime.now());
        post.setImageUrl(imageUrl);
        postRepository.save(post);

        //create post created event
        PostCreatedEvent postCreatedEvent=PostCreatedEvent
                .builder()
                .ownerUserId(userId)
                .postId(post.getPostId())
                .createdAt(post.getCreatedAt())
                .build();

        postCreatedEventKafkaTemplate.send("post-created-topic",postCreatedEvent);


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
