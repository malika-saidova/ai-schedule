package uz.university.aischedule.repository;

import uz.university.aischedule.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    List<Teacher> findByLastName(String lastName);
    Teacher findByEmail(String email);
}