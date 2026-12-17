# Battleship

Copyright © 2026 Daniel Shapiro, Ethan Semanko, Gabriel Lopez and Kevin Arguelles
This work is licensed under the Creative	Commons Attribution-NonCommercial 4.0
International License (CC BY-NC 4.0).

**Setup and Run Instructions:**

The following instructions assume that you have downloaded JavaFx, have the IDE Eclipse installed and have JavaFx imported into Eclipse. 

To either compile or run the code you will need to replace [YOUR_PATH] with your computer’s path to JavaFx. 

If you do not remember your JavaFx path you can follow these steps to find it:
- In the Eclipse IDE at the top bar click → Window → Preferences → Java → Build Path → User Libraries → Click the JavaFx Dropdown and you will see the path 
- The path looks like “C:\...\lib”
- Copy the full path and put it in place of [YOUR_PATH] with quotation marks (“ “) around the path

Here is the command to compile the code:
javac --module-path [YOUR_PATH] --add-modules javafx.controls -d bin $(find src -name ".java" -not -path "src/test/") 

Here is the command to run the code:
java --module-path [YOUR_PATH] --add-modules javafx.controls -cp bin Battleship

In theory we can run the program with two separate instances on separate machines. If you want to test the multiplayer you can run it on the same machine with two separate windows. 

The following next steps assume that you have pulled the project from the Github repository csc-335-fall-2026-335-team-project-battleship-group-6 onto your local machine.

Open up two separate terminal windows with the absolute path that looks similar to:
 ~/git/csc-335-fall-2026-335-team-project-battleship-group-6

Copy and Paste the run command with [YOUR_PATH] filled in, into both windows (you can assume that the project is compiled to the latest version) and press ENTER on both terminals.

Each terminal will get their own instance of the game window. You will be prompted to pick either “Singleplayer” or “Multiplayer”. Both versions play the Battleship rules from Hasbro. 

---------------------------------------------------------------------------------------------------------------------

**How to Play the Game**

<u>Multiplayer:</u><br>
One instance clicks “Host Game” while the other instance clicks “Join Game”. The instance that clicked “Join Game” is prompted to enter an IP Address. The Hoster instance defaults to the local machine so the joiner instance can type in “localhost” (not case sensitive) or “127.0.0.1”.
<br>
<br>
<u>Singleplayer:</u><br>
On the drop down, pick between the three levels of difficulty: Easy, Normal, Hard. Once ready click “Play”. You will play against a bot until one of you wins.
<br>
<br>
<u>How to place ships:</u><br>
You will be prompted to place a single ship at a time. Place your ships at the bottom board on your screen. You will click on two spots to place the ship. Each spot corresponds to either end of the ship. Both points must be the length of the ship apart either in the horizontal or vertical direction. Ships can not be placed outside the designated place ship board or overlap with other ships. 

After all the ships have been placed you will be prompted to “Rest Ships” or “Confirm Fleet Placement”. If you want to change how all your ships are placed click “Rest Ships”. Once both players have clicked “Confirm Fleet Placement” the hosting player goes first.
<br>
<br>
<u>How to make FIRE moves against your opponent:</u><br>
Click the top board that is above your ships on one square at a time to make you guess as to where the opponent placed their ships. A white circle means MISS and a red circle means HIT. 

<u>Rematch:</u><br>
If you SUNK an enemies ship you will be notified through a popup on the screen.
Once you have WON or LOST you will be prompted with a popup either to “Rematch” or “Quit”. Both players need to click “Rematch” in order to play again. “Rematch” works the same way as in Single Player but you do not need to wait for the bot to confirm a rematch.


**For more information on special cases like window closure mid-game or network drop out see section “Overview of a Some Features”**

---------------------------------------------------------------------------------------------------------------------

**Wow Factor Explanation:**

The Wow Factor is a Singleplayer mode against a bot of varying levels of difficulty. The three levels are:
- <u>EASY:</u> makes random guesses but once the bot gets a hit then it hunts for neighboring squares
- <u>NORMAL:</u> follows a checkerboard pattern but once the bot gets a hit then it hints for neighboring squares. This strategy follows the strategy outlined in Mark Rober’s Youtube video “I Solved Every Board Game” credited below.
- <u>HARD:</u> randomly always hits your ships every single time

“Rematch” works the same way as in Single Player but you do not need to wait for the bot to confirm a rematch.

---------------------------------------------------------------------------------------------------------------------

**Further Overview of other features:**

- If one instance is already hosting on the machine and another tries to host as well it will force that instance back to the start screen. 
- If either instance for multiplayer exits the game early the game notifies the other instance and puts that instance back to the start menu. The same applies if once instance types CTRL-C in their terminal. 
- If an instance tries to join a game that does not exist a popup occurs to notify the user

---------------------------------------------------------------------------------------------------------------------

**Test Case Coverage Report:**

All of the test files state what they test like important rules, edge cases, invalid inputs, and persistence behavior.
Here is the full test suite code coverage (excludes Networking and GUI code):<br>
<br>
File name with the code coverage:<br><br>
Message.java         - 100.0%<br>
BattleshipModel.java - 96.7%<br>
BattleshipBoard.java - 97.9%<br>
BattleshipShip.java  - 100.0%<br>
OrientationEnum.java - 100.0%<br>
ShipEnum.java - 100.0%<br>
BattleshipController.java - 88.3%<br>
BattleshipBot.java - 99.8%<br>
<br>
The test suite are:<br>

- BattleshipModelTest.java
- MessageTest.java
- BattleShipControllerTest.java
- BattleshipBotTest.java
- BattleshipBoardAndShipTest.java

---------------------------------------------------------------------------------------------------------------------

**All Meeting Notes:**

<u><b>Here is the overview notes for meeting one:</b></u><br>

- For the wow factor bot have the first node do random shots, second is checkerboard pattern from the Mark Rober video, third we could possibly have the “wall” hacks where it always hits your ship
- Our TA Taoseef wants us to email him after our meeting team tomorrow to tell him who is doing what for the next milestone
- Add to the README and state what test cases to look at and the code coverage for each
- Coverage report: Lists 90% statement coverage for non-network and GUI code
- You can on your README state that we have a test suit (one bullet)
- On the README have brief notes from each meeting

<br>

<u><b>Daniel Shapiro’s answers to the questions presented during the 1st meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**

- Basic placement work of the ship on the board object and in all directions
- Ship board allows only one type of ship to be placed not duplicates
- Board does not allow for overlapped ships
- I finished the Ship class
- You can also hit the ship

**What went well, and what should change?**
- The placement of the ship in all directions and ship class
- Will still need to update board for hit map

**What is blocking you?**
- Nothing really for this first milestone
- We have a planned call tomorrow to assign the tickets for milestone 2

**What questions do you need to ask the stakeholder?**
- What is the Include a coverage report and tests
- Just need to know how networking works and what exactly is being passed around
- Need to how to send a hit across a network

**What will each team member work on next?**
**(What will you work on next?)**
- Either networking or wow factor
- We will change roles/ working on things for the next milestone

<br>

<u><b>Ethan Semanko’s answers to the questions presented during the 1st meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**
- Completed the initial BattleshipModel and BattleshipController classes.
- The model handles both player boards, ship placement, readiness, turns, shooting, hit/miss/sunk results, victory conditions, and resetting the game.
- Controller connects the Model to the eventual GUI and networking implementation.
- Added JUnit 5 tests for both classes covering the major game mechanics.
- Can demonstrate the game logic through the Model and Controller tests.

**What went well, and what should change?**
- Was able to build off Daniel's existing Board and Ship classes without needing to rewrite them.
- Got most of the core game logic implemented, including switching turns and determining a winner.
- Kept the Controller relatively simple so it should be easier to integrate with the GUI and networking.
- I still need to fully test everything together and make adjustments based on how the other classes interact.

**What is blocking you?**
- Nothing major right now.

**What questions do you need to ask the stakeholder?**
- Should the Model or Board be responsible for storing and updating the hit map
- What exactly needs to be sent between the two players over the network, especially when someone fires a shot?
- Should the host maintain the entire game state while the client only receives information relevant to them?

**What will each team member work on next?**
**(What will you work on next?)**
- Wow factor ideally

<br>

<u><b>Gabriel Lopez’s answers to the questions presented during the 1st meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**<br>
The rest of the team built the model/controller (up to allowing for ship placement), and basic networking. I worked on the GUI, specifically creating the board and creating the ship placement interface.

**What went well, and what should change?**<br>
Once I figured out how to use a Canvas node to draw all the ships on and figured out how rotations work in JavaFX, the project went smoothly. From here, the only things that need to be implemented are allowing for shots to take place and for maybe the color/background to be improved just so it is visually more appealing.

**What is blocking you?**<br>
The only thing blocking me for the next sprint is having the model/controller finished to allow for the game to be finished. This will allow for the view to be finished, as well as for me to implement the Battleship Bot.

**What questions do you need to ask the stakeholder?**<br>
Are test cases needed for the end of Milestone 2?

**What will each team member work on next?**
**(What will you work on next?)**<br>
I will be implementing the wow factor- a single player bot that the player can play against. My plan is to make it with 3 difficulties, one of which includes the algorithm from a recent Mark Rober board game video.

<br>

<u><b>Kevin Argulles’s answers to the questions presented during the 1st meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**
- I implemented a basic connection experiment between two instances.
- The client has to enter a password to authenticate and enter the message loop
- The server and client send serialized message instances between each other.
- When either side wants to close their connection, they can type exit to send a disconnect message.

**What went well, and what should change?**
- Got the basic network connection working between a Server and Client that passes Message objects around.

**What is blocking you?**
- Nothing is blocking me until I have to integrate the network on a separate thread.

**What questions do you need to ask the stakeholder?**
- (If there is time): are our kanban tasks too broad and should we split them up further?

**What will each team member work on next?**
**(What will you work on next?)**<br>
Pick up work on the GUI, clean up the battleship UI, implement main menu to navigate to single player with bot and multiplayer, linkage for network capabilities

- Resize the board
- Where to put hit map
- All ships laid out at the same time
- Drag and drop (if time)
- Turn indicator
- Start menu
- Name
- Singleplayer (slider for diff.), multiplayer (ip, password)
- Animations (explosion, maybe radar)
- Win/loss screen

<br>
<br>

<u><b>Here is the overview notes for meeting two:</b></u><br>

- Our TA Taoseef does not think we need to do a slide show presentation. He will get back to us on that.
- Instead just do a screen share of the core game and wow factor and film it.
- At the end of the README credit where we got the sprites from and also the meeting notes.
- Go through both the Team Project Spec and the Battleship spec at the end to ensure we have everything we need
- In the README have project setup steps but they do not need to be very detailed. Just enough for the TA to know how to run it for grading. 
- In the README we do not need to have the game rules
- In the README describe how to place ships, the wow factor and what the graceful disconnect and CTRL-C of threading

<br>

<u><b>Daniel Shapiro’s answers to the questions presented during the 2nd meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**<br>
I added the high level threading and networking between the client and server objects that pass the Message object around. I went ahead and did Milestone three by adding in the graceful disconnect and what would happen when someone types in CTRL-C into their terminal. I think this completes the threading requirements for the project.

**What went well, and what should change?**<br>
Although, I did struggle with the threading and graceful disconnect after changing the code I got it to work and have no blocking on either side. I do not think anything needs to be changed since I went ahead and did the threading and networking requirements for milestone 3. 

**What is blocking you?**<br>
I plan on doing the README and Java Doc generation for Milestone 3. What is blocking me is that I need to wait for everyone else to finish their sections so I can properly document them in the README and then generate the Java Doc.

**What questions do you need to ask the stakeholder?**

- On one of the specs it mentions: “Credit external assets, data, libraries, and references”. Do we need to state that we used -ArrayLists etc? 
- Do we need to have a UML for this project?
- Do we need a slide show presentation?
- What is the general format of the README?
- Does the README need to be heavily detailed assuming a non-technical person can understand the setup instructions?

**What will each team member work on next?**
**(What will you work on next?)**<br>
I plan on doing the README and Java Doc 

<br>

<u><b>Ethan Semanko’s answers to the questions presented during the 2nd meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**
- Updated the Model's shooting logic to record hits and misses directly on the Board's hit map.
- Added observer notifications so the GUI knows which player's board changed after a shot.
- Added validation to ensure ships fit entirely within the 10×10 board in all four direction

**What went well, and what should change?**
- Got the shooting logic working with the Board's hit map without needing to completely rewrite the Model.
- Observer notifications were pretty easy to integrate with what Kevin had already implemented.

**What is blocking you?**
- Nothing too much

**What questions do you need to ask the stakeholder?**
- Were we able to hit all of your expectations in all your capacities if not what could we have done to do so.

**What will each team member work on next?**
**(What will you work on next?)**
- Final polish touches on View
- Fun points

<br>

<u><b>Gabriel Lopez’s answers to the questions presented during the 2nd meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**<br>
The team worked on finishing the game logic and handling all network features of the game. I worked on the BattleshipBot, specifically creating the three algorithms for each difficulty level, as well as created controller methods for the controller to use the Battleship Bot.

**What went well, and what should change?**<br>
The hardest part was thinking of edge cases and figuring out how to implement neighbor hunting. Aside from that, the project went well. From here, I just need to finish rigorous testing of the bot code to ensure that it is fully accurate and does not break.

**What is blocking you?**<br>
No blockers this week.

**What questions do you need to ask the stakeholder?**<br>
Is the wow factor good enough as it is right now? For the view, is it okay if the grid lines go over the ship or does the ship have to go over the grid lines?

**What will each team member work on next?**
**(What will you work on next?)**<br>
Next, I will work on finishing the unit tests for the Battleship Bot to at least 90% coverage. In addition, if needed, I will help clean up certain aspects of the view such as making sure the ship sprites are drawn on top of the grid instead of below.

<br>

<u><b>Kevin Argulles’s answers to the questions presented during the 2nd meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**
- Two connected clients can play a complete match from placement to victory.
- Enforce placement rules, readiness, turns, shot results, and hidden information.

**What went well, and what should change?**
- Implementation of the starting screens and the addition of the networking threading
- Will need to clean up how the GUI looks and add in the single player mode

**What is blocking you?**
- Nothing should be blocking me assuming the battleship bot code is working and I do know that Gabriel mentioned he didn’t write test cases for it yet.

**What questions do you need to ask the stakeholder?**
- Nothing this time.

**What will each team member work on next?**
**(What will you work on next?)**
- Implement singleplayer functionality, clean up the game menu to indicate whose turn it is on both ends. General cleanup of my code.
- We plan a presentation and present it on Sunday.

<u><b>Meeting three was over email. No overview notes.</b></u>
<br>
<br>

<u><b>Daniel Shapiro’s answers to the questions presented during the 3rd meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**
- Nothing the Project is Done

**What went well, and what should change?**
- I participated in the video demonstration
- Created the slide presentation
- Generated the JavaDoc
- Created the README

**What is blocking you?**
- The README and slide show was very straight forward
- Nothing needs to change since the project is done

**What questions do you need to ask the stakeholder?**
- Nothing now since the project is done.
- During the milestone I just had to wait for all team members to be done with their parts before I could finish mine

**What will each team member work on next?**
**(What will you work on next?)**
- Nothing at this time.

<br>

<u><b>Ethan Semanko’s answers to the questions presented during the 3rd meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**
- Multiplayer, bot in singleplayer, networking, graceful disconnects, and rematch have all been implemented by the team.
I have done the following things:
- Created a reusable function for animation to show the gifs and images for a certain period of time.
- Created an explosion animation on the sinking of player and enemy ship.
- Implemented Runnable to ensure that the notification of sinking ship completes before the popup appears after the animation ends.
- Modified the size of the window to be able to accommodate game boards.
- Explosion animation and modified GUI demo will be shown


**What went well, and what should change?**
- The coding and communication this week was really good.

**What is blocking you?**
- Not having more time to do fun things.

**What questions do you need to ask the stakeholder?**
- What does a finished project look like to you?
- How does it make you feel?


**What will each team member work on next?**
**(What will you work on next?)**
- Nothing we are all done


<br>

<u><b>Gabriel Lopez’s answers to the questions presented during the 3rd meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**<br>
Nothing left to work on, just study for the final.

**What went well, and what should change?**<br>
The team worked on debugging, finishing test cases, and adding additional fun features to the game like explosions when a ship sinks. As far as what I did, I finished the BattleshipBot, made sure it is bug-free, and finished testing for the BattleshipBot.

**What is blocking you?**<br>
Our group coordination and cooperation to find bugs and figure out how to solve them was good. For me it was really hard to figure out how to test the bot since it makes random decisions, but I eventually made some specific logical test cases as well as brute forced a large number of tests to find new bugs I did not think of before.

**What questions do you need to ask the stakeholder?**<br>
No blockers currently.

**What will each team member work on next?**
**(What will you work on next?)**<br>
Will there be a final stand-up meeting?

<br>

<u><b>Kevin Argulles’s answers to the questions presented during the 3rd meeting:</b></u>

**What did the team complete, and what can you demonstrate?**
**(What did you complete and what can you show?)**<br>
I implemented singleplayer and improvements to the game GUI.

**What went well, and what should change?**<br>
Implementing singleplayer from the bot was fairly trivial, but there was a bug that had to be fixed in the bot at first.

**What is blocking you?**<br>
The singleplayer bot was not tested at the start of the milestone.

**What questions do you need to ask the stakeholder?**<br>
N/A

**What will each team member work on next?**
**(What will you work on next?)**<br>
N/A the project is done

---------------------------------------------------------------------------------------------------------------------

**Asset and Strategy Credits:**

<u>We got the ship sprites from this website:</u><br>
https://opengameart.org/content/sea-warfare-set-ships-and-more
We used the ShipBattleshipHull.png, ShipCarrierHull.png, ShipCruiserHull.png, ShipDestroyerHull.png, ShipPatrolHull.png, ShipSubMarineHull.png.<br><br>

<u>Explosion Animation:</u><br>
https://www.deviantart.com/tatmione/art/Explosion-Sprite-Animated---Game-Art-556964326
We used this Explosion Sprite Animated - Game Art by Tatmione on DeviantArt

For the Normal level of the wow factor we used the strategy that Mark Rober laid out in his Youtube video “I Solved Every Board Game”.
https://www.youtube.com/watch?v=26P1KyvrmjI (12:43 - 13:37)

---------------------------------------------------------------------------------------------------------------------
**Video & Presentation:**

<u>Slide Show Presentation:</u> https://docs.google.com/presentation/d/17nyQoCO3kzYFibOm0ZhILyr_Nkv6ZHlF8IrM3AFxWKU/edit?slide=id.h5cd7a83a8a6e2c6d_0_110#slide=id.h5cd7a83a8a6e2c6d_0_110
<br>
<br>
<u>Video Demo:</u>  https://www.youtube.com/watch?v=ktJvQ44iHtc 

---------------------------------------------------------------------------------------------------------------------
**Notes on the Threading Graceful Disconnect:**

<img width="1145" height="624" alt="mail google" src="https://github.com/user-attachments/assets/6c643d3d-6749-427a-80f9-4a84a7453c44" />

<img width="1145" height="704" alt="mail google" src="https://github.com/user-attachments/assets/0900da0c-f7a8-47f2-8196-3637ae27097f" />

<img width="1145" height="561" alt="mail google" src="https://github.com/user-attachments/assets/54e5ece3-8272-4159-8f8f-aab7bef8b5a5" />


