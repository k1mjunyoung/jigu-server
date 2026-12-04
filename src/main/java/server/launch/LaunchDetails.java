package server.launch;

import java.util.List;

/** 상세 화면에서 보여주기만 하는 값. 조회 조건으로 쓰지 않아 한 컬럼에 JSON으로 저장한다. */
public record LaunchDetails(List<Video> videos, List<Link> links, List<TimelineEvent> timeline) {

    public record Video(String url, String title, String source, String publisher, boolean live) {
    }

    public record Link(String url, String title, String source) {
    }

    public record TimelineEvent(String label, String relativeTime) {
    }

    public static LaunchDetails empty() {
        return new LaunchDetails(List.of(), List.of(), List.of());
    }
}
