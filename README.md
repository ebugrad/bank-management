# 🏦 Java Swing Bank Management System

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Swing-blue?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

A robust, **Multi-threaded** desktop banking application developed using **Java Swing**. This project features a secure backend implementation and a modern "Dark Mode" user interface.

It is designed to demonstrate **Object-Oriented Programming (OOP)**, **Concurrency patterns**, and modern GUI design principles in Java without relying on external database frameworks.

---

## 📸 Screenshots

|              Login Screen               |                  Dashboard                  | Admin Panel |                 Login Selection                  |            Registration Screen            | 
|:---------------------------------------:|:-------------------------------------------:|:---:|:------------------------------------------------:|:-----------------------------------------:|
| [Login](screenshots/CustomerAccess.png) | [Dashboard](screenshots/DashboardPanel.png) | [Admin](screenshots/AdminPanel.png) | [Selection](screenshots/LoginSelectionPanel.png) | [Register](screenshots/RegisterPanel.png) |


---

## 🚀 Features

### 🔐 Security & Data Integrity
*   **Secure Authentication:** User PINs are **never** stored in plain text. They are hashed using **SHA-256** with a randomly generated **Salt**.
*   **Thread-Safety:** Data consistency across multiple threads is ensured using the **Monitor Pattern** and `ConcurrentHashMap`.
*   **Deadlock Protection:** A **Lock Ordering** algorithm is implemented in the money transfer logic to prevent deadlocks when two accounts transfer money simultaneously.
*   **Persistence:** All user data and transaction history are serialized and saved locally to a file (`bank_data.dat`).

### 💻 User Interface (GUI)
*   **Modern Dark Theme:** A consistent look and feel provided by a custom `StyleTheme` utility class.
*   **Asynchronous Operations:** Heavy tasks (Registration, Deletion, Transfers) are executed in the background using **SwingWorker** to prevent the UI from freezing.
*   **CardLayout Navigation:** Smooth transitions between screens (Login, Dashboard, Admin, Register).

### 🛠 Functionalities
*   **Customer Panel:**
    *   View Current Balance.
    *   Deposit & Withdraw Money.
    *   Transfer funds to other accounts (Thread-safe).
    *   View Transaction History.
*   **Admin Panel:**
    *   List all registered users.
    *   Delete users (Asynchronous background task).

---

## 🏗 Architecture

The project follows an **MVC-like (Model-View-Controller)** separation of concerns:

1.  **Model (`model` package):**
    *   `User.java`: Represents the customer and business logic. Protected by `synchronized` blocks.
2.  **Service (`service` package):**
    *   `BankService.java`: The core logic hub. Handles database (Map) management, File I/O, and transfer synchronization.
3.  **View (`view` package):**
    *   Contains all Swing components. Delegates user actions to the `BankService`.
4.  **Utils (`utils` package):**
    *   `StyleTheme.java`: Factory methods for UI components (Buttons, TextFields) to ensure design consistency.

---

## ⚙️ Setup and Execution

### Requirements
*   **Java Development Kit (JDK):** Version 17 or higher.

### Installation & Run

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/ebugrad/bank-management.git]
    cd bank-management
    ```

2.  **Compile the source code:**
    ```bash
    # Create a bin directory for compiled classes
    mkdir bin
    
    # Compile all Java files (Linux/Mac)
    javac -d bin src/**/*.java
    
    # Windows (PowerShell)
    Get-ChildItem -Recurse -Filter *.java | ForEach-Object { javac -d bin $_.FullName }
    ```

3.  **Run the application:**
    ```bash
    java -cp bin BankApp
    ```

---  

## 🔑 Default Credentials

The application automatically creates demo data upon the first launch for testing purposes.

| Role | ID / Account No | Password / PIN | Permissions |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `1234` | View users, Delete users |
| **Customer** | `1234` | `0000` | Transfer, Deposit, Withdraw |

> **Note:** The demo customer account starts with an initial balance of **$5000.00**.

---

## 🤝 Contribution

This project is for educational purposes. Feel free to fork the repository and submit Pull Requests for improvements (e.g., Database integration, Interest calculation, Receipt generation).

1.  Fork the Project
2.  Create your Feature Branch (`git checkout -b feature/AdditionalFeature`)
3.  Commit your Changes (`git commit -m 'Add some Feature'`)
4.  Push to the Branch (`git push origin feature/AdditionalFeature`)
5.  Open a Pull Request

---

## 📄 License

This project is licensed under the **MIT License**.