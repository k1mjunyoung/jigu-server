# jigu-server

로켓 발사 일정 서비스의 백엔드입니다.
서비스: https://www.jigu.dev

## 기술

Java 21, Spring Boot 4, Spring Data JPA, Spring Security, PostgreSQL, Docker

## 해결한 문제

- 외부 API의 시간당 15회 제한: 주기적으로 수집해 DB에 저장하고, 조회는 DB에서 처리
- 발사 일정 변경 추적: 값이 달라졌을 때만 변경 이력 저장
- 토큰 유출 대비: 세션 토큰은 해시만 저장, 비밀번호는 BCrypt

## API

| 메서드 | 경로 | 설명 |
| --- | --- | --- |
| GET | `/api/launches?type=upcoming\|previous&size=20` | 발사 목록 |
| GET | `/api/launches/{id}` | 발사 상세 |
| POST | `/api/auth/signup`, `/api/auth/login`, `/api/auth/logout` | 가입, 로그인, 로그아웃 |
| GET | `/api/auth/me` | 내 정보 |
| GET, POST | `/api/launches/{id}/comments` | 댓글 조회, 작성 |
| DELETE | `/api/comments/{id}` | 내 댓글 삭제 |

로그인이 필요한 요청은 `Authorization: Bearer <token>` 헤더를 보냅니다.

## 실행

`.env.example`을 `.env`로 복사해 값을 채웁니다.

```bash
createdb jigu
./gradlew test
./gradlew bootRun
```

테스트는 메모리 DB를 사용하므로 `.env` 없이 실행할 수 있습니다.
