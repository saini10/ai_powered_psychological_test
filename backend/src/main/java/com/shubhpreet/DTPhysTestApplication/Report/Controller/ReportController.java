package com.shubhpreet.DTPhysTestApplication.Report.Controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.RequestDTO;
import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.StructuredReportDTO;
import com.shubhpreet.DTPhysTestApplication.OpenAI.Service.OpenAIService;
import com.shubhpreet.DTPhysTestApplication.Report.DTO.ReportResponseDTO;
import com.shubhpreet.DTPhysTestApplication.Report.Service.ReportService;
import com.shubhpreet.DTPhysTestApplication.Util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reports")
@PreAuthorize("isAuthenticated()")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private OpenAIService openAIService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/generate-and-save")
    public String generateAndSave(@RequestBody RequestDTO requestDTO,
                                  @RequestHeader("Authorization") String authHeader) throws JsonProcessingException {

        String email = extractEmailFromHeader(authHeader);
        StructuredReportDTO report = openAIService.structuredReport(requestDTO);

        reportService.saveReport(email, report);
        return "Report generated and saved.";
    }

//    @GetMapping("/all")
//    public List<StructuredReportDTO> getAllReports(@RequestHeader("Authorization") String authHeader) throws JsonProcessingException {
//        String email = extractEmailFromHeader(authHeader);
//        return reportService.getAllReports(email);
//    }

    @GetMapping("/all")
    public List<ReportResponseDTO> getAllReports(@RequestHeader("Authorization") String authHeader) throws JsonProcessingException {
        String email = extractEmailFromHeader(authHeader);
        return reportService.getAllReports(email);
    }


    @DeleteMapping("/{id}")
    public String deleteReport(@PathVariable Long id,
                               @RequestHeader("Authorization") String authHeader) {

        String email = extractEmailFromHeader(authHeader);
        boolean success = reportService.deleteReportById(email, id);

        if (success) {
            return "Report deleted successfully.";
        } else {
            throw new RuntimeException("Report not found or unauthorized.");
        }
    }


    private String extractEmailFromHeader(String header) {
        String token = header.substring(7); // Remove "Bearer "
        return jwtUtil.extractEmail(token);
    }
}
