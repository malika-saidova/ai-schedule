package uz.university.aischedule.algorithm;

import uz.university.aischedule.entity.*;
import org.springframework.stereotype.Component;
import java.util.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Component
public class GeneticAlgorithm {

    private final FitnessCalculator fitnessCalculator;
    private final Random random = new Random();

    // Algoritm parametrlari
    private static final int POPULATION_SIZE = 100;
    private static final int GENERATIONS = 500;
    private static final double MUTATION_RATE = 0.1;
    private static final double CROSSOVER_RATE = 0.8;
    private static final int TOURNAMENT_SIZE = 5;

    public GeneticAlgorithm(FitnessCalculator fitnessCalculator) {
        this.fitnessCalculator = fitnessCalculator;
    }

    // Asosiy algoritm
    public Individual run(List<Teacher> teachers,
                          List<Room> rooms,
                          List<Group> groups,
                          List<Subject> subjects,
                          Long targetGroupId) {

        // 1. Boshlang'ich populyatsiya yaratish
        Population population = initializePopulation(teachers, rooms, groups, subjects, targetGroupId);

        // 2. Evolutsiya jarayoni
        for (int generation = 0; generation < GENERATIONS; generation++) {

            // Fitness hisoblash
            population.calculateFitness(fitnessCalculator, teachers, rooms, groups, subjects);

            // Eng yaxshi individni saqlash
            Individual best = population.getFittest();

            // Yangi populyatsiya yaratish
            Population newPopulation = new Population(POPULATION_SIZE, false);

            // Elitizm (eng yaxshi 10% ni saqlab qolish)
            int elitismCount = (int) (POPULATION_SIZE * 0.1);
            for (int i = 0; i < elitismCount; i++) {
                newPopulation.saveIndividual(i, population.getFittest(i).copy());
            }

            // Qolgan individlarni yaratish
            for (int i = elitismCount; i < POPULATION_SIZE; i++) {
                Individual parent1 = tournamentSelection(population);
                Individual parent2 = tournamentSelection(population);

                Individual offspring;
                if (random.nextDouble() < CROSSOVER_RATE) {
                    offspring = crossover(parent1, parent2);
                } else {
                    offspring = parent1.copy();
                }

                if (random.nextDouble() < MUTATION_RATE) {
                    mutate(offspring, teachers, rooms, groups, subjects);
                }

                newPopulation.saveIndividual(i, offspring);
            }

            population = newPopulation;

            // Har 50 generatsiyada natijani chiqarish
            if (generation % 50 == 0) {
                System.out.printf("Generation %d: Best fitness = %.2f%n",
                        generation, best.getFitness());
            }
        }

        return population.getFittest();
    }

    // Boshlang'ich populyatsiya
    private Population initializePopulation(List<Teacher> teachers,
                                            List<Room> rooms,
                                            List<Group> groups,
                                            List<Subject> subjects,
                                            Long targetGroupId) {

        Population population = new Population(POPULATION_SIZE, false);

        for (int i = 0; i < POPULATION_SIZE; i++) {
            Individual individual = new Individual(targetGroupId);
            List<Lesson> schedule = generateRandomSchedule(teachers, rooms, groups, subjects, targetGroupId);
            individual.setSchedule(schedule);
            population.saveIndividual(i, individual);
        }

        return population;
    }

    // Random dars jadvali yaratish
    private List<Lesson> generateRandomSchedule(List<Teacher> teachers,
                                                List<Room> rooms,
                                                List<Group> groups,
                                                List<Subject> subjects,
                                                Long targetGroupId) {

        List<Lesson> schedule = new ArrayList<>();
        Group targetGroup = groups.stream()
                .filter(g -> g.getId().equals(targetGroupId))
                .findFirst()
                .orElse(groups.get(0));

        // Har bir fan uchun dars qo'shish
        for (Subject subject : targetGroup.getSubjects()) {
            // Haftada necha soat bo'lsa, shuncha dars
            int lessonsCount = subject.getHoursPerWeek();

            for (int i = 0; i < lessonsCount; i++) {
                Lesson lesson = new Lesson();
                lesson.setSubject(subject);

                // Random o'qituvchi tanlash (shu fanni o'qitadigan)
                List<Teacher> subjectTeachers = teachers.stream()
                        .filter(t -> t.getSubjects().contains(subject))
                        .toList();
                if (!subjectTeachers.isEmpty()) {
                    lesson.setTeacher(subjectTeachers.get(random.nextInt(subjectTeachers.size())));
                }

                // Random xona
                lesson.setRoom(rooms.get(random.nextInt(rooms.size())));

                // Guruh
                lesson.setGroup(targetGroup);

                // Random kun
                lesson.setDayOfWeek(DayOfWeek.values()[random.nextInt(5)]); // Dush-Juma

                // Random vaqt (9:00 - 17:00)
                int hour = 9 + random.nextInt(8);
                lesson.setStartTime(LocalTime.of(hour, 0));
                lesson.setEndTime(LocalTime.of(hour + 1, 30)); // 1.5 soatlik dars

                lesson.setLessonType(Lesson.LessonType.values()[
                        random.nextInt(Lesson.LessonType.values().length)
                        ]);

                schedule.add(lesson);
            }
        }

        return schedule;
    }

    // Turnir seleksiyasi
    private Individual tournamentSelection(Population population) {
        Population tournament = new Population(TOURNAMENT_SIZE, false);
        for (int i = 0; i < TOURNAMENT_SIZE; i++) {
            int randomIndex = random.nextInt(population.size());
            tournament.saveIndividual(i, population.getIndividual(randomIndex));
        }
        return tournament.getFittest();
    }

    // Krossover (genetik material almashish)
    private Individual crossover(Individual parent1, Individual parent2) {
        Individual offspring = new Individual(parent1.getGroupId());
        List<Lesson> childSchedule = new ArrayList<>();

        int crossoverPoint = random.nextInt(parent1.getSchedule().size());

        for (int i = 0; i < parent1.getSchedule().size(); i++) {
            if (i < crossoverPoint) {
                childSchedule.add(parent1.getSchedule().get(i));
            } else {
                childSchedule.add(parent2.getSchedule().get(i));
            }
        }

        offspring.setSchedule(childSchedule);
        return offspring;
    }

    // Mutatsiya (tasodifiy o'zgarish)
    private void mutate(Individual individual,
                        List<Teacher> teachers,
                        List<Room> rooms,
                        List<Group> groups,
                        List<Subject> subjects) {

        List<Lesson> schedule = individual.getSchedule();
        int mutationIndex = random.nextInt(schedule.size());

        Lesson lesson = schedule.get(mutationIndex);

        // Tasodifiy parametrni o'zgartirish
        int mutationType = random.nextInt(3);
        switch (mutationType) {
            case 0: // Vaqtni o'zgartirish
                int hour = 9 + random.nextInt(8);
                lesson.setStartTime(LocalTime.of(hour, 0));
                lesson.setEndTime(LocalTime.of(hour + 1, 30));
                break;
            case 1: // Kunni o'zgartirish
                lesson.setDayOfWeek(DayOfWeek.values()[random.nextInt(5)]);
                break;
            case 2: // Xonani o'zgartirish
                lesson.setRoom(rooms.get(random.nextInt(rooms.size())));
                break;
        }
    }
}