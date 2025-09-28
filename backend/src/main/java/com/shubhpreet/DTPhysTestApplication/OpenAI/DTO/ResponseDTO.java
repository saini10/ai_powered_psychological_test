    package com.shubhpreet.DTPhysTestApplication.OpenAI.DTO;

    import com.fasterxml.jackson.annotation.JsonProperty;
    import lombok.Data;

    import java.util.List;

    @Data
    public class ResponseDTO {

        @JsonProperty
        private String question;

        @JsonProperty
        private List<String> options;


    }
