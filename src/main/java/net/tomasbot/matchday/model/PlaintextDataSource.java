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

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

@Getter
@ToString(callSuper = true)
@Entity
public class PlaintextDataSource<T> extends DataSource<T> {

  @ToString.Exclude
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
  private final List<PatternKit<?>> patternKits = new ArrayList<>();
  @Setter private String linkSelector;

  public PlaintextDataSource(@NotNull String title, @NotNull URI baseUri, @NotNull Class<T> clazz) {
    super(title, baseUri, clazz);
  }

  @Contract("_ -> new")
  public static <T> @NonNull PlaintextDataSource<T> from(@NonNull DataSource<T> dataSource) {
    PlaintextDataSource<T> plainSource =
        new PlaintextDataSource<>(
            dataSource.getTitle(), dataSource.getBaseUri(), dataSource.getClazz());

    plainSource.setPluginId(dataSource.getPluginId());
    plainSource.setDataSourceId(dataSource.getDataSourceId());
    plainSource.setEnabled(dataSource.isEnabled());
    plainSource.setFlared(dataSource.isFlared());

    return plainSource;
  }

  public PlaintextDataSource() {
    super();
  }

  public PlaintextDataSource(
      @NotNull String title,
      @NotNull URI baseUri,
      @NotNull Class<T> clazz,
      @NotNull List<PatternKit<?>> patternKits) {
    super(title, baseUri, clazz);
    this.patternKits.addAll(patternKits);
  }

  public PlaintextDataSource(
      @NotNull String title,
      @NotNull URI baseUri,
      @NotNull Class<T> clazz,
      @NotNull String linkSelector,
      @NotNull List<PatternKit<?>> patternKits) {
    super(title, baseUri, clazz);
    this.linkSelector = linkSelector;
    this.patternKits.addAll(patternKits);
  }

  @SuppressWarnings("unchecked cast")
  public <S> List<PatternKit<? extends S>> getPatternKitsFor(@NotNull Class<S> clazz) {
    return patternKits.stream()
        .filter(patternKit -> patternKit.getClazz().equals(clazz))
        .map(patternKit -> (PatternKit<? extends S>) patternKit)
        .collect(Collectors.toList());
  }

  public boolean addPatternKit(@NotNull PatternKit<?> patternKit) {
    return this.patternKits.add(patternKit);
  }

  public void addAllPatternKits(@NotNull Collection<? extends PatternKit<?>> kits) {
    this.patternKits.addAll(kits);
  }
}
