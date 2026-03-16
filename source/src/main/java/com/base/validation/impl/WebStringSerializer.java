package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

public class WebStringSerializer extends JsonSerializer<Object> {
    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider sp) throws IOException {
        ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String type = (attr != null) ? attr.getRequest().getHeader("X-Client-Type") : null;

        if (BaseConstant.X_CLIENT_WEB.equalsIgnoreCase(type) && value != null) {
            gen.writeString(value.toString());
        } else {
            gen.writeObject(value);
        }
    }
}