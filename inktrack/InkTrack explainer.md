# InkTrack Technical Explainer

This document provides a detailed explanation of the technical components, patterns, and "wrappers" used in the InkTrack application. It focuses on the Vaadin framework usage, the data layer architecture, and the service layer integration.

## 1. Data Layer: Entities and Wrappers

The application uses a **JPA (Java Persistence API)** based data layer. The term "wrapper" in this context often refers to how your data objects are structured and how Vaadin wraps them for UI interaction.

### AbstractEntity (The Base Wrapper)
Located in: `com.adso.inktrack.data.AbstractEntity`

This is a **Mapped Superclass** that serves as the foundation for all your data entities (like `Client`, `Product`, etc.). It "wraps" common functionality so you don't have to repeat it in every class.

*   **Purpose**: Provides a consistent ID and Versioning strategy for all entities.
*   **Key Components**:
    *   `@Id`: Defines the primary key.
    *   `@GeneratedValue`: Handles auto-incrementing IDs (using a sequence generator).
    *   `@Version`: Used for optimistic locking (prevents two users from overwriting each other's changes simultaneously).
    *   `equals()` and `hashCode()`: Implemented based on the `id`, ensuring that two objects representing the same database row are treated as equal by Java collections.

### Concrete Entities (e.g., Client)
Located in: `com.adso.inktrack.data.Client`

These classes extend `AbstractEntity`. They represent the actual data tables in your database.

*   **Usage**: They are simple POJOs (Plain Old Java Objects) with getters and setters.
*   **Annotations**:
    *   `@Entity`: Marks the class as a database table.
    *   `@Column`: Configures column properties (nullable, unique, precision).

---

## 2. Service Layer

Located in: `com.adso.inktrack.services` (e.g., `ClientService.java`)

The service layer acts as a bridge between your UI (Views) and your Database (Repositories).

*   **Role**: It contains the business logic. The UI should never talk directly to the Repository; it should always go through the Service.
*   **Key Methods**:
    *   `findAll()`: Fetches all records.
    *   `save(Entity)`: Creates or updates a record.
    *   `delete(id)`: Removes a record.
*   **Why use it?**: It allows you to swap out the underlying data storage without changing the UI code, and it provides a central place for business rules (e.g., "You can't delete a client with active debt").

---

## 3. Vaadin Components & Wrappers

This is where the UI magic happens. Vaadin uses several "wrappers" to connect your Java code to the HTML/JS frontend.

### A. Binder (The Data Wrapper)
Used in: `ClientForm.java`

The `Binder` is one of the most important components. It wraps a business object (like a `Client`) and connects its properties to UI fields (like `TextField`).

**How it works:**
1.  **Creation**: `Binder<Client> binder = new Binder<>(Client.class);`
    *   *Parameter*: The class of the bean you are binding. This allows the binder to use reflection to find properties.

2.  **Binding**:
    ```java
    binder.bind(firstNameField, Client::getNombre, Client::setNombre);
    ```
    *   **Wrapper Parameters**:
        *   `firstNameField`: The UI component (TextField) to bind.
        *   `Client::getNombre`: A **Method Reference** to the getter. The Binder calls this to read the value from the object and show it in the field.
        *   `Client::setNombre`: A **Method Reference** to the setter. The Binder calls this to write the user's input back into the object.

3.  **Setting the Bean**: `binder.setBean(client);`
    *   This tells the binder *which specific instance* of the object to edit. Once set, changes in the UI are automatically pushed to this object (if valid).

### B. Grid (The List Wrapper)
Used in: `ClientesView.java`

The `Grid` component wraps a list of objects and displays them in a tabular format.

**Key Features:**
1.  **Creation**: `new Grid<>(Client.class, false)`
    *   *Parameter 1*: The class type.
    *   *Parameter 2*: `false` means "don't automatically create columns for every single field". We want to define them manually for control.

2.  **Adding Columns**:
    ```java
    basicGrid.addColumn(Client::getNombre).setHeader("Nombre");
    ```
    *   Uses a method reference (`Client::getNombre`) to know what data to show in that column.

3.  **Component Columns (Custom Wrappers)**:
    Sometimes text isn't enough. You can wrap complex logic in a `ComponentRenderer` (or `addComponentColumn` shorthand).
    ```java
    basicGrid.addComponentColumn(client -> {
        Icon icon;
        if (client.getFiado()) { ... }
        return icon;
    });
    ```
    *   This allows you to render Buttons, Icons, or Layouts inside a grid cell based on the row's data.

### C. Dialog (The Modal Wrapper)
Used in: `ClientesView.java`

A `Dialog` wraps a component (like your `ClientForm`) and displays it in a floating overlay (modal) above the rest of the UI.

*   **Usage**:
    ```java
    Dialog dialog = new Dialog();
    dialog.add(form);
    dialog.open();
    ```
*   It handles the "modality" (blocking interaction with the background) and positioning.

### D. Composite (The View Wrapper)
Used in: `ClientesView.java`

`public class ClientesView extends Composite<VerticalLayout>`

*   **Concept**: Instead of extending `VerticalLayout` directly, you extend `Composite`.
*   **Benefit**: It hides the implementation details of the root component. You access the actual layout via `getContent()`. It's a cleaner encapsulation pattern.

---

## 4. Summary of "Wrappers"

To summarize the terminology you might encounter:

| Term | What it wraps | Purpose |
| :--- | :--- | :--- |
| **AbstractEntity** | Database Fields (ID, Version) | Provides common DB identity logic. |
| **Binder** | A Java Bean (e.g., Client) | Syncs data between Java objects and UI fields. |
| **Grid** | A List of Beans | Displays data in a table. |
| **Service** | Repository/Database | Wraps data access with business logic. |
| **Composite** | A Vaadin Layout | Encapsulates the view structure. |

## 5. Typical Data Flow

1.  **User** opens `ClientesView`.
2.  **View** calls `ClientService.findAll()`.
3.  **Service** calls `ClientRepository.findAll()`.
4.  **Repository** executes SQL via Hibernate/JPA and returns `List<Client>`.
5.  **View** passes this list to `Grid.setItems()`.
6.  **User** clicks "Edit".
7.  **View** gets the selected `Client` object and passes it to `Form.setClient()`.
8.  **Form** passes the object to `Binder.setBean()`.
9.  **Binder** reads values using Getters and updates TextFields.
10. **User** types new data and clicks "Save".
11. **Binder** writes values using Setters to the `Client` object.
12. **View** passes the updated `Client` to `ClientService.save()`.
