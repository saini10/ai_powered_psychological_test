package com.shubhpreet.DTPhysTestApplication.Report.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.StructuredReportDTO;
import com.shubhpreet.DTPhysTestApplication.Report.DTO.ReportResponseDTO;
import com.shubhpreet.DTPhysTestApplication.Report.Entity.Report;
import com.shubhpreet.DTPhysTestApplication.Report.Repository.ReportRepository;
import com.shubhpreet.DTPhysTestApplication.User.Entity.User;
import com.shubhpreet.DTPhysTestApplication.User.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public void saveReport(String email, StructuredReportDTO reportDTO) throws JsonProcessingException {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) return;

        String json = objectMapper.writeValueAsString(reportDTO);

        Report report = new Report();
        report.setUser(userOpt.get());
        report.setReportJson(json);
        report.setTimestamp(LocalDateTime.now());

        reportRepository.save(report);
    }

//    public List<StructuredReportDTO> getAllReports(String email) throws JsonProcessingException {
//        Optional<User> userOpt = userRepository.findByEmail(email);
//        if (userOpt.isEmpty()) return List.of();
//
//        List<Report> reports = reportRepository.findByUser(userOpt.get());
//
//        return reports.stream()
//                .map(r -> {
//                    try {
//                        return objectMapper.readValue(r.getReportJson(), StructuredReportDTO.class);
//                    } catch (JsonProcessingException e) {
//                        return null;
//                    }
//                })
//                .filter(r -> r != null)
//                .toList();
//    }


    public List<ReportResponseDTO> getAllReports(String email) throws JsonProcessingException {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) return List.of();

        List<Report> reports = reportRepository.findByUser(userOpt.get());

        return reports.stream()
                .map(r -> {
                    try {
                        StructuredReportDTO dto = objectMapper.readValue(r.getReportJson(), StructuredReportDTO.class);
                        return new ReportResponseDTO(r.getId(), dto);
                    } catch (JsonProcessingException e) {
                        return null;
                    }
                })
                .filter(r -> r != null)
                .toList();
    }

    public boolean deleteReportById(String email, Long reportId) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) return false;

        Optional<Report> reportOpt = reportRepository.findById(reportId);
        if (reportOpt.isPresent() && reportOpt.get().getUser().equals(userOpt.get())) {
            reportRepository.deleteById(reportId);
            return true;
        }

        return false;
    }


}
