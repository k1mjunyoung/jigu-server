package server.launch;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.databind.json.JsonMapper;

@Converter
class LaunchDetailsConverter implements AttributeConverter<LaunchDetails, String> {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    @Override
    public String convertToDatabaseColumn(LaunchDetails details) {
        return details == null ? null : MAPPER.writeValueAsString(details);
    }

    @Override
    public LaunchDetails convertToEntityAttribute(String json) {
        return json == null ? LaunchDetails.empty() : MAPPER.readValue(json, LaunchDetails.class);
    }
}
