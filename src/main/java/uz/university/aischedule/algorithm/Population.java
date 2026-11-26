package uz.university.aischedule.algorithm;

import uz.university.aischedule.entity.*;
import lombok.Data;
import java.util.*;

@Data
public class Population {
    private Individual[] individuals;

    public Population(int populationSize, boolean initialize) {
        individuals = new Individual[populationSize];
        if (initialize) {
            for (int i = 0; i < populationSize; i++) {
                individuals[i] = new Individual(null);
            }
        }
    }

    public void calculateFitness(FitnessCalculator calculator,
                                 List<Teacher> teachers,
                                 List<Room> rooms,
                                 List<Group> groups,
                                 List<Subject> subjects) {
        for (Individual individual : individuals) {
            double fitness = calculator.calculateFitness(individual, teachers, rooms, groups, subjects);
            individual.setFitness(fitness);
        }
    }

    public Individual getFittest() {
        return getFittest(0);
    }

    public Individual getFittest(int index) {
        Arrays.sort(individuals, (a, b) ->
                Double.compare(b.getFitness(), a.getFitness()));
        return individuals[index];
    }

    public void saveIndividual(int index, Individual individual) {
        individuals[index] = individual;
    }

    public Individual getIndividual(int index) {
        return individuals[index];
    }

    public int size() {
        return individuals.length;
    }
}