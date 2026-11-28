package net.tomasbot.matchday.api.controller.converter;

import static net.tomasbot.matchday.api.controller.converter.ApplicationSettingsSerializer.TYPE;

import net.tomasbot.matchday.model.ApplicationSettings;
import org.jspecify.annotations.NonNull;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class ApplicationSettingsDeserializer extends ValueDeserializer<ApplicationSettings> {

  @Override
  public ApplicationSettings deserialize(@NonNull JsonParser parser, DeserializationContext ctxt)
      throws JacksonException {
    String data = parser.readValueAsTree().toString();
    return net.tomasbot.matchday.common.JsonParser.fromJson(data, TYPE);
  }
}
