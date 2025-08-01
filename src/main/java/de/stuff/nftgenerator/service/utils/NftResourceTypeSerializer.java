package de.stuff.nftgenerator.service.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import de.stuff.nftgenerator.domain.enums.NftResourceType;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class NftResourceTypeSerializer extends JsonSerializer<NftResourceType> {

    @Override
    public void serialize(NftResourceType value, JsonGenerator gen, SerializerProvider arg2) throws IOException {
        gen.writeString(value.getDisplayName());
    }
}
