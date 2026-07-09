package com.acme.app.comment;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/comments/{commentId}/attachments")
public class CommentAttachmentController {

    private final CommentAttachmentService attachmentService;

    public CommentAttachmentController(CommentAttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping
    public ResponseEntity<?> upload(@PathVariable UUID commentId,
                                    @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(attachmentService.upload(commentId, file));
    }

    @GetMapping
    public ResponseEntity<?> list(@PathVariable UUID commentId) {
        return ResponseEntity.ok(attachmentService.findByComment(commentId));
    }
}
