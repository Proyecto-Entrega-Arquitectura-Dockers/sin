package edu.javeriana.sso.sin.messaging;

import tools.jackson.databind.json.JsonMapper;

/** Serialización JSON manual: los mensajes viajan como texto, independientes de la clase Java. (Jackson 3 en Boot 4) */
public final class Json {
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private Json() {}

    public static String aTexto(Object o) {
        return MAPPER.writeValueAsString(o);
    }

    public static <T> T deTexto(String json, Class<T> tipo) {
        return MAPPER.readValue(json, tipo);
    }
}
