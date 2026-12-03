# D5 Individual Reflection - Gowri Pajjur

## What changed from the spec, and why?

Our final Spotter application changed from our original specification as we 
learned what was realistic to implement throughout the project. We completed 
profile discovery, swiping, mutual matching, and messaging, and added shared 
workout routines as our D4 change feature. We also implemented workout history, allowing matched users to record completed workouts and review previous 
sessions. We explored Android and Wi-Fi functionality, while leaving out 
distance-based matching to prioritize a working application. 

## What does “separation of concerns” mean to you after this project?

In Week 10, I mainly understood separation of concerns as dividing code into 
different classes. After working on Spotter, I understand that it also means 
giving each class a clear responsibility and minimizing dependencies between 
different parts of the application. The model manages the data and application 
logic, the view displays information to users, and the controller handles user 
input and connects the two. Working on this project helped me understand how 
this organization makes code easier to maintain, test, and modify. 

## Where did keeping the model and view apart pay off?

Keeping the model and view separate was especially helpful when we developed
both the console and Swing versions of Spotter. Both interfaces could use the 
same matching, messaging, and workout logic without requiring us to rewrite it.
It also made testing easier because we could use JUnit to check the model
independently of the user interface. This helped us identify problems more
easily and make changes without affecting unrelated parts of the application.

## What did adding your D4 feature reveal about your design — and what would you draw differently if you started over?

Adding our D4 shared workout feature showed us that our design was flexible 
enough to support new functionality without changing the entire application. 
We were able to add workout-related classes while continuing to use our existing matching system to make sure only matched users could share routines. However, 
adding workout history later showed us that we could have planned how workout 
data would be stored and organized more carefully. If we started over, I would 
include shared workouts and workout history in our original design diagrams so 
that the relationships between users, matches, and workouts were clearer from 
the beginning.

## Where did MVC feel like overhead, and how did you handle it?

MVC sometimes felt like extra work when we were adding smaller features because 
even a simple change could require updates to multiple classes. For example, 
adding workout history involved changing the model to store completed sessions, updating the controller to handle completing workouts, and modifying the view 
to display the history. At first, this made the process feel more complicated 
than putting everything in one class. We handled this by working on one part at 
a time and testing each change before moving on. Although it required more organization, MVC made it easier to find problems and keep our code manageable 
as the project grew.

## How did your approach to using GenAI shift across all three projects? (Draw on your GenAI notes from each deliverable.)

My approach to using GenAI changed throughout the three projects. During 
Project 1, I mainly used ChatGPT to help understand requirements and organize 
ideas. During Project 2, we used ChatGPT for suggestions on how to improve 
our Pokémon game's design, including adding methods like getPokemon() 
and getItemAmount() to help classes work together. However, we made our final 
design decisions through group discussions. By Project 3, I used GenAI more for implementing features, debugging errors, and reviewing test cases for Spotter. 
I learned that AI-generated suggestions were not always correct, so I needed to 
review the code and run JUnit tests to verify that it worked. Overall, I became 
more confident using GenAI as a helpful tool while still making my own decisions 
about the project.


