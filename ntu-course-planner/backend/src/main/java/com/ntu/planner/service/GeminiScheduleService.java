package com.ntu.planner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ntu.planner.dto.CourseDto;
import com.ntu.planner.dto.PreferenceDto;
import com.ntu.planner.dto.ScheduleDto;
import com.ntu.planner.dto.SemesterPlanDto;
import com.ntu.planner.enums.Term;
import com.ntu.planner.exception.ApiException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class GeminiScheduleService implements AiScheduleService {
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;

    public GeminiScheduleService(
            ObjectMapper objectMapper,
            @Value("${gemini.api-key:}") String apiKey,
            @Value("${gemini.model:gemini-3.5-flash}") String model) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public ScheduleDto generateSchedule(
            Long studentId,
            List<CourseDto> courses,
            PreferenceDto preference,
            String note) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "GEMINI_API_KEY is not configured.");
        }

        try {
            String requestBody = objectMapper.writeValueAsString(buildRequest(studentId, courses, preference, note));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/" + model
                            + ":generateContent"))
                    .timeout(Duration.ofSeconds(40))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpClient httpClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ApiException(
                        HttpStatus.BAD_GATEWAY,
                        "Gemini request failed with HTTP " + response.statusCode() + ".");
            }
            return parseGeminiResponse(studentId, response.body());
        } catch (ApiException exception) {
            throw exception;
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Gemini returned invalid JSON.");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Gemini request was interrupted.");
        }
    }

    private ObjectNode buildRequest(
            Long studentId,
            List<CourseDto> courses,
            PreferenceDto preference,
            String note) {
        ObjectNode root = objectMapper.createObjectNode();
        ArrayNode contents = root.putArray("contents");
        ObjectNode content = contents.addObject();
        content.put("role", "user");
        ArrayNode parts = content.putArray("parts");
        parts.addObject().put("text", buildPrompt(studentId, courses, preference, note));

        ObjectNode generationConfig = root.putObject("generationConfig");
        generationConfig.put("responseMimeType", "application/json");
        generationConfig.set("responseSchema", buildResponseSchema());
        return root;
    }

    private String buildPrompt(Long studentId, List<CourseDto> courses, PreferenceDto preference, String note) {
        StringBuilder builder = new StringBuilder();
        builder.append("Create an 8-semester NTU course plan as JSON only. ")
                .append("Use year values 1 through 4 and term values FALL or SPRING. ")
                .append("The student's exchange semester should be left empty if applicable. ")
                .append("Return only course codes from the catalog. Student id: ").append(studentId).append(". ");
        if (preference != null) {
            builder.append("Preferences: start after ").append(preference.preferredStartTime())
                    .append(", end before ").append(preference.preferredEndTime())
                    .append(", avoid Friday: ").append(preference.avoidFriday())
                    .append(", max credits: ").append(preference.maxCreditsPerSemester()).append(". ");
        }
        if (note != null && !note.isBlank()) {
            builder.append("Student note: ").append(note).append(". ");
        }
        builder.append("Catalog: ");
        for (CourseDto course : courses) {
            builder.append(course.code())
                    .append(" | ").append(course.title())
                    .append(" | credits ").append(course.credits())
                    .append(" | ").append(course.category())
                    .append(" | offered ").append(course.semesterOffered())
                    .append(" | prerequisites ").append(course.prerequisiteCodes())
                    .append("; ");
        }
        return builder.toString();
    }

    private ObjectNode buildResponseSchema() {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("type", "OBJECT");
        ObjectNode properties = root.putObject("properties");
        ObjectNode semesters = properties.putObject("semesters");
        semesters.put("type", "ARRAY");
        ObjectNode item = semesters.putObject("items");
        item.put("type", "OBJECT");
        ObjectNode semesterProperties = item.putObject("properties");
        semesterProperties.putObject("year").put("type", "INTEGER");
        ObjectNode term = semesterProperties.putObject("term");
        term.put("type", "STRING");
        ArrayNode termEnum = term.putArray("enum");
        termEnum.add("FALL");
        termEnum.add("SPRING");
        ObjectNode courseCodes = semesterProperties.putObject("courseCodes");
        courseCodes.put("type", "ARRAY");
        courseCodes.putObject("items").put("type", "STRING");
        ArrayNode requiredSemester = item.putArray("required");
        requiredSemester.add("year");
        requiredSemester.add("term");
        requiredSemester.add("courseCodes");
        root.putArray("required").add("semesters");
        return root;
    }

    private ScheduleDto parseGeminiResponse(Long studentId, String responseBody) throws IOException {
        JsonNode response = objectMapper.readTree(responseBody);
        JsonNode textNode = response.at("/candidates/0/content/parts/0/text");
        if (textNode.isMissingNode() || textNode.asText().isBlank()) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Gemini response did not include a JSON schedule.");
        }
        String json = stripCodeFence(textNode.asText());
        GeminiPlan geminiPlan = objectMapper.readValue(json, GeminiPlan.class);
        List<SemesterPlanDto> semesters = geminiPlan.semesters().stream()
                .map(semester -> new SemesterPlanDto(
                        semester.year(),
                        Term.valueOf(semester.term().toUpperCase()),
                        semester.courseCodes() == null ? List.of() : semester.courseCodes(),
                        List.of(),
                        null))
                .toList();
        return new ScheduleDto(studentId, semesters);
    }

    private String stripCodeFence(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```(?:json)?\\s*", "");
            trimmed = trimmed.replaceFirst("\\s*```$", "");
        }
        return trimmed;
    }

    private record GeminiPlan(List<GeminiSemester> semesters) {
    }

    private record GeminiSemester(Integer year, String term, List<String> courseCodes) {
    }
}
