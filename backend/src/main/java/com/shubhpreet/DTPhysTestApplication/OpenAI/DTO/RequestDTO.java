package com.shubhpreet.DTPhysTestApplication.OpenAI.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class RequestDTO {

    @JsonProperty
    private String age;

    @JsonProperty
    private String gender;

    @JsonProperty
    private Integer totalQuestions;

    @JsonProperty
    private List<QA> qaList;

    @Data
    public static class QA {

        @JsonProperty
        private String q;

        @JsonProperty
        private String a;


    }

}
