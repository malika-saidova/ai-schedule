package uz.university.aischedule.dto;

import lombok.Data;
import uz.university.aischedule.entity.Lesson;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ScheduleDTO {
    private Long id;
    private String name;
    private LocalDateTime generatedAt;
    private Long groupId;
    private String groupName;
    private List<Lesson> lessons;
    private String status;
    private Double fitnessScore;
    private String generatedBy;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
}