
# -Corporate-Banking-Client-Credit-Management-System
The Corporate Banking Client &amp; Credit Management System digitizes client onboarding and credit request workflows for Relationship Managers and Analysts. It replaces manual spreadsheets with automated tracking, dashboards, and audit trails, enabling faster approvals, fewer errors, and stronger compliance oversight.

# Corporate Banking Client & Credit Management System

A full-stack enterprise application for managing corporate banking clients and credit requests, built with **Spring Boot**, **Angular 18**, and **MongoDB**.

## 🏗️ Architecture

- **Frontend**: Angular 18 with Angular Material UI
- **Backend**: Spring Boot 3.2.1 with MongoDB
- **Database**: MongoDB 7.0
- **Authentication**: JWT-based authentication with role-based access control
- **Containerization**: Docker & Docker Compose

## 🎯 Features

### Authentication & Authorization
- JWT-based secure authentication
- Role-based access control (Admin, Relationship Manager, Analyst)
- Protected routes with Angular guards
- BCrypt password encryption

### Relationship Manager Features
- Onboard corporate clients
- Manage client profiles (create, edit, view)
- Search and filter clients by name/industry
- Submit credit requests for clients
- View own submitted credit requests

### Analyst Features
- Review all credit requests
- Approve/reject credit requests
- Add remarks to credit decisions

### Admin Features
- Create new users (Admin, RM, Analyst)
- Manage user accounts
- Activate/deactivate users

## 🚀 Quick Start

### Prerequisites
- Docker and Docker Compose installed
- Ports 80, 8080, and 27017 available

### Running the Application

1. **Clone the repository**
```bash
git clone <repository-url>
cd corporate-banking-system
```

2. **Start all services**
```bash
docker-compose up --build
```

This will start:
- MongoDB on port 27017
- Spring Boot backend on port 8080
- Angular frontend on port 80

3. **Access the application**
- Frontend: http://localhost
- Backend API: http://localhost:8080/api

### Default Credentials

The application comes with pre-configured users:

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| Relationship Manager | rm1 | rm123 |
| Analyst | analyst1 | analyst123 |

## 📁 Project Structure

```
corporate-banking-system/
├── backend/                    # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/banking/
│   │   │   │   ├── config/           # Security & configuration
│   │   │   │   ├── controller/       # REST controllers
│   │   │   │   ├── dto/              # Data transfer objects
│   │   │   │   ├── exception/        # Exception handling
│   │   │   │   ├── model/            # MongoDB entities
│   │   │   │   ├── repository/       # MongoDB repositories
│   │   │   │   ├── security/         # JWT & authentication
│   │   │   │   └── service/          # Business logic
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/                     # Unit tests
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/                   # Angular 18 frontend
│   ├── src/
│   │   ├── app/
│   │   │   ├── core/
│   │   │   │   ├── guards/           # Auth & role guards
│   │   │   │   ├── interceptors/     # HTTP interceptors
│   │   │   │   ├── models/           # TypeScript interfaces
│   │   │   │   └── services/         # API services
│   │   │   ├── features/
│   │   │   │   ├── admin/            # Admin module
│   │   │   │   ├── analyst/          # Analyst module
│   │   │   │   ├── auth/             # Login module
│   │   │   │   └── rm/               # RM module
│   │   │   └── app.routes.ts
│   │   └── environments/
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── angular.json
│   └── package.json
│
├── docker-compose.yml
├── mongo-init.js
└── README.md
```

## 🔧 Development Setup

### Backend Development

```bash
cd backend
./mvnw spring-boot:run
```

The backend will start on http://localhost:8080

### Frontend Development

```bash
cd frontend
npm install
npm start
```

The frontend will start on http://localhost:4200

## 🧪 Testing

### Backend Tests

```bash
cd backend
./mvnw test
./mvnw jacoco:report
```

Coverage reports are generated in `target/site/jacoco/index.html`

### Frontend Tests

```bash
cd frontend
npm test
npm run test:coverage
```

Coverage reports are generated in `coverage/index.html`

## 📊 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - Register new user (Admin only)
- `GET /api/auth/me` - Get current user

### Client Management
- `POST /api/rm/clients` - Create client (RM only)
- `GET /api/clients` - Get all clients
- `GET /api/clients/{id}` - Get client by ID
- `PUT /api/clients/{id}` - Update client (RM only)

### Credit Requests
- `POST /api/credit-requests` - Create credit request (RM only)
- `GET /api/credit-requests` - Get credit requests
- `GET /api/credit-requests/{id}` - Get credit request by ID
- `PUT /api/credit-requests/{id}` - Update status (Analyst only)

### Admin
- `GET /api/admin/users` - Get all users
- `GET /api/admin/users/{id}` - Get user by ID
- `PUT /api/admin/users/{id}/status` - Update user status

## 🔐 Security Features

- JWT token-based authentication
- BCrypt password hashing
- Role-based access control (RBAC)
- CORS configuration
- Protected API endpoints
- HTTP-only cookies recommended for production
- Input validation on all endpoints

## 📦 Technologies Used

### Backend
- Spring Boot 3.2.1
- Spring Security
- Spring Data MongoDB
- JWT (jjwt 0.12.3)
- Lombok
- JUnit 5 & Mockito
- JaCoCo

### Frontend
- Angular 18
- Angular Material
- RxJS
- TypeScript 5.5
- Jasmine & Karma

### DevOps
- Docker
- Docker Compose
- Nginx
- MongoDB 7.0

## 🐛 Troubleshooting

### MongoDB Connection Issues
If the backend fails to connect to MongoDB:
```bash
docker-compose down -v
docker-compose up --build
```

### Port Conflicts
If ports are already in use, modify `docker-compose.yml`:
```yaml
ports:
  - "8081:8080"  # Change backend port
  - "4200:80"    # Change frontend port
```

### Frontend Not Loading
1. Check if all containers are running: `docker-compose ps`
2. Check backend health: `curl http://localhost:8080/api/auth/login`
3. Check logs: `docker-compose logs frontend`

## 📝 Environment Variables

### Backend
- `MONGODB_HOST` - MongoDB host (default: localhost)
- `MONGODB_PORT` - MongoDB port (default: 27017)
- `MONGODB_DATABASE` - Database name (default: corporate_banking)
- `JWT_SECRET` - JWT signing key
- `JWT_EXPIRATION` - Token expiration time (default: 86400000ms)

### Frontend
- `API_URL` - Backend API URL (configured in environment files)

## 🚢 Production Deployment

### Build for Production

```bash
# Build backend
cd backend
./mvnw clean package -DskipTests

# Build frontend
cd frontend
npm run build
```

### Security Recommendations for Production
1. Change default JWT secret
2. Use strong MongoDB credentials
3. Enable HTTPS/TLS
4. Configure proper CORS origins
5. Implement rate limiting
6. Enable MongoDB authentication
7. Use environment-specific configurations
8. Implement proper logging and monitoring

## 📄 License

This project is for educational purposes.

## 👥 Contributors

Capstone Project - Corporate Banking System

## 📞 Support

For issues and questions, please create an issue in the repository.
```

```.gitignore file=".gitignore"
# IDE
.idea/
.vscode/
*.iml
*.iws
*.ipr

# OS
.DS_Store
Thumbs.db

# Docker
.env

# Logs
*.log

# Build artifacts
target/
dist/
node_modules/

# Database
*.db
data/

