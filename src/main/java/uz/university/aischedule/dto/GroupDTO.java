package uz.university.aischedule.dto;

import lombok.Data;
import java.util.List;

@Data
public class GroupDTO {
    private Long id;
    private String name;
    private Integer studentCount;
    private Integer semester;
    private List<Long> subjectIds; // Guruh o'qiydigan fanlar ID si
}