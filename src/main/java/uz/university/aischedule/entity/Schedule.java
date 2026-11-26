package uz.university.aischedule.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private LocalDateTime generatedAt;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private Group group;

    @OneToMany
    private List<Lesson> lessons;

    @Enumerated(EnumType.STRING)
    private Status status;

    private Double fitnessScore; // AI optimallik balli

    private String generatedBy; // AI model nomi

    private LocalDateTime validFrom;

    private LocalDateTime validTo;

    public enum Status {
        DRAFT, ACTIVE, ARCHIVED
    }
}