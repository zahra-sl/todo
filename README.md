# To Do List

This is a command line to do list written in Java that keeps its data in memory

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
