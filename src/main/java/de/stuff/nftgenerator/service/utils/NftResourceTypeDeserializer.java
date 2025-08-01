package de.stuff.nftgenerator.service.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import de.stuff.nftgenerator.domain.enums.NftResourceType;

import java.io.IOException;

public class NftResourceTypeDeserializer extends StdDeserializer<NftResourceType> {

    public NftResourceTypeDeserializer() {
        this(null);
    }

    public NftResourceTypeDeserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public NftResourceType deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
        JsonNode node = jp.getCodec().readTree(jp);
        return NftResourceType.getByDisplayName(node.asText());
    }
}
