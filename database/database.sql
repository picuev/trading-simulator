-- =====================================================================
--  Trading Simulator - Database script
--  Design Patterns final project (Java Swing + MariaDB/XAMPP)
--
--  WARNING: this script DELETES the database `trading_simulator` and
--  creates it again from scratch. All users and transactions created
--  during testing will be lost.
--
--  How to run it (XAMPP):
--    1. Start Apache and MySQL in the XAMPP Control Panel.
--    2. Open http://localhost/phpmyadmin
--    3. Import tab -> choose this file -> Import.
--
--  Demo users (password for both: demo123)
--    demo_basic    -> BASIC plan   (commission 1% of the amount)
--    demo_premium  -> PREMIUM plan (commission flat $2.00)
--  Tax (IGV Peru): 18% of the COMMISSION, on both buys and sells.
--  These rates must match the Java classes (Strategy + Decorator).
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS trading_simulator;
CREATE DATABASE trading_simulator
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE trading_simulator;

-- ---------------------------------------------------------------------
--  users: people who use the simulator
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id               INT            NOT NULL AUTO_INCREMENT,
    username         VARCHAR(50)    NOT NULL,
    password_hash    CHAR(64)       NOT NULL,              -- SHA-256 in hexadecimal
    full_name        VARCHAR(100)   NOT NULL,
    cash_balance     DECIMAL(15,2)  NOT NULL DEFAULT 10000.00,
    commission_plan  ENUM('BASIC','PREMIUM') NOT NULL DEFAULT 'BASIC',
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT ck_users_cash CHECK (cash_balance >= 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  stocks: made-up companies of the market
-- ---------------------------------------------------------------------
CREATE TABLE stocks (
    id              INT            NOT NULL AUTO_INCREMENT,
    symbol          VARCHAR(10)    NOT NULL,
    name            VARCHAR(100)   NOT NULL,
    sector          VARCHAR(50)    NOT NULL,
    current_price   DECIMAL(12,2)  NOT NULL,              -- changes every few seconds
    previous_close  DECIMAL(12,2)  NOT NULL,              -- initial price, for % change
    CONSTRAINT pk_stocks PRIMARY KEY (id),
    CONSTRAINT uq_stocks_symbol UNIQUE (symbol),
    CONSTRAINT ck_stocks_price CHECK (current_price > 0 AND previous_close > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  holdings: what each user owns right now (current state)
--  One row per user and stock. Delete the row when quantity reaches 0.
-- ---------------------------------------------------------------------
CREATE TABLE holdings (
    user_id        INT            NOT NULL,
    stock_id       INT            NOT NULL,
    quantity       INT            NOT NULL,
    avg_buy_price  DECIMAL(12,2)  NOT NULL,
    CONSTRAINT pk_holdings PRIMARY KEY (user_id, stock_id),
    CONSTRAINT fk_holdings_user  FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE,
    CONSTRAINT fk_holdings_stock FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE RESTRICT,
    CONSTRAINT ck_holdings_quantity CHECK (quantity > 0),
    CONSTRAINT ck_holdings_price CHECK (avg_buy_price > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  transactions: history of every buy and sell (never updated)
--  tax  = commission * 18% (IGV), on both buys and sells
--  BUY  total = price * quantity + commission + tax  (what was paid)
--  SELL total = price * quantity - commission - tax  (what was received)
-- ---------------------------------------------------------------------
CREATE TABLE transactions (
    id          INT            NOT NULL AUTO_INCREMENT,
    user_id     INT            NOT NULL,
    stock_id    INT            NOT NULL,
    type        ENUM('BUY','SELL') NOT NULL,
    quantity    INT            NOT NULL,
    price       DECIMAL(12,2)  NOT NULL,
    commission  DECIMAL(12,2)  NOT NULL DEFAULT 0.00,
    tax         DECIMAL(12,2)  NOT NULL DEFAULT 0.00,
    total       DECIMAL(15,2)  NOT NULL,
    created_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_transactions PRIMARY KEY (id),
    CONSTRAINT fk_transactions_user  FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE,
    CONSTRAINT fk_transactions_stock FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE RESTRICT,
    CONSTRAINT ck_transactions_quantity CHECK (quantity > 0),
    CONSTRAINT ck_transactions_amounts CHECK (price > 0 AND commission >= 0 AND tax >= 0 AND total >= 0)
) ENGINE = InnoDB;

CREATE INDEX idx_transactions_user_date ON transactions (user_id, created_at);

-- =====================================================================
--  SEED DATA
-- =====================================================================

-- 20 made-up companies: 4 sectors x 5 companies.
-- At the start, current_price = previous_close.
INSERT INTO stocks (symbol, name, sector, current_price, previous_close) VALUES
    -- Tecnología
    ('CHSK', 'Chaski Systems S.A.',       'Tecnología',   120.00, 120.00),
    ('NAZC', 'Nazca Cloud S.A.',          'Tecnología',    85.50,  85.50),
    ('QHPQ', 'Qhapaq Digital S.A.',       'Tecnología',    64.20,  64.20),
    ('PCHT', 'Pachatech S.A.',            'Tecnología',    42.30,  42.30),
    ('INTI', 'Inti Software S.A.',        'Tecnología',    18.75,  18.75),
    -- Minería
    ('TTGL', 'Titicaca Gold S.A.',        'Minería',       97.10,  97.10),
    ('HCOP', 'Huascarán Copper S.A.',     'Minería',       54.80,  54.80),
    ('ANDM', 'Andes Mining S.A.',         'Minería',       32.40,  32.40),
    ('CLCA', 'Colca Silver S.A.',         'Minería',       23.90,  23.90),
    ('PRCM', 'Paracas Minerals S.A.',     'Minería',       12.60,  12.60),
    -- Finanzas
    ('LIMB', 'Lima Bank S.A.',            'Finanzas',      45.00,  45.00),
    ('HRSG', 'Huari Seguros S.A.',        'Finanzas',      33.75,  33.75),
    ('MSTC', 'Misti Capital S.A.',        'Finanzas',      27.60,  27.60),
    ('CLLI', 'Callao Inversiones S.A.',   'Finanzas',      15.20,  15.20),
    ('AMZF', 'Amazonía Financiera S.A.',  'Finanzas',       8.35,   8.35),
    -- Farmacéutica
    ('QINA', 'Quina Pharma S.A.',         'Farmacéutica',  71.90,  71.90),
    ('CAMU', 'Camu Biotech S.A.',         'Farmacéutica',  38.60,  38.60),
    ('MACA', 'Maca Labs S.A.',            'Farmacéutica',  26.40,  26.40),
    ('KNTR', 'Kuntur Farma S.A.',         'Farmacéutica',  19.50,  19.50),
    ('MUNA', 'Muña Health S.A.',          'Farmacéutica',  11.25,  11.25);

-- Demo users. Password for both: demo123
-- SHA-256('demo123') = d3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791
-- cash_balance already reflects the demo purchases below.
INSERT INTO users (username, password_hash, full_name, cash_balance, commission_plan) VALUES
    ('demo_basic',
     'd3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791',
     'Usuario Demo Básico', 9065.10, 'BASIC'),
    ('demo_premium',
     'd3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791',
     'Usuario Demo Premium', 9097.64, 'PREMIUM');

-- Demo purchases, so the Portfolio and History screens have data from day 1.
--
-- demo_basic (BASIC: commission 1%, IGV 18% of the commission):
--   10 ANDM x 32.40  = 324.00 + commission 3.24 + IGV 0.58 = 327.82
--    5 CHSK x 120.00 = 600.00 + commission 6.00 + IGV 1.08 = 607.08
--   Cash: 10000.00 - 327.82 - 607.08 = 9065.10
--
-- demo_premium (PREMIUM: commission $2.00, IGV 18% of the commission):
--   20 LIMB x 45.00  = 900.00 + commission 2.00 + IGV 0.36 = 902.36
--   Cash: 10000.00 - 902.36 = 9097.64
INSERT INTO transactions (user_id, stock_id, type, quantity, price, commission, tax, total)
SELECT u.id, s.id, 'BUY', 10, 32.40, 3.24, 0.58, 327.82
FROM users u, stocks s WHERE u.username = 'demo_basic' AND s.symbol = 'ANDM';

INSERT INTO transactions (user_id, stock_id, type, quantity, price, commission, tax, total)
SELECT u.id, s.id, 'BUY', 5, 120.00, 6.00, 1.08, 607.08
FROM users u, stocks s WHERE u.username = 'demo_basic' AND s.symbol = 'CHSK';

INSERT INTO transactions (user_id, stock_id, type, quantity, price, commission, tax, total)
SELECT u.id, s.id, 'BUY', 20, 45.00, 2.00, 0.36, 902.36
FROM users u, stocks s WHERE u.username = 'demo_premium' AND s.symbol = 'LIMB';

INSERT INTO holdings (user_id, stock_id, quantity, avg_buy_price)
SELECT u.id, s.id, 10, 32.40
FROM users u, stocks s WHERE u.username = 'demo_basic' AND s.symbol = 'ANDM';

INSERT INTO holdings (user_id, stock_id, quantity, avg_buy_price)
SELECT u.id, s.id, 5, 120.00
FROM users u, stocks s WHERE u.username = 'demo_basic' AND s.symbol = 'CHSK';

INSERT INTO holdings (user_id, stock_id, quantity, avg_buy_price)
SELECT u.id, s.id, 20, 45.00
FROM users u, stocks s WHERE u.username = 'demo_premium' AND s.symbol = 'LIMB';

-- =====================================================================
--  Quick check (optional): run these in the SQL tab after importing.
--    SELECT * FROM stocks;          -- 20 rows
--    SELECT * FROM users;           -- 2 rows
--    SELECT * FROM holdings;        -- 3 rows
--    SELECT * FROM transactions;    -- 3 rows
-- =====================================================================
