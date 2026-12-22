# MiniBank — Digital Banking System

A full-stack simulated digital banking application built with **Java 21 (Spring Boot)**, **MySQL**, and **ReactJS (Vite)** following a clean **MVC + Service + Repository** architecture.

---

## Key Features

### Customer Portal (`/`)
- **Authentication & Registration:** JWT-based login/logout; account registration with a mandatory 6-digit PIN and Citizen ID (`citizenId`) to link multiple bank accounts under one identity.
- **PIN-Protected Dashboard:** Account numbers, balances, and notification details are masked by default and unlocked via PIN verification. Includes internal QR payload generation.
- **Internal Transfers & Beneficiaries:** 24/7 internal transfer with bank autocomplete, recipient verification, QR payload parsing, saved beneficiary contacts, `Idempotency-Key` deduplication, and `Pessimistic Locking` (`SELECT ... FOR UPDATE`) to prevent race conditions and deadlocks.
- **Simulated Top-Up & Transaction History:** Submit top-up requests (`PENDING`) and track full transaction history.
- **Savings (Read-Only):** View active/settled/cancelled savings accounts and reference interest rates.
- **Telco & Data Top-Up + Vouchers:** Pay for mobile/data packages using claimed promotional vouchers.
- **Notifications & Profile:** View balance-change and system-wide announcements; unlock Profile via PIN to edit personal info, change password, manage per-account PINs, or close an account (`balance == 0`).

### Administrator Portal (`/admin`)
- **Customer & Savings Management (by Citizen ID):** Search customers by `citizenId` to open, settle, or cancel savings accounts on their behalf, or close accounts with owner PIN verification.
- **Top-Up Approval:** Confirm or reject customer top-up requests.
- **System-Wide Broadcast Notifications:** Send maintenance, upgrade, or promotional announcements to all customer accounts.
- **Audit Logs:** Immutable tracking of sensitive administrative actions.

---

## Project Structure

```text
BankMini/
├── backend/                 # Spring Boot 3.3 + Java 21 + MySQL
│   ├── src/main/java/com/minibank/
│   │   ├── config/          # SecurityConfig, GlobalExceptionHandler, DataInitializer
│   │   ├── controller/      # REST Controllers (41 endpoints)
│   │   ├── dto/             # Request/Response DTOs
│   │   ├── entity/          # 15 JPA Entities mapped to MySQL tables
│   │   ├── repository/      # Spring Data JPA Repositories
│   │   ├── security/        # JWT Filter & Utility
│   │   └── service/         # Business Logic & @Transactional Services
│   └── .env.example
├── frontend/                # ReactJS + Vite + React Router + Axios
│   ├── src/
│   │   ├── api/             # Axios client with JWT interceptor
│   │   ├── components/      # Reusable components (PinBox)
│   │   └── pages/           # Customer & Admin pages
│   └── .env.example
└── Mini_Bank_First.docx     # System Analysis & Design Documentation
```

---

## Prerequisites

- **Java:** JDK 21
- **Maven:** 3.8+
- **Node.js:** 18+ (with `npm`)
- **Database:** MySQL 8.0+ running on port `3306`

---

## Getting Started (Local Setup)

### 1. Start the Backend (Spring Boot)

```bash
cd backend
cp .env.example .env
```

Update `backend/.env` with your local MySQL credentials (e.g., `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT=8081`). Then run:

```bash
mvn spring-boot:run
```

> On first startup, Hibernate automatically creates the `minibank` database and 15 tables, and `DataInitializer` seeds demo accounts, savings products, telco packages, and vouchers.

Backend will be available at: `http://localhost:8081`

### 2. Start the Frontend (ReactJS)

Open a new terminal tab:

```bash
cd frontend
cp .env.example .env
```

Ensure `frontend/.env` points to your backend port:

```env
VITE_API_BASE_URL=http://localhost:8081/api
```

Install dependencies and start the development server:

```bash
npm install
npm run dev
```

Frontend will be available at: `http://localhost:5173`

---

## Demo Accounts

| Role | Username | Password | Default PIN | Citizen ID | Account Number | Initial Balance |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` | `123456` | `001090000000` | — | — |
| **Customer 1** | `customer1` | `123456` | `123456` | `001203000001` | `MB10000001` | 10,000,000 VND |
| **Customer 2** | `customer2` | `123456` | `123456` | `001203000002` | `MB10000002` | 5,000,000 VND |
