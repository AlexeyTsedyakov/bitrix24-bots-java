package io.github.bitrix24.bots.api.json;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;

/**
 * Custom Jackson deserializer for Bitrix24 object fields that may arrive as {@code false},
 * {@code "0"}, {@code "false"}, empty string {@code ""}, empty array {@code []}, or {@code null}
 * instead of a JSON object.
 */
public class BitrixObjectOrFalseDeserializer extends ValueDeserializer<Object> {

    private final JavaType targetType;
    private final ValueDeserializer<Object> delegate;

    public BitrixObjectOrFalseDeserializer() {
        this(null, null);
    }

    public BitrixObjectOrFalseDeserializer(JavaType targetType, ValueDeserializer<Object> delegate) {
        this.targetType = targetType;
        this.delegate = delegate;
    }

    @Override
    public ValueDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) {
        JavaType resolvedType = property != null ? property.getType() : null;
        ValueDeserializer<Object> resolvedDelegate = resolvedType != null
                ? ctxt.findRootValueDeserializer(resolvedType)
                : null;
        return new BitrixObjectOrFalseDeserializer(resolvedType, resolvedDelegate);
    }

    @Override
    public Object deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
        JsonToken token = p.currentToken();
        if (token == JsonToken.VALUE_NULL || token == JsonToken.VALUE_FALSE) {
            return null;
        }
        if (token == JsonToken.VALUE_STRING) {
            String text = p.getString().trim();
            if (text.isEmpty() || "0".equals(text) || "false".equalsIgnoreCase(text)) {
                return null;
            }
            return ctxt.handleUnexpectedToken(targetClass(), p);
        }
        if (token == JsonToken.START_ARRAY) {
            if (p.nextToken() == JsonToken.END_ARRAY) {
                return null;
            }
            return ctxt.handleUnexpectedToken(targetType != null ? targetType : ctxt.constructType(Object.class), p);
        }
        if (token == JsonToken.START_OBJECT) {
            ValueDeserializer<Object> deserializer = delegate != null
                    ? delegate
                    : ctxt.findRootValueDeserializer(targetType);
            return deserializer.deserialize(p, ctxt);
        }
        return ctxt.handleUnexpectedToken(targetClass(), p);
    }

    private Class<?> targetClass() {
        return targetType != null ? targetType.getRawClass() : Object.class;
    }
}
