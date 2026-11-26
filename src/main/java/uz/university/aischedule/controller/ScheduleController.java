package uz.university.aischedule.controller;

import uz.university.aischedule.entity.Schedule;
import uz.university.aischedule.dto.ScheduleDTO;
import uz.university.aischedule.service.ScheduleService;
import uz.university.aischedule.repository.ScheduleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/schedule")
@CrossOrigin(origins = "*")
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final ScheduleRepository scheduleRepository;

    public ScheduleController(ScheduleService scheduleService,
                              ScheduleRepository scheduleRepository) {
        this.scheduleService = scheduleService;
        this.scheduleRepository = scheduleRepository;
    }

    // POST /api/schedule/generate/{groupId} - AI orqali jadval yaratish
    @PostMapping("/generate/{groupId}")
    public ResponseEntity<Schedule> generateSchedule(@PathVariable Long groupId) {
        try {
            Schedule schedule = scheduleService.generateScheduleForGroup(groupId);
            return new ResponseEntity<>(schedule, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // GET /api/schedule - Barcha jadvallarni olish
    @GetMapping
    public List<ScheduleDTO> getAllSchedules() {
        return scheduleRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET /api/schedule/{id} - Bitta jadvalni olish
    @GetMapping("/{id}")
    public ResponseEntity<ScheduleDTO> getScheduleById(@PathVariable Long id) {
        return scheduleRepository.findById(id)
                .map(this::convertToDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/schedule/group/{groupId} - Guruh bo'yicha jadvallarni olish
    @GetMapping("/group/{groupId}")
    public List<ScheduleDTO> getSchedulesByGroup(@PathVariable Long groupId) {
        return scheduleRepository.findByGroupId(groupId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET /api/schedule/active - Faol jadvallarni olish
    @GetMapping("/active")
    public List<ScheduleDTO> getActiveSchedules() {
        return scheduleRepository.findByStatus(Schedule.Status.ACTIVE).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // PUT /api/schedule/{id}/activate - Jadvalni faollashtirish
    @PutMapping("/{id}/activate")
    public ResponseEntity<Schedule> activateSchedule(@PathVariable Long id) {
        return scheduleRepository.findById(id)
                .map(schedule -> {
                    schedule.setStatus(Schedule.Status.ACTIVE);
                    scheduleRepository.save(schedule);
                    return ResponseEntity.ok(schedule);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/schedule/{id} - Jadvalni o'chirish
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long id) {
        if (scheduleRepository.existsById(id)) {
            scheduleRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Entity -> DTO converter
    private ScheduleDTO convertToDTO(Schedule schedule) {
        ScheduleDTO dto = new ScheduleDTO();
        dto.setId(schedule.getId());
        dto.setName(schedule.getName());
        dto.setGeneratedAt(schedule.getGeneratedAt());

        if (schedule.getGroup() != null) {
            dto.setGroupId(schedule.getGroup().getId());
            dto.setGroupName(schedule.getGroup().getName());
        }

        dto.setLessons(schedule.getLessons());
        dto.setStatus(schedule.getStatus() != null ? schedule.getStatus().name() : null);
        dto.setFitnessScore(schedule.getFitnessScore());
        dto.setGeneratedBy(schedule.getGeneratedBy());
        dto.setValidFrom(schedule.getValidFrom());
        dto.setValidTo(schedule.getValidTo());

        return dto;
    }
}