# To Do List

This is a command line to do list written in Java that keeps its data in memory

## Layers

The program has three layers and each layer only knows the one below it

- **cli** reads the input and shows the results and calls the services
- **service** checks the login and the ownership of the data and runs the steps of each story
- **repository** stores the data and finds it and knows nothing about the rules of the stories

All layers share the `model` package which holds the entities and value objects with their own rules

`TodoApplication` creates the objects and passes them through the constructors

### Responsibilities in each story

| Story | cli | service | repository |
|---|---|---|---|
| 1 register | `AccountCommands` asks for the username and password and shows the result | `AuthService.register` checks that the user is a guest and the username is free and hashes the password | `UserRepository` looks for the username with `findByUsername` and stores the new user with `nextId` and `save` |
| 2 log in | `AccountCommands` asks for the username and password and shows the result | `AuthService.login` checks the password against the stored hash and remembers the current user | `UserRepository` finds the user with `findByUsername` |
| 3 log out | `AccountCommands` shows the result | `AuthService.logout` forgets the current user | no repository is used because no stored data changes |
| 4 create a list | `ListCommands` asks for the name and shows the new id | `ListService.createList` checks that the user has no other list with this name | `TaskListRepository` finds the lists of the user with `findByOwner` and stores the new one with `nextId` and `save` |
| 5 view lists | `ListCommands` shows the id and name and undone count of each list or a message when there is none | `ListService.viewLists` counts the undone tasks of each list | `TaskListRepository` finds the lists with `findByOwner` and `TaskRepository` finds their tasks with `findByList` |
| 6 delete a list | `ListCommands` asks for the list id and shows the result or the reason of the rejection | `ListService.deleteList` checks the owner and rejects a list that has any task | `TaskListRepository` finds the list with `findById` and removes it with `delete` and `TaskRepository` finds its tasks with `findByList` |
| 7 create a task | `TaskCommands` and `TaskForm` ask for the list id and title and priority and deadline and reject an impossible date | `TaskService.createTask` checks the owner of the list and builds a valid title and deadline | `TaskListRepository` finds the list with `findById` and `TaskRepository` stores the task with `nextId` and `save` |
| 8 view tasks | `TaskCommands` asks for the list id and shows the tasks or a message when there is none | `TaskService.viewTasks` checks the owner of the list | `TaskListRepository` finds the list with `findById` and `TaskRepository` finds its tasks with `findByList` |
| 9 edit a task | `TaskCommands` shows the current values and `TaskForm` asks for the new ones | `TaskService.editTask` checks the owner and rejects a done task and saves only when all new values are valid | `TaskListRepository` finds the lists of the user with `findByOwner` and `TaskRepository` finds the task with `findById` and keeps the change with `save` |
| 10 change the status | `TaskCommands` and `TaskForm` ask for the task id and new status and show the result | `TaskService.changeStatus` checks the owner and the `Task` object rejects the status it already has | `TaskListRepository` finds the lists of the user with `findByOwner` and `TaskRepository` finds the task with `findById` and keeps the change with `save` |
| 11 delete a task | `TaskCommands` shows the task and asks for confirmation and stops when the user cancels | `TaskService.deleteTask` checks the owner before the deletion | `TaskListRepository` finds the lists of the user with `findByOwner` and `TaskRepository` finds the task with `findById` and removes it with `delete` |
| 12 view overdue tasks | `TaskCommands` shows the overdue tasks with their list names or a message when there is none | `TaskService.viewOverdueTasks` picks the overdue tasks of all lists and sorts them by deadline and then by id | `TaskListRepository` finds the lists with `findByOwner` and `TaskRepository` finds their tasks with `findByList` |

In stories 4 to 12 the service first checks that a user is logged in

An id that is missing and an id that belongs to another user give the same answer `مورد یافت نشد` from the service

## Repository contracts

The services reach the data only through the three interfaces of the `repository` package

Each interface has one in memory implementation

The contract of each method has three parts

- **REQUIRES** is what the caller must make sure of before the call
- **MODIFIES** is the data that the call may change
- **EFFECTS** is the result and the change that the call guarantees

### Shared rules

These rules hold for every method and are not repeated in the tables

- no argument may be `null` and no method returns `null`
- a method throws `DataAccessException` when it cannot reach the data and the stored data stays the same
- every returned `List` is in ascending order of id and the caller cannot change it
- a change to an object from a repository is only sure to be kept after `save` is called
- the services check the domain rules such as a unique username or an empty list before deletion and the repositories do not check them

### Empty result and data access failure

The search methods keep these two cases apart

| Case | What the method does | What the user sees |
|---|---|---|
| the search is complete and nothing matches | returns an empty `Optional` or an empty `List` | a message such as `مورد یافت نشد` or `هنوز فهرستی ندارید` |
| the search could not be completed | throws `DataAccessException` and returns nothing | `دسترسی به داده ها ممکن نشد` |

An empty result always means that the data does not exist

The in memory repositories do not depend on an outside source so they never throw `DataAccessException`

The contract includes it for other implementations such as a file or a database

### UserRepository

```java
long nextId();
void save(User user);
Optional<User> findByUsername(Username username);
```

| Method | REQUIRES | MODIFIES | EFFECTS |
|---|---|---|---|
| `nextId` | nothing | the id counter of users | returns a positive id that is greater than all earlier ids |
| `save` | the id of the user comes from `nextId` | the stored users | stores the user and replaces the stored user with the same id if there is one |
| `findByUsername` | nothing | nothing | returns the user whose username equals the given one with case sensitive comparison or an empty `Optional` if there is none |

### TaskListRepository

```java
long nextId();
void save(TaskList list);
Optional<TaskList> findById(long id);
List<TaskList> findByOwner(long ownerId);
void delete(long id);
```

| Method | REQUIRES | MODIFIES | EFFECTS |
|---|---|---|---|
| `nextId` | nothing | the id counter of lists | returns a positive id that is greater than all earlier ids and never gives the id of a deleted list again |
| `save` | the id of the list comes from `nextId` | the stored lists | stores the list and replaces the stored list with the same id if there is one |
| `findById` | nothing | nothing | returns the list with this id or an empty `Optional` if there is none and does not check the owner |
| `findByOwner` | nothing | nothing | returns all lists of this user or an empty `List` if the user has none |
| `delete` | the list has no tasks | the stored lists | removes the list with this id and changes nothing if there is none |

### TaskRepository

```java
long nextId();
void save(Task task);
Optional<Task> findById(long id);
List<Task> findByList(long listId);
void delete(long id);
```

| Method | REQUIRES | MODIFIES | EFFECTS |
|---|---|---|---|
| `nextId` | nothing | the id counter of tasks | returns a positive id that is greater than all earlier ids and never gives the id of a deleted task again |
| `save` | the id of the task comes from `nextId` | the stored tasks | stores the task and replaces the stored task with the same id if there is one |
| `findById` | nothing | nothing | returns the task with this id or an empty `Optional` if there is none and does not check the owner |
| `findByList` | nothing | nothing | returns all done and undone tasks of this list or an empty `List` if there are none |
| `delete` | nothing | the stored tasks | removes the task with this id and changes nothing if there is none |
