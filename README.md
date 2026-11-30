# Online Shopping Management System (Hibernate ORM + MySQL)

A Java backend practice project demonstrating relational entity mappings and full **CRUD** (Create, Read, Update, Delete) operations using [Hibernate ORM](https://hibernate.org/orm/) and [MySQL](https://www.mysql.com/).

## Entities & Relationships
- **Customer** (`customers`) — One-to-One with `CustomerProfile`, One-to-Many with `CustomerAddress`, One-to-Many with `Orders`
- **CustomerProfile** (`customer_profiles`) — Profile details (`dateOfBirth`, `gender`, `membershipType`)
- **CustomerAddress** (`customer_addresses`) — Delivery/billing addresses linked to a customer
- **Orders** (`orders`) — One-to-One with `Payment`, Many-to-Many with `Product` via `order_products`
- **Product** (`products`) — Product catalog items (`productName`, `price`, `quantity`)
- **Payment** (`payments`) — Payment records (`amount`, `paymentMode`, `paymentDate`)

## Operations Demonstrated (`Main.java`)
- **Create:** Persists sample customer, profile, addresses, products, order, and payment records
- **Read:** Fetches persisted customer details along with associated profile, addresses, order, products, and payment
- **Update:** Updates an order's status (e.g., `CONFIRMED` to `SHIPPED`)
- **Delete:** Deletes a sample address record and verifies the updated state

## Setup & Configuration
1. Ensure MySQL server is running and update database credentials in `src/main/resources/hibernate.cfg.xml` (use a placeholder before committing secrets).
2. Hibernate is configured with `createDatabaseIfNotExist=true` and `hibernate.hbm2ddl.auto=update`.
