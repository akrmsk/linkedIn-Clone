package com.codingshuttle.linkedInProject.UploaderService.service;


import org.springframework.web.multipart.MultipartFile;

public interface UploaderService {

    public String upload(MultipartFile file);
}
