package com.codingshuttle.linkedInProject.postsService.service;

import com.codingshuttle.linkedInProject.postsService.auth.AuthContextHolder;
import com.codingshuttle.linkedInProject.postsService.entity.Post;
import com.codingshuttle.linkedInProject.postsService.entity.PostLike;
import com.codingshuttle.linkedInProject.postsService.event.PostLikedEvent;
import com.codingshuttle.linkedInProject.postsService.exception.BadRequestException;
import com.codingshuttle.linkedInProject.postsService.exception.ResourceNotFoundException;
import com.codingshuttle.linkedInProject.postsService.repository.PostLikeRepository;
import com.codingshuttle.linkedInProject.postsService.repository.PostRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PostLikeService {


    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final ModelMapper modelMapper;
    private final KafkaTemplate<Long, PostLikedEvent> postLikedEventKafkaTemplate;

    @Transactional
    public void likePost(Long postId) {
        Long userId= AuthContextHolder.getCurrentUserId();
        Post post=postRepository.findById(postId)
                .orElseThrow(()->new ResourceNotFoundException("post not found with id: "+postId));
        Boolean hasAlreadyLiked=postLikeRepository.existsByUserIdAndPostId(userId,postId);
        if(hasAlreadyLiked){
            throw new BadRequestException("Post has already been liked!");
        }
        PostLike postToBeLiked=new PostLike();
        postToBeLiked.setPostId(postId);
        postToBeLiked.setUserId(userId);
        PostLike likedPost=postLikeRepository.save(postToBeLiked);

        //create event
        PostLikedEvent postLikedEvent=PostLikedEvent
                .builder()
                .ownerUserId(post.getUserId())
                .postId(post.getPostId())
                .likedUserId(userId)
                .likedAt(LocalDateTime.now())
                .build();

        //SEND NOTIFICATIONS

        postLikedEventKafkaTemplate.send("post-liked-topic",postLikedEvent);


    }
    @Transactional
    public void unlikePost(Long postId) {
        Long userId=AuthContextHolder.getCurrentUserId();;
        Post post=postRepository.findById(postId)
                .orElseThrow(()->new ResourceNotFoundException("post not found with id: "+postId));
        Boolean hasAlreadyliked=postLikeRepository.existsByUserIdAndPostId(userId,postId);
        if(!hasAlreadyliked){
            throw new BadRequestException("Post has already been Unliked!");
        }
        postLikeRepository.deleteByUserIdAndPostId(userId,postId);
    }
}
