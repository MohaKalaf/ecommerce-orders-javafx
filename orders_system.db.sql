BEGIN TRANSACTION;
CREATE TABLE IF NOT EXISTS "admins" (
	"admin_id"	INTEGER,
	PRIMARY KEY("admin_id"),
	FOREIGN KEY("admin_id") REFERENCES "users"("user_id") ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS "customers" (
	"customer_id"	INTEGER,
	"billing_address"	TEXT,
	"delivery_address"	TEXT,
	PRIMARY KEY("customer_id"),
	FOREIGN KEY("customer_id") REFERENCES "users"("user_id") ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS "order_details" (
	"order_detail_id"	INTEGER,
	"order_id"	INTEGER NOT NULL,
	"product_id"	INTEGER NOT NULL,
	"product_name"	TEXT NOT NULL,
	"unit_price"	REAL NOT NULL,
	"quantity"	INTEGER NOT NULL,
	PRIMARY KEY("order_detail_id" AUTOINCREMENT),
	FOREIGN KEY("order_id") REFERENCES "orders"("order_id") ON DELETE CASCADE,
	FOREIGN KEY("product_id") REFERENCES "products"("product_id")
);
CREATE TABLE IF NOT EXISTS "orders" (
	"order_id"	INTEGER,
	"order_number"	TEXT NOT NULL UNIQUE,
	"customer_id"	INTEGER NOT NULL,
	"date"	TEXT NOT NULL,
	"status"	TEXT DEFAULT 'Processing' CHECK("status" IN ('Pending', 'Processing', 'Shipped', 'Delivered', 'Returned', 'Cancelled')),
	"total_order_price"	REAL NOT NULL,
	PRIMARY KEY("order_id" AUTOINCREMENT),
	FOREIGN KEY("customer_id") REFERENCES "customers"("customer_id") ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS "products" (
	"product_id"	INTEGER,
	"name"	TEXT NOT NULL,
	"price"	REAL NOT NULL,
	"colour"	TEXT,
	"available_quantity"	INTEGER NOT NULL DEFAULT 0,
	PRIMARY KEY("product_id" AUTOINCREMENT)
);
CREATE TABLE IF NOT EXISTS "return_items" (
	"return_item_id"	INTEGER,
	"return_id"	INTEGER NOT NULL,
	"order_detail_id"	INTEGER NOT NULL,
	"return_quantity"	INTEGER NOT NULL,
	PRIMARY KEY("return_item_id" AUTOINCREMENT),
	FOREIGN KEY("order_detail_id") REFERENCES "order_details"("order_detail_id"),
	FOREIGN KEY("return_id") REFERENCES "returns"("return_id") ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS "returns" (
	"return_id"	INTEGER,
	"order_id"	INTEGER NOT NULL,
	"reason"	TEXT NOT NULL,
	"details"	TEXT,
	"request_date"	TEXT DEFAULT CURRENT_TIMESTAMP,
	"return_status"	TEXT DEFAULT 'Pending' CHECK("return_status" IN ('Pending', 'Approved', 'Rejected')),
	PRIMARY KEY("return_id" AUTOINCREMENT),
	FOREIGN KEY("order_id") REFERENCES "orders"("order_id") ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS "users" (
	"user_id"	INTEGER,
	"email"	TEXT NOT NULL UNIQUE,
	"password"	TEXT NOT NULL,
	"last_login"	TEXT,
	"role"	TEXT NOT NULL CHECK("role" IN ('Admin', 'Customer')),
	"first_name"	TEXT NOT NULL DEFAULT '',
	"last_name"	TEXT NOT NULL DEFAULT '',
	PRIMARY KEY("user_id" AUTOINCREMENT)
);
INSERT INTO "admins" VALUES (1);
INSERT INTO "users" VALUES (1,'test@example.com','123',NULL,'Admin','Karen','Karen');
COMMIT;
