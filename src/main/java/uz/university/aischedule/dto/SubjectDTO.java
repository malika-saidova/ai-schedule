package uz.university.aischedule.dto;

import lombok.Data;

@Data
public class SubjectDTO {
    private Long id;
    private String name;
    private String code;
    private Integer credits;
    private Integer hoursPerWeek;
    private String description;
}