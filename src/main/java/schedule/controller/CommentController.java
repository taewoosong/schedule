package schedule.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import schedule.dto.CreateCommentRequest;
import schedule.dto.CreateCommentResponse;
import schedule.service.CommentService;

@RestController
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    // 댓글 생성 요청을 처리하는 POST API
    @PostMapping("/schedules/{scheduleId}/comments")
    public ResponseEntity<CreateCommentResponse> createComment(@RequestBody CreateCommentRequest request , @PathVariable Long scheduleId) {
        // 일정 ID와 댓글 요청 데이터를 Service에 전달하여 댓글 생성
        CreateCommentResponse createCommentResponse = commentService.createComment(scheduleId,request);
        // 생성 결과를 HTTP 상태 코드 201과 함께 반환
        return ResponseEntity.status(HttpStatus.CREATED).body(createCommentResponse);
    }
}
