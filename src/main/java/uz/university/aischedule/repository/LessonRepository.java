package uz.university.aischedule.repository;

import uz.university.aischedule.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByTeacherId(Long teacherId);
    List<Lesson> findByGroupId(Long groupId);
    List<Lesson> findByRoomIdAndDayOfWeek(Long roomId, DayOfWeek dayOfWeek);
}