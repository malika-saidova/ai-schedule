package uz.university.aischedule.controller;

import uz.university.aischedule.entity.Teacher;
import uz.university.aischedule.dto.TeacherDTO;
import uz.university.aischedule.repository.TeacherRepository;
import uz.university.aischedule.repository.SubjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/teachers")
@CrossOrigin(origins = "*") // Frontend ulanishi uchun
public class TeacherController {

    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;

    public TeacherController(TeacherRepository teacherRepository,
                             SubjectRepository subjectRepository) {
        this.teacherRepository = teacherRepository;
        this.subjectRepository = subjectRepository;
    }

    // GET /api/teachers - Barcha o'qituvchilarni olish
    @GetMapping
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    // GET /api/teachers/{id} - Bitta o'qituvchini olish
    @GetMapping("/{id}")
    public ResponseEntity<Teacher> getTeacherById(@PathVariable Long id) {
        return teacherRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/teachers - Yangi o'qituvchi qo'shish
    @PostMapping
    @Transactional
    public ResponseEntity<Teacher> createTeacher(@RequestBody TeacherDTO teacherDTO) {
        Teacher teacher = new Teacher();
        teacher.setFirstName(teacherDTO.getFirstName());
        teacher.setLastName(teacherDTO.getLastName());
        teacher.setEmail(teacherDTO.getEmail());
        teacher.setPhone(teacherDTO.getPhone());
        teacher.setDegree(teacherDTO.getDegree());

        // Fanlarni bog'lash
        if (teacherDTO.getSubjectIds() != null) {
            teacher.setSubjects(
                    teacherDTO.getSubjectIds().stream()
                            .map(id -> subjectRepository.findById(id).orElse(null))
                            .filter(subject -> subject != null)
                            .collect(Collectors.toList())
            );
        }

        Teacher savedTeacher = teacherRepository.save(teacher);
        return new ResponseEntity<>(savedTeacher, HttpStatus.CREATED);
    }

    // PUT /api/teachers/{id} - O'qituvchini yangilash
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Teacher> updateTeacher(@PathVariable Long id,
                                                 @RequestBody TeacherDTO teacherDTO) {
        return teacherRepository.findById(id)
                .map(teacher -> {
                    teacher.setFirstName(teacherDTO.getFirstName());
                    teacher.setLastName(teacherDTO.getLastName());
                    teacher.setEmail(teacherDTO.getEmail());
                    teacher.setPhone(teacherDTO.getPhone());
                    teacher.setDegree(teacherDTO.getDegree());

                    // Fanlarni yangilash
                    if (teacherDTO.getSubjectIds() != null) {
                        teacher.setSubjects(
                                teacherDTO.getSubjectIds().stream()
                                        .map(subjectId -> subjectRepository.findById(subjectId).orElse(null))
                                        .filter(subject -> subject != null)
                                        .collect(Collectors.toList())
                        );
                    }

                    teacherRepository.save(teacher);
                    return ResponseEntity.ok(teacher);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/teachers/{id} - O'qituvchini o'chirish
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id) {
        if (teacherRepository.existsById(id)) {
            teacherRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // GET /api/teachers/search?lastName=... - Familiya bo'yicha qidirish
    @GetMapping("/search")
    public List<Teacher> searchTeachers(@RequestParam(required = false) String lastName) {
        if (lastName != null) {
            return teacherRepository.findByLastName(lastName);
        }
        return teacherRepository.findAll();
    }
}