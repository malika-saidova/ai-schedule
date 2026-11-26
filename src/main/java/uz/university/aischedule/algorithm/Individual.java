package uz.university.aischedule.algorithm;

import uz.university.aischedule.entity.*;
import lombok.Data;
import java.util.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
public class Individual {
    private List<Lesson> schedule;  // Darslar ro'yxati
    private double fitness;          // Optimallik balli
    private Long groupId;            // Qaysi guruh uchun

    public Individual(Long groupId) {
        this.groupId = groupId;
        this.schedule = new ArrayList<>();
        this.fitness = 0.0;
    }

    // Individual nusxasini olish
    public Individual copy() {
        Individual copy = new Individual(this.groupId);
        copy.schedule = new ArrayList<>(this.schedule);
        copy.fitness = this.fitness;
        return copy;
    }
}