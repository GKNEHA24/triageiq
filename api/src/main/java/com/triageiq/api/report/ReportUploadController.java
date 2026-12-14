package com.triageiq.api.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportUploadController {

    private final ReportUploadService uploadService;

    public ReportUploadController(ReportUploadService uploadService) {
        this.uploadService = uploadService;
    }

    @PostMapping(path = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ReportUploadService.UploadResult upload(
            @RequestParam("project") String project,
            @RequestParam("file") MultipartFile file) throws IOException {
        if (project.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "project is required");
        }
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file is empty");
        }
        String xml = new String(file.getBytes(), StandardCharsets.UTF_8);
        String fileName = file.getOriginalFilename() == null ? "unknown.xml" : file.getOriginalFilename();
        try {
            return uploadService.upload(project, fileName, xml);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
