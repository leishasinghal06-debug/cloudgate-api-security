# API Gateway Security — Cloud Gateway Design

> A production-ready API Access Control and Security system built using Java Spring Boot, deployed on AWS Mumbai Region, featuring JWT authentication, Role-Based Access Control, multiple load balancing algorithms, traffic management with circuit breaker pattern, and a real-time monitoring dashboard.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Architecture](#architecture)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Security Layers](#security-layers)
- [Load Balancing Algorithms](#load-balancing-algorithms)
- [API Endpoints](#api-endpoints)
- [Installation & Setup](#installation--setup)
- [Dashboard](#dashboard)
- [Project Structure](#project-structure)
- [Author](#author)

---

## Project Overview

Modern applications rely heavily on APIs, but unsecured APIs are one of the biggest vulnerabilities in software systems. According to OWASP, broken authentication and improper access control are among the top API security threats.

This project implements a **Cloud API Gateway** that acts as a single secure entry point for all API traffic. Every incoming request passes through multiple security checks before reaching the backend services — ensuring only authenticated, authorized, and rate-limited requests are processed.

The system is built on **AWS Mumbai Region (ap-south-1)** using **Java Spring Boot** for the backend, with a clean interactive dashboard for real-time monitoring.

---

## Architecture

```
Client (Web / Mobile / External Service)
           |
           | HTTPS Request
           v
+---------------------------+
|     AWS API Gateway       |  <-- Single Entry Point
|     CloudGate System      |
+---------------------------+
           |
    +------+------+
    |  Security   |
    |  Pipeline   |
    +------+------+
           |
  +--------+--------+
  |                 |
  v                 v
Check 1          Check 2
TLS 1.3          JWT Token
Encryption       Verification
  |                 |
  v                 v
Check 3          Check 4
RBAC             Rate Limiting
Authorization    100 req/min
  |                 |
  v                 v
Check 5          Check 6
Input            CloudWatch
Validation       Logging
  |
  v
+---------------------------+
|     Load Balancer         |
|  Round Robin / Least      |
|  Connections / Health     |
+---------------------------+
  |          |          |
  v          v          v
Server 1   Server 2   Server 3
ap-south   ap-south   ap-south
  -1a        -1b        -1c
```

---

## Features

### Security
- JWT (JSON Web Token) authentication with HS384 signing algorithm
- Role-Based Access Control (RBAC) with Admin and User roles
- Token expiry management (1 hour expiry)
- 401 Unauthorized for missing/invalid tokens
- 403 Forbidden for insufficient role permissions
- 429 Too Many Requests for rate limit violations
- TLS 1.3 encryption for all traffic in transit
- Input validation to prevent SQL injection and XSS attacks

### Load Balancing
- **Round Robin** — Distributes requests equally across all healthy servers in rotation
- **Least Connections** — Routes to the server with the minimum active connections, preventing overload
- **Health Check Based** — Monitors server response times and routes to the fastest available server
- Automatic failover when a server goes offline
- Server weight configuration for heterogeneous environments

### Traffic Management
- Circuit Breaker pattern with three states — CLOSED, HALF-OPEN, OPEN
- Rate limiting at 100 requests per minute per user
- Automatic throttling under high traffic conditions
- Traffic level monitoring — LOW, MEDIUM, HIGH, CRITICAL
- Real-time request counting and connection tracking

### Monitoring
- Real-time request logs with timestamp, method, path, status code
- Server health scoring (0–10 scale)
- Response time tracking per server
- Active connection monitoring
- CloudWatch-style logging interface

---

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot 3.5 |
| Security | Spring Security, JWT (jjwt 0.12.3) |
| Build Tool | Maven |
| Cloud | AWS Elastic Beanstalk, Mumbai Region |
| Frontend | HTML5, CSS3, JavaScript |
| API Testing | Postman |
| Logging | Spring Boot Logging, CloudWatch |

---

## Security Layers

| Layer | Name | Description |
|-------|------|-------------|
| L1 | TLS 1.3 Encryption | All traffic encrypted end-to-end |
| L2 | JWT Authentication | Token verified on every request |
| L3 | RBAC Authorization | Role-based access control |
| L4 | Rate Limiting | 100 requests per minute per user |
| L5 | Input Validation | SQL injection and XSS prevention |
| L6 | CloudWatch Logging | All requests logged to AWS CloudWatch |

---

## Load Balancing Algorithms

### Round Robin
Requests are distributed equally across all healthy servers in a rotating sequence. Best for servers with equal capacity.
```
Request 1 → Server 1
Request 2 → Server 2
Request 3 → Server 3
Request 4 → Server 1 (repeats)
```

### Least Connections
Routes each new request to the server with the fewest active connections. Best for varying request processing times.
```
Server 1 — 80 connections
Server 2 — 20 connections  ← selected
Server 3 — 60 connections
```

### Health Check Based
Monitors server response time every cycle and routes to the fastest responding server. Automatically removes unhealthy servers.
```
Server 1 — 180ms
Server 2 — 45ms  ← selected (fastest)
Server 3 — 120ms
```

---

## API Endpoints

### Public Endpoints (No authentication required)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/public/health | System health check |
| GET | /api/public/security-info | Security layer information |
| POST | /api/auth/login | Login and get JWT token |
| POST | /api/auth/validate | Validate a JWT token |

### User Endpoints (Requires USER or ADMIN role)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/user/profile | Get user profile |

### Admin Endpoints (Requires ADMIN role only)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/admin/dashboard | Admin dashboard data |

### Gateway Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/gateway/cluster | Cluster status |
| GET | /api/gateway/traffic | Traffic management status |
| GET | /api/gateway/health-report | Server health report |
| GET | /api/gateway/route/round-robin | Route via Round Robin |
| GET | /api/gateway/route/least-connections | Route via Least Connections |
| GET | /api/gateway/route/health-check | Route via Health Check |
| GET | /api/gateway/server/{id}/toggle | Toggle server online/offline |

---

## Installation & Setup

### Prerequisites
- Java 21 or higher
- Maven (included via mvnw)

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/api-gateway-security-cloud.git
cd api-gateway-security-cloud
```

**2. Run the application**
```bash
./mvnw spring-boot:run
```
On Windows:
```bash
.\mvnw.cmd spring-boot:run
```

**3. Access the API**
```
http://localhost:8080/api/public/health
```

**4. Login credentials**
```
Admin: username=admin, password=admin123
User:  username=user,  password=user123
```

**5. Open the Dashboard**

Open `dashboard.html` in your browser.

---

## Dashboard

The interactive dashboard provides:

- **Welcome Page** — Project overview and entry point
- **Login Page** — JWT token generation with role selection
- **Load Balancing Tab** — Algorithm selection, server status, health report
- **API Tester Tab** — Test all endpoints with one click
- **Traffic Tab** — Circuit breaker and rate limit monitoring
- **Security Tab** — Security layers and RBAC role matrix
- **Live Logs Tab** — Real-time CloudWatch-style request logs

---

## Project Structure

```
api-security/
├── src/
│   └── main/
│       └── java/
│           └── com/cloudgate/apisecurity/
│               ├── ApiSecurityApplication.java
│               ├── config/
│               │   └── SecurityConfig.java
│               ├── controller/
│               │   ├── ApiController.java
│               │   ├── AuthController.java
│               │   └── GatewayController.java
│               ├── filter/
│               │   └── RateLimitFilter.java
│               ├── model/
│               │   └── ApiResponse.java
│               ├── security/
│               │   └── JwtUtil.java
│               └── service/
│                   └── LoadBalancerService.java
├── dashboard.html
├── pom.xml
└── README.md
```

---

## RBAC Role Matrix

| Endpoint | Public | User | Admin |
|----------|--------|------|-------|
| /api/public/* | Yes | Yes | Yes |
| /api/user/* | No | Yes | Yes |
| /api/admin/* | No | No | Yes |
| /api/gateway/* | Yes | Yes | Yes |
| /api/auth/* | Yes | Yes | Yes |

---

## Author

**Leisha Singhal**
NTCC Industry Project
AWS Mumbai Region — ap-south-1

---

## Keywords

`api-security` `jwt` `spring-boot` `aws` `load-balancing` `rate-limiting` `rbac` `circuit-breaker` `cloud-gateway` `java` `spring-security` `api-gateway` `microservices` `ntcc`
