package ru.mytimecheck.mainService.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JsonConverter {
    private final ObjectMapper objectMapper;

    public String serializeToJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Error during JSON serialization", e);
        }
    }

}
