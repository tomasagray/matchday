CREATE TABLE `proper_name`
(
    `id`   bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `secure_cookie`
(
    `id`           bigint NOT NULL AUTO_INCREMENT,
    `cookie_value` longtext,
    `domain`       varchar(255) DEFAULT NULL,
    `http_only`    bit(1) NOT NULL,
    `max_age`      decimal      DEFAULT NULL,
    `name`         varchar(255) DEFAULT NULL,
    `path`         varchar(255) DEFAULT NULL,
    `same_site`    varchar(255) DEFAULT NULL,
    `secure`       bit(1) NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `artwork`
(
    `id`         bigint NOT NULL AUTO_INCREMENT,
    `created`    datetime     DEFAULT NULL,
    `file`       varchar(255) DEFAULT NULL,
    `file_size`  bigint       DEFAULT NULL,
    `height`     int    NOT NULL,
    `media_type` varchar(255) DEFAULT NULL,
    `modified`   datetime     DEFAULT NULL,
    `width`      int    NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `artwork_sanity_report`
(
    `id`               varchar(255) NOT NULL,
    `total_db_entries` bigint       NOT NULL,
    `total_files`      bigint       NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `artwork_sanity_report$dangling_artwork`
(
    `id`          varchar(255) NOT NULL,
    `artwork_id`  bigint       DEFAULT NULL,
    `create_date` varchar(255) DEFAULT NULL,
    `file_path`   varchar(255) DEFAULT NULL,
    `filesize`    bigint       DEFAULT NULL,
    `height`      int          NOT NULL,
    `width`       int          NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `artwork_sanity_report_dangling_db_entries`
(
    `artwork_sanity_report_id` varchar(255) NOT NULL,
    `dangling_db_entries_id`   varchar(255) NOT NULL,
    UNIQUE KEY `UK_43ex9hgoq8t94noexy5jvbsy5` (`dangling_db_entries_id`),
    KEY `FKsdbwmfrcx270virotm5c2ie6f` (`artwork_sanity_report_id`),
    CONSTRAINT `FK7nbonif6qvjnp0dmska9kfhlj` FOREIGN KEY (`dangling_db_entries_id`) REFERENCES `artwork_sanity_report$dangling_artwork` (`id`),
    CONSTRAINT `FKsdbwmfrcx270virotm5c2ie6f` FOREIGN KEY (`artwork_sanity_report_id`) REFERENCES `artwork_sanity_report` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `artwork_collection`
(
    `id`             bigint NOT NULL AUTO_INCREMENT,
    `role`           int DEFAULT NULL,
    `selected_index` int    NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `artwork_collection_collection`
(
    `artwork_collection_id` bigint NOT NULL,
    `collection_id`         bigint NOT NULL,
    PRIMARY KEY (`artwork_collection_id`, `collection_id`),
    UNIQUE KEY `collection_id` (`collection_id`),
    CONSTRAINT `fk_artcolcol_on_artwork` FOREIGN KEY (`collection_id`) REFERENCES `artwork` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `fk_artcolcol_on_artwork_collection` FOREIGN KEY (`artwork_collection_id`) REFERENCES `artwork_collection` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `artwork_sanity_report_dangling_files`
(
    `artwork_sanity_report_id` varchar(255) NOT NULL,
    `dangling_files`           varchar(255) DEFAULT NULL,
    KEY `FKjmelvanr64ouk2rvhr4qjx2s4` (`artwork_sanity_report_id`),
    CONSTRAINT `FKjmelvanr64ouk2rvhr4qjx2s4` FOREIGN KEY (`artwork_sanity_report_id`) REFERENCES `artwork_sanity_report` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `country`
(
    `name`           varchar(255) NOT NULL,
    `flag_file_name` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `competition`
(
    `id`           varchar(255) NOT NULL,
    `country_name` varchar(255) DEFAULT NULL,
    `emblem_id`    bigint       DEFAULT NULL,
    `fanart_id`    bigint       DEFAULT NULL,
    `name_id`      bigint       DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `FK_COMPETITION_ON_COUNTRY_NAME` (`country_name`),
    KEY `FK_COMPETITION_ON_EMBLEM` (`emblem_id`),
    KEY `FK_COMPETITION_ON_FANART` (`fanart_id`),
    KEY `FKsm71y25lvi9xjp3gnqbdqxalm` (`name_id`),
    CONSTRAINT `FK30vs730j9vnx89th8tlv94b7w` FOREIGN KEY (`country_name`) REFERENCES `country` (`name`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FK6rf31h39fut85b1ip4s7qblf1` FOREIGN KEY (`emblem_id`) REFERENCES `artwork_collection` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FKb9lw9c3l3nv89n2tfwoouvom7` FOREIGN KEY (`fanart_id`) REFERENCES `artwork_collection` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FKsm71y25lvi9xjp3gnqbdqxalm` FOREIGN KEY (`name_id`) REFERENCES `proper_name` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `country_locales`
(
    `country_name` varchar(255) NOT NULL,
    `locales`      varchar(255) DEFAULT NULL,
    KEY `fk_country_locales_on_country` (`country_name`),
    CONSTRAINT `FKmhm2g8ao82m5x2vs1gc8h0kes` FOREIGN KEY (`country_name`) REFERENCES `country` (`name`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `data_source`
(
    `data_source_id` varchar(255) NOT NULL,
    `base_uri`       varchar(255) DEFAULT NULL,
    `clazz`          varchar(255) DEFAULT NULL,
    `enabled`        bit(1)       NOT NULL,
    `plugin_id`      varchar(255) DEFAULT NULL,
    `title`          varchar(255) DEFAULT NULL,
    `is_flared`      bit(1)       NOT NULL,
    PRIMARY KEY (`data_source_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `event`
(
    `event_id`       varchar(255) NOT NULL,
    `date`           datetime     DEFAULT NULL,
    `fixture_number` int          DEFAULT NULL,
    `title`          varchar(255) DEFAULT NULL,
    `end_date`       date         DEFAULT NULL,
    `start_date`     date         DEFAULT NULL,
    `artwork_id`     bigint       DEFAULT NULL,
    `competition_id` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`event_id`),
    KEY `FK_EVENT_ON_ARTWORK` (`artwork_id`),
    KEY `FK_EVENT_ON_COMPETITION` (`competition_id`),
    CONSTRAINT `FK85f41n4jedyyklje848aiaet3` FOREIGN KEY (`artwork_id`) REFERENCES `artwork` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FK_EVENT_ON_COMPETITION` FOREIGN KEY (`competition_id`) REFERENCES `competition` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_file_source`
(
    `file_src_id`          varchar(255) NOT NULL,
    `approximate_duration` varchar(255) DEFAULT NULL,
    `audio_bitrate`        bigint       DEFAULT NULL,
    `audio_channels`       varchar(255) DEFAULT NULL,
    `audio_codec`          varchar(255) DEFAULT NULL,
    `channel`              varchar(255) DEFAULT NULL,
    `filesize`             bigint       DEFAULT NULL,
    `framerate`            int          NOT NULL,
    `languages`            varchar(255) DEFAULT NULL,
    `media_container`      varchar(255) DEFAULT NULL,
    `resolution`           int          DEFAULT NULL,
    `source`               varchar(255) DEFAULT NULL,
    `video_bitrate`        bigint       DEFAULT NULL,
    `video_codec`          varchar(255) DEFAULT NULL,
    PRIMARY KEY (`file_src_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `event_file_sources`
(
    `event_event_id`           varchar(255) NOT NULL,
    `file_sources_file_src_id` varchar(255) NOT NULL,
    PRIMARY KEY (`event_event_id`, `file_sources_file_src_id`),
    UNIQUE KEY `file_sources_file_src_id` (`file_sources_file_src_id`),
    CONSTRAINT `FK32qvdypbk57j8h2syo7flmh4q` FOREIGN KEY (`event_event_id`) REFERENCES `event` (`event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FK6r97wciosdj9xv6gbesqr0d7b` FOREIGN KEY (`file_sources_file_src_id`) REFERENCES `video_file_source` (`file_src_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `file_server_user`
(
    `user_id`   varchar(255) NOT NULL,
    `email`     text,
    `logged_in` bit(1)       NOT NULL,
    `password`  text,
    `server_id` varchar(255) DEFAULT NULL,
    `username`  text,
    PRIMARY KEY (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `file_server_user_cookies`
(
    `file_server_user_user_id` varchar(255) NOT NULL,
    `cookies_id`               bigint       NOT NULL,
    UNIQUE KEY `cookies_id` (`cookies_id`),
    KEY `fk_filserusecoo_on_file_server_user` (`file_server_user_user_id`),
    CONSTRAINT `fk_filserusecoo_on_file_server_user` FOREIGN KEY (`file_server_user_user_id`) REFERENCES `file_server_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `fk_filserusecoo_on_secure_cookie` FOREIGN KEY (`cookies_id`) REFERENCES `secure_cookie` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `hibernate_sequence`
(
    `next_val` bigint NOT NULL AUTO_INCREMENT,
    PRIMARY KEY (`next_val`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `highlight`
(
    `event_id` varchar(255) NOT NULL,
    PRIMARY KEY (`event_id`),
    CONSTRAINT `FK5j6u1t55mjfa3yqwbivjonw2g` FOREIGN KEY (`event_id`) REFERENCES `event` (`event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `highlight_file_sources`
(
    `highlight_event_id`       char(36) NOT NULL,
    `file_sources_file_src_id` char(36) NOT NULL,
    PRIMARY KEY (`highlight_event_id`, `file_sources_file_src_id`),
    UNIQUE KEY `file_sources_file_src_id` (`file_sources_file_src_id`),
    CONSTRAINT `fk_higfilsou_on_highlight` FOREIGN KEY (`highlight_event_id`) REFERENCES `highlight` (`event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `fk_higfilsou_on_video_file_source` FOREIGN KEY (`file_sources_file_src_id`) REFERENCES `video_file_source` (`file_src_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `team`
(
    `id`           varchar(255) NOT NULL,
    `country_name` varchar(255) DEFAULT NULL,
    `emblem_id`    bigint       DEFAULT NULL,
    `fanart_id`    bigint       DEFAULT NULL,
    `name_id`      bigint       DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `FK3rgkgnn6l57r7uu86s1yxxoqq` (`name_id`),
    KEY `FK_TEAM_ON_COUNTRY_NAME` (`country_name`),
    KEY `FK_TEAM_ON_EMBLEM` (`emblem_id`),
    KEY `FK_TEAM_ON_FANART` (`fanart_id`),
    CONSTRAINT `FK3rgkgnn6l57r7uu86s1yxxoqq` FOREIGN KEY (`name_id`) REFERENCES `proper_name` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FK_TEAM_ON_COUNTRY_NAME` FOREIGN KEY (`country_name`) REFERENCES `country` (`name`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FK_TEAM_ON_EMBLEM` FOREIGN KEY (`emblem_id`) REFERENCES `artwork_collection` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FKcp07ddjgud2g0sm7exgjt0b5q` FOREIGN KEY (`fanart_id`) REFERENCES `artwork_collection` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `match_game`
(
    `event_id`     varchar(255) NOT NULL,
    `away_team_id` varchar(255) NOT NULL,
    `home_team_id` varchar(255) NOT NULL,
    PRIMARY KEY (`event_id`),
    KEY `FK_MATCH_GAME_ON_AWAY_TEAM` (`away_team_id`),
    KEY `FK_MATCH_GAME_ON_HOME_TEAM` (`home_team_id`),
    CONSTRAINT `FK45wbruxytdwgevr6j7uiygni6` FOREIGN KEY (`away_team_id`) REFERENCES `team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FK6snshxj2fp0u6m8w0wh28q4hc` FOREIGN KEY (`event_id`) REFERENCES `event` (`event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FK_MATCH_GAME_ON_HOME_TEAM` FOREIGN KEY (`home_team_id`) REFERENCES `team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `match_game_file_sources`
(
    `match_game_event_id`      char(36) NOT NULL,
    `file_sources_file_src_id` char(36) NOT NULL,
    PRIMARY KEY (`match_game_event_id`, `file_sources_file_src_id`),
    UNIQUE KEY `file_sources_file_src_id` (`file_sources_file_src_id`),
    CONSTRAINT `fk_matgamfilsou_on_match` FOREIGN KEY (`match_game_event_id`) REFERENCES `match_game` (`event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `fk_matgamfilsou_on_video_file_source` FOREIGN KEY (`file_sources_file_src_id`) REFERENCES `video_file_source` (`file_src_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `pattern_kit`
(
    `id`      bigint NOT NULL AUTO_INCREMENT,
    `clazz`   varchar(255) DEFAULT NULL,
    `pattern` longtext,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `pattern_kit_fields`
(
    `pattern_kit_id` bigint NOT NULL,
    `fields`         varchar(255) DEFAULT NULL,
    `fields_key`     int    NOT NULL,
    PRIMARY KEY (`pattern_kit_id`, `fields_key`),
    CONSTRAINT `fk_patternkit_fields_on_pattern_kit` FOREIGN KEY (`pattern_kit_id`) REFERENCES `pattern_kit` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `pattern_kit_template`
(
    `id`   bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(255) DEFAULT NULL,
    `type` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `pattern_kit_template_fields`
(
    `pattern_kit_template_id` bigint NOT NULL,
    `field_name`              varchar(255) DEFAULT NULL,
    `required`                bit(1)       DEFAULT NULL,
    KEY `fk_patternkittemplate_fields_on_pattern_kit_template` (`pattern_kit_template_id`),
    CONSTRAINT `FKlrf4gep4xfkrhnwm6j4dka2uu` FOREIGN KEY (`pattern_kit_template_id`) REFERENCES `pattern_kit_template` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `pattern_kit_template_related_templates`
(
    `pattern_kit_template_id` bigint NOT NULL,
    `related_templates_id`    bigint NOT NULL,
    UNIQUE KEY `related_templates_id` (`related_templates_id`),
    KEY `fk_patkittemreltem_on_patternkittemplate` (`pattern_kit_template_id`),
    CONSTRAINT `fk_patkittemreltem_on_relatedtemplates` FOREIGN KEY (`related_templates_id`) REFERENCES `pattern_kit_template` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FKg61g3brg68shwxdd9hccy29e8` FOREIGN KEY (`pattern_kit_template_id`) REFERENCES `pattern_kit_template` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `plaintext_data_source`
(
    `data_source_id` varchar(255) NOT NULL,
    `link_selector`  varchar(255) DEFAULT NULL,
    PRIMARY KEY (`data_source_id`),
    CONSTRAINT `FK_PLAIN_TEXT_DATA_SOURCE_ON_DATA_SOURCE_ID` FOREIGN KEY (`data_source_id`) REFERENCES `data_source` (`data_source_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `plaintext_data_source_pattern_kits`
(
    `plaintext_data_source_data_source_id` varchar(255) NOT NULL,
    `pattern_kits_id`                      bigint       NOT NULL,
    UNIQUE KEY `pattern_kits_id` (`pattern_kits_id`),
    KEY `fk_pladatsoupatkit_on_plaintext_data_source` (`plaintext_data_source_data_source_id`),
    CONSTRAINT `FKe6ps13c9hodidxa0fg3ccomg8` FOREIGN KEY (`pattern_kits_id`) REFERENCES `pattern_kit` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FKtdk2i8onxouj5p6o4jipm0yr5` FOREIGN KEY (`plaintext_data_source_data_source_id`) REFERENCES `plaintext_data_source` (`data_source_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `synonym`
(
    `id`   varchar(32) NOT NULL,
    `name` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `proper_name_synonyms`
(
    `proper_name_id` bigint NOT NULL,
    `synonyms_id`    varchar(32) DEFAULT NULL,
    UNIQUE KEY `synonyms_id` (`synonyms_id`),
    KEY `fk_pronamsyn_on_proper_name` (`proper_name_id`),
    CONSTRAINT `fk_pronamsyn_on_proper_name` FOREIGN KEY (`proper_name_id`) REFERENCES `proper_name` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `proper_name_synonyms_ibfk_1` FOREIGN KEY (`synonyms_id`) REFERENCES `synonym` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `restore_point`
(
    `id`                     varchar(255) NOT NULL,
    `backup_archive`         varchar(255) DEFAULT NULL,
    `competition_count`      int          DEFAULT NULL,
    `data_source_count`      int          DEFAULT NULL,
    `event_count`            int          DEFAULT NULL,
    `file_server_user_count` int          DEFAULT NULL,
    `filesize`               bigint       DEFAULT NULL,
    `team_count`             int          DEFAULT NULL,
    `timestamp`              bigint       DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `stream_job_state`
(
    `id`               bigint NOT NULL AUTO_INCREMENT,
    `completion_ratio` double DEFAULT NULL,
    `error`            longtext,
    `status`           int    DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `task_state`
(
    `id` bigint NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `FK_TASK_STATE_ON_ID` FOREIGN KEY (`id`) REFERENCES `stream_job_state` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `task_list_state`
(
    `id` bigint NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `FK9m9bvje33opw6cgjcxjflj3rf` FOREIGN KEY (`id`) REFERENCES `stream_job_state` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `task_list_state_task_states`
(
    `task_list_state_id` bigint NOT NULL,
    `task_states_id`     bigint NOT NULL,
    UNIQUE KEY `task_states_id` (`task_states_id`),
    KEY `fk_taslisstatassta_on_task_list_state` (`task_list_state_id`),
    CONSTRAINT `fk_taslisstatassta_on_task_state` FOREIGN KEY (`task_states_id`) REFERENCES `task_state` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FKno6l627k9ab0im6fypkpmbml1` FOREIGN KEY (`task_list_state_id`) REFERENCES `task_list_state` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_file`
(
    `file_id`        varchar(255) NOT NULL,
    `external_url`   varchar(255) DEFAULT NULL,
    `internal_url`   longtext,
    `last_refreshed` bigint       DEFAULT NULL,
    `metadata`       longtext,
    `title`          int          DEFAULT NULL,
    PRIMARY KEY (`file_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_stream_locator`
(
    `stream_locator_id`  bigint NOT NULL,
    `playlist_path`      varchar(255) DEFAULT NULL,
    `timestamp`          datetime     DEFAULT NULL,
    `state_id`           bigint       DEFAULT NULL,
    `video_file_file_id` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`stream_locator_id`),
    KEY `FK_VIDEO_STREAM_LOCATOR_ON_STATE` (`state_id`),
    KEY `FK_VIDEO_STREAM_LOCATOR_ON_VIDEO_FILE_FILE_ID` (`video_file_file_id`),
    CONSTRAINT `FK41kj2to96u3estg7wuym1t7x2` FOREIGN KEY (`state_id`) REFERENCES `task_state` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FK7jfepb9e9tqug0ir6t9xbggod` FOREIGN KEY (`video_file_file_id`) REFERENCES `video_file` (`file_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_sanity_report`
(
    `id`                      varchar(255) NOT NULL,
    `total_locator_playlists` bigint       NOT NULL,
    `total_stream_locators`   bigint       NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_sanity_report$dangling_locator_playlist`
(
    `id`               varchar(255) NOT NULL,
    `completion_ratio` double       NOT NULL,
    `file_src_id`      binary(255)  DEFAULT NULL,
    `playlist_id`      bigint       DEFAULT NULL,
    `state`            varchar(255) DEFAULT NULL,
    `storage_location` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_sanity_report$dangling_video_stream_locator`
(
    `id`                varchar(255) NOT NULL,
    `completion_ratio`  double       NOT NULL,
    `playlist_path`     varchar(255) DEFAULT NULL,
    `state`             varchar(255) DEFAULT NULL,
    `stream_locator_id` bigint       DEFAULT NULL,
    `video_file_id`     varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_sanity_report$dangling_locator_playlist_stream_locators`
(
    `video_sanity_report$dangling_locator_playlist_id` varchar(255) NOT NULL,
    `stream_locators_id`                               varchar(255) NOT NULL,
    UNIQUE KEY `UK_bll5hqaaonvs0x7kux5r9nu4j` (`stream_locators_id`),
    KEY `FKbt0hnxvrgg8ffxdh3ssyyu11n` (`video_sanity_report$dangling_locator_playlist_id`),
    CONSTRAINT `FKbt0hnxvrgg8ffxdh3ssyyu11n` FOREIGN KEY (`video_sanity_report$dangling_locator_playlist_id`) REFERENCES `video_sanity_report$dangling_locator_playlist` (`id`),
    CONSTRAINT `FKglpflhhvwm4xdijywtuge45jn` FOREIGN KEY (`stream_locators_id`) REFERENCES `video_sanity_report$dangling_video_stream_locator` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_sanity_report_dangling_playlists`
(
    `video_sanity_report_id` varchar(255) NOT NULL,
    `dangling_playlists_id`  varchar(255) NOT NULL,
    UNIQUE KEY `UK_5duftnioyrfa744g8vphv76v5` (`dangling_playlists_id`),
    KEY `FKauvnbtpc5wev93709dhgnosg4` (`video_sanity_report_id`),
    CONSTRAINT `FK8lo20n3aehj5owqil7lcm6bn4` FOREIGN KEY (`dangling_playlists_id`) REFERENCES `video_sanity_report$dangling_locator_playlist` (`id`),
    CONSTRAINT `FKauvnbtpc5wev93709dhgnosg4` FOREIGN KEY (`video_sanity_report_id`) REFERENCES `video_sanity_report` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_sanity_report_dangling_stream_locators`
(
    `video_sanity_report_id`      varchar(255) NOT NULL,
    `dangling_stream_locators_id` varchar(255) NOT NULL,
    UNIQUE KEY `UK_al3ofp53w9s6lvc7qtk9iyadg` (`dangling_stream_locators_id`),
    KEY `FKj0ryh4ofudthw5cspwvnqh9v5` (`video_sanity_report_id`),
    CONSTRAINT `FK60nt7fice5wl32swlek6lty8c` FOREIGN KEY (`dangling_stream_locators_id`) REFERENCES `video_sanity_report$dangling_video_stream_locator` (`id`),
    CONSTRAINT `FKj0ryh4ofudthw5cspwvnqh9v5` FOREIGN KEY (`video_sanity_report_id`) REFERENCES `video_sanity_report` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `sanity_report`
(
    `id`                       varchar(255) NOT NULL,
    `requires_healing`         bit(1)       NOT NULL,
    `timestamp`                datetime(6)  DEFAULT NULL,
    `artwork_sanity_report_id` varchar(255) DEFAULT NULL,
    `video_sanity_report_id`   varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `FKrdbenxkndot0nc2gxjc2fwoal` (`artwork_sanity_report_id`),
    KEY `FKkumi8ydwbp4tih3nhxb7tjee8` (`video_sanity_report_id`),
    CONSTRAINT `FKkumi8ydwbp4tih3nhxb7tjee8` FOREIGN KEY (`video_sanity_report_id`) REFERENCES `video_sanity_report` (`id`),
    CONSTRAINT `FKrdbenxkndot0nc2gxjc2fwoal` FOREIGN KEY (`artwork_sanity_report_id`) REFERENCES `artwork_sanity_report` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `settings`
(
    `id`                       bigint NOT NULL AUTO_INCREMENT,
    `artwork_storage_location` varchar(255) DEFAULT NULL,
    `backup_location`          varchar(255) DEFAULT NULL,
    `log_filename`             varchar(255) DEFAULT NULL,
    `prune_videos`             varchar(255) DEFAULT NULL,
    `refresh_events`           varchar(255) DEFAULT NULL,
    `timestamp`                datetime     DEFAULT NULL,
    `video_expired_days`       int    NOT NULL,
    `video_storage_location`   varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `single_stream_locator`
(
    `stream_locator_id` bigint NOT NULL,
    PRIMARY KEY (`stream_locator_id`),
    CONSTRAINT `FKh5w78f19u5e2dh2yw8dym0j3c` FOREIGN KEY (`stream_locator_id`) REFERENCES `video_stream_locator` (`stream_locator_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `team_colors`
(
    `team_id` varchar(255) NOT NULL,
    `alpha`   int          NOT NULL DEFAULT '0',
    `blue`    int          NOT NULL DEFAULT '0',
    `green`   int          NOT NULL DEFAULT '0',
    `red`     int          NOT NULL DEFAULT '0',
    KEY `fk_team_colors_on_team` (`team_id`),
    CONSTRAINT `fk_team_colors_on_team` FOREIGN KEY (`team_id`) REFERENCES `team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_file_pack`
(
    `id` varchar(255) NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_file_pack_video_files`
(
    `video_file_pack_id`  varchar(255) NOT NULL,
    `video_files_file_id` varchar(255) NOT NULL,
    `pack_id`             int          NOT NULL,
    PRIMARY KEY (`video_file_pack_id`, `pack_id`),
    UNIQUE KEY `video_files_file_id` (`video_files_file_id`),
    CONSTRAINT `fk_vidfilpacvidfil_on_video_file` FOREIGN KEY (`video_files_file_id`) REFERENCES `video_file` (`file_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FKm3cibg22cya8tdm8vt7omwsvd` FOREIGN KEY (`video_file_pack_id`) REFERENCES `video_file_pack` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_file_source_video_file_packs`
(
    `video_file_source_file_src_id` varchar(255) NOT NULL,
    `video_file_packs_id`           varchar(255) NOT NULL,
    UNIQUE KEY `video_file_packs_id` (`video_file_packs_id`),
    KEY `fk_vidfilsouvidfilpac_on_video_file_source` (`video_file_source_file_src_id`),
    CONSTRAINT `fk_vidfilsouvidfilpac_on_video_file_source` FOREIGN KEY (`video_file_source_file_src_id`) REFERENCES `video_file_source` (`file_src_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FKmuvre4ml6u44nmmpeg12gph62` FOREIGN KEY (`video_file_packs_id`) REFERENCES `video_file_pack` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_stream_locator_playlist`
(
    `id`                      bigint NOT NULL,
    `storage_location`        varchar(255) DEFAULT NULL,
    `timestamp`               datetime     DEFAULT NULL,
    `file_source_file_src_id` varchar(255) DEFAULT NULL,
    `state_id`                bigint       DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `FK1u5lmbivs7ut9hp6776lvu14t` (`file_source_file_src_id`),
    KEY `FK_VIDEO_STREAM_LOCATOR_PLAYLIST_ON_STATE` (`state_id`),
    CONSTRAINT `FK1u5lmbivs7ut9hp6786lvu14t` FOREIGN KEY (`file_source_file_src_id`) REFERENCES `video_file_source` (`file_src_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `FKhsoxov486f7wcux0fnpi6pq8n` FOREIGN KEY (`state_id`) REFERENCES `task_list_state` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE `video_stream_locator_playlist_stream_locators`
(
    `video_stream_locator_playlist_id`  bigint NOT NULL,
    `stream_locators_stream_locator_id` bigint NOT NULL,
    UNIQUE KEY `stream_locators_stream_locator_id` (`stream_locators_stream_locator_id`),
    KEY `fk_vidstrlocplastrloc_on_video_stream_locator_playlist` (`video_stream_locator_playlist_id`),
    CONSTRAINT `FK4v1q4jsdry74em6b60ynuhrjl` FOREIGN KEY (`video_stream_locator_playlist_id`) REFERENCES `video_stream_locator_playlist` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `fk_vidstrlocplastrloc_on_video_stream_locator` FOREIGN KEY (`stream_locators_stream_locator_id`) REFERENCES `video_stream_locator` (`stream_locator_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

# Security tables
CREATE TABLE users
(
    username VARCHAR(50)  NOT NULL PRIMARY KEY,
    password VARCHAR(500) NOT NULL,
    enabled  boolean      not null
);

CREATE TABLE authorities
(
    username  VARCHAR(50) NOT NULL,
    authority VARCHAR(50) NOT NULL,
    constraint fk_authorities_users foreign key (username) references users (username)
);

CREATE TABLE persistent_logins
(
    username  VARCHAR(64) NOT NULL,
    series    VARCHAR(64) PRIMARY KEY,
    token     VARCHAR(64) NOT NULL,
    last_used TIMESTAMP   NOT NULL
);

CREATE UNIQUE INDEX ix_auth_username ON authorities (username, authority);

# Sequence tables
CREATE TABLE video_stream_locator_playlist_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE video_stream_locator_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE stream_job_state_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE secure_cookie_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE proper_name_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE pattern_kit_template_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE pattern_kit_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE artwork_collection_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE artwork_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE blogger_feed_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;

CREATE TABLE blogger_seq
(
    next_val BIGINT DEFAULT 0
) ENGINE = InnoDB;
