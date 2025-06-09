package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.AttendanceStatisticsDTO;
import com.example.missionentreprise.repositories.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    public AttendanceStatisticsDTO getStatistics() {
        long total = attendanceRepository.countTotal();
        long presents = attendanceRepository.countPresent();
        long absents = attendanceRepository.countAbsent();
        double rate = total > 0 ? (presents * 100.0 / total) : 0;

        return new AttendanceStatisticsDTO(total, presents, absents, rate);
    }
}
