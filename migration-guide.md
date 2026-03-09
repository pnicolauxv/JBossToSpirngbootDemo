# Step-by-Step Migration Guide: JBoss EAP → Spring Boot Container
## Step 1: Baseline Application Setup (JBoss EAP 8)

Goal: Set up and validate the existing Spring REST application running on JBoss EAP 8 with Java 21.

### 1.1 Project Overview
Project Name: jboss-spring-app
- Technology: Classic Spring MVC, non–Spring Boot
- REST Endpoint: /api/greeting
- Java Version: 21
- Server: JBoss EAP 8
- Packaging: WAR

Project Structure
```bash
jboss-spring-app/
├─ pom.xml
├─ src/main/java/com/demo/
│  ├─ config/
│  │  ├─ WebConfig.java
│  │  └─ WebAppInitializer.java
│  ├─ service/
│  │  └─ GreetingService.java
│  └─ controller/
│     └─ GreetingController.java
```
Components Overview

| Component           | Type                        | Function                                                                 |
|--------------------|-----------------------------|--------------------------------------------------------------------------|
| `WebConfig`         | `@Configuration`           | Enables Spring MVC and performs component scanning for the `com.demo` package. |
| `WebAppInitializer` | `WebApplicationInitializer`| Configures the Spring MVC `DispatcherServlet` programmatically, without `web.xml`. |
| `GreetingService`   | `@Service`                 | Business service returning a greeting message.                           |
| `GreetingController`| `@RestController`          | Exposes the `/api/greeting` endpoint, returning a JSON message from `GreetingService`. |

### 1.2 Dependencies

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


### 1.3 Deployment & Validation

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

Outcome: Baseline app running on JBoss validated. Ready for migration.

## Step 2: Migration to Spring Boot

Goal: Transform the WAR application into a self-contained Spring Boot executable JAR.

### 2.1 Conceptual Changes
| Aspect	            | JBoss EAP (Old)	                                                    | Spring Boot (New)                     | 
|-----------------------|-----------------------------------------------------------------------|---------------------------------------|
| Packaging	WAR	        | Executable                                                            | JAR                                   | 
| Servlet Container	    | Provided externally	                                                | Embedded Tomcat                       | 
| Configuration	        | `WebConfig`, `WebAppInitializer`	                                    | `@SpringBootApplication`              | 
| Dependencies	        | Manual (`spring-webmvc`, `jackson-databind`, `jakarta.servlet-api`)   | spring-boot-starter-web (all-in-one)  | 
| Deployment	        | Server deploy (`WAR`)	                                                | `java -jar`                           | 

### 2.2 Project Structure
```bash
springboot-app/
├─ pom.xml
└─ src/main/java/com/demo/
   ├─ SpringbootAppApplication.java
   ├─ controller/
   │  └─ GreetingController.java
   └─ service/
       └─ GreetingService.java
```

Removed: WebAppInitializer, WebConfig, WAR packaging, servlet API dependency

### 2.3 Dependencies (pom.xml)
- **Spring Boot Web Starter** (spring-boot-starter-web)
    - Provides everything needed to expose REST endpoints:
        - Spring MVC (@Controller, @RestController, @RequestMapping)
        - Jackson for JSON serialization/deserialization
        - Embedded Tomcat for running the application without an external server
    - Reason: Combines the old dependencies (spring-webmvc, jackson-databind, Servlet API) in a single starter, simplifying setup and removing the need for WAR packaging.
- **Spring Boot Maven Plugin** (spring-boot-maven-plugin)
    - Enables building executable JARs with embedded Tomcat
    - Allows running the app via java -jar
    - Reason: Replaces the WAR deployment workflow, allowing a self-contained Spring Boot application.

All legacy Spring and servlet dependencies are replaced by Spring Boot starter.

### 2.4 Reused Code

GreetingService and GreetingController remain unchanged.

### 2.5 Configuration Externalization

src/main/resources/application.properties
```bash
server.port=8080
spring.application.name=springboot-app
# Optional to preserve old context root
# server.servlet.context-path=/jboss-spring-app
```

### 2.6 Build & Run
1. **Build**
```bash
mvn clean package
```
2. **Generated artifact:**
```bash
target/springboot-app-1.0-SNAPSHOT.jar
```

3. **Run**
```bash
java -jar target/springboot-app-1.0-SNAPSHOT.jar
```

4. **Expected Output:**
```bash
Tomcat started on port 8080
Started SpringbootAppApplication
```

5. **Test Endpoint**
```bash
curl http://localhost:8080/api/greeting
```

6. **Response:**
```bash
{"message":"Hello from Spring Boot!"}

```

## Step 3: Containerization

Goal: Package the Spring Boot app as a Docker container for OpenShift deployment.

### 3.1 Create Dockerfile
```bash
FROM eclipse-temurin:21-jdk-jammy
ARG JAR_FILE=target/springboot-app-1.0-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

### 3.2 Build & Run Locally
```bash
docker build -t springboot-app:latest .
docker run -p 8080:8080 springboot-app:latest
```

Test endpoint:
```bash
curl http://localhost:8080/api/greeting
```

## Step 4: Operational Notes
| Feature/Aspect	          | JBoss EAP Model	                    | Spring Boot Container Model                                       | 
|---------------------------|-------------------------------------|-------------------------------------------------------------------| 
| Deployment	              | WAR to server	                      | Self-contained executable                                         | 
| Lifecycle	                | Managed by EAP	                    | Managed by container/runtime                                      | 
| Scaling	                  | Vertical or multiple server nodes	  | Horizontal via multiple containers                                | 
| Config Management	        | Server configs, properties	        | Externalized via application.properties or environment variables  | 
| Dependencies	            | Provided by EAP	                    | Included in JAR                                                   | 
| OpenShift Compatibility	  | Moderate	                          | High                                                              | 