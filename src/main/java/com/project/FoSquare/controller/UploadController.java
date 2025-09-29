package com.project.FoSquare.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@RestController
public class UploadController {

    private static final String UPLOAD_DIR = "uploads/";

    @PostMapping("/upload-image")
    public ResponseEntity<?> uploadImage(@RequestParam("image")MultipartFile file){
        Map<String, String> resp = new HashMap<>();

        if(file.isEmpty()){
            resp.put("error", "파일이 없습니다.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("파일이 없습니다.");
        }

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR + fileName);

        try{

            File dir = new File(UPLOAD_DIR);
            if(!dir.exists()){
                dir.mkdir();
            }
            Files.write(filePath, file.getBytes());


            resp.put("url", "http://localhost:8080/" + UPLOAD_DIR + fileName);

            return ResponseEntity.status(HttpStatus.OK).body(resp);
        } catch (IOException e) {
            resp.put("error", "파일 업로드 실패: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("파일 업로드 실패!");
        }
    }
}
