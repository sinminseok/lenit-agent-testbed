package com.acme.app.comment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class CommentAttachmentService {

    private static final Set<String> ALLOWED = Set.of("image/png", "image/jpeg", "image/gif", "image/webp");
    private static final long MAX_SIZE = 5 * 1024 * 1024; // 5MB
    private static final int MAX_PER_COMMENT = 3;

    private final CommentRepository commentRepository;
    private final CommentAttachmentRepository attachmentRepository;
    private final S3Uploader s3Uploader;

    public CommentAttachmentService(CommentRepository commentRepository,
                                    CommentAttachmentRepository attachmentRepository,
                                    S3Uploader s3Uploader) {
        this.commentRepository = commentRepository;
        this.attachmentRepository = attachmentRepository;
        this.s3Uploader = s3Uploader;
    }

    @Transactional
    public CommentAttachment upload(UUID commentId, MultipartFile file) {
        if (!ALLOWED.contains(file.getContentType())) {
            throw new UnsupportedMediaTypeException(file.getContentType());
        }
        if (file.getSize() > MAX_SIZE) {
            throw new FileTooLargeException(file.getSize(), MAX_SIZE);
        }
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));
        if (attachmentRepository.countByCommentId(commentId) >= MAX_PER_COMMENT) {
            throw new AttachmentLimitExceededException(MAX_PER_COMMENT);
        }
        String url = s3Uploader.upload("comment-attachments", file);
        return attachmentRepository.save(CommentAttachment.of(comment, url, file.getContentType(), file.getSize()));
    }

    @Transactional(readOnly = true)
    public List<CommentAttachment> findByComment(UUID commentId) {
        return attachmentRepository.findByCommentIdOrderByCreatedAt(commentId);
    }
}
