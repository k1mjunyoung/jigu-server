package server.comment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import server.member.Member;

import java.time.Instant;

@Entity
@Table(name = "comment", indexes = @Index(name = "idx_comment_launch", columnList = "launchId, id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Comment {

    static final int MAX_LENGTH = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 36)
    private String launchId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id")
    private Member author;

    @Column(nullable = false, length = MAX_LENGTH)
    private String content;

    @Column(nullable = false)
    private Instant createdAt;

    static Comment create(String launchId, Member author, String content, Instant now) {
        Comment comment = new Comment();
        comment.launchId = launchId;
        comment.author = author;
        comment.content = content;
        comment.createdAt = now;
        return comment;
    }
}
