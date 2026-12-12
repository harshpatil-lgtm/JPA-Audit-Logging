# Audit Logging with JPA Entity Listeners

A beginner-friendly Maven project demonstrating automatic CREATE, UPDATE and DELETE audit records using Java 17, Jakarta Persistence, Hibernate ORM and an in-memory H2 database.

## Requirements

- JDK 17 or newer
- Apache Maven 3.8+ (or use the Maven support available in your IDE)
- Visual Studio Code with the **Extension Pack for Java**

## Open and run in Visual Studio Code

1. Extract `jpa-audit-logging.zip` to a folder.
2. Open Visual Studio Code.
3. Select **File > Open Folder** and choose the extracted `jpa-audit-logging` folder.
4. Wait for the Java and Maven projects to finish importing.
5. Open `src/main/java/com/enterprise/audit/AuditDemoMain.java`.
6. Run the `main` method using the **Run** link above it, or open the VS Code terminal and run:

   ```bash
   mvn clean compile exec:java
   ```

On the first run Maven downloads the required libraries, so an internet connection is needed.

## Windows PowerShell

Check Java and Maven:

```powershell
java -version
mvn -version
```

Then, from the project folder:

```powershell
mvn clean compile exec:java
```

## Expected result

The program creates a Product, updates its price, deletes it, and then prints three audit records. The records should show:

- `CREATE` by `student.user`
- `UPDATE` by `admin.reviewer`
- `DELETE` by `student.user`

Hibernate creates the H2 database tables automatically. The database is in-memory, so its contents are reset when the program ends.

## Project structure

```text
jpa-audit-logging/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/com/enterprise/audit/
        │   ├── AuditDemoMain.java
        │   ├── context/AuditContext.java
        │   ├── entity/AuditLog.java
        │   ├── entity/Product.java
        │   └── listener/AuditListener.java
        └── resources/META-INF/persistence.xml
```

## How it works

- `Product` is annotated with `@EntityListeners(AuditListener.class)`.
- `@PrePersist`, `@PreUpdate` and `@PreRemove` detect the entity lifecycle events.
- `AuditContext` stores the current username in a `ThreadLocal`; `withUser` always clears it in a `finally` block.
- `AuditLog` stores entity name, entity ID, action, user and timestamp.
- The listener uses a separate `EntityManager` to write audit rows and ignores `AuditLog` itself to prevent recursive logging.
- The Product uses a sequence-generated ID so the ID is available during `@PrePersist`.

## Important note

This is a teaching/demo implementation. Writing audit records in a separate transaction means an audit row can commit even if the business transaction later fails. Production systems commonly use transaction-aware auditing or an outbox/event approach so the business change and audit record have the required atomicity. Also, `hibernate.hbm2ddl.auto=create-drop` is suitable for this in-memory demo, not for production databases.
