CREATE TABLE IF NOT EXISTS users (
                       id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       username VARCHAR(30) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       created_at TIMESTAMPTZ DEFAULT NOW(),
                       updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS files (
                       id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       user_id INT NOT NULL,
                       file_name VARCHAR(500) NOT NULL,
                       file_uuid VARCHAR(50) NOT NULL UNIQUE,
                       file_size BIGINT NOT NULL,
                       created_at TIMESTAMPTZ DEFAULT NOW(),
                       updated_at TIMESTAMPTZ DEFAULT NOW(),
                       CONSTRAINT user_id_fk FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);


CREATE TABLE IF NOT EXISTS tokens (
                        token VARCHAR(43) PRIMARY KEY,
                        user_id INT unique NOT NULL,
                        expire_time TIMESTAMPTZ NOT NULL DEFAULT (NOW() + INTERVAL '30 minutes'),
                        CONSTRAINT user_id_fk1 FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);


