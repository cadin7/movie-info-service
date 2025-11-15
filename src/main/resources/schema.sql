CREATE TABLE IF NOT EXISTS search_query (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title_normalized VARCHAR(256) NOT NULL,
    api_source VARCHAR(8) NOT NULL,
    requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_title_normalized ON search_query(title_normalized);
CREATE INDEX idx_api_source ON search_query(api_source);
CREATE INDEX idx_requested_at ON search_query(requested_at);

