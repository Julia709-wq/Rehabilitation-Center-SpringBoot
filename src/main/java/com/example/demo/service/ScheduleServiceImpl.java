package com.example.demo.service;

import com.example.demo.model.Schedule;
import com.example.demo.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ScheduleServiceImpl implements ScheduleService{
    private final ScheduleRepository scheduleRepository;

    @Autowired
    public ScheduleServiceImpl(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    @Override
    public List<Schedule> getAllSchedulesWithDoctors() {return scheduleRepository.findAllWithDoctors();}

    @Override
    public Schedule getScheduleWithDoctor(Long id) {return scheduleRepository.findByIdWithDoctor(id)
                .orElseThrow(() -> new IllegalArgumentException("Расписание не найдено с id: " + id));}

    @Override
    public Schedule save(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }

    @Override
    public Schedule findById(Long id) {
        return scheduleRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteSchedule(Long id) {Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Расписание не найдено с id: " + id));
        scheduleRepository.delete(schedule);}

}
