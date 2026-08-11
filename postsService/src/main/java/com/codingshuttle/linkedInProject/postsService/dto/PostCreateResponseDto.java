package com.codingshuttle.linkedInProject.postsService.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PostCreateResponseDto {
    private String content;
    private String url;
}
