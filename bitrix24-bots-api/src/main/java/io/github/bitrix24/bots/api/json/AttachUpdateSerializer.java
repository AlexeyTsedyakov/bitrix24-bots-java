package io.github.bitrix24.bots.api.json;

import io.github.bitrix24.bots.api.model.method.message.attach.Attach;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class AttachUpdateSerializer extends ValueSerializer<Attach> {

    private final ValueSerializer<Object> defaultSerializer;

    public AttachUpdateSerializer() {
        this(null);
    }

    public AttachUpdateSerializer(ValueSerializer<Object> defaultSerializer) {
        this.defaultSerializer = defaultSerializer;
    }

    @Override
    public ValueSerializer<?> createContextual(SerializationContext ctxt, BeanProperty property) {
        ValueSerializer<Object> delegate = ctxt.findRootValueSerializer(Attach.class);
        return new AttachUpdateSerializer(delegate);
    }

    @Override
    public void serialize(Attach value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
        if (value == null || value.isEmpty()) {
            gen.writeString("");
        } else if (defaultSerializer != null) {
            defaultSerializer.serialize(value, gen, ctxt);
        } else {
            ctxt.findValueSerializer(Attach.class).serialize(value, gen, ctxt);
        }
    }

    @Override
    public boolean isEmpty(SerializationContext ctxt, Attach value) {
        return false;
    }
}
