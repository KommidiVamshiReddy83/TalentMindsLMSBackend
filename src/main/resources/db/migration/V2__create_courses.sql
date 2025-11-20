CREATE TABLE IF NOT EXISTS courses (
    course_id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    duration INT NOT NULL,

    created_by BIGINT NOT NULL,
    assigned_trainer BIGINT DEFAULT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (course_id),

    CONSTRAINT fk_course_creator FOREIGN KEY (created_by) REFERENCES users(user_id),
    CONSTRAINT fk_course_trainer FOREIGN KEY (assigned_trainer) REFERENCES users(user_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
