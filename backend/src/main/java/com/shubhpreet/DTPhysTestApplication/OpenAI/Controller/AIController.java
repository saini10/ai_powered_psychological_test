package com.shubhpreet.DTPhysTestApplication.OpenAI.Controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.RequestDTO;
import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.ResponseDTO;
import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.StructuredReportDTO;
import com.shubhpreet.DTPhysTestApplication.OpenAI.Service.OpenAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("hello")
public class AIController {

    @Autowired
    private OpenAIService openAIService;

    @PostMapping("/question")
    public ResponseDTO helloFromGet(@RequestBody RequestDTO requestDTO){
        System.out.println("Age: " + requestDTO.getAge());
        return openAIService.response(requestDTO);
    }

    @PostMapping("/report")
    public String helloFromPost(@RequestBody RequestDTO requestDTO) throws JsonProcessingException {
        return openAIService.report(requestDTO);
    }

    @PostMapping("/structured-report")
    public StructuredReportDTO getStructuredReport(@RequestBody RequestDTO requestDTO) throws JsonProcessingException {
        return openAIService.structuredReport(requestDTO);
    }

}
