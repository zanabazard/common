package nm.common.utils;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Json {
	public static String toJson(Object data) {
		String rawData = "";
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
			objectMapper.enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
			rawData = objectMapper.writeValueAsString(data);
		} catch (JsonProcessingException ex) {
			System.err.println("***Exception: nomin.core.utils.Json.toJson: " + ex.getMessage());
			rawData = null;
		}
		return rawData;
	}

	public static <T> T toJsonObject(String rawData, Class<T> type) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
			objectMapper.enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
			T result = objectMapper.readValue(rawData, type);
			return result;
		} catch (Exception ex) {
			System.err.println("***Exception: nomin.core.utils.Json.toJsonObject: " + ex.getMessage());
		}
		return null;
	}
	
	public static <T> List<T> toJsonList(String rawData, Class<T> type) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
            objectMapper.enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
            return objectMapper.readValue(rawData, new TypeReference<List<T>>() {});
        } catch (Exception ex) {
            System.err.println("***Exception: nomin.core.utils.Json.toJsonList: " + ex.getMessage());
        }
        return null;
    }
}
