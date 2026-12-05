package com.example.gringotts;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffCommands staffMapper;
    private final StaffLocker staffService;

    // 1. View roster: http://localhost:8080/staff/all
    @GetMapping("/all")
    public List<Staff> getAll() {
        return staffMapper.findAllBasic();
    }

    /* 2. Hire Staff: http://localhost:8080/staff/hire? + suffix
    * For instance, to hire Bill Weasley as a curse breaker, and make him work on Monday and Friday:
    * http://localhost:8080/staff/hire?name=Bill&job=CURSE_BREAKER&breed=HUMAN&days=Monday,Wednesday,Friday
    */
    @GetMapping("/hire")
    public String hire(@RequestParam String name,
                       @RequestParam(defaultValue = "CLERK") String job,
                       @RequestParam(defaultValue = "GOBLIN") String breed,
                       @RequestParam(defaultValue = "Monday,Tuesday,Wednesday,Thursday,Friday") String days) {
        staffMapper.hireStaff(name, job, breed, days);
        return "Hired at Gringotts: " + name + " (" + job + "), Schedule: " + days;
    }

    // 3. Change schedule: http://localhost:8080/staff/schedule?id=1&days=Saturday,Sunday
    @GetMapping("/schedule")
    public String changeSchedule(@RequestParam Integer id, @RequestParam String days) {
        return staffService.safeChangeSchedule(id, days);
    }

    // 4. Fire staff: http://localhost:8080/staff/fire?id=1
    @GetMapping("/fire")
    public String fire(@RequestParam Integer id) {
        int rows = staffMapper.fireStaff(id);
        return rows > 0 ? "Fired staff #" + id + " from Gringotts!" : "Staff ID not found!";
    }
}
