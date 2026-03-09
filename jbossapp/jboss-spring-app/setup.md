# Step 1: Baseline Application Setup

We are using a classic Spring application deployed on **JBoss EAP 8** with **Java 21**.  
The application exposes a REST endpoint `/api/greeting` that returns a simple greeting message.

---

## 1.1 Project Structure
```bash
jboss-spring-app/
├─ pom.xml
├─ src/main/java/com/demo/
│ ├─ config/
│ │ ├─ WebConfig.java
│ │ └─ WebAppInitializer.java
│ ├─ service/
│ │ └─ GreetingService.java
│ ├─ controller/
│ │ └─ GreetingController.java
```

---

## 1.2 Component Overview

| Component           | Type                        | Function                                                                 |
|--------------------|-----------------------------|--------------------------------------------------------------------------|
| `WebConfig`         | `@Configuration`           | Enables Spring MVC and performs component scanning for the `com.demo` package. |
| `WebAppInitializer` | `WebApplicationInitializer`| Configures the Spring MVC `DispatcherServlet` programmatically, without `web.xml`. |
| `GreetingService`   | `@Service`                 | Business service returning a greeting message.                           |
| `GreetingController`| `@RestController`          | Exposes the `/api/greeting` endpoint, returning a JSON message from `GreetingService`. |

---

## 1.3 Project Dependencies

- **Spring Context (`spring-context`)**
  - Provides core Spring features: dependency injection, `@Configuration`, `@ComponentScan`, `@Service`.  
  - Essential for your application to recognize Spring beans and manage the application context.

- **Spring Web MVC (`spring-webmvc`)**
  - Provides the `DispatcherServlet`, REST/Controller support (`@Controller`, `@RestController`, `@RequestMapping`).  
  - Required for your WAR running on JBoss to handle HTTP requests.  
  *Note: In a Spring Boot application, this would be included automatically via `spring-boot-starter-web`.*

- **Jackson Databind (`jackson-databind`)**
  - Handles JSON serialization/deserialization for REST endpoints.  
  - Necessary for your `/api/greeting` endpoint to return JSON responses.

- **Jakarta Servlet API (`jakarta.servlet-api`)**
  - Provides Servlet interfaces (`ServletContext`, `ServletRegistration`, etc.).  
  - Marked as `provided` because JBoss/WildFly supplies it at runtime.  
  - Not needed if the app is migrated to a Spring Boot JAR with embedded Tomcat or Jetty.

---

## 1.4 Architecture

- Classic Spring WAR, non-Spring Boot  
- Layers: REST Controllers → Service layer  
- `DispatcherServlet` configured programmatically (`WebAppInitializer`)  

---

## 1.5 Deployment Model

- Maven WAR package: `jboss-spring-app.war`  
- Deployed on **WildFly/JBoss EAP 8**  
- Server listens on port `8080`  
- Depends on the container for Servlet API and lifecycle management  

---

## 1.6 Validation on JBoss EAP

1. **Build the WAR:**
```bash
mvn clean package
```

2. **Copy WAR to JBoss deployments folder:**
```bash
cp target/jboss-spring-app.war $JBOSS_HOME/standalone/deployments/
```

3. **Start JBoss:**
```bash
$JBOSS_HOME/bin/standalone.sh -b 0.0.0.0
```

4. **Test the REST endpoint::**
```bash
curl http://localhost:8080/jboss-spring-app/api/greeting
```

Expected Response:
```bash
{"message":"Hello from Spring running on JBoss EAP 8!"}
```

Result:
The application runs successfully on JBoss EAP 8 with Java 21, serving as the baseline for migration to Spring Boot.