package uz.university.aischedule.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "subjects")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String code;

    private Integer credits; // ECTS kreditlar

    private Integer hoursPerWeek;

    @Column(length = 500)
    private String description;

    @ManyToMany(mappedBy = "subjects")
    private List<Teacher> teachers;

    @ManyToMany(mappedBy = "subjects")
    private List<Group> groups;

    @OneToMany(mappedBy = "subject")
    private List<Lesson> lessons;
}