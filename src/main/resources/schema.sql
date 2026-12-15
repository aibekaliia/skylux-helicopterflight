CREATE TABLE app_user (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(150) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    phone         VARCHAR(50),
    user_role     VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL
);

CREATE TABLE region (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    region_code VARCHAR(50) NOT NULL UNIQUE,
    image_url   VARCHAR(300)
);

CREATE TABLE helicopter (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand               VARCHAR(100)  NOT NULL,
    model               VARCHAR(100)  NOT NULL,
    production_year     INT           NOT NULL,
    seats               INT           NOT NULL,
    range_km            INT           NOT NULL,
    cruise_speed_kmh    INT           NOT NULL,
    for_rent            BOOLEAN       NOT NULL,
    for_sale            BOOLEAN       NOT NULL,
    rent_price_per_hour DECIMAL(12,2),
    sale_price          DECIMAL(14,2),
    available           BOOLEAN       NOT NULL,
    image_url           VARCHAR(300)
);

CREATE TABLE tour (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    region_id        BIGINT        NOT NULL,
    duration_days    INT           NOT NULL,
    price_per_person DECIMAL(10,2) NOT NULL,
    child_percent    INT           NOT NULL,
    max_group_size   INT           NOT NULL,
    active           BOOLEAN       NOT NULL,
    image_url        VARCHAR(300),
    FOREIGN KEY (region_id) REFERENCES region(id)
);

CREATE TABLE tour_departure (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    tour_id     BIGINT NOT NULL,
    start_date  DATE   NOT NULL,
    seats_total INT    NOT NULL,
    FOREIGN KEY (tour_id) REFERENCES tour(id)
);

-- N:M: which helicopters fly which tour
CREATE TABLE tour_helicopter (
    tour_id       BIGINT NOT NULL,
    helicopter_id BIGINT NOT NULL,
    PRIMARY KEY (tour_id, helicopter_id),
    FOREIGN KEY (tour_id)       REFERENCES tour(id),
    FOREIGN KEY (helicopter_id) REFERENCES helicopter(id)
);

CREATE TABLE booking (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id           BIGINT        NOT NULL,
    booking_type      VARCHAR(10)   NOT NULL,
    helicopter_id     BIGINT,
    departure_id      BIGINT,
    flight_start      TIMESTAMP,
    flight_hours      INT,
    adults            INT           NOT NULL,
    children          INT           NOT NULL,
    total_price       DECIMAL(12,2) NOT NULL,
    status            VARCHAR(20)   NOT NULL,
    payment_reference VARCHAR(50)   NOT NULL,
    card_last4        VARCHAR(4)    NOT NULL,
    created_at        TIMESTAMP     NOT NULL,
    FOREIGN KEY (user_id)       REFERENCES app_user(id),
    FOREIGN KEY (helicopter_id) REFERENCES helicopter(id),
    FOREIGN KEY (departure_id)  REFERENCES tour_departure(id)
);

CREATE TABLE inquiry (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT,
    inquiry_type    VARCHAR(20)  NOT NULL,
    full_name       VARCHAR(150) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    phone           VARCHAR(50),
    message         VARCHAR(2000),
    adults          INT          NOT NULL,
    children        INT          NOT NULL,
    preferred_dates VARCHAR(200),
    helicopter_id   BIGINT,
    tour_id         BIGINT,
    status          VARCHAR(20)  NOT NULL,
    created_at      TIMESTAMP    NOT NULL
);

CREATE TABLE faq_item (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    sort_order INT NOT NULL
);

CREATE TABLE site_setting (
    setting_key   VARCHAR(50) PRIMARY KEY,
    setting_value VARCHAR(500)
);

-- Texts in many languages for regions, helicopters, tours and FAQ
CREATE TABLE translation (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type VARCHAR(20)   NOT NULL,
    entity_id   BIGINT        NOT NULL,
    lang        VARCHAR(5)    NOT NULL,
    field_name  VARCHAR(30)   NOT NULL,
    content     VARCHAR(2000) NOT NULL
);

DROP TABLE IF EXISTS review;
CREATE TABLE review (id BIGINT AUTO_INCREMENT PRIMARY KEY, author VARCHAR(100) NOT NULL, rating INT NOT NULL, body VARCHAR(1000) NOT NULL, review_date DATE NOT NULL);
