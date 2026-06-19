--  campusxchange Database Schema


-- Drop existing tables in correct order to avoid FK errors (for local resets)
DROP TABLE IF EXISTS message, conversation, review, notification, trade_offer,
  listing_image, listing, category,
  user_organization, user_interest, user_skill, skills,
    profile_photo, profile, users CASCADE;


-- USERS

CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    date_of_birth DATE,
    university VARCHAR(255),
    email_verified BOOLEAN DEFAULT FALSE,
    trust_score DOUBLE PRECISION DEFAULT 0,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    show_location BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

CREATE INDEX idx_users_location ON users(latitude, longitude) WHERE show_location = TRUE;


-- PROFILE

CREATE TABLE profile (
    profile_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    major VARCHAR(255),
    year VARCHAR(50),
    bio TEXT,
    location VARCHAR(255),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    show_location BOOLEAN DEFAULT FALSE,
    career_goals TEXT,
    availability VARCHAR(100),
    linkedin VARCHAR(255),
    github VARCHAR(255),
    portfolio VARCHAR(255),
    career VARCHAR(255),
    career_experience TEXT,
    research_publications TEXT,
    awards TEXT,
    profile_complete BOOLEAN DEFAULT FALSE,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_profile_location ON profile(latitude, longitude) WHERE show_location = TRUE;


-- PROFILE_PHOTO

CREATE TABLE profile_photo (
    photo_id SERIAL PRIMARY KEY,
    profile_id INT REFERENCES profile(profile_id) ON DELETE CASCADE,
    photo_url VARCHAR(255),
    is_primary BOOLEAN DEFAULT TRUE,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- SKILL
CREATE TABLE skills (
    skill_id SERIAL PRIMARY KEY,
    skill_name VARCHAR(100) NOT NULL UNIQUE,
    skill_category VARCHAR(100),
    description TEXT
);


-- USER_SKILL

CREATE TABLE user_skill (
    skill_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    skill_name VARCHAR(255) NOT NULL,
    skill_level VARCHAR(100),
    offering BOOLEAN DEFAULT FALSE,
    seeking BOOLEAN DEFAULT FALSE
);


CREATE INDEX idx_user_skill_userid ON user_skill(user_id);


-- USER_INTEREST

CREATE TABLE user_interest (
    interest_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    interest_name VARCHAR(255) NOT NULL,
    category VARCHAR(100)
);

CREATE INDEX idx_user_interest_userid ON user_interest(user_id);


-- USER_ORGANIZATION

CREATE TABLE user_organization (
    org_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    organization_name VARCHAR(255) NOT NULL,
    role VARCHAR(100)
);


CREATE INDEX idx_user_organization_userid ON user_organization(user_id);

-- USER_LANGUAGE
CREATE TABLE IF NOT EXISTS user_language (
    language_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    language_name VARCHAR(100) NOT NULL,
    proficiency_level VARCHAR(50)
);

CREATE INDEX IF NOT EXISTS idx_user_language_userid ON user_language(user_id);

-- CATEGORY

CREATE TABLE category (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL UNIQUE,
  applies_to VARCHAR(20)
);


-- LISTING

CREATE TABLE listing (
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

CREATE INDEX idx_listing_owner ON listing(owner_id);
CREATE INDEX idx_listing_category ON listing(category_id);


-- LISTING_IMAGE

CREATE TABLE listing_image (
  id SERIAL PRIMARY KEY,
  listing_id INT REFERENCES listing(id) ON DELETE CASCADE,
  image_data BYTEA,
  image_type VARCHAR(100),
  image_name VARCHAR(255),
  sort_order INT DEFAULT 0
);

CREATE INDEX idx_listing_image_listing ON listing_image(listing_id);


-- TRADE_OFFER

CREATE TABLE trade_offer (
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

CREATE INDEX idx_trade_offer_proposer ON trade_offer(proposer_id);
CREATE INDEX idx_trade_offer_recipient ON trade_offer(recipient_id);
CREATE INDEX idx_trade_offer_offered_listing ON trade_offer(offered_listing_id);


-- CONVERSATION

CREATE TABLE conversation (
  id SERIAL PRIMARY KEY,
  trade_offer_id INT UNIQUE REFERENCES trade_offer(id) ON DELETE CASCADE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- MESSAGE

CREATE TABLE message (
    message_id SERIAL PRIMARY KEY,
  conversation_id INT REFERENCES conversation(id) ON DELETE CASCADE,
    sender_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    message_content TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE INDEX idx_message_conversationid ON message(conversation_id);
CREATE INDEX idx_message_senderid ON message(sender_id);


-- REVIEW

CREATE TABLE review (
  id SERIAL PRIMARY KEY,
  trade_offer_id INT REFERENCES trade_offer(id) ON DELETE CASCADE,
  reviewer_id INT REFERENCES users(user_id) ON DELETE CASCADE,
  reviewee_id INT REFERENCES users(user_id) ON DELETE CASCADE,
  rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  comment TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT unique_trade_offer_reviewer UNIQUE (trade_offer_id, reviewer_id)
);

CREATE INDEX idx_review_reviewee ON review(reviewee_id);


-- NOTIFICATION

CREATE TABLE notification (
  id SERIAL PRIMARY KEY,
  recipient_id INT REFERENCES users(user_id) ON DELETE CASCADE,
  type VARCHAR(80) NOT NULL,
  payload TEXT,
  is_read BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_notification_recipient ON notification(recipient_id);
CREATE INDEX idx_notification_is_read ON notification(is_read);


-- Insert test users
INSERT INTO users (email, password_hash, first_name, last_name, date_of_birth, university, email_verified)
VALUES 
  ('alice.johnson@university.edu', 'hashed123', 'Alice', 'Johnson', '2002-05-15', 'State University', TRUE),
  ('bob.smith@university.edu', 'hashed123', 'Bob', 'Smith', '2001-08-22', 'State University', TRUE),
  ('charlie.brown@university.edu', 'hashed123', 'Charlie', 'Brown', '2003-02-10', 'Tech University', TRUE),
  ('diana.prince@university.edu', 'hashed123', 'Diana', 'Prince', '2000-11-30', 'State University', TRUE),
  ('emma.watson@university.edu', 'hashed123', 'Emma', 'Watson', '2002-07-18', 'Arts College', TRUE),
  ('frank.miller@university.edu', 'hashed123', 'Frank', 'Miller', '2001-03-25', 'Tech University', TRUE),
  ('grace.hopper@university.edu', 'hashed123', 'Grace', 'Hopper', '2000-12-09', 'State University', TRUE),
  ('henry.ford@university.edu', 'hashed123', 'Henry', 'Ford', '2003-01-14', 'Business School', TRUE);

-- Insert profiles for test users
INSERT INTO profile (user_id, major, year, bio, location, profile_complete)
SELECT user_id, 
  CASE (user_id % 4)
    WHEN 0 THEN 'Computer Science'
    WHEN 1 THEN 'Business Administration'
    WHEN 2 THEN 'Graphic Design'
    ELSE 'Mechanical Engineering'
  END,
  CASE (user_id % 8)
    WHEN 0 THEN '1st Year'
    WHEN 1 THEN '2nd Year'
    WHEN 2 THEN '3rd Year'
    WHEN 3 THEN '4th Year'
    WHEN 4 THEN '5th Year'
    WHEN 5 THEN 'Postgraduate'
    WHEN 6 THEN 'PhD Scholar'
    ELSE 'Alumni'
  END,
  CASE (user_id % 4)
    WHEN 0 THEN 'Passionate about software development and AI. Love building web applications and learning new technologies.'
    WHEN 1 THEN 'Business major with focus on entrepreneurship. Looking to network and collaborate on startup ideas.'
    WHEN 2 THEN 'Creative designer specializing in UI/UX. Always looking for new design challenges and collaborations.'
    ELSE 'Engineering student interested in robotics and automation. Seeking study partners and project collaborators.'
  END,
  CASE (user_id % 4)
    WHEN 0 THEN 'Atlanta, Georgia'
    WHEN 1 THEN 'New York, New York'
    WHEN 2 THEN 'Los Angeles, California'
    ELSE 'Chicago, Illinois'
  END,
  TRUE
FROM users
WHERE email LIKE '%@university.edu' OR email LIKE '%@university.edu';

-- Insert user skills
INSERT INTO user_skill (user_id, skill_name, skill_level, offering, seeking)
VALUES
  (1, 'JavaScript', 'Advanced', TRUE, FALSE),
  (1, 'React', 'Intermediate', TRUE, FALSE),
  (1, 'Python', 'Beginner', FALSE, TRUE),
  (2, 'Marketing', 'Advanced', TRUE, FALSE),
  (2, 'Public Speaking', 'Intermediate', TRUE, FALSE),
  (2, 'Data Analysis', 'Beginner', FALSE, TRUE),
  (3, 'Java', 'Advanced', TRUE, FALSE),
  (3, 'Machine Learning', 'Intermediate', TRUE, FALSE),
  (3, 'Web Design', 'Beginner', FALSE, TRUE),
  (4, 'Graphic Design', 'Advanced', TRUE, FALSE),
  (4, 'Photoshop', 'Advanced', TRUE, FALSE),
  (4, 'Video Editing', 'Intermediate', FALSE, TRUE),
  (5, 'Illustration', 'Advanced', TRUE, FALSE),
  (5, 'Digital Art', 'Advanced', TRUE, FALSE),
  (5, '3D Modeling', 'Beginner', FALSE, TRUE),
  (6, 'C++', 'Advanced', TRUE, FALSE),
  (6, 'Embedded Systems', 'Intermediate', TRUE, FALSE),
  (6, 'Mobile Development', 'Beginner', FALSE, TRUE),
  (7, 'Database Design', 'Advanced', TRUE, FALSE),
  (7, 'SQL', 'Advanced', TRUE, FALSE),
  (7, 'Cloud Computing', 'Intermediate', FALSE, TRUE),
  (8, 'Finance', 'Advanced', TRUE, FALSE),
  (8, 'Excel', 'Advanced', TRUE, FALSE),
  (8, 'Programming', 'Beginner', FALSE, TRUE);

-- Insert user interests
INSERT INTO user_interest (user_id, interest_name, category)
VALUES
  (1, 'Tech', 'Technology'),
  (1, 'Gaming', 'Entertainment'),
  (1, 'Hiking', 'Outdoor'),
  (2, 'Business', 'Career'),
  (2, 'Networking', 'Social'),
  (2, 'Reading', 'Hobbies'),
  (3, 'Programming', 'Technology'),
  (3, 'Robotics', 'Technology'),
  (3, 'Sports', 'Fitness'),
  (4, 'Art', 'Creative'),
  (4, 'Photography', 'Creative'),
  (4, 'Music', 'Entertainment'),
  (5, 'Art', 'Creative'),
  (5, 'Drawing', 'Creative'),
  (5, 'Movies', 'Entertainment'),
  (6, 'Engineering', 'Career'),
  (6, 'Cars', 'Hobbies'),
  (6, 'Gaming', 'Entertainment'),
  (7, 'Data Science', 'Technology'),
  (7, 'Research', 'Academic'),
  (7, 'Travel', 'Lifestyle'),
  (8, 'Finance', 'Career'),
  (8, 'Investing', 'Career'),
  (8, 'Golf', 'Sports');

-- Insert user organizations
INSERT INTO user_organization (user_id, organization_name, role)
VALUES
  (1, 'Computer Science Club', 'Member'),
  (1, 'Hackathon Team', 'Participant'),
  (2, 'Business Society', 'Vice President'),
  (2, 'Entrepreneurship Club', 'Member'),
  (3, 'Robotics Club', 'Member'),
  (3, 'Engineering Society', 'Member'),
  (4, 'Design Club', 'President'),
  (4, 'Art Society', 'Member'),
  (5, 'Art Club', 'Treasurer'),
  (5, 'Creative Writing Club', 'Member'),
  (6, 'Engineering Club', 'Member'),
  (6, 'Car Enthusiasts Club', 'Member'),
  (7, 'Data Science Society', 'Secretary'),
  (7, 'Research Group', 'Member'),
  (8, 'Finance Club', 'Member'),
  (8, 'Investment Society', 'Member');

-- Insert profile photos for test users
-- Note: These use placeholder filenames. You can replace these with actual photo files
-- by copying images to the uploads/ directory with these exact filenames.
-- Or use the populate-photos.ps1 script to automatically assign photos.
INSERT INTO profile_photo (profile_id, photo_url, is_primary, uploaded_at)
SELECT 
  p.profile_id,
  '/uploads/' || 
  CASE u.email
    WHEN 'alice.johnson@university.edu' THEN 'alice-profile.jpg'
    WHEN 'bob.smith@university.edu' THEN 'bob-profile.jpg'
    WHEN 'charlie.brown@university.edu' THEN 'charlie-profile.jpg'
    WHEN 'diana.prince@university.edu' THEN 'diana-profile.jpg'
    WHEN 'emma.watson@university.edu' THEN 'emma-profile.jpg'
    WHEN 'frank.miller@university.edu' THEN 'frank-profile.jpg'
    WHEN 'grace.hopper@university.edu' THEN 'grace-profile.jpg'
    WHEN 'henry.ford@university.edu' THEN 'henry-profile.jpg'
    ELSE 'default-profile.jpg'
  END,
  TRUE,
  CURRENT_TIMESTAMP
FROM profile p
JOIN users u ON p.user_id = u.user_id
WHERE u.email LIKE '%@university.edu'
  AND NOT EXISTS (
    SELECT 1 FROM profile_photo pp WHERE pp.profile_id = p.profile_id
  );
