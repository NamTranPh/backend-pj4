-- Before V5, create/update requests stored duration in minutes while successful
-- transcoding stored duration in seconds. Rows without a master playlist have
-- not been successfully transcoded, so their legacy request value is minutes.
-- Successful transcodes set master_playlist_key and duration together.
UPDATE movie
SET duration = duration * 60
WHERE duration IS NOT NULL
  AND duration > 0
  AND master_playlist_key IS NULL;

UPDATE episode
SET duration = duration * 60
WHERE duration IS NOT NULL
  AND duration > 0
  AND master_playlist_key IS NULL;
