package com.example.gringotts;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
// Lock the table of all staffs when one of them has a work day schedule change
// Not required for id, because PostgreSQL locks it, and makes id unique
public class StaffLocker {

    private final StaffCommands staffMapper;

    /**
     * Atomically updates an employee's schedule under a pessimistic lock.
     * Prevents concurrent managers from reading stale rosters and accidentally
     * leaving a day (e.g., Sunday) completely unstaffed.
     */
    @Transactional(rollbackFor = Exception.class)   // Unlock automatically after the method, rollback if fail
    public String safeChangeSchedule(Integer workId, String newDaysCsv) {
        // 1. Lock the roster rows until this transaction commits.
        // Any concurrent manager trying to edit schedules must wait here for the fresh data.
        List<Staff> lockedRoster = staffMapper.lockAllStaffForSchedule();

        // 2. Verify the target employee actually exists in the locked snapshot
        boolean exists = lockedRoster.stream()
                .anyMatch(s -> s.getWorkId().equals(workId));
        if (!exists) {
            throw new IllegalArgumentException("Staff ID #" + workId + " not found!");
        }

        // 3. Safely apply the schedule update
        staffMapper.updateSchedule(workId, newDaysCsv);
        return "Safely updated schedule for staff #" + workId + " to: " + newDaysCsv;
    }
}
