package net.tomasbot.matchday.api.controller.converter;

import java.lang.reflect.Type;
import net.tomasbot.matchday.common.JsonParser;
import net.tomasbot.matchday.model.ApplicationSettings;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class ApplicationSettingsSerializer extends ValueSerializer<ApplicationSettings> {

  static final Type TYPE = new TypeReference<ApplicationSettings>() {}.getType();

  @Override
  public void serialize(ApplicationSettings settings, JsonGenerator gen, SerializationContext ctxt)
      throws JacksonException {
    if (settings == null) return;

    String json = JsonParser.toJson(settings, TYPE);
    gen.writeRaw(json);
  }
}
