# To Do List

This is a command line to do list written in Java that keeps its data in memory

## Run guide

### What you need

- Windows with PowerShell
- Git
- JDK 17
- an internet connection for the first build

Maven does not need to be installed because the project has the Maven Wrapper

### Get the project

```powershell
git clone https://github.com/zahra-sl/todo.git
cd todo
```

### Set the Java path

Put the folder of your own JDK 17 in this command

```powershell
$env:JAVA_HOME = "C:\path\to\jdk-17"
```

This setting stays until the terminal is closed

### Build and test

```powershell
.\mvnw.cmd clean package
```

This command compiles the code and runs all tests and makes `target\todo.jar`

### Run the program

```powershell
chcp 65001
& "$env:JAVA_HOME\bin\java.exe" -jar target\todo.jar
```

The first line is needed so the terminal reads and shows Persian text correctly

### Use the program

Type the number of an option and press Enter and then answer the questions

- register with option `1` and log in with option `2` before you use the other options
- write a deadline like `2030-01-20` with English digits or leave it empty for no deadline
- press Enter in the edit option to keep the old value
- write `-` in the edit option to remove the deadline
- choose option `0` to close the program

The data stays in memory only and is lost when the program closes

This example makes a list and a task after the login and the menu before each choice is left out

<div dir="rtl">

```
شماره گزینه: 4
نام فهرست: دانشگاه
فهرست با شناسه 1 ایجاد شد
شماره گزینه: 7
شناسه فهرست: 1
عنوان کار: گزارش کارگاه
اولویت (1 کم، 2 متوسط، 3 زیاد): 3
مهلت به شکل yyyy-MM-dd (خالی برای بدون مهلت):
کار با شناسه 1 ایجاد شد
شماره گزینه: 8
شناسه فهرست: 1
شناسه: 1 | عنوان: گزارش کارگاه | اولویت: زیاد | مهلت: بدون مهلت | وضعیت: انجام نشده
```

</div>

## Project structure

```
todo
├── .mvn/wrapper/maven-wrapper.properties
├── diagrams
│   ├── domain-model
│   ├── domain-stories
│   └── uml
├── report
│   └── todo-report.pdf
├── src
│   ├── main/java/ir/aut/todo
│   │   ├── cli
│   │   ├── model
│   │   ├── repository
│   │   ├── service
│   │   └── TodoApplication.java
│   └── test/java/ir/aut/todo
│       ├── cli
│       ├── model
│       ├── repository
│       ├── scenario
│       └── service
├── .gitignore
├── README.md
├── mvnw
├── mvnw.cmd
└── pom.xml
```

### Code

| Path in `src/main/java/ir/aut/todo` | Content |
|---|---|
| `cli` | the menu and the questions and the messages |
| `service` | the steps of the stories and the password hashing |
| `repository` | the repository interfaces and their in memory classes |
| `model` | the entities and value objects and their errors |
| `TodoApplication.java` | the start of the program |

### Tests

| Path in `src/test/java/ir/aut/todo` | Content |
|---|---|
| `scenario` | the 12 stories from the input to the output of the program |
| `model` | the rules of the entities and value objects |
| `repository` | the contracts of the repositories |
| `service` | the password hashing |
| `cli` | the message for a data access failure |

### Diagrams and report

| Path | Content |
|---|---|
| `diagrams/domain-stories` | the main and alternative domain stories |
| `diagrams/domain-model` | the domain model |
| `diagrams/uml` | the class and object and activity and component and deployment and sequence diagrams |
| `report/todo-report.pdf` | the final report in Persian |

Each diagram has a `.png` picture and an editable source with the same name

- the `.egn` files open in [Egon](https://egon.io)
- the `.puml` files open in [PlantUML](https://plantuml.com)

### Build files

- `pom.xml` holds the settings of the build and the test library
- `mvnw` and `mvnw.cmd` and the `.mvn` folder are the Maven Wrapper
- `.gitignore` keeps the build output and the private files out of the repository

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

## Comparison of the two versions

The tag `v1.0.0` marks the initial version and the redesign came after it

The same 80 scenarios ran on both versions and the scenario files are identical in both

Each scenario gives the input of a user to the whole program and compares the replies with the expected text

| Story | What the scenarios check | Scenarios | Passed on the initial version | Passed on the redesigned version |
|---|---|---|---|---|
| 1 register | trimmed and unique username and password length | 4 | 4 | 4 |
| 2 log in | correct pair and one message for every wrong pair | 7 | 7 | 7 |
| 3 log out | login needed again for every option and data kept | 11 | 11 | 11 |
| 4 create a list | name limits and unique name for each user | 6 | 6 | 6 |
| 5 view lists | undone counts and message for no lists | 2 | 2 | 2 |
| 6 delete a list | only an empty list is deleted | 4 | 4 | 4 |
| 7 create a task | title limits and priority and valid deadline | 12 | 12 | 12 |
| 8 view tasks | all fields of the tasks and message for an empty list | 2 | 2 | 2 |
| 9 edit a task | kept and removed values and nothing saved after an invalid value | 10 | 10 | 10 |
| 10 change the status | both directions and the undone count and the same status rejected | 3 | 3 | 3 |
| 11 delete a task | confirmation and cancellation | 5 | 5 | 5 |
| 12 view overdue tasks | order and list names and tasks that are not overdue | 4 | 4 | 4 |
| personal data in stories 4 to 12 | same answer for a missing id and an id of another user | 10 | 10 | 10 |
| total | | 80 | 80 | 80 |

The redesign did not change the behavior of any story in these scenarios

### What changed in the design

| Topic | Initial version | Redesigned version |
|---|---|---|
| stored data | the services keep the data in their own lists | the repositories keep the data behind interfaces |
| tasks | two services share one list of tasks | both services use `TaskRepository` |
| password hashing | `AuthService` creates the hashing class | `AuthService` receives `PasswordHasher` through its constructor |
| menu | `TodoMenu` does all the work of the cli | `TodoMenu` runs the options of small classes behind `MenuSection` |
| data access failure | there is no case for it | the user sees `دسترسی به داده ها ممکن نشد` and the program goes on |

### How to repeat the comparison

Run the scenarios on the redesigned version

```powershell
.\mvnw.cmd test "-Dtest=ir.aut.todo.scenario.*Test"
```

Switch to the initial version and run the same command

```powershell
git switch --detach v1.0.0
.\mvnw.cmd test "-Dtest=ir.aut.todo.scenario.*Test"
```

Go back to the branch you came from

```powershell
git switch -
```

## Git workflow

### Branches

- `main` starts the repository and receives the final version at the end
- `develop` comes from `main` and collects the finished stages
- each stage has its own branch that comes from `develop`

### Steps of a stage

- create the branch of the stage from `develop`
- make one commit for each independent change
- push the branch and open a pull request into `develop`
- merge it with a merge commit so the separate commits stay visible

These commands show the steps for stage 4

```powershell
git switch develop
git switch -c stage-4-uml
git push -u origin stage-4-uml
git switch develop
git merge --no-ff stage-4-uml
git push origin develop
```

The pull request is opened on GitHub after the branch is pushed and before the merge

### Commit messages

Each message has this format

```
<type>: <short summary>
```

The summary is in English and starts with an imperative verb and the whole line has at most 72 characters

| Type | Use |
|---|---|
| `init` | start the repository |
| `feat` | add a new behavior |
| `fix` | correct a mistake |
| `style` | change only the format of the code |
| `refactor` | change the design and keep the behavior |
| `docs` | change the documents and diagrams |
| `test` | add or change tests |
| `chore` | change the build and tools |

### Pull requests

| Stage | Branch | Pull request |
|---|---|---|
| 1 domain design | `stage-1-domain-design` | [pull request 1](https://github.com/zahra-sl/todo/pull/1) |
| 2 initial version | `stage-2-initial-version` | [pull request 2](https://github.com/zahra-sl/todo/pull/2) |
| 3 redesign | `stage-3-redesign` | [pull request 3](https://github.com/zahra-sl/todo/pull/3) |
| 4 UML diagrams | `stage-4-uml` | [pull request 4](https://github.com/zahra-sl/todo/pull/4) |

The later stages are in the [list of merged pull requests](https://github.com/zahra-sl/todo/pulls?q=is%3Apr+is%3Amerged)

### Tags

The tag `v1.0.0` marks the initial version on `develop` so it can be run again after the redesign
