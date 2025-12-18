package com.example.demo.repository;

import com.example.demo.model.Schedule;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    @Query("SELECT s FROM Schedule s LEFT JOIN FETCH s.doctor ORDER BY s.day, s.startTime")
    List<Schedule> findAllWithDoctors();

    @Query("SELECT s FROM Schedule s LEFT JOIN FETCH s.doctor WHERE s.id = :id")
    Optional<Schedule> findByIdWithDoctor(@Param("id") Long id);

    @EntityGraph(attributePaths = "doctor")
    List<Schedule> findByDoctorId(Long doctorId);
}
