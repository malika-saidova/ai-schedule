package uz.university.aischedule.algorithm;

import uz.university.aischedule.entity.Lesson;
import uz.university.aischedule.entity.Teacher;
import uz.university.aischedule.entity.Room;
import uz.university.aischedule.entity.Group;
import uz.university.aischedule.entity.Subject;

import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.*;

@Component
public class FitnessCalculator {

    // Maksimal ball
    private static final double MAX_FITNESS = 100.0;

    // Penalty og'irliklari
    private static final double TEACHER_CONFLICT_PENALTY = 50.0;
    private static final double ROOM_CONFLICT_PENALTY = 40.0;
    private static final double GROUP_CONFLICT_PENALTY = 45.0;
    private static final double ROOM_CAPACITY_PENALTY = 20.0;
    private static final double TEACHER_TIME_PENALTY = 15.0;

    public double calculateFitness(Individual individual,
                                   List<Teacher> teachers,
                                   List<Room> rooms,
                                   List<Group> groups,
                                   List<Subject> subjects) {

        double fitness = MAX_FITNESS;
        List<Lesson> schedule = individual.getSchedule();

        // 1. O'qituvchi ziddiyatlari (bir vaqtda ikki dars)
        fitness -= checkTeacherConflicts(schedule) * TEACHER_CONFLICT_PENALTY;

        // 2. Xona ziddiyatlari (bir vaqtda ikki dars bir xonada)
        fitness -= checkRoomConflicts(schedule) * ROOM_CONFLICT_PENALTY;

        // 3. Guruh ziddiyatlari (bir vaqtda ikki dars bir guruhda)
        fitness -= checkGroupConflicts(schedule) * GROUP_CONFLICT_PENALTY;

        // 4. Xona sig'imi tekshiruvi
        fitness -= checkRoomCapacity(schedule) * ROOM_CAPACITY_PENALTY;

        // 5. O'qituvchining ish vaqti cheklovlari
        fitness -= checkTeacherTimeConstraints(schedule) * TEACHER_TIME_PENALTY;

        // 6. Optimal vaqt oralig'i (ertalabki darslar ko'proq ball)
        fitness += calculateTimePreference(schedule);

        return Math.max(0, Math.min(MAX_FITNESS, fitness));
    }

    private int checkTeacherConflicts(List<Lesson> schedule) {
        int conflicts = 0;
        Map<String, List<Lesson>> teacherTimeMap = new HashMap<>();

        for (Lesson lesson : schedule) {
            if (lesson.getTeacher() == null || lesson.getDayOfWeek() == null || lesson.getStartTime() == null) {
                continue;
            }

            String key = lesson.getTeacher().getId() + "_" +
                    lesson.getDayOfWeek() + "_" +
                    lesson.getStartTime();

            if (teacherTimeMap.containsKey(key)) {
                conflicts++;
            } else {
                teacherTimeMap.put(key, Arrays.asList(lesson));
            }
        }
        return conflicts;
    }

    private int checkRoomConflicts(List<Lesson> schedule) {
        int conflicts = 0;
        Map<String, List<Lesson>> roomTimeMap = new HashMap<>();

        for (Lesson lesson : schedule) {
            if (lesson.getRoom() == null || lesson.getDayOfWeek() == null || lesson.getStartTime() == null) {
                continue;
            }

            String key = lesson.getRoom().getId() + "_" +
                    lesson.getDayOfWeek() + "_" +
                    lesson.getStartTime();

            if (roomTimeMap.containsKey(key)) {
                conflicts++;
            } else {
                roomTimeMap.put(key, Arrays.asList(lesson));
            }
        }
        return conflicts;
    }

    private int checkGroupConflicts(List<Lesson> schedule) {
        int conflicts = 0;
        Map<String, List<Lesson>> groupTimeMap = new HashMap<>();

        for (Lesson lesson : schedule) {
            if (lesson.getGroup() == null || lesson.getDayOfWeek() == null || lesson.getStartTime() == null) {
                continue;
            }

            // TO'G'RILANGAN QISM:
            String key = lesson.getGroup().getId() + "_" +
                    lesson.getDayOfWeek() + "_" +
                    lesson.getStartTime();

            if (groupTimeMap.containsKey(key)) {
                conflicts++;
            } else {
                groupTimeMap.put(key, Arrays.asList(lesson));
            }
        }
        return conflicts;
    }

    private int checkRoomCapacity(List<Lesson> schedule) {
        int violations = 0;
        for (Lesson lesson : schedule) {
            if (lesson.getGroup() != null && lesson.getRoom() != null) {
                if (lesson.getGroup().getStudentCount() > lesson.getRoom().getCapacity()) {
                    violations++;
                }
            }
        }
        return violations;
    }

    private int checkTeacherTimeConstraints(List<Lesson> schedule) {
        // O'qituvchining ish vaqti: 9:00 - 18:00
        int violations = 0;
        LocalTime startWork = LocalTime.of(9, 0);
        LocalTime endWork = LocalTime.of(18, 0);

        for (Lesson lesson : schedule) {
            if (lesson.getStartTime() != null && lesson.getEndTime() != null) {
                if (lesson.getStartTime().isBefore(startWork) ||
                        lesson.getEndTime().isAfter(endWork)) {
                    violations++;
                }
            }
        }
        return violations;
    }

    private double calculateTimePreference(List<Lesson> schedule) {
        double preference = 0;
        // Ertalabgi darslar (9-12) yuqori ball
        for (Lesson lesson : schedule) {
            if (lesson.getStartTime() != null) {
                LocalTime time = lesson.getStartTime();
                int hour = time.getHour();

                if (hour >= 9 && hour <= 12) {
                    preference += 2;
                } else if (hour >= 13 && hour <= 15) {
                    preference += 1.5;
                } else {
                    preference += 0.5;
                }
            }
        }
        return preference;
    }
}