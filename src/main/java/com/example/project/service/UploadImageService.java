package com.example.project.service;

import com.example.project.exception.ImageExtentionInvalidExeption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UploadImageService {
    @Value("${imageUploadDir}")
    private String imageUploadDir;

    public Boolean verify(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        String fileName = file.getOriginalFilename();
        String fileExtension = fileName.substring(fileName.lastIndexOf("."));
        if (!fileExtension.equals(".jpg") && !fileExtension.equals(".png") && !fileExtension.equals(".jpeg")) {
            throw new ImageExtentionInvalidExeption("Ảnh không đúng định dạng");
        }
        return true;
    }

    public List<String> uploadImages(List<MultipartFile> files) {
        List<String> images = new ArrayList<>();
        for (MultipartFile file : files) {
            if (verify(file)) {
                File dir = new File(imageUploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                String newName = System.currentTimeMillis() + file.getOriginalFilename();
                File dest = new File(imageUploadDir, newName);
                try {
                    file.transferTo(dest);
                    images.add("/images/" + newName);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return images;
    }
}
