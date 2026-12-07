-- Laboratory 7
-- Creates the table used to store friend requests.

CREATE TABLE friend_requests (
                                 id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

                                 from_id BIGINT NOT NULL,
                                 to_id BIGINT NOT NULL,

                                 status VARCHAR(10) NOT NULL DEFAULT 'PENDING',

                                 date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 FOREIGN KEY (from_id)
                                     REFERENCES users(id) ON DELETE CASCADE,

                                 FOREIGN KEY (to_id)
                                     REFERENCES users(id) ON DELETE CASCADE,

                                 CHECK (from_id <> to_id),

                                 CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);