CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    completed_profile BOOLEAN NOT NULL,
    name VARCHAR(255),
    cpf VARCHAR(255),
    rg VARCHAR(255),
    phone VARCHAR(255),
    position VARCHAR(255),
    salary VARCHAR(255),
    email VARCHAR(255)
);
