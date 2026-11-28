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

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import jakarta.persistence.*;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import net.tomasbot.matchday.db.SynonymIdGenerator;
import org.hibernate.annotations.IdGeneratorType;
import org.jetbrains.annotations.NotNull;

@Getter
@Setter
@Entity
public class Synonym {

  private final String name;
  @EmbeddedId @SynonymId private Md5Id id;

  public Synonym() {
    this.id = null;
    this.name = null;
  }

  public Synonym(@NotNull String name) {
    this.name = name.trim();
    this.id = new Md5Id(this.name);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Synonym synonym)) return false;
    return Objects.equals(getId(), synonym.getId()) && Objects.equals(getName(), synonym.getName());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId(), getName());
  }

  @Override
  public String toString() {
    return String.format("Synonym{id=%s, name='%s'}", id, name);
  }

  @IdGeneratorType(SynonymIdGenerator.class)
  @Retention(RUNTIME)
  @Target({FIELD, METHOD})
  public @interface SynonymId {}
}
