# E-Commerce Orders Management System

A JavaFX desktop application for managing customer orders within a modular e-commerce marketplace.
Design made in Figma.

> **Academic Project** — Developed as part of the NC1605 Group Project module at Brunel University London. The full system is composed of seven independent components built by different team members. **I was responsible for the Orders module**, covering everything from UI design through to database logic and PDF invoice generation.

![Java](https://img.shields.io/badge/Java-21-orange) ![JavaFX](https://img.shields.io/badge/JavaFX-21-blue) ![SQLite](https://img.shields.io/badge/SQLite-3.49-green) ![Maven](https://img.shields.io/badge/Maven-Build-red)

<br>

<p align="center">
  <img src="docs/screenshots/user-flow.png" alt="Conceptual User Flow" width="90%"/>
</p>

> *The image above shows the conceptual Figma design for the complete system. Due to time constraints, not all screens and sub-components were fully implemented — see [Future Improvements](#future-improvements) for what would be completed given more time.*
(Figma - Design User Flow)
## What It Does

The system lets administrators and customers manage the full order lifecycle through a polished dark/light themed interface made in figma and ported into FXML using JavaFX:

- **Sign in** with role-based authentication (Admin vs Customer) that routes each user to their appropriate dashboard
- **Browse products** on a filterable card grid with category, price range, and text search — add items to a draft order
- **Finalize orders** by selecting a customer (live search-as-you-type), adjusting quantities, and confirming checkout
- **View & manage orders** in a paginated, sortable table with status badges, date/status filters, and full-text search
- **Drill into order details** to see line items, delete products, message the customer, or initiate returns/cancellations
- **Automatic status simulation** via a background scheduler that progresses orders through Processing → Shipped → Delivered
- **PDF invoice generation** on every successful order using Apache PDFBox

## Architecture & Technical Highlights

The project follows an **MVC + DAO** architecture with clear separation of concerns:

```
src/main/java/com/mohammadkalaf/
├── models/          # Domain objects (User, Admin, Customer, Order, Product, ReturnRequest...)
├── dao/             # Data Access layer — all SQL lives here (OrderDAO, UserDAO, ProductDAO...)
├── controllers/     # JavaFX FXML controllers for each view
├── utils/           # Singletons & helpers (DatabaseConnection, ThemeManager, UserSession, InvoiceGenerator)
└── exceptions/      # Custom business exceptions (InsufficientStockException)
```

**Key design decisions:**

- **OOP & Polymorphism** — `User` is abstract; `Admin` and `Customer` override `getDashboardView()` so the sign-in controller routes dynamically without if/else chains
- **Singleton pattern** — `DatabaseConnection` and `UserSession` ensure a single shared state across the application
- **Transactional integrity** — `OrderDAO.placeOrder()` and `ReturnsDAO.submitReturnRequest()` use manual `commit`/`rollback` to guarantee atomicity
- **Dark/Light theming** — `ThemeManager` persists preference via `java.util.prefs` and swaps CSS at the Scene root level, including styled alert dialogs
- **Multithreaded simulation** — `OrderStatusSimulator` runs a daemon `ScheduledExecutorService` to auto-progress order statuses on a timer
- **Custom font pipeline** — `FontLoader` dynamically loads 54 Inter font variants and auto-generates a CSS file for SceneBuilder compatibility

## Tech Stack

| Layer | Technology |
|---|---|
| Design Tool | Figma (wireframes & prototyping) |
| Language | Java 21 |
| UI Framework | JavaFX 21 + FXML + CSS |
| Database | SQLite 3.49 (via JDBC) |
| PDF Generation | Apache PDFBox 2.0 |
| Build Tool | Maven |

## Database Schema

Seven normalised tables with foreign key constraints and `ON DELETE CASCADE`:

`users` → `admins` / `customers` → `orders` → `order_details` → `returns` → `return_items` + `products`

The full schema is in [`orders_system.db.sql`](orders_system.db.sql).

## Getting Started

### Prerequisites
- **Java 21+** (JDK)
- **Maven 3.8+**

### Run
```bash
git clone https://github.com/YOUR_USERNAME/ecommerce-orders-javafx.git
cd ecommerce-orders-javafx
mvn clean javafx:run
```

### Default Login
| Role | Email | Password |
|---|---|---|
| Admin | test@example.com | 123 |

## Screenshots

> *Screenshots can be added to `docs/screenshots/` — see the Figma user flow above for the full UI overview.*

## My Contribution

As the **Orders component owner** in a team of seven, I designed and implemented:

- Complete database schema for orders, order details, returns, and return items
- All FXML layouts and CSS styling (dark + light themes) for the orders workflow
- Full DAO layer with parameterised queries, batch inserts, and transaction management
- Product browsing interface with dynamic filtering for the order creation flow
- Role-based authentication system with polymorphic dashboard routing
- PDF invoice generation pipeline
- Background order status simulation using Java concurrency

## Future Improvements

With additional development time, the following would bring the implementation in line with the original Figma design:

- **Customer-facing dashboard** — build out `CustomerOrdersDashboard.fxml` so customers can browse and place orders from their own view
- **Full return/cancellation workflow** — the DAO and models are in place (`ReturnsDAO`, `ReturnRequest`, `ReturnItem`); the UI forms for submitting and approving returns need to be wired up
- **Stock validation at checkout** — enforce inventory checks before confirming an order (the custom `InsufficientStockException` is already scaffolded)
- **Change Order Status dialog** — admin modal for manually transitioning order statuses, as shown in the Figma design
- **Shopping basket view** — a dedicated basket/cart screen matching the conceptual design
- **JUnit test coverage** for DAO methods and business logic
- **Password hashing** — currently stored in plaintext for prototype purposes

## License

Academic project — not licensed for commercial use.
