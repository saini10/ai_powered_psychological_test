package com.shubhpreet.DTPhysTestApplication.Report.Repository;

import com.shubhpreet.DTPhysTestApplication.Report.Entity.Report;
import com.shubhpreet.DTPhysTestApplication.User.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByUser(User user);
}
