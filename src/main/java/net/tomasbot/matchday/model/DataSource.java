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

package net.tomasbot.matchday.model;

import jakarta.persistence.*;
import java.net.URI;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.tomasbot.matchday.db.converter.UriConverter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;
import org.jetbrains.annotations.NotNull;

@Getter
@Setter
@Entity
@ToString
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class DataSource<T> {

  private final Class<T> clazz;

  @Convert(converter = UriConverter.class)
  private final URI baseUri;
  @Id
  @UuidGenerator
  @JdbcTypeCode(SqlTypes.VARCHAR)
  private UUID dataSourceId;
  private final String title;

  @JdbcTypeCode(SqlTypes.VARCHAR)
  private UUID pluginId;

  private boolean enabled = true;
  private boolean isFlared;

  public DataSource() {
    this.title = null;
    this.baseUri = null;
    this.clazz = null;
  }

  public DataSource(@NotNull String title, @NotNull URI baseUri, @NotNull Class<T> clazz) {
    this.title = title;
    this.baseUri = baseUri;
    this.clazz = clazz;
  }

  public DataSource(String title, URI baseUri, Class<T> clazz, UUID pluginId) {
    this.title = title;
    this.baseUri = baseUri;
    this.clazz = clazz;
    this.pluginId = pluginId;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof DataSource<?> that)) return false;
    return isEnabled() == that.isEnabled()
        && Objects.equals(getDataSourceId(), that.getDataSourceId())
        && Objects.equals(getClazz(), that.getClazz())
        && Objects.equals(getTitle(), that.getTitle())
        && Objects.equals(getBaseUri(), that.getBaseUri())
        && Objects.equals(getPluginId(), that.getPluginId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        getDataSourceId(), getClazz(), getTitle(), getBaseUri(), getPluginId(), isEnabled());
  }

  public static class DataSourceImpl<S> extends DataSource<S> {
    public DataSourceImpl(@NotNull String title, @NotNull URI baseUri, @NotNull Class<S> clazz) {
      super(title, baseUri, clazz);
    }
  }
}
