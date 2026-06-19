-- Migration 002: transition from swipe/match model to listing/trade-offer model

ALTER TABLE users
ADD COLUMN IF NOT EXISTS trust_score DOUBLE PRECISION DEFAULT 0;

CREATE TABLE IF NOT EXISTS category (
    id SERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    applies_to VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS listing (
    id SERIAL PRIMARY KEY,
    owner_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(20) NOT NULL CHECK (type IN ('ITEM', 'SERVICE', 'SKILL')),
    category_id INT REFERENCES category(id),
    condition VARCHAR(100),
    estimated_value_tag VARCHAR(100),
    desired_exchange TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE', 'PENDING_TRADE', 'TRADED', 'REMOVED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_listing_owner ON listing(owner_id);
CREATE INDEX IF NOT EXISTS idx_listing_category ON listing(category_id);

CREATE TABLE IF NOT EXISTS listing_image (
    id SERIAL PRIMARY KEY,
    listing_id INT REFERENCES listing(id) ON DELETE CASCADE,
    image_data BYTEA,
    image_type VARCHAR(100),
    image_name VARCHAR(255),
    sort_order INT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_listing_image_listing ON listing_image(listing_id);

CREATE TABLE IF NOT EXISTS trade_offer (
    id SERIAL PRIMARY KEY,
    proposer_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    recipient_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    offered_listing_id INT REFERENCES listing(id) ON DELETE CASCADE,
    requested_listing_id INT REFERENCES listing(id) ON DELETE SET NULL,
    message TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'COUNTERED', 'COMPLETED', 'CANCELLED')),
    parent_offer_id INT REFERENCES trade_offer(id) ON DELETE SET NULL,
    proposer_confirmed BOOLEAN DEFAULT FALSE,
    recipient_confirmed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_trade_offer_proposer ON trade_offer(proposer_id);
CREATE INDEX IF NOT EXISTS idx_trade_offer_recipient ON trade_offer(recipient_id);
CREATE INDEX IF NOT EXISTS idx_trade_offer_offered_listing ON trade_offer(offered_listing_id);

CREATE TABLE IF NOT EXISTS conversation (
    id SERIAL PRIMARY KEY,
    trade_offer_id INT UNIQUE REFERENCES trade_offer(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Preserve existing message rows by creating conversation rows keyed by legacy match_id values.
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_schema = 'public' AND table_name = 'match'
    ) THEN
        INSERT INTO conversation (id, created_at)
        SELECT m.match_id, COALESCE(m.matched_at, CURRENT_TIMESTAMP)
        FROM match m
        ON CONFLICT (id) DO NOTHING;
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'message' AND column_name = 'match_id'
    ) THEN
        ALTER TABLE message RENAME COLUMN match_id TO conversation_id;
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_schema = 'public' AND table_name = 'message'
    ) THEN
        ALTER TABLE message DROP CONSTRAINT IF EXISTS message_match_id_fkey;
        ALTER TABLE message DROP CONSTRAINT IF EXISTS fk_message_match;

        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint WHERE conname = 'fk_message_conversation'
        ) THEN
            ALTER TABLE message
            ADD CONSTRAINT fk_message_conversation
            FOREIGN KEY (conversation_id) REFERENCES conversation(id) ON DELETE CASCADE;
        END IF;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_message_conversationid ON message(conversation_id);
DROP INDEX IF EXISTS idx_message_matchid;

-- Keep the sequence aligned after explicit IDs were inserted above.
SELECT setval(
    pg_get_serial_sequence('conversation', 'id'),
    GREATEST(COALESCE((SELECT MAX(id) FROM conversation), 0), 1),
    true
);

CREATE TABLE IF NOT EXISTS review (
    id SERIAL PRIMARY KEY,
    trade_offer_id INT REFERENCES trade_offer(id) ON DELETE CASCADE,
    reviewer_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    reviewee_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_trade_offer_reviewer UNIQUE (trade_offer_id, reviewer_id)
);

CREATE INDEX IF NOT EXISTS idx_review_reviewee ON review(reviewee_id);

CREATE TABLE IF NOT EXISTS notification (
    id SERIAL PRIMARY KEY,
    recipient_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    type VARCHAR(80) NOT NULL,
    payload TEXT,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_notification_recipient ON notification(recipient_id);
CREATE INDEX IF NOT EXISTS idx_notification_is_read ON notification(is_read);

DROP TABLE IF EXISTS swipe CASCADE;
DROP TABLE IF EXISTS match CASCADE;
