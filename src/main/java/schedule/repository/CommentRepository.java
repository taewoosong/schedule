package schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import schedule.entity.Comment;


// JpaRepository를 상속하여 기본 CRUD 기능 사용
// 댓글 데이터를 저장하고 조회하기 위한 Repository 인터페이스 선언
public interface CommentRepository extends JpaRepository<Comment, Long> {

}
