CREATE TABLE IF NOT EXISTS material (
    id BIGINT PRIMARY KEY,
    material_code VARCHAR(50) NOT NULL UNIQUE,
    material_name VARCHAR(100) NOT NULL,
    spec VARCHAR(100),
    unit VARCHAR(20) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS inbound_order (
    id BIGINT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    status TINYINT NOT NULL DEFAULT 0,
    operator VARCHAR(50) NOT NULL,
    operate_time TIMESTAMP,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS inbound_order_detail (
    id BIGINT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    material_code VARCHAR(50) NOT NULL,
    material_name VARCHAR(100) NOT NULL,
    spec VARCHAR(100),
    unit VARCHAR(20) NOT NULL,
    quantity INT NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS outbound_order (
    id BIGINT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    status TINYINT NOT NULL DEFAULT 0,
    operator VARCHAR(50) NOT NULL,
    operate_time TIMESTAMP,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS outbound_order_detail (
    id BIGINT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    material_code VARCHAR(50) NOT NULL,
    material_name VARCHAR(100) NOT NULL,
    spec VARCHAR(100),
    unit VARCHAR(20) NOT NULL,
    quantity INT NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS inventory_flow (
    id BIGINT PRIMARY KEY,
    flow_no VARCHAR(50) NOT NULL UNIQUE,
    material_code VARCHAR(50) NOT NULL,
    material_name VARCHAR(100) NOT NULL,
    business_type TINYINT NOT NULL,
    business_no VARCHAR(50) NOT NULL,
    inbound_quantity INT NOT NULL DEFAULT 0,
    outbound_quantity INT NOT NULL DEFAULT 0,
    before_stock INT NOT NULL,
    after_stock INT NOT NULL,
    operator VARCHAR(50) NOT NULL,
    operate_time TIMESTAMP NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_material_code ON material(material_code);
CREATE INDEX IF NOT EXISTS idx_inbound_order_no ON inbound_order(order_no);
CREATE INDEX IF NOT EXISTS idx_inbound_detail_order_id ON inbound_order_detail(order_id);
CREATE INDEX IF NOT EXISTS idx_outbound_order_no ON outbound_order(order_no);
CREATE INDEX IF NOT EXISTS idx_outbound_detail_order_id ON outbound_order_detail(order_id);
CREATE INDEX IF NOT EXISTS idx_flow_material_code ON inventory_flow(material_code);
CREATE INDEX IF NOT EXISTS idx_flow_business ON inventory_flow(business_type, business_no);
