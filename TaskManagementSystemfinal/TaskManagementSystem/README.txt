Task Management System  -  NetBeans project (Java 8 or newer)

HOW TO OPEN
  NetBeans > File > Open Project... > select the folder "TaskManagementSystem" > Open.
  (If NetBeans complains, use: File > New Project > Java Application, name it
   TaskManagementSystem, untick "Create Main Class", then copy this project's
   "src" folder content into the new project's "src" folder.)

HOW TO RUN
  Right click the project > Run   (main class: taskmanager.Main)
  To run the console self-test: right click ConsoleDemo.java > Run File.

PATTERNS
  Singleton      : TaskManager, NotificationSystem
  Factory Method : TaskCreator (+3 concrete), UserCreator (+3 concrete), CreatorRegistry
  Observer       : TaskObserver / NotificationListener (+ concrete observers)
  Prototype      : Task.clone(), TaskTemplateRegistry (templates + Duplicate button)
  Proxy          : TaskService, TaskServiceProxy (protection proxy in front of TaskManager)
