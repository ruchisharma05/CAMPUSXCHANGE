-- Add receiver_id to messages for participant-specific unread tracking in conversations
ALTER TABLE message
ADD COLUMN IF NOT EXISTS receiver_id BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_message_receiver'
    ) THEN
        ALTER TABLE message
        ADD CONSTRAINT fk_message_receiver
            FOREIGN KEY (receiver_id) REFERENCES users(user_id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_message_receiver_id ON message(receiver_id);
CREATE INDEX IF NOT EXISTS idx_message_conversation_receiver_unread ON message(conversation_id, receiver_id, is_read);
