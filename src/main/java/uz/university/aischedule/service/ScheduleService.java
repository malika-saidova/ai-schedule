package uz.university.aischedule.service;

import uz.university.aischedule.algorithm.*;
import uz.university.aischedule.entity.*;
import uz.university.aischedule.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduleService {

    private final GeneticAlgorithm geneticAlgorithm;
    private final TeacherRepository teacherRepository;
    private final RoomRepository roomRepository;
    private final GroupRepository groupRepository;
    private final SubjectRepository subjectRepository;
    private final ScheduleRepository scheduleRepository;

    public ScheduleService(GeneticAlgorithm geneticAlgorithm,
                           TeacherRepository teacherRepository,
                           RoomRepository roomRepository,
                           GroupRepository groupRepository,
                           SubjectRepository subjectRepository,
                           ScheduleRepository scheduleRepository) {
        this.geneticAlgorithm = geneticAlgorithm;
        this.teacherRepository = teacherRepository;
        this.roomRepository = roomRepository;
        this.groupRepository = groupRepository;
        this.subjectRepository = subjectRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Transactional
    public Schedule generateScheduleForGroup(Long groupId) {

        List<Teacher> teachers = teacherRepository.findAll();
        List<Room> rooms = roomRepository.findAll();
        List<Group> groups = groupRepository.findAll();
        List<Subject> subjects = subjectRepository.findAll();

        // Genetic Algorithm ishga tushirish
        Individual bestIndividual = geneticAlgorithm.run(
                teachers, rooms, groups, subjects, groupId
        );

        // Natijani saqlash
        Schedule schedule = new Schedule();
        schedule.setName("AI Generated Schedule - " + LocalDateTime.now());
        schedule.setGeneratedAt(LocalDateTime.now());
        schedule.setGroup(groupRepository.findById(groupId).orElse(null));
        schedule.setLessons(bestIndividual.getSchedule());
        schedule.setStatus(Schedule.Status.ACTIVE);
        schedule.setFitnessScore(bestIndividual.getFitness());
        schedule.setGeneratedBy("Genetic Algorithm v1.0");
        schedule.setValidFrom(LocalDateTime.now());
        schedule.setValidTo(LocalDateTime.now().plusMonths(6));

        return scheduleRepository.save(schedule);
    }
}