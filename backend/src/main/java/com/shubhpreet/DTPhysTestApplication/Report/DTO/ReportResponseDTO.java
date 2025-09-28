package com.shubhpreet.DTPhysTestApplication.Report.DTO;

import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.StructuredReportDTO;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReportResponseDTO {
    private Long id;
    private StructuredReportDTO report;
}
