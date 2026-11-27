# E-Shop Management System & Admin Dashboard

A Java desktop e-commerce and inventory management application built with **Java Swing**, **JDBC**, and **MySQL**. The system provides role-based interfaces for customers and administrators,
complete with authentication, product browsing, cart management, and administrative reporting.

## Key Features
- **Authentication & Session Management:** Landing page, user registration (`SignupPage`), login (`LoginPage`), and session tracking (`SessionManager`).
- **Customer Dashboard (`UserDashboard`):** Browse products, view product cards (`ProductDisplayPanel`), manage shopping cart items, and track account balance.
- **Admin Dashboard (`AdminDashboard`):** Manage store products, monitor inventory and orders, and export product reports (`PRODUCTS_report.csv`).
- **Database Integration (`DBConnection`):** Connects directly to a MySQL database (`eshop_db`) via JDBC using the included SQL schema (`eshop_db (1).sql`).

## Tech Stack
- **Language & GUI:** Java, Java Swing (`javax.swing`, `java.awt`)
- **Database & Connectivity:** MySQL, JDBC (`com.mysql.cj.jdbc.Driver`)
- **Project Build:** Apache Ant / NetBeans (`build.xml`, `nbproject/`)

## Project Structure
- `src/Main/` — Application entry point
- `src/AuthFrame/` — Landing, login, signup, header navigation, and session management
- `src/AdminDashboard/` — Administrator management panels and reporting
- `src/UserDashboard/` — Customer shopping and dashboard views
- `src/DBConnection/` — MySQL JDBC database connection handler (`DBConnection.java`)
- `eshop_db (1).sql` — MySQL database schema and initial data

## How to Run Locally

### 1. Set Up the MySQL Database
1. Start your local MySQL server (e.g., XAMPP, WAMP, or MySQL Workbench).
2. Create a database named `eshop_db`.
3. Import `eshop_db (1).sql` into `eshop_db`.
4. Update database credentials in `src/DBConnection/DBConnection.java` if your MySQL username or password differs from `root` / `""`.

### 2. Build and Run the Application
1. Open the `e-shop` folder in **NetBeans**, **IntelliJ IDEA**, or **VS Code** (with Java Extension Pack).
2. Ensure the **MySQL Connector/J** (`.jar`) library is added to the project classpath.
3. Run the main class inside `src/Main/`.
