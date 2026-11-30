package schedule.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import schedule.dto.*;
import schedule.entity.Comment;
import schedule.entity.Schedule;
import schedule.repository.CommentRepository;
import schedule.repository.ScheduleRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ScheduleService {
    // 생성자 주입을 통해 Repository 연결
    private final ScheduleRepository scheduleRepository;
    private final CommentRepository commentRepository;

    // 일정 생성 메서드 및 트랜잭션 적용
    @Transactional
    public CreateScheduleResponse createSchedule(CreateScheduleRequest request){

        // 사용자 입력 검증
        if(request.getTitle() == null || request.getTitle().isBlank()){
            throw new IllegalArgumentException("제목을 입력해주세요.");
        }else if(request.getTitle().length() > 30){
            throw new IllegalArgumentException("제목은 최대 30자까지 입력할 수 있습니다.");
        }

        if(request.getContent() == null || request.getContent().isBlank()){
            throw new IllegalArgumentException("내용을 입력해주세요.");
        }else if(request.getContent().length() > 200){
            throw new IllegalArgumentException("내용은 최대 200자까지 입력할 수 있습니다.");
        }

        if(request.getAuthor() == null || request.getAuthor().isBlank()){
            throw new IllegalArgumentException("작성자 명을 입력하세요.");
        }
        if(request.getPassword() == null || request.getPassword().isBlank()){
            throw new IllegalArgumentException("비밀번호 를 입력하세요.");
        }

        // Request DTO에서 전달받은 데이터로 Schedule 객체 생성
        Schedule schedule = new Schedule(
                request.getTitle(),
                request.getContent(),
                request.getAuthor(),
                request.getPassword()
        );
        // Repository를 통해 일정 데이터를 DB에 저장
        Schedule savedSchedule = scheduleRepository.save(schedule);
        // 저장된 Entity의 데이터를 Response DTO로 변환하여 반환
        // 비밀번호는 응답 데이터에서 제외
        return new CreateScheduleResponse(
                savedSchedule.getId(),
                savedSchedule.getTitle(),
                savedSchedule.getContent(),
                savedSchedule.getAuthor(),
                savedSchedule.getCreatedAt(),
                savedSchedule.getModifiedAt()
        );
    }

    // 단건 조회 메서드 및 읽기 전용 트랜잭션 적용
    @Transactional(readOnly = true)
    public ChoiceScheduleDetailResponse choiceScheduleResponse(Long scheduleId) {
        // Repository를 통해 ID에 해당하는 일정 조회
        // 해당 일정이 존재하지 않으면 예외 발생
        Schedule schedule = scheduleRepository.findById(scheduleId).orElseThrow(
                () -> new IllegalArgumentException("없는 일정입니다.")
        );

        // DB에 저장된 전체 댓글을 List로 조회
        List<Comment> comments = commentRepository.findAll();
        // 해당 일정의 댓글만 필터링하고 응답 DTO 목록으로 변환
        List<CreateCommentResponse> commentResponses = comments.stream()
                // DB에 저장된 전체 댓글을 List로 조회
                .filter(comment -> scheduleId.equals(comment.getScheduleId()))

                // Comment Entity를 응답 DTO로 변환 (비밀번호 제외)
                .map(comment -> new CreateCommentResponse(
                        comment.getId(),
                        comment.getContent(),
                        comment.getAuthor(),
                        comment.getScheduleId(),
                        comment.getCreatedAt(),
                        comment.getModifiedAt()
                ))
                .toList();

        // 조회된 Entity를 Response DTO로 변환하여 반환
        return new ChoiceScheduleDetailResponse(
                schedule.getId(),
                schedule.getTitle(),
                schedule.getContent(),
                schedule.getAuthor(),
                schedule.getCreatedAt(),
                schedule.getModifiedAt(),
                commentResponses
        );
    }

    // 전체 일정 조회 및 읽기 전용 트랜잭션 적용
    @Transactional(readOnly = true)
    // 조회한 일정 목록을 저장할 List 변수 선언
    public List<ChoiceScheduleResponse> choiceSchedulesAll(String author) {
        // Repository를 통해 전체 일정 조회
        List<Schedule> schedules = scheduleRepository.findAll();

        // 조회 결과를 반환할 DTO 리스트 생성
        List<ChoiceScheduleResponse> dtos = new ArrayList<>();

        // 작성자명이 입력된 경우 일치하지 않는 일정을 목록에서 제외
        if(author != null){
            schedules.removeIf(schedule -> !author.equals(schedule.getAuthor()));
        }

        // 수정일 기준 내림차순 정렬
        schedules.sort(Comparator.comparing(Schedule::getModifiedAt).reversed());

        // 반복문을 통해 Entity를 Response DTO로 변환
        for (Schedule schedule : schedules) {

            ChoiceScheduleResponse dto = new ChoiceScheduleResponse(
                    schedule.getId(),
                    schedule.getTitle(),
                    schedule.getContent(),
                    schedule.getAuthor(),
                    schedule.getCreatedAt(),
                    schedule.getModifiedAt()
            );
            dtos.add(dto);
        }
        return dtos;
    }

    // 일정 수정 메서드 및 트랜잭션 적용
    @Transactional
    public UpdateScheduleResponse updateSchedule(Long id, UpdateScheduleRequest request) {
        // Repository를 통해 수정할 일정 조회
        Schedule schedule = scheduleRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("없는 일정입니다.")
        );

        if(request.getAuthor() == null || request.getAuthor().isBlank()){
            throw new IllegalArgumentException("작성자 명을 입력하세요.");
        }
        if(request.getPassword() == null || request.getPassword().isBlank()){
            throw new IllegalArgumentException("비밀번호 를 입력하세요.");
        }

        // 비밀번호가 일치하지 않으면 예외 발생
        if(!Objects.equals(request.getPassword(), schedule.getPassword())){
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }


        // 사용자 입력 검증
        if(request.getTitle() == null || request.getTitle().isBlank()){
            throw new IllegalArgumentException("제목을 입력해주세요.");
        }else if(request.getTitle().length() > 30){
            throw new IllegalArgumentException("제목은 최대 30자까지 입력할 수 있습니다.");
        }


        // 일정의 제목과 작성자명 수정
        schedule.updateSchedule(request.getTitle(), request.getAuthor());
        return new UpdateScheduleResponse(
                schedule.getId(),
                schedule.getTitle(),
                schedule.getContent(),
                schedule.getAuthor(),
                schedule.getCreatedAt(),
                schedule.getModifiedAt()
        );
    }

    // 일정 삭제 메서드 및 트랜잭션 적용
    @Transactional
    public void delete(Long id, DeleteScheduleRequest request) {
        // Repository를 통해 삭제할 일정 조회
        Schedule schedule = scheduleRepository.findById(id).orElseThrow(
                // 일정이 존재하지 않으면 예외 발생
                () -> new IllegalArgumentException("없는 일정입니다.")
        );

        // 사용자 입력 검증
        if(request.getPassword() == null || request.getPassword().isBlank()){
            throw new IllegalArgumentException("비밀번호 를 입력하세요.");
        }

        // 비밀번호가 일치하지 않으면 예외 발생
        if(!Objects.equals(request.getPassword(), schedule.getPassword())){
            throw new IllegalArgumentException(("비밀번호가 일치하지 않습니다."));
        }

        // Repository를 통해 일정 삭제
        scheduleRepository.deleteById(id);
    }
}
