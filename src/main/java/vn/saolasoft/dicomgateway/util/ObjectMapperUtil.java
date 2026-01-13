package vn.saolasoft.dicomgateway.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ObjectMapperUtil {

    private static final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .setSerializationInclusion(JsonInclude.Include.NON_NULL);

    private ObjectMapperUtil() {
    }

    public static ObjectMapperUtil getInstance() {
        return Holder.INSTANCE;
    }

    public String toJson(Object object) {
        try {
            if (object == null) {
                return null;
            }
            return mapper.writeValueAsString(object);
        } catch (Exception e) {
            return null;
        }
    }

    public <T> T fromJson(String json, Class<T> clazz) {
        try {
            if (json == null) {
                return null;
            }
            return mapper.readValue(json, clazz);
        } catch (Exception e) {
            return null;
        }
    }

    private static class Holder {
        private static final ObjectMapperUtil INSTANCE = new ObjectMapperUtil();
    }
}
