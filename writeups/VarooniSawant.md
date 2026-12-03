# D5 Individual Reflection - Varooni Sawant

## What changed from the spec, and why?

Our final Spotter application changed from our original spec as we developed more features and figured out what worked best. We added more profile information, including workout experience, goals, gym preferences, availability, and a bio. We also implemented distance-based matching and workout history, which were originally stretch goals. Our D4 change feature, shared workout routines, was also added to the application. On the View side, we made some changes to SpotterView to work with the controller, and the Swing view needed listeners to display chat updates in real time. These changes helped us support the features we wanted in the final application. 

## What does “separation of concerns” mean to you after this project?

In Week 10, I mainly understood separation of concerns as dividing code into Model, View, and Controller classes. After working on Spotter, I realized it is more about making sure each class has its own responsibility. Since I worked mainly on the View, I learned that its job is to display information without handling the actual application logic. For example, ProfileView formats user information and handles missing fields, but it does not need to know how matching or queues work. This made the code easier to understand and maintain. 

## Where did keeping the model and view apart pay off?

Keeping the Model and View separate was especially helpful when writing tests for my formatter classes. For example, I could test WorkoutView using a list of display lines without having to create actual users or workouts. It also helped when we added shared workouts because we did not have to change most of the existing model classes just to display the new feature. Both the console and Swing versions could use the same model, which meant we did not have to duplicate the application logic for different interfaces.

## What did adding your D4 feature reveal about your design — and what would you draw differently if you started over?

Working on the D4 workout display in both the console and Swing versions helped me understand how a new feature connects the Model, View, and Controller. It showed me that our original system diagram did not fully account for things like Swing listeners and live updates. If I were starting over, I would include these listeners in the diagram and show how the View receives updates from the model. I would also include a shared way of creating sessions so that adding new managers, like WorkoutManager, would require less additional setup.

## Where did MVC feel like overhead, and how did you handle it?

MVC sometimes felt like extra work because even a simple feature, like displaying a shared workout, required changes across the model, controller, console formatter, and Swing view. At times, it felt like a lot of steps just to get one feature working. I handled this by keeping my View classes small and making sure the actual logic stayed in the model. I also learned that having tests written does not always mean they are running. I found that two of my test classes were missing the necessary JUnit annotations, which reminded me to check that my tests were actually being executed.

## How did your approach to using GenAI shift across all three projects? (Draw on your GenAI notes from each deliverable.)

My approach to using GenAI changed throughout the three projects. In Project 1, I barely used it and mainly relied on it to understand concepts while writing the code myself. In Project 2, BasketBuddy, we used it more for debugging, finding missing parts in our code, documentation, and generating parts of the GUI. We also realized that relying on generated code without fully understanding it could make debugging harder. By Project 3, Spotter, we used GenAI for reviewing our spec against the rubric, assisting with development, and documentation. I still wrote my View classes and tests myself, while AI assistance was used during other parts of development and integration. We also had to review the generated work because some of the documentation did not match our final code. Overall, I learned that GenAI can be helpful when I am stuck or need to understand something, but I still prefer writing code myself because I learn more when I work through problems on my own.
