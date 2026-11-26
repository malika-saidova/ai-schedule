package uz.university.aischedule.controller;

import uz.university.aischedule.entity.Subject;
import uz.university.aischedule.dto.SubjectDTO;
import uz.university.aischedule.repository.SubjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@CrossOrigin(origins = "*")
public class SubjectController {

    private final SubjectRepository subjectRepository;

    public SubjectController(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    @GetMapping
    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Subject> getSubjectById(@PathVariable Long id) {
        return subjectRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Subject> createSubject(@RequestBody SubjectDTO subjectDTO) {
        Subject subject = new Subject();
        subject.setName(subjectDTO.getName());
        subject.setCode(subjectDTO.getCode());
        subject.setCredits(subjectDTO.getCredits());
        subject.setHoursPerWeek(subjectDTO.getHoursPerWeek());
        subject.setDescription(subjectDTO.getDescription());

        Subject savedSubject = subjectRepository.save(subject);
        return new ResponseEntity<>(savedSubject, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Subject> updateSubject(@PathVariable Long id,
                                                 @RequestBody SubjectDTO subjectDTO) {
        return subjectRepository.findById(id)
                .map(subject -> {
                    subject.setName(subjectDTO.getName());
                    subject.setCode(subjectDTO.getCode());
                    subject.setCredits(subjectDTO.getCredits());
                    subject.setHoursPerWeek(subjectDTO.getHoursPerWeek());
                    subject.setDescription(subjectDTO.getDescription());

                    subjectRepository.save(subject);
                    return ResponseEntity.ok(subject);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        if (subjectRepository.existsById(id)) {
            subjectRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/search")
    public ResponseEntity<Subject> searchByName(@RequestParam String name) {
        Subject subject = subjectRepository.findByName(name);
        if (subject != null) {
            return ResponseEntity.ok(subject);
        }
        return ResponseEntity.notFound().build();
    }
}