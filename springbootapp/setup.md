# Step 2: Migration to Spring Boot

We are migrating the existing JBoss EAP 8 WAR application to a Spring Boot 3 executable JAR using Java 21.
The application exposes the REST endpoint /api/greeting.

## 2.1 Conceptual Changes

| Component / Concept	    | Before (JBoss EAP)	            | After (Spring Boot)       |
|---------------------------|-----------------------------------|---------------------------|
| Packaging	                | WAR	                            | Executable JAR            |
| Servlet container	        | External server (JBoss/WildFly)   | Embedded Tomcat           | 
| Application initializer	| `WebApplicationInitializer`	    | `@SpringBootApplication`  | 
| Spring MVC configuration	| Manual (`spring-webmvc`)	        | `spring-boot-starter-web` | 
| Servlet API	            | Provided by server	            | Included automatically    | 
| Deployment	            | Server deploy (`WAR`)	            | `java -jar` execution     | 

---

2.2 New Project Structure
```bash
springboot-app/
├─ pom.xml
└─ src/main/java/com/demo/
   ├─ SpringbootAppApplication.java
   ├─ controller/
   │   └─ GreetingController.java
   └─ service/
       └─ GreetingService.java
```
⚠ Completely Removed Components

| Component	            | Reason for Removal                                            | 
|-----------------------|---------------------------------------------------------------|
| `WebAppInitializer`	| Spring Boot auto-configures DispatcherServlet                 | 
| `WebConfig`	        | `@SpringBootApplication` includes configuration & scanning    | 
| WAR packaging	        | Now we build an executable JAR                                | 
| Servlet API	        | Automatically included in embedded Tomcat                     | 

## 2.3 Project Dependencies (Spring Boot)
- Spring Boot Web Starter (spring-boot-starter-web)
    - Provides everything you need to expose REST endpoints:
        - Spring MVC (@Controller, @RestController, @RequestMapping)
        - Jackson for JSON serialization/deserialization
        - Embedded Tomcat for running the application without an external server
    - Reason: Combines the old dependencies (spring-webmvc, jackson-databind, Servlet API) in a single starter, simplifying setup and removing the need for WAR packaging.
- Spring Boot Maven Plugin (spring-boot-maven-plugin)
    - Enables building executable JARs with embedded Tomcat
    - Allows running the app via java -jar
    - Reason: Replaces the WAR deployment workflow, allowing a self-contained Spring Boot application.

No Longer Needed Dependencies from JBoss Baseline
| Old Dependency	    | Reason Removed                                            | 
| ----------------------| ----------------------------------------------------------| 
| `spring-webmvc`       | Included automatically via `spring-boot-starter-web`      | 
| `jackson-databind`	| Included automatically via` spring-boot-starter-web`      | 
| `jakarta.servlet-api`	| Embedded Tomcat provides the Servlet API automatically    | 
| WAR packaging	        | Spring Boot builds an executable JAR                      | 


## 2.5 Reused Code (No Changes)
- GreetingService
- GreetingController

## 2.6 Configuration Externalization

Create:

src/main/resources/application.properties
```bash
server.port=8080
spring.application.name=springboot-app
```
Notes:
- Configuration is now inside the JAR, not on the server
- Can be overridden with environment variables

## 2.7 Build & Run
1. Build
```bash
mvn clean package
```
2. Generated artifact:
```bash
target/springboot-app-1.0-SNAPSHOT.jar
```

3. Run
```bash
java -jar target/springboot-app-1.0-SNAPSHOT.jar
```

4. Expected Output:
```bash
Tomcat started on port 8080
Started SpringbootAppApplication
```

5. Test Endpoint
```bash
curl http://localhost:8080/api/greeting
```

6. Response:
```bash
{"message":"Hello from Spring Boot!"}

```


Note: The WAR context root (/jboss-spring-app) no longer exists.
To preserve it:
```bash
server.servlet.context-path=/jboss-spring-app
```

## 2.9 Operational Impact
**Before (Application Server Model)**
- Centralized server management
- WAR deployment
- Shared container
- Provided dependencies
- Lifecycle controlled by JBoss/EAP

**Now (Spring Boot Container Model)**
- Self-contained application
- Embedded Tomcat
- No application server required
- Simpler for Docker/Kubernetes
- Ideal for OpenShift
- Easier horizontal scaling
