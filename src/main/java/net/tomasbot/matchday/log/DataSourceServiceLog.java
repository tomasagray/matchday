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

package net.tomasbot.matchday.log;

import java.util.List;
import java.util.stream.StreamSupport;
import net.tomasbot.matchday.api.service.DataSourceService;
import net.tomasbot.matchday.model.DataSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.jetbrains.annotations.NotNull;

@Aspect
public class DataSourceServiceLog {

  private static final Logger logger = LogManager.getLogger(DataSourceService.class);

  @Before(
      "execution(* net.tomasbot.matchday.api.service.DataSourceService.refreshAllDataSources(..))")
  public void logDataSourceRefresh(@NotNull JoinPoint jp) {
    logger.info("Refreshing all DataSources with SnapshotRequest: {}", jp.getArgs()[0]);
  }

  @Before(
      "execution(* net.tomasbot.matchday.api.service.DataSourceService.refreshDataSourcesForPlugin(..))")
  public void logRefreshDataSourceForPlugin(@NotNull JoinPoint jp) {
    final Object[] args = jp.getArgs();
    if (args.length == 2) {
      logger.info("Refreshing DataSources for plugin: {} with request: {}", args[1], args[0]);
    }
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.refreshDataSource(..))")
  public void logRefreshDataSource(@NotNull JoinPoint jp) {
    final Object[] args = jp.getArgs();
    if (args.length == 2 && args[1] instanceof final DataSource<?> dataSource) {
      final Object request = args[0];
      logger.info(
          "Refreshing DataSource: {} with request: {}", dataSource.getDataSourceId(), request);
    }
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.refreshOnUrl(..))")
  public void logRefreshDataSourcesOnUrl(@NotNull JoinPoint jp) {
    logger.info("Refreshing all DataSources using URL: {}", jp.getArgs()[0]);
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.save(..))")
  public void logSaveNewDataSource(@NotNull JoinPoint jp) {
    logger.info("Attempting to save new DataSource: {}", jp.getArgs()[0]);
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.saveAll(..))")
  public void logSaveAllDataSources(@NotNull JoinPoint jp) {
    final Iterable<?> sources = (Iterable<?>) jp.getArgs()[0];
    final List<?> sourceList = StreamSupport.stream(sources.spliterator(), false).toList();
    logger.info("Saving: {} Data Sources...", sourceList.size());
  }

  @Around(
      "execution(* net.tomasbot.matchday.api.service.DataSourceService.getDataSourcesForPlugin(..))")
  public Object logGetDataSourcesForPlugin(@NotNull ProceedingJoinPoint jp) throws Throwable {
    logger.info("Fetching Data Sources for plugin ID: {}", jp.getArgs()[0]);
    Object result = jp.proceed();
    if (result instanceof final List<?> sources) {
      logger.info("Retrieved {} sources from database", sources.size());
    } else {
      logger.error("Database returned invalid data: {}", result);
    }
    return result;
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.fetchById(..))")
  public void logGetDataSourceById(@NotNull JoinPoint jp) {
    logger.info("Getting DataSource with ID: {}", jp.getArgs()[0]);
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.fetchAll())")
  public void logGetAllDataSources() {
    logger.info("Retrieving ALL DataSources from database...");
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.update(..))")
  public void logUpdateDataSource(@NotNull JoinPoint jp) {
    final DataSource<?> dataSource = (DataSource<?>) jp.getArgs()[0];
    logger.info("Updating DataSource with ID: {}...", dataSource.getDataSourceId());
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.updateAll(..))")
  public void logUpdateManyDataSources(@NotNull JoinPoint jp) {
    final Iterable<?> sources = (Iterable<?>) jp.getArgs()[0];
    final List<?> sourceList = StreamSupport.stream(sources.spliterator(), false).toList();
    logger.info("Updating: {} DataSources...", sourceList.size());
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.delete(..))")
  public void logDeleteDataSource(@NotNull JoinPoint jp) {
    logger.info("Deleting Data Source: {}", jp.getArgs()[0]);
  }

  @Before("execution(* net.tomasbot.matchday.api.service.DataSourceService.deleteAll(..))")
  public void logDeleteManyDataSources(@NotNull JoinPoint jp) {
    final Iterable<?> sources = (Iterable<?>) jp.getArgs()[0];
    final List<?> sourceList = StreamSupport.stream(sources.spliterator(), false).toList();
    logger.info("Deleting: {} DataSources...", sourceList.size());
  }

  @Before(
      "execution(* net.tomasbot.matchday.api.service.DataSourceService.toggleDataSourceEnabled(..))")
  public void logToggleDataSource(@NotNull JoinPoint joinPoint) {
    Object[] args = joinPoint.getArgs();
    if (args.length == 0) return;

    if (args.length == 2) {
      if (args[1] instanceof Boolean isEnabled) {
        Object id = args[0];
        if (isEnabled) logger.info("Enabling DataSource: {}", id);
        else logger.info("Disabling DataSource: {}", id);
      }
    }
  }

  @Before(
      "execution(* net.tomasbot.matchday.api.service.DataSourceService.toggleIsDataSourceFlared(..))")
  public void logToggleIsDataSourceFlared(@NotNull JoinPoint jp) {
    Object[] args = jp.getArgs();

    if (args.length == 2) {
      if (args[1] instanceof Boolean isFlared) {
        Object id = args[0];
        if (isFlared) logger.info("Configuring DataSource {} to use Flaresolverr proxy...", id);
        else logger.info("Disabling Flaresolverr proxy for DataSource: {}", id);
      }
    }
  }
}
