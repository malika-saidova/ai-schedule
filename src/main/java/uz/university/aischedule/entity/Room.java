package uz.university.aischedule.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "rooms")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String number;

    private Integer capacity;

    @Enumerated(EnumType.STRING)
    private RoomType type;

    private String building;

    private Integer floor;

    private boolean hasProjector;

    private boolean hasComputer;

    @OneToMany(mappedBy = "room")
    private List<Lesson> lessons;

    public enum RoomType {
        LECTURE_HALL, SEMINAR_ROOM, LABORATORY, COMPUTER_LAB
    }
}