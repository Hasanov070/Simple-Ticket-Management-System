# Simple Ticket Management System

A Java 21 console application for managing IT support tickets. It demonstrates encapsulation, input validation, custom exceptions, Java collections, and unit testing with JUnit 5.

## Getting started

Install JDK 21, Maven, and Git. Build and run from the project root:

```bash
git clone https://github.com/Hasanov070/Simple-Ticket-Management-System.git
cd Simple-Ticket-Management-System
mvn clean package
java -cp target/classes az.example.tickets.Main
```

In IntelliJ IDEA, open the project as a Maven project and run `az.example.tickets.Main`.

## Console menu

The menu is in Azerbaijani. The application loads sample tickets at startup and keeps all changes in memory until you exit.

| Option | Action |
| --- | --- |
| 1 | Create a ticket |
| 2 | Show all tickets |
| 3 | Find a ticket by ID |
| 4 | Filter by status |
| 5 | Filter by priority |
| 6 | Change a ticket's status |
| 7 | Delete a ticket |
| 8 | Sort by creation time, oldest or newest first |
| 9 | Update a ticket's title, description, and priority |
| 0 | Exit |

To try the app, use option **2** to see the sample tickets. Then use option **4** and select `OPEN` to see tickets **1001** and **1003**.

## Ticket rules

- IDs must be positive and unique. Titles must contain non-whitespace text. Titles are trimmed, and a null description is stored as an empty string.
- Each ticket has a priority of `LOW`, `MEDIUM`, or `HIGH`.
- New tickets start as `OPEN`. The allowed transitions are `OPEN → IN_PROGRESS → CLOSED → OPEN`. Changing a ticket to its current status is rejected.
- The ID and creation timestamp stay fixed when ticket details are updated.

## Project structure

| Component | Responsibility |
| --- | --- |
| `Main` and `SampleTickets` | Initialize the service, load sample tickets, and start the menu. |
| `TicketMenu` | Read console input, call the service, and display results. |
| `TicketService` | Store tickets in a `LinkedHashMap`, handle ticket operations, and filter or sort the results. |
| `Ticket` | Validate ticket details and enforce status transitions. |
| `TicketServiceTest` | Test ticket operations and business rules. |

## Tests

Run the JUnit 5 suite from the project root:

```bash
mvn test
```

The 13 tests cover creation, updates, deletion, status and priority filters, missing and duplicate IDs, input validation, allowed and rejected status changes, reopening, and insertion order.

## Project notes

- [Java learning notes](src/main/java/az/example/tickets/learnings/LEARNINGS.md)
- [Spring learning notes](src/main/java/az/example/tickets/SpringLearnings.md)
- [Application flow diagram](src/main/java/az/example/tickets/diagrams/flow.svg)
- [UML class diagram](src/main/java/az/example/tickets/diagrams/uml.svg)
