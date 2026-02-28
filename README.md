# Energy Management System

Hey there! This is a distributed system I built to manage and monitor energy consumption across various smart devices. The project uses a microservices architecture to keep things scalable and modular.

## What's inside?
I've split the logic into several Spring Boot services that talk to each other through RabbitMQ and store data in PostgreSQL:
*   **User & Auth**: Handles registration, logins, and JWT-based security.
*   **Device Management**: Where you create and map smart devices to users.
*   **Monitoring & Alerts**: Consumes real-time data from a **Simulator**, calculates hourly usage, and triggers alerts if limits are hit.
*   **Smart Features**: Includes a chat service for support and a load balancer to handle incoming data efficiently.

The frontend is a clean React dashboard for both admins and regular users.

## Architecture at a glance

```mermaid
graph TD
    User[Browser] -->|API| Gateway[Nginx Gateway]
    Gateway --> UserService
    Gateway --> DeviceService
    Gateway --> AuthService
    Gateway --> MonitoringService
    
    Simulator -->|RabbitMQ| MonitoringService
    MonitoringService -->|Persistence| DB[(PostgreSQL)]
```

## Getting it running
Everything is containerized, so you just need Docker. 

1.  Fire up your terminal in the project root.
2.  Run:
    ```bash
    docker-compose up --build
    ```
3.  Give it a minute to pull images and start the databases.

## Quick Links
Once it's up, you can find everything here:
- **Dashboard**: [http://localhost:8090](http://localhost:8090)
- **RabbitMQ Admin**: [http://localhost:15672](http://localhost:15672) (guest/guest)

## How to use it
*   **Register/Login**: Head to the dashboard and create an account. 
*   **Admin Access**: If you want to see the admin features, you can set the `role` to `ADMIN` in the database.
*   **Monitoring**: Once you have a device assigned, the Simulator will start feeding data, and you'll see real-time updates on your dashboard.

