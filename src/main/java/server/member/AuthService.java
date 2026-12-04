package server.member;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Duration SESSION_LIFETIME = Duration.ofDays(30);
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final Pattern NICKNAME = Pattern.compile("[0-9A-Za-z가-힣_]{2,20}");
    private static final int PASSWORD_MIN = 8;
    /** BCrypt가 받는 최대 길이. */
    private static final int PASSWORD_MAX_BYTES = 72;

    private final MemberRepository members;
    private final MemberSessionRepository sessions;
    private final PasswordEncoder encoder;
    /** 없는 이메일도 같은 시간이 걸리도록 비교에 쓰는 값. */
    private final String absentHash;

    public AuthService(MemberRepository members, MemberSessionRepository sessions, PasswordEncoder encoder) {
        this.members = members;
        this.sessions = sessions;
        this.encoder = encoder;
        this.absentHash = encoder.encode(SessionTokens.generate());
    }

    public record Issued(String token, Instant expiresAt, long memberId, String nickname) {
    }

    @Transactional
    public Issued signup(String email, String password, String nickname) {
        String address = normalize(email);
        String name = nickname == null ? "" : nickname.strip();
        require(address.length() <= 254 && EMAIL.matcher(address).matches(), "이메일 형식이 올바르지 않습니다.");
        require(NICKNAME.matcher(name).matches(), "닉네임은 한글, 영문, 숫자, _로 2자에서 20자까지입니다.");
        require(password != null && password.length() >= PASSWORD_MIN && fits(password),
                "비밀번호는 8자 이상, 72바이트 이하여야 합니다.");
        if (members.existsByEmail(address)) {
            throw conflict("이미 가입된 이메일입니다.");
        }
        if (members.existsByNickname(name)) {
            throw conflict("이미 사용 중인 닉네임입니다.");
        }
        try {
            return issue(members.saveAndFlush(Member.create(address, encoder.encode(password), name, Instant.now())));
        } catch (DataIntegrityViolationException e) {
            // 확인과 저장 사이에 다른 요청이 먼저 가입한 경우.
            throw conflict("이미 사용 중인 이메일 또는 닉네임입니다.");
        }
    }

    @Transactional
    public Issued login(String email, String password) {
        var member = members.findByEmail(normalize(email));
        boolean matches = password != null && fits(password)
                && encoder.matches(password, member.map(Member::getPasswordHash).orElse(absentHash));
        if (member.isEmpty() || !matches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        return issue(member.get());
    }

    @Transactional
    public void logout(String tokenHash) {
        sessions.deleteById(tokenHash);
    }

    private Issued issue(Member member) {
        String token = SessionTokens.generate();
        Instant expiresAt = Instant.now().plus(SESSION_LIFETIME);
        sessions.save(MemberSession.create(SessionTokens.hash(token), member, expiresAt));
        return new Issued(token, expiresAt, member.getId(), member.getNickname());
    }

    private static String normalize(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    private static boolean fits(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= PASSWORD_MAX_BYTES;
    }

    private static void require(boolean valid, String message) {
        if (!valid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
