-- =====================================================================================
-- V2.0.0: Align schema with Hibernate 7 / Spring Boot 4 entity mappings
--
-- Written against the live md_dev schema (MySQL, 2026-11-28). This migration is
-- NON-DESTRUCTIVE: no data-bearing column or table is dropped, and every type change
-- keeps all existing values (verified: all UUID values are 36 chars; all enum
-- ordinals are within TINYINT range).
--
-- Changes:
--   1. UUID columns:   VARCHAR(255) -> VARCHAR(36)   (@JdbcTypeCode(SqlTypes.VARCHAR))
--   2. Enum ordinals:  INT          -> TINYINT        (Hibernate 6+ ordinal mapping)
--   3. Add two FKs Hibernate expects but that are missing from md_dev
--   4. Sequences:      drop unused hibernate_sequence; move the per-entity *_seq
--                      tables past existing IDs so new IDs cannot collide
--
-- NOTE: MySQL DDL is not transactional. If this script fails part-way, restore
-- from backup (or fix forward) before re-running.
-- =====================================================================================


-- -------------------------------------------------------------------------------------
-- 1a. Drop every FK that references, or is defined on, a UUID column being resized.
--     (MySQL refuses to MODIFY a column that participates in an FK.) They are all
--     re-created with their original names in step 1c.
-- -------------------------------------------------------------------------------------
ALTER TABLE artwork_sanity_report_dangling_db_entries
    DROP FOREIGN KEY FK7nbonif6qvjnp0dmska9kfhlj;

ALTER TABLE event
    DROP FOREIGN KEY FK9eo591plrdwkqa80xl4dtdjc6;

ALTER TABLE event_file_sources
    DROP FOREIGN KEY FK32qvdypbk57j8h2syo7flmh4q,
    DROP FOREIGN KEY FK6r97wciosdj9xv6gbesqr0d7b;

ALTER TABLE file_server_user_cookies
    DROP FOREIGN KEY FKj4y244w4om91bo6i15vrxnmu7;

ALTER TABLE highlight
    DROP FOREIGN KEY FK5j6u1t55mjfa3yqwbivjonw2g;

ALTER TABLE match_game
    DROP FOREIGN KEY FK45wbruxytdwgevr6j7uiygni6,
    DROP FOREIGN KEY FK6snshxj2fp0u6m8w0wh28q4hc,
    DROP FOREIGN KEY FKcc9nmfmn3osdk7v0j8s7odfem;

ALTER TABLE plaintext_data_source
    DROP FOREIGN KEY FK412wpfqdduca3m76hxbnu8drm;

ALTER TABLE plaintext_data_source_pattern_kits
    DROP FOREIGN KEY FKtdk2i8onxouj5p6o4jipm0yr5;

ALTER TABLE sanity_report
    DROP FOREIGN KEY FKkumi8ydwbp4tih3nhxb7tjee8,
    DROP FOREIGN KEY FKrdbenxkndot0nc2gxjc2fwoal;

ALTER TABLE team_colors
    DROP FOREIGN KEY FK5t5bq7s88b18w51rqe47h9oub;

ALTER TABLE video_file_pack_video_files
    DROP FOREIGN KEY FKhw2tvkky9cex87xsnn1uxx39d,
    DROP FOREIGN KEY FKm3cibg22cya8tdm8vt7omwsvd;

ALTER TABLE video_file_source_video_file_packs
    DROP FOREIGN KEY FKmuvre4ml6u44nmmpeg12gph62,
    DROP FOREIGN KEY FKs0t6pfyr8jr6ogt43oqben9js;

ALTER TABLE `video_sanity_report$dangling_locator_playlist_stream_locators`
    DROP FOREIGN KEY FKbt0hnxvrgg8ffxdh3ssyyu11n,
    DROP FOREIGN KEY FKglpflhhvwm4xdijywtuge45jn;

ALTER TABLE video_sanity_report_dangling_playlists
    DROP FOREIGN KEY FK8lo20n3aehj5owqil7lcm6bn4,
    DROP FOREIGN KEY FKauvnbtpc5wev93709dhgnosg4;

ALTER TABLE video_sanity_report_dangling_stream_locators
    DROP FOREIGN KEY FK60nt7fice5wl32swlek6lty8c,
    DROP FOREIGN KEY FKj0ryh4ofudthw5cspwvnqh9v5;

ALTER TABLE video_stream_locator
    DROP FOREIGN KEY FK7jfepb9e9tqug0ir6t9xbggod;

ALTER TABLE video_stream_locator_playlist
    DROP FOREIGN KEY FK1u5lmbivs7ut9hp6786lvu14t;


-- -------------------------------------------------------------------------------------
-- 1b. Resize UUID columns VARCHAR(255) -> VARCHAR(36). Nullability is preserved;
--     MODIFY keeps existing PRIMARY KEY / UNIQUE indexes.
-- -------------------------------------------------------------------------------------
ALTER TABLE artwork_sanity_report
    MODIFY id VARCHAR(36) NOT NULL;

ALTER TABLE `artwork_sanity_report$dangling_artwork`
    MODIFY id VARCHAR(36) NOT NULL;

ALTER TABLE artwork_sanity_report_dangling_db_entries
    MODIFY artwork_sanity_report_id VARCHAR(36) NOT NULL,
    MODIFY dangling_db_entries_id VARCHAR(36) NOT NULL;

ALTER TABLE artwork_sanity_report_dangling_files
    MODIFY artwork_sanity_report_id VARCHAR(36) NOT NULL;

ALTER TABLE competition
    MODIFY id VARCHAR(36) NOT NULL;

ALTER TABLE data_source
    MODIFY data_source_id VARCHAR(36) NOT NULL,
    MODIFY plugin_id VARCHAR(36) NULL;

ALTER TABLE event
    MODIFY event_id VARCHAR(36) NOT NULL,
    MODIFY competition_id VARCHAR(36) NULL;

ALTER TABLE event_file_sources
    MODIFY event_event_id VARCHAR(36) NOT NULL,
    MODIFY file_sources_file_src_id VARCHAR(36) NOT NULL;

ALTER TABLE file_server_user
    MODIFY user_id VARCHAR(36) NOT NULL,
    MODIFY server_id VARCHAR(36) NULL;

ALTER TABLE file_server_user_cookies
    MODIFY file_server_user_user_id VARCHAR(36) NOT NULL;

ALTER TABLE highlight
    MODIFY event_id VARCHAR(36) NOT NULL;

ALTER TABLE match_game
    MODIFY event_id VARCHAR(36) NOT NULL,
    MODIFY away_team_id VARCHAR(36) NOT NULL,
    MODIFY home_team_id VARCHAR(36) NOT NULL;

ALTER TABLE plaintext_data_source
    MODIFY data_source_id VARCHAR(36) NOT NULL;

ALTER TABLE plaintext_data_source_pattern_kits
    MODIFY plaintext_data_source_data_source_id VARCHAR(36) NOT NULL;

ALTER TABLE sanity_report
    MODIFY artwork_sanity_report_id VARCHAR(36) NULL,
    MODIFY video_sanity_report_id VARCHAR(36) NULL;

ALTER TABLE team
    MODIFY id VARCHAR(36) NOT NULL;

ALTER TABLE team_colors
    MODIFY team_id VARCHAR(36) NOT NULL;

ALTER TABLE video_file
    MODIFY file_id VARCHAR(36) NOT NULL;

ALTER TABLE video_file_pack
    MODIFY id VARCHAR(36) NOT NULL;

ALTER TABLE video_file_pack_video_files
    MODIFY video_file_pack_id VARCHAR(36) NOT NULL,
    MODIFY video_files_file_id VARCHAR(36) NOT NULL;

ALTER TABLE video_file_source
    MODIFY file_src_id VARCHAR(36) NOT NULL;

ALTER TABLE video_file_source_video_file_packs
    MODIFY video_file_packs_id VARCHAR(36) NOT NULL,
    MODIFY video_file_source_file_src_id VARCHAR(36) NOT NULL;

ALTER TABLE video_sanity_report
    MODIFY id VARCHAR(36) NOT NULL;

ALTER TABLE `video_sanity_report$dangling_locator_playlist`
    MODIFY id VARCHAR(36) NOT NULL;

ALTER TABLE `video_sanity_report$dangling_locator_playlist_stream_locators`
    MODIFY stream_locators_id VARCHAR(36) NOT NULL,
    MODIFY `video_sanity_report$dangling_locator_playlist_id` VARCHAR(36) NOT NULL;

ALTER TABLE `video_sanity_report$dangling_video_stream_locator`
    MODIFY id VARCHAR(36) NOT NULL;

ALTER TABLE video_sanity_report_dangling_playlists
    MODIFY dangling_playlists_id VARCHAR(36) NOT NULL,
    MODIFY video_sanity_report_id VARCHAR(36) NOT NULL;

ALTER TABLE video_sanity_report_dangling_stream_locators
    MODIFY dangling_stream_locators_id VARCHAR(36) NOT NULL,
    MODIFY video_sanity_report_id VARCHAR(36) NOT NULL;

ALTER TABLE video_stream_locator
    MODIFY video_file_file_id VARCHAR(36) NULL;

ALTER TABLE video_stream_locator_playlist
    MODIFY file_source_file_src_id VARCHAR(36) NULL;


-- -------------------------------------------------------------------------------------
-- 1c. Re-create the FKs dropped in 1a (same names, same columns, same targets).
-- -------------------------------------------------------------------------------------
ALTER TABLE artwork_sanity_report_dangling_db_entries
    ADD CONSTRAINT FK7nbonif6qvjnp0dmska9kfhlj FOREIGN KEY (dangling_db_entries_id)
        REFERENCES `artwork_sanity_report$dangling_artwork` (id);

ALTER TABLE event
    ADD CONSTRAINT FK9eo591plrdwkqa80xl4dtdjc6 FOREIGN KEY (competition_id) REFERENCES competition (id);

ALTER TABLE event_file_sources
    ADD CONSTRAINT FK32qvdypbk57j8h2syo7flmh4q FOREIGN KEY (event_event_id) REFERENCES event (event_id),
    ADD CONSTRAINT FK6r97wciosdj9xv6gbesqr0d7b FOREIGN KEY (file_sources_file_src_id)
        REFERENCES video_file_source (file_src_id);

ALTER TABLE file_server_user_cookies
    ADD CONSTRAINT FKj4y244w4om91bo6i15vrxnmu7 FOREIGN KEY (file_server_user_user_id)
        REFERENCES file_server_user (user_id);

ALTER TABLE highlight
    ADD CONSTRAINT FK5j6u1t55mjfa3yqwbivjonw2g FOREIGN KEY (event_id) REFERENCES event (event_id);

ALTER TABLE match_game
    ADD CONSTRAINT FK45wbruxytdwgevr6j7uiygni6 FOREIGN KEY (away_team_id) REFERENCES team (id),
    ADD CONSTRAINT FK6snshxj2fp0u6m8w0wh28q4hc FOREIGN KEY (event_id) REFERENCES event (event_id),
    ADD CONSTRAINT FKcc9nmfmn3osdk7v0j8s7odfem FOREIGN KEY (home_team_id) REFERENCES team (id);

ALTER TABLE plaintext_data_source
    ADD CONSTRAINT FK412wpfqdduca3m76hxbnu8drm FOREIGN KEY (data_source_id) REFERENCES data_source (data_source_id);

ALTER TABLE plaintext_data_source_pattern_kits
    ADD CONSTRAINT FKtdk2i8onxouj5p6o4jipm0yr5 FOREIGN KEY (plaintext_data_source_data_source_id)
        REFERENCES plaintext_data_source (data_source_id);

ALTER TABLE sanity_report
    ADD CONSTRAINT FKkumi8ydwbp4tih3nhxb7tjee8 FOREIGN KEY (video_sanity_report_id) REFERENCES video_sanity_report (id),
    ADD CONSTRAINT FKrdbenxkndot0nc2gxjc2fwoal FOREIGN KEY (artwork_sanity_report_id)
        REFERENCES artwork_sanity_report (id);

ALTER TABLE team_colors
    ADD CONSTRAINT FK5t5bq7s88b18w51rqe47h9oub FOREIGN KEY (team_id) REFERENCES team (id);

ALTER TABLE video_file_pack_video_files
    ADD CONSTRAINT FKhw2tvkky9cex87xsnn1uxx39d FOREIGN KEY (video_files_file_id) REFERENCES video_file (file_id),
    ADD CONSTRAINT FKm3cibg22cya8tdm8vt7omwsvd FOREIGN KEY (video_file_pack_id) REFERENCES video_file_pack (id);

ALTER TABLE video_file_source_video_file_packs
    ADD CONSTRAINT FKmuvre4ml6u44nmmpeg12gph62 FOREIGN KEY (video_file_packs_id) REFERENCES video_file_pack (id),
    ADD CONSTRAINT FKs0t6pfyr8jr6ogt43oqben9js FOREIGN KEY (video_file_source_file_src_id)
        REFERENCES video_file_source (file_src_id);

ALTER TABLE `video_sanity_report$dangling_locator_playlist_stream_locators`
    ADD CONSTRAINT FKbt0hnxvrgg8ffxdh3ssyyu11n FOREIGN KEY (`video_sanity_report$dangling_locator_playlist_id`)
        REFERENCES `video_sanity_report$dangling_locator_playlist` (id),
    ADD CONSTRAINT FKglpflhhvwm4xdijywtuge45jn FOREIGN KEY (stream_locators_id)
        REFERENCES `video_sanity_report$dangling_video_stream_locator` (id);

ALTER TABLE video_sanity_report_dangling_playlists
    ADD CONSTRAINT FK8lo20n3aehj5owqil7lcm6bn4 FOREIGN KEY (dangling_playlists_id)
        REFERENCES `video_sanity_report$dangling_locator_playlist` (id),
    ADD CONSTRAINT FKauvnbtpc5wev93709dhgnosg4 FOREIGN KEY (video_sanity_report_id)
        REFERENCES video_sanity_report (id);

ALTER TABLE video_sanity_report_dangling_stream_locators
    ADD CONSTRAINT FK60nt7fice5wl32swlek6lty8c FOREIGN KEY (dangling_stream_locators_id)
        REFERENCES `video_sanity_report$dangling_video_stream_locator` (id),
    ADD CONSTRAINT FKj0ryh4ofudthw5cspwvnqh9v5 FOREIGN KEY (video_sanity_report_id)
        REFERENCES video_sanity_report (id);

ALTER TABLE video_stream_locator
    ADD CONSTRAINT FK7jfepb9e9tqug0ir6t9xbggod FOREIGN KEY (video_file_file_id) REFERENCES video_file (file_id);

ALTER TABLE video_stream_locator_playlist
    ADD CONSTRAINT FK1u5lmbivs7ut9hp6786lvu14t FOREIGN KEY (file_source_file_src_id)
        REFERENCES video_file_source (file_src_id);


-- -------------------------------------------------------------------------------------
-- 2. Enum ordinal columns INT -> TINYINT (Hibernate 6+ maps ordinal enums to TINYINT;
--    `ddl-auto=validate` rejects INT). Current max value in md_dev is 7.
-- -------------------------------------------------------------------------------------
ALTER TABLE artwork_collection
    MODIFY role TINYINT NULL;

ALTER TABLE stream_job_state
    MODIFY status TINYINT NULL;

ALTER TABLE video_file
    MODIFY title TINYINT NULL;

ALTER TABLE video_file_pack_video_files
    MODIFY pack_id TINYINT NOT NULL;

ALTER TABLE video_file_source
    MODIFY resolution TINYINT NULL;


-- -------------------------------------------------------------------------------------
-- 3. FKs mapped by ArtworkSanityReport but absent from md_dev (both tables are empty).
-- -------------------------------------------------------------------------------------
ALTER TABLE artwork_sanity_report_dangling_db_entries
    ADD CONSTRAINT FKsdbwmfrcx270virotm5c2ie6f FOREIGN KEY (artwork_sanity_report_id)
        REFERENCES artwork_sanity_report (id);

ALTER TABLE artwork_sanity_report_dangling_files
    ADD CONSTRAINT FKjmelvanr64ouk2rvhr4qjx2s4 FOREIGN KEY (artwork_sanity_report_id)
        REFERENCES artwork_sanity_report (id);


-- -------------------------------------------------------------------------------------
-- 4. Sequences
--    VideoStreamLocator / VideoStreamLocatorPlaylist use @GeneratedValue (AUTO), which in
--    Hibernate 6+ means per-entity "<entity>_seq" tables with a pooled optimizer
--    (allocation size 50). Under Hibernate 5 they drew from the shared hibernate_sequence,
--    so the new *_seq tables still say next_val = 1 while IDs up to 42 already exist.
--    Moving next_val to MAX(id) + 51 means the lowest ID Hibernate can hand out is
--    above every existing ID.
-- -------------------------------------------------------------------------------------
UPDATE video_stream_locator_seq
SET next_val = GREATEST(next_val,
                        (SELECT COALESCE(MAX(stream_locator_id), 0) + 51 FROM video_stream_locator));

UPDATE video_stream_locator_playlist_seq
SET next_val = GREATEST(next_val,
                        (SELECT COALESCE(MAX(id), 0) + 51 FROM video_stream_locator_playlist));

-- No entity uses hibernate_sequence any more (all other generated IDs are IDENTITY /
-- AUTO_INCREMENT, which md_dev already has).
DROP TABLE hibernate_sequence;
