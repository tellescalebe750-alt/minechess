CREATE TABLE matches (
    id                BIGSERIAL PRIMARY KEY,
    white_player_id   BIGINT REFERENCES users(id),
    black_player_id   BIGINT REFERENCES users(id),
    share_code        VARCHAR(6) NOT NULL UNIQUE,
    status            VARCHAR(20) NOT NULL DEFAULT 'WAITING'
                      CHECK (status IN ('WAITING', 'IN_PROGRESS', 'FINISHED')),
    result            VARCHAR(20)
                      CHECK (result IN ('WHITE_WIN', 'BLACK_WIN', 'DRAW')),
    pgn               TEXT,
    fen               VARCHAR(255) DEFAULT 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1',
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    finished_at       TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_matches_share_code ON matches(share_code);
CREATE INDEX idx_matches_white_player ON matches(white_player_id);
CREATE INDEX idx_matches_black_player ON matches(black_player_id);
CREATE INDEX idx_matches_status ON matches(status);
