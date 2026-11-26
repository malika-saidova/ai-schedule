package uz.university.aischedule.controller;

import uz.university.aischedule.entity.Room;
import uz.university.aischedule.dto.RoomDTO;
import uz.university.aischedule.repository.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    private final RoomRepository roomRepository;

    public RoomController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @GetMapping
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Room> getRoomById(@PathVariable Long id) {
        return roomRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Room> createRoom(@RequestBody RoomDTO roomDTO) {
        Room room = new Room();
        room.setNumber(roomDTO.getNumber());
        room.setCapacity(roomDTO.getCapacity());
        room.setType(roomDTO.getType());
        room.setBuilding(roomDTO.getBuilding());
        room.setFloor(roomDTO.getFloor());
        room.setHasProjector(roomDTO.isHasProjector());
        room.setHasComputer(roomDTO.isHasComputer());

        Room savedRoom = roomRepository.save(room);
        return new ResponseEntity<>(savedRoom, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Room> updateRoom(@PathVariable Long id,
                                           @RequestBody RoomDTO roomDTO) {
        return roomRepository.findById(id)
                .map(room -> {
                    room.setNumber(roomDTO.getNumber());
                    room.setCapacity(roomDTO.getCapacity());
                    room.setType(roomDTO.getType());
                    room.setBuilding(roomDTO.getBuilding());
                    room.setFloor(roomDTO.getFloor());
                    room.setHasProjector(roomDTO.isHasProjector());
                    room.setHasComputer(roomDTO.isHasComputer());

                    roomRepository.save(room);
                    return ResponseEntity.ok(room);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        if (roomRepository.existsById(id)) {
            roomRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/number/{number}")
    public ResponseEntity<Room> getRoomByNumber(@PathVariable String number) {
        Room room = roomRepository.findByNumber(number);
        if (room != null) {
            return ResponseEntity.ok(room);
        }
        return ResponseEntity.notFound().build();
    }
}