package server.comment;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import server.launch.LaunchRepository;
import server.member.MemberPrincipal;
import server.member.MemberRepository;

import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentRepository comments;
    private final LaunchRepository launches;
    private final MemberRepository members;

    public record CommentRequest(String content) {
    }

    public record CommentResponse(long id, long authorId, String nickname, String content, Instant createdAt) {

        static CommentResponse from(Comment c) {
            return new CommentResponse(c.getId(), c.getAuthor().getId(), c.getAuthor().getNickname(),
                    c.getContent(), c.getCreatedAt());
        }
    }

    /** 최신 것부터 200개. */
    @GetMapping("/api/launches/{launchId}/comments")
    public List<CommentResponse> list(@PathVariable String launchId) {
        return comments.findTop200ByLaunchIdOrderByIdDesc(launchId).stream().map(CommentResponse::from).toList();
    }

    @PostMapping("/api/launches/{launchId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public CommentResponse create(@PathVariable String launchId,
                                  @RequestBody CommentRequest request,
                                  @AuthenticationPrincipal MemberPrincipal me) {
        String content = request.content() == null ? "" : request.content().strip();
        if (content.isEmpty() || content.length() > Comment.MAX_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "댓글은 1자에서 " + Comment.MAX_LENGTH + "자까지입니다.");
        }
        if (!launches.existsById(launchId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "발사를 찾을 수 없습니다.");
        }
        var author = members.getReferenceById(me.id());
        return CommentResponse.from(comments.save(Comment.create(launchId, author, content, Instant.now())));
    }

    @DeleteMapping("/api/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable long id, @AuthenticationPrincipal MemberPrincipal me) {
        Comment comment = comments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "댓글을 찾을 수 없습니다."));
        if (comment.getAuthor().getId() != me.id()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 댓글만 삭제할 수 있습니다.");
        }
        comments.delete(comment);
    }
}
