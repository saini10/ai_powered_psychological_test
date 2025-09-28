package com.shubhpreet.DTPhysTestApplication.OpenAI.Service;



import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.RequestDTO;
import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.ResponseDTO;
import com.shubhpreet.DTPhysTestApplication.OpenAI.DTO.StructuredReportDTO;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class OpenAIService {

    private final OpenAiChatModel chatModel;

    private String promptQA = "You are an expert in creating adaptive mental health surveys. I am designing a survey to assess mental health, specifically depression, by asking personalized questions based on the user's previous answers. \n" +
            "\n" +
            "Here are the details for the current user:\n" +
            "- **User demographic details**: Age: {age}, Gender: {gender}\n" +
            "- **Total questions to be asked**: {total_questions}\n" +
            "- **Questions already answered**: {questions_answered}\n" +
            "\n" +
            "Below is the user's question-answer (QA) history so far:\n" +
            "{user_qa_history}\n" +
            "\n" +
            "Please generate the next question with appropriate response options. Ensure the question is relevant to mental health and aligns with the user's demographic and previous answers.\n" +
            " Multiple choice Question with specific options \n" +
            "\n" +
            "The next question should:\n" +
            "- Help assess depression progressively.\n" +
            "- Converge toward meaningful insights within the remaining {remaining_questions} questions.\n Format: {format}"
            + "Don not include instructions of format in the response. Such as $schema: https://json-schema.org/draft/2020-12/schema," +
            "  type: object," +
            "  properties:";;


    private String promptReport = "You are a mental health expert and report writer. Analyze the given question-answer (QA) data collected from a mental health survey. Based on the user's responses, generate a concise and structured report including:\n" +
            "\n" +
            "1. **Depression Severity Score**: Calculate the severity level based on responses. Use these classifications:\n" +
            "   - 0-4: Minimal or no depression\n" +
            "   - 5-9: Mild depression\n" +
            "   - 10-14: Moderate depression\n" +
            "   - 15-19: Moderately severe depression\n" +
            "   - 20-27: Severe depression\n" +
            "\n" +
            "2. **Key Insights**: Identify recurring symptoms or high-severity patterns.\n" +
            "\n" +
            "3. **Category-wise Breakdown**: Provide scores and severity for emotional, physical, and cognitive symptoms.\n" +
            "\n" +
            "4. **Recommendations**: Suggest actionable advice based on responses.\n" +
            "\n" +
            "5. **Urgency Level**: Assign urgency (Green, Yellow, Red) and briefly explain the reasoning.\n" +
            "\n" +
            "---\n" +
            "\n" +
            "### Formatting Instructions\n" +
            "\n" +
            "Generate the report in this structured format:\n" +
            "\n" +
            "\uD83D\uDCCA **Psychological Assessment Report** \uD83D\uDCCA\n" +
            "\n" +
            "**1. User Details**:\n" +
            "- **Age**: [age]\n" +
            "- **Gender**: [gender]\n" +
            "\n" +
            "---\n" +
            "\n" +
            "**2. Depression Severity Score**:\n" +
            "Severity Level: [Minimal/Mild/Moderate/Severe]  \n" +
            "Score: [Calculated Score/Total Possible Score]\n" +
            "\n" +
            "---\n" +
            "\n" +
            "**3. Key Insights**:\n" +
            "- Symptom 1: [Description]\n" +
            "- Symptom 2: [Description]\n" +
            "- Symptom 3: [Description]\n" +
            "\n" +
            "---\n" +
            "\n" +
            "**4. Category-wise Breakdown**:\n" +
            "- **Emotional Symptoms**: [Score/10] - [Severity Level]\n" +
            "- **Physical Symptoms**: [Score/10] - [Severity Level]\n" +
            "- **Cognitive Symptoms**: [Score/10] - [Severity Level]\n" +
            "\n" +
            "---\n" +
            "\n" +
            "**5. Recommendations**:\n" +
            "- [Recommendation 1]\n" +
            "- [Recommendation 2]\n" +
            "- [Recommendation 3]\n" +
            "\n" +
            "---\n" +
            "\n" +
            "**6. Urgency Level**:\n" +
            "[Color: Green/Yellow/Red]  \n" +
            "[Explanation]\n" +
            "\n" +
            "---\n" +
            "\n" +
            "### Input Format\n" +
            "\n" +
            "Provide the input as a JSON object:\n" +
            "{json}" +
            "### Task\n" +
            "\n" +
            "Analyze the input data and generate the report. Ensure the output is:\n" +
            "1. Concise yet informative.\n" +
            "2. Well-formatted and easy to read.\n" +
            "3. Tailored to the user's responses with meaningful recommendations.";



//    private String structuredPromptReport = """
//            You are a mental health expert and report writer. Based on the user's question-answer history which are as follows:
//            {qa}.
//
//            User selected gender : {gender} and age: {age}
//
//            Generate a psychological assessment in the following {format}.
//
//            Do not include explanations, markdown or any other text. Return **only the JSON**.
//
//            """;

    private String structuredPromptReport = """
You are a mental health expert and report writer.

Here is the user's question-answer history:
{qa}

User Details:
- Gender: {gender}
- Age: {age}

Generate a psychological assessment in exactly this JSON structure:
{format}. 

Score Instructions:
- Each symptom category (emotional, physical, cognitive) and DepressionScore should be scored on a scale of **1 to 10**, where:
  - **1** = perfectly fine (no symptom)
  - **10** = severe depression symptoms

Don not include instructions of format in the response. Such as $schema: https://json-schema.org/draft/2020-12/schema,
            type: object, properties:
""";



    @Autowired
    public OpenAIService(OpenAiChatModel chatModel) {
        this.chatModel = chatModel;
    }


    public StructuredReportDTO structuredReport(RequestDTO requestDTO) throws JsonProcessingException {

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(requestDTO);

        BeanOutputConverter<StructuredReportDTO> beanOutputConverter = new BeanOutputConverter<>(StructuredReportDTO.class);
        String format = beanOutputConverter.getFormat();

        System.out.println("Format: " + format);

        PromptTemplate promptTemplate = new PromptTemplate(
                structuredPromptReport,
                Map.of("qa", createQAListNew(requestDTO), "gender", requestDTO.getGender(),
                        "age", requestDTO.getAge(), "format", format)
        );

        Prompt prompt = promptTemplate.create();
        try {
            ChatResponse response = chatModel.call(prompt);
            return beanOutputConverter.convert(response.getResult().getOutput().getContent());
        } catch (Exception e) {
            // log the error or return a default error message
            System.err.println("OpenAI Error: " + e.getMessage());
            throw new RuntimeException("Failed to generate response from AI");
        }

//        //ChatResponse response = chatModel.call(prompt);
//
//        String llmOutput = response.getResult().getOutput().getContent();
//        System.out.println("LLM Output:\n" + llmOutput);

        //return beanOutputConverter.convert(response.getResult().getOutput().getContent());
    }


    private String createQAListNew(RequestDTO requestDTO) {
        if (requestDTO == null || requestDTO.getQaList() == null || requestDTO.getQaList().isEmpty()) {
            return "No previous responses.";
        }

        StringBuilder result = new StringBuilder();
        int count = 1;
        for (RequestDTO.QA qa : requestDTO.getQaList()) {
            result.append(count++)
                    .append(". Q: ").append(qa.getQ() != null ? qa.getQ() : "No question")
                    .append("\n   A: ").append(qa.getA() != null ? qa.getA() : "No answer")
                    .append("\n");
        }
        return result.toString().trim();
    }


    public String report(RequestDTO requestDTO) throws JsonProcessingException {

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(requestDTO);

        PromptTemplate promptTemplate = new PromptTemplate(promptReport, Map.of("json", jsonString));

        Prompt prompt = promptTemplate.create();


        ChatResponse response = chatModel.call(
                prompt);

        return response.getResult().getOutput().getContent();

    }

    public ResponseDTO response(RequestDTO requestDTO) {

        System.out.println("Age: " + requestDTO.getAge());

        BeanOutputConverter<ResponseDTO> beanOutputConverter = new BeanOutputConverter<>(ResponseDTO.class);

        String format = beanOutputConverter.getFormat();

        int size = 0;

// Ensure qaList is not null and get its size
        if (requestDTO.getQaList() != null) {
            size = requestDTO.getQaList().size();
        }

// Use a default value of 0 for totalQuestions if it is null
        int totalQuestions = requestDTO.getTotalQuestions() != null ? requestDTO.getTotalQuestions() : 0;

// Calculate remaining questions
        int remain = totalQuestions - size;

        PromptTemplate promptTemplate = new PromptTemplate(promptQA, Map.of("age", requestDTO.getAge(), "gender", requestDTO.getGender(),
                "user_qa_history",createQAList(requestDTO), "total_questions", requestDTO.getTotalQuestions() ,
                "questions_answered", size, "remaining_questions", remain, "format", format));


        Prompt prompt = promptTemplate.create();

        System.out.println("Prompt: " + prompt);

        ChatResponse response = chatModel.call(
                prompt);

        System.out.println("Response " + response.toString());

        return beanOutputConverter.convert(response.getResult().getOutput().getContent());


        //return response.toString();

    }

    private String createQAList(RequestDTO requestDTO) {
        if (requestDTO == null || requestDTO.getQaList() == null || requestDTO.getQaList().isEmpty()) {
            return ""; // Return empty string if qaList is null or empty
        }

        StringBuilder result = new StringBuilder();
        List<RequestDTO.QA> qaList = requestDTO.getQaList();

        for (int i = 0; i < qaList.size(); i++) {
            RequestDTO.QA qa = qaList.get(i);
            result.append(i + 1) // Add 1 to index for numbering
                    .append(" Q: ")
                    .append(qa.getQ() != null ? qa.getQ() : "No question") // Handle null question
                    .append(", A: ")
                    .append(qa.getA() != null ? qa.getA() : "No answer") // Handle null answer
                    .append("\n"); // Add new line for the next QA pair
        }

        return result.toString().trim(); // Return the concatenated string
    }



}
