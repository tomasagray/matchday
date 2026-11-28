/*
 * Copyright (c) 2022.
 *
 * This file is part of Matchday.
 *
 * Matchday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Matchday is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Matchday.  If not, see <http://www.gnu.org/licenses/>.
 */

package net.tomasbot.matchday.api.controller.converter;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import net.tomasbot.matchday.model.Country;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.type.TypeFactory;
import tools.jackson.databind.util.Converter;

@Component
public class StringToCountryConverter implements Converter<String, Country> {

  @Value("${artwork.flag-uri-format}")
  private String FLAG_URI_FORMATTER;

  private @NonNull Country doConversion(String name) {
    List<Locale> locales =
        Arrays.stream(Locale.getAvailableLocales())
            .filter(locale -> locale.getDisplayCountry().equals(name))
            .filter(locale -> locale.toString().matches("[a-z]{2}_[A-Z]{2}"))
            .collect(Collectors.toList());

    if (!locales.isEmpty()) {
      Locale primaryLocale = locales.get(0);
      String countryCode = primaryLocale.getCountry();
      String flagPath = String.format(FLAG_URI_FORMATTER, countryCode);

      return new Country(name, locales, flagPath);
    } else {
      throw new IllegalArgumentException("No country matching: " + name);
    }
  }

  @Override
  public Country convert(DeserializationContext ctxt, String value) {
    return doConversion(value);
  }

  @Override
  public Country convert(SerializationContext ctxt, String value) {
    return doConversion(value);
  }

  @Override
  public JavaType getInputType(@NotNull TypeFactory typeFactory) {
    return typeFactory.constructType(String.class);
  }

  @Override
  public JavaType getOutputType(@NotNull TypeFactory typeFactory) {
    return typeFactory.constructType(Country.class);
  }
}
