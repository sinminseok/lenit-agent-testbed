package com.acme.app.comment;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "comment_attachments")
public class CommentAttachment {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id", nullable = false)
    private Comment comment;

    @Column(nullable = false)
    private String fileUrl;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false)
    private long fileSize;

    private Instant createdAt = Instant.now();

    public static CommentAttachment of(Comment comment, String fileUrl, String contentType, long fileSize) {
        CommentAttachment a = new CommentAttachment();
        a.comment = comment;
        a.fileUrl = fileUrl;
        a.contentType = contentType;
        a.fileSize = fileSize;
        return a;
    }
}
