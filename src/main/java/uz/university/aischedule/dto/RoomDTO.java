package uz.university.aischedule.dto;

import lombok.Data;
import uz.university.aischedule.entity.Room;

@Data
public class RoomDTO {
    private Long id;
    private String number;
    private Integer capacity;
    private Room.RoomType type;
    private String building;
    private Integer floor;
    private boolean hasProjector;
    private boolean hasComputer;
}