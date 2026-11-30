package schedule.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import schedule.dto.CreateCommentRequest;
import schedule.dto.CreateCommentResponse;
import schedule.entity.Comment;
import schedule.entity.Schedule;
import schedule.repository.CommentRepository;
import schedule.repository.ScheduleRepository;

import java.util.List;


@Service
@RequiredArgsConstructor
public class CommentService {
    private final ScheduleRepository scheduleRepository;
    private final CommentRepository commentRepository;

    @Transactional
    public CreateCommentResponse createComment(Long scheduleId, CreateCommentRequest request) {
        // Repository를 통해 ID에 해당하는 일정 조회
        // 해당 일정이 존재하지 않으면 예외 발생
        Schedule schedule = scheduleRepository.findById(scheduleId).orElseThrow(
                () -> new IllegalArgumentException("없는 일정입니다.")
        );


        List<Comment> comments = commentRepository.findAll();
        long commentCount = comments.stream()
                .filter(comment -> scheduleId.equals(comment.getScheduleId()))
                .count();

        // 댓글갯수 10개넘으면 작성불가.
        if(commentCount >= 10){
            throw new IllegalArgumentException("댓글은 최대 10개까지 작성할 수 있습니다.");
        }

        Comment comment = new Comment(
                request.getContent(),
                request.getAuthor(),
                request.getPassword(),
                scheduleId
        );
        // Repository를 통해 댓글 데이터를 DB에 저장
        Comment savedComment = commentRepository.save(comment);

        // 저장된 Entity의 데이터를 Response DTO로 변환하여 반환
        // 비밀번호는 응답 데이터에서 제외
        return new CreateCommentResponse(
                savedComment.getId(),
                savedComment.getContent(),
                savedComment.getAuthor(),
                savedComment.getScheduleId(),
                savedComment.getCreatedAt(),
                savedComment.getModifiedAt()
        );
    }
}
