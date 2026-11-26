package uz.university.aischedule.dto;

import lombok.Data;
import java.util.List;

@Data
public class TeacherDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String degree;
    private List<Long> subjectIds; // O'qituvchi o'tadigan fanlar ID si
}