package com.example.gringotts;

import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface StaffCommands {

    // Fetch all staff members (convert PostgreSQL TEXT[] array to comma-separated string for quick display)
    @Select("SELECT work_id AS workId, name, occupation, breed, array_to_string(work_days, ',') AS tempDays FROM staff")
    @Results({
            @Result(property = "workId", column = "workId"),
            @Result(property = "name", column = "name"),
            @Result(property = "occupation", column = "occupation"),
            @Result(property = "breed", column = "breed")
    })
    List<Staff> findAllBasic();

    // Hire: split comma-separated string (e.g., "Monday,Friday") into a native PostgreSQL TEXT[] array
    @Insert("INSERT INTO staff (name, occupation, breed, work_days) " +
            "VALUES (#{name}, #{occupation}, #{breed}, string_to_array(#{daysCsv}, ','))")
    int hireStaff(@Param("name") String name,
                  @Param("occupation") String occupation,
                  @Param("breed") String breed,
                  @Param("daysCsv") String daysCsv);

    // Change Schedule: overwrite work_days array for a given employee
    @Update("UPDATE staff SET work_days = string_to_array(#{daysCsv}, ',') WHERE work_id = #{workId}")
    int updateSchedule(@Param("workId") Integer workId, @Param("daysCsv") String daysCsv);

    // Lock all staff rows during schedule edits so no one reads stale shifts and causes an unstaffed day
    @Select("SELECT work_id AS workId, name, occupation, breed, array_to_string(work_days, ',') AS tempDays " +
            "FROM staff FOR UPDATE")
    List<Staff> lockAllStaffForSchedule();

    // Fire: remove staff record by ID
    @Delete("DELETE FROM staff WHERE work_id = #{workId}")
    int fireStaff(@Param("workId") Integer workId);
}
