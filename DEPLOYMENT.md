# Deployment Guide

## Development Environment Setup

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- PostgreSQL 14+
- Git

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd poc-saas
   ```

2. **Configure the database**
   ```bash
   # Create PostgreSQL database
   psql -U postgres -c "CREATE DATABASE saas_platform;"
   ```

3. **Update application properties**
   ```bash
   # Edit src/main/resources/application.properties
   # Update database connection details
   # Change jwt.secret to a secure value
   ```

4. **Build the project**
   ```bash
   mvn clean install
   ```

5. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

6. **Access the application**
   - API: http://localhost:8080/api
   - Swagger UI: http://localhost:8080/api/swagger-ui.html
   - API Docs: http://localhost:8080/api/v3/api-docs

## Production Deployment

### Using Docker

1. **Create a Dockerfile**
   ```dockerfile
   FROM openjdk:17-jdk-slim
   COPY target/saas-platform-1.0.0.jar app.jar
   ENTRYPOINT ["java", "-jar", "/app.jar"]
   ```

2. **Build Docker image**
   ```bash
   mvn clean package
   docker build -t saas-platform:1.0.0 .
   ```

3. **Run Docker container**
   ```bash
   docker run -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/saas_platform \
             -e SPRING_DATASOURCE_USERNAME=postgres \
             -e SPRING_DATASOURCE_PASSWORD=postgres_password \
             -e JWT_SECRET=your-secure-secret-key \
             -p 8080:8080 \
             saas-platform:1.0.0
   ```

### Using Docker Compose

1. **Create docker-compose.yml**
   ```yaml
   version: '3.8'
   services:
     postgres:
       image: postgres:15-alpine
       environment:
         POSTGRES_USER: postgres
         POSTGRES_PASSWORD: postgres_password
         POSTGRES_DB: saas_platform
       ports:
         - "5432:5432"
       volumes:
         - postgres_data:/var/lib/postgresql/data

     saas-platform:
       build: .
       environment:
         SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/saas_platform
         SPRING_DATASOURCE_USERNAME: postgres
         SPRING_DATASOURCE_PASSWORD: postgres_password
         JWT_SECRET: your-secure-secret-key
       ports:
         - "8080:8080"
       depends_on:
         - postgres

   volumes:
     postgres_data:
   ```

2. **Start the application**
   ```bash
   docker-compose up -d
   ```

3. **Stop the application**
   ```bash
   docker-compose down
   ```

### Using Kubernetes

1. **Create ConfigMap for application properties**
   ```yaml
   apiVersion: v1
   kind: ConfigMap
   metadata:
     name: saas-platform-config
   data:
     application.properties: |
       spring.application.name=saas-platform
       spring.datasource.url=jdbc:postgresql://postgres-service:5432/saas_platform
       spring.datasource.username=postgres
       spring.datasource.password=${DB_PASSWORD}
       jwt.secret=${JWT_SECRET}
   ```

2. **Create Deployment**
   ```yaml
   apiVersion: apps/v1
   kind: Deployment
   metadata:
     name: saas-platform
   spec:
     replicas: 2
     selector:
       matchLabels:
         app: saas-platform
     template:
       metadata:
         labels:
           app: saas-platform
       spec:
         containers:
         - name: saas-platform
           image: saas-platform:1.0.0
           ports:
           - containerPort: 8080
           env:
           - name: DB_PASSWORD
             valueFrom:
               secretKeyRef:
                 name: db-secret
                 key: password
           - name: JWT_SECRET
             valueFrom:
               secretKeyRef:
                 name: jwt-secret
                 key: secret
   ```

3. **Create Service**
   ```yaml
   apiVersion: v1
   kind: Service
   metadata:
     name: saas-platform-service
   spec:
     type: LoadBalancer
     selector:
       app: saas-platform
     ports:
     - protocol: TCP
       port: 80
       targetPort: 8080
   ```

## Environment Variables

| Variable | Description | Example |
|----------|-------------|---------|
| SPRING_DATASOURCE_URL | Database connection URL | jdbc:postgresql://localhost:5432/saas_platform |
| SPRING_DATASOURCE_USERNAME | Database username | postgres |
| SPRING_DATASOURCE_PASSWORD | Database password | secure_password |
| JWT_SECRET | JWT signing secret | your-256-bit-secure-key |
| JWT_EXPIRATION | Token expiration in ms | 86400000 |
| SERVER_PORT | Application port | 8080 |
| LOGGING_LEVEL_ROOT | Root log level | INFO |

## Database Backup & Recovery

### Backup PostgreSQL database
```bash
pg_dump -h localhost -U postgres -d saas_platform > backup.sql
```

### Restore PostgreSQL database
```bash
psql -h localhost -U postgres -d saas_platform < backup.sql
```

## Monitoring

### Health Check
```bash
curl http://localhost:8080/api/actuator/health
```

### Application Metrics
```bash
curl http://localhost:8080/api/actuator/metrics
```

## Troubleshooting

### Issue: Database connection refused
- Ensure PostgreSQL is running
- Check connection credentials in application.properties
- Verify database exists

### Issue: Out of memory
- Increase JVM heap size: `-Xmx2g`
- Monitor tenant schema size
- Archive old files

### Issue: Slow query performance
- Add database indexes
- Implement query caching
- Consider partitioning large tables

## Security Checklist

- [ ] Change default JWT secret
- [ ] Enable HTTPS/SSL
- [ ] Configure firewall rules
- [ ] Set up database encryption
- [ ] Enable audit logging
- [ ] Implement rate limiting
- [ ] Set up monitoring and alerts
- [ ] Regular security updates
- [ ] Backup strategy in place
- [ ] Disaster recovery plan

## Performance Tuning

### Database Optimization
- Create indexes on frequently queried columns
- Use connection pooling (HikariCP)
- Set appropriate batch sizes

### Application Optimization
- Enable response caching
- Use pagination for large datasets
- Implement lazy loading
- Monitor memory usage

## Scaling Considerations

1. **Horizontal Scaling:** Deploy multiple instances behind load balancer
2. **Database Scaling:** Consider read replicas for read-heavy workloads
3. **Caching:** Implement Redis for frequently accessed data
4. **CDN:** Use CDN for static file uploads
5. **Microservices:** Consider splitting into services as it grows
