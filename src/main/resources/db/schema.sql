DROP TABLE IF EXISTS items;
CREATE TABLE items (
  id         VARCHAR(36)   PRIMARY KEY,
  name       VARCHAR(100)  NOT NULL,
  quantity   INT           NOT NULL,
  created_at TIMESTAMP     NOT NULL,
  updated_at TIMESTAMP     NOT NULL
);
