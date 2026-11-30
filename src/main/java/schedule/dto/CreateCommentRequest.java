package schedule.dto;

import lombok.Getter;

// Getter 어노테이션선언
@Getter

public class CreateCommentRequest {
    private String content;
    private String author;
    private String password;
}
