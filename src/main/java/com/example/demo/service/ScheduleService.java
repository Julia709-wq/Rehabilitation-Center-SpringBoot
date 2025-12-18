package com.example.demo.service;

import com.example.demo.model.Schedule;

import java.util.List;

public interface ScheduleService {

    List<Schedule> getAllSchedulesWithDoctors();
    Schedule save(Schedule schedule);
    Schedule findById(Long id);
    Schedule getScheduleWithDoctor(Long id);
    void deleteSchedule(Long id);
}
