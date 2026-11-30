package schedule.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class CreateCommentResponse {
    private final Long id;
    private final String content;
    private final String author;
    private final LocalDateTime createdAt;
    private final LocalDateTime modifiedAt;
    private final Long scheduleId;

    //매개변수 생성자 작성
    public CreateCommentResponse(Long id, String content, String author, Long scheduleId , LocalDateTime createdAt, LocalDateTime modifiedAt) {
        // 생성자로 전달받은 값을 각 필드에 저장
        this.id = id;
        this.content = content;
        this.author = author;
        this.scheduleId = scheduleId;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;

    }
}
