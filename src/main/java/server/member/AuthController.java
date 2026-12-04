package server.member;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService auth;

    public record SignupRequest(String email, String password, String nickname) {
    }

    public record LoginRequest(String email, String password) {
    }

    public record MemberResponse(long id, String nickname) {
    }

    public record SessionResponse(String token, Instant expiresAt, MemberResponse member) {

        static SessionResponse from(AuthService.Issued issued) {
            return new SessionResponse(issued.token(), issued.expiresAt(),
                    new MemberResponse(issued.memberId(), issued.nickname()));
        }
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse signup(@RequestBody SignupRequest request) {
        return SessionResponse.from(auth.signup(request.email(), request.password(), request.nickname()));
    }

    @PostMapping("/login")
    public SessionResponse login(@RequestBody LoginRequest request) {
        return SessionResponse.from(auth.login(request.email(), request.password()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal MemberPrincipal me) {
        auth.logout(me.tokenHash());
    }

    @GetMapping("/me")
    public MemberResponse me(@AuthenticationPrincipal MemberPrincipal me) {
        return new MemberResponse(me.id(), me.nickname());
    }
}
