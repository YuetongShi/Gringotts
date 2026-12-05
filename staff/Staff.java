package com.example.gringotts;

import lombok.Data;
import java.util.List;

@Data
public class Staff {
    private Integer workId;
    private String name;
    private String occupation;
    private String breed;
    private List<String> workDays; // Maps to PostgreSQL TEXT[] array
}
