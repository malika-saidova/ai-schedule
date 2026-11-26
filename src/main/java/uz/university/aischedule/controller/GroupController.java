package uz.university.aischedule.controller;

import uz.university.aischedule.entity.Group;
import uz.university.aischedule.dto.GroupDTO;
import uz.university.aischedule.repository.GroupRepository;
import uz.university.aischedule.repository.SubjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/groups")
@CrossOrigin(origins = "*")
public class GroupController {

    private final GroupRepository groupRepository;
    private final SubjectRepository subjectRepository;

    public GroupController(GroupRepository groupRepository,
                           SubjectRepository subjectRepository) {
        this.groupRepository = groupRepository;
        this.subjectRepository = subjectRepository;
    }

    @GetMapping
    public List<Group> getAllGroups() {
        return groupRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Group> getGroupById(@PathVariable Long id) {
        return groupRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Group> createGroup(@RequestBody GroupDTO groupDTO) {
        Group group = new Group();
        group.setName(groupDTO.getName());
        group.setStudentCount(groupDTO.getStudentCount());
        group.setSemester(groupDTO.getSemester());

        // Fanlarni bog'lash
        if (groupDTO.getSubjectIds() != null) {
            group.setSubjects(
                    groupDTO.getSubjectIds().stream()
                            .map(id -> subjectRepository.findById(id).orElse(null))
                            .filter(subject -> subject != null)
                            .collect(Collectors.toList())
            );
        }

        Group savedGroup = groupRepository.save(group);
        return new ResponseEntity<>(savedGroup, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Group> updateGroup(@PathVariable Long id,
                                             @RequestBody GroupDTO groupDTO) {
        return groupRepository.findById(id)
                .map(group -> {
                    group.setName(groupDTO.getName());
                    group.setStudentCount(groupDTO.getStudentCount());
                    group.setSemester(groupDTO.getSemester());

                    // Fanlarni yangilash
                    if (groupDTO.getSubjectIds() != null) {
                        group.setSubjects(
                                groupDTO.getSubjectIds().stream()
                                        .map(subjectId -> subjectRepository.findById(subjectId).orElse(null))
                                        .filter(subject -> subject != null)
                                        .collect(Collectors.toList())
                        );
                    }

                    groupRepository.save(group);
                    return ResponseEntity.ok(group);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long id) {
        if (groupRepository.existsById(id)) {
            groupRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<Group> getGroupByName(@PathVariable String name) {
        Group group = groupRepository.findByName(name);
        if (group != null) {
            return ResponseEntity.ok(group);
        }
        return ResponseEntity.notFound().build();
    }
}