package com.learning.order_service.controllers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdScalarSerializer;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;

import java.io.IOException;

public class SqlLiteralSerializer extends StdScalarSerializer<String> {

    public SqlLiteralSerializer() {
        super(String.class);
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (gen instanceof YAMLGenerator) {
            YAMLGenerator yamlGen = (YAMLGenerator) gen;
            yamlGen.writeString(value); // forces |
        } else {
            gen.writeString(value);
        }
    }
}
