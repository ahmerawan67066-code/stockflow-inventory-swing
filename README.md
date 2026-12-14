# StockFlow — Inventory Management System

**StockFlow** is a desktop inventory and stock control application built with **Java**, **Java Swing / Java2D**, **JDBC**, and **MySQL**. It combines a dark glassmorphic interface over a real-time 3D wireframe backdrop with live KPI tracking, valuation analytics, low-stock alerts, CSV export, and an automatic **Local SQL Mode** fallback.

![Dashboard Overview](screenshots/02_dashboard_overview.png)

---

## Key Features

- **Real-Time 3D Animated Backdrop & Dark Glassmorphic UI** — Custom Java2D rendering featuring a perspective-projected 3D wave lattice, rotating wireframe cubes, connected 3D node mesh, and smoked-glass translucent cards.
- **Role-Based Sign-In & Live Connection Indicator** — Authenticates users against MySQL (`users` table) with a pulsing live status indicator and automatic **Local SQL Mode** fallback when MySQL is unavailable.
- **Animated KPI Summary Cards** — Smooth count-up metrics for **Total Products**, **Units in Stock**, **Inventory Value**, and **Reorder Alerts**.
- **Visual Analytics** — Animated horizontal category valuation bar chart and segmented donut ring chart for stock health (`In Stock`, `Low Stock`, `Critical`, `Out of Stock`).
- **Low-Stock Alert Workspace** — Dedicated navigation view with a live alert badge filtering all SKUs below the reorder threshold (`< 10` units).
- **Search, Multi-Filter & CRUD Modals** — Instant search-as-you-type across product names, IDs, and descriptions, category/status dropdown filters, validated Add/Edit modal with live stock-value preview, and double-click row editing.
- **CSV Export** — Export the currently filtered inventory catalog to a `.csv` file.

---

## Screenshots

| Sign-In Screen | Analytics & Valuation |
|---|---|
| ![Sign-In Screen](screenshots/01_login_screen.png) | ![Analytics View](screenshots/05_analytics_view.png) |

| Low Stock Alerts | Add / Edit Product Modal |
|---|---|
| ![Low Stock Alerts](screenshots/04_low_stock_alerts.png) | ![Edit Product Modal](screenshots/06_edit_product_modal.png) |

---

## Tech Stack

- **Language:** Java (JDK 17+ / 26 tested)
- **Desktop UI & Graphics:** Java Swing, AWT, Custom Java2D (`Graphics2D`, `SwingWorker`, `javax.swing.Timer`)
- **Database & Connectivity:** MySQL 8+, JDBC (`mysql-connector-j-9.5.0.jar`)
- **Architecture:** Layered `StockManagement` / `model` / `DAO` / `View`

---

## Project Structure

```text
├── database/
│   └── inventory_db.sql          # MySQL schema & sample seed data
├── lib/
│   └── mysql-connector-j-9.5.0.jar
├── screenshots/                  # Application UI screenshots
├── src/
│   ├── StockManagement/
│   │   └── Main.java             # Application entry point & Nimbus L&F setup
│   ├── model/
│   │   └── Product.java          # Product entity, valuation & status logic
│   ├── DAO/
│   │   ├── DatabaseConnection.java # JDBC connection via env vars / defaults
│   │   └── ProductDAO.java       # MySQL queries + Local SQL Mode fallback
│   └── View/
│       ├── UITheme.java          # Palette, glassmorphic cards, 3D background
│       ├── AnalyticsPanels.java  # Category valuation & stock health charts
│       ├── LoginFrame.java       # Sign-in window
│       ├── DashboardFrame.java   # Main workspace, sidebar, KPIs & catalog
│       └── AddEditProductDialog.java # Add/Edit product modal with live preview
└── .gitignore
```

---

## Database Setup (Optional)

StockFlow works out of the box in **Local SQL Mode** using its built-in in-memory dataset. To persist data in **MySQL**:

1. Start your MySQL server (e.g., MySQL 8.0 or XAMPP).
2. Import [`database/inventory_db.sql`](database/inventory_db.sql):
   ```sql
   SOURCE database/inventory_db.sql;
   ```
3. *(Optional)* Override default connection settings (`jdbc:mysql://localhost:3306/inventory_db`, user `root`, empty password) using environment variables:
   ```powershell
   $env:DB_URL = "jdbc:mysql://localhost:3306/inventory_db?connectTimeout=1500&socketTimeout=3000"
   $env:DB_USER = "your_mysql_user"
   $env:DB_PASSWORD = "your_mysql_password"
   ```

---

## Build & Run

### Windows (PowerShell)
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -encoding UTF-8 -d out -cp "lib\mysql-connector-j-9.5.0.jar" (Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "out;lib\mysql-connector-j-9.5.0.jar" StockManagement.Main
```

### macOS / Linux
```bash
mkdir -p out
javac -encoding UTF-8 -d out -cp "lib/mysql-connector-j-9.5.0.jar" $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j-9.5.0.jar" StockManagement.Main
```

---

## Default Local Credentials

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | Administrator |
| `staff` | `staff123` | Inventory Staff |
