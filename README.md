# Casino Practice — CS 2114 Project 3 (Group 66)

**Team Members:** Michaela, Glenn, Will, Aidan  
**Overview:** Casino Practice is a Java casino card-game simulator built using the Model-View-Controller (MVC) architecture, backed by a custom singly linked `LinkedQueue<E>` for turn rotation and deck management.

---

## How to Compile and Run the Program

### Eclipse 
1. Import the project into Eclipse (**File > Import > General > Existing Projects into Workspace**).
2. Right-click `PokerApp.java` in the Package Explorer.
3. Select **Run As > Java Application**.

---

## How to Compile and Run the Tests

### Eclipse
1. Right-click the project or test folder in the Package Explorer.
2. Select **Run As > JUnit Test**.

---

## Final Attribution Table

| File | Team Member(s) | Contribution Summary |
| `Card.java` | Michaela | Implemented immutable card representation with suit, rank (2–14), and rank comparison logic. |
| `CardTest.java` | Michaela | Wrote JUnit tests covering card construction, getters, rank comparisons, and invalid inputs. |
| `Player.java` | Michaela | Implemented player state management (chips, current bet, hand list, folded status, human/bot flag). |
| `PlayerTest.java` | Michaela | Wrote JUnit tests verifying chip updates, betting state resets, and fold flags. |
| `SessionStats.java` | Michaela | Implemented session tracking for wins, losses, and net chip gain/loss with input validation. |
| `SessionStatsTest.java` | Michaela | Wrote JUnit tests for win/loss recording, net gain math, and negative-amount exceptions. |
| `HandEvaluator.java` | Michaela | Implemented 5-card community and hole card hand-ranking logic and tie-breaking evaluation. |
| `HandEvaluatorTest.java` | Michaela | Wrote JUnit tests verifying hand hierarchy, tie splits, and invalid board sizes. |
| `LinkedQueue.java` | Aidan | Implemented custom generic singly linked queue (`enqueue`, `dequeue`, `peek`, `isEmpty`) for deck and turn order. |
| `LinkedQueueTest.java` | Aidan | Wrote JUnit tests covering FIFO ordering, boundary conditions, and null/empty exceptions. |
| `GameSnapshot.java` | Aidan | Implemented immutable read-only game state snapshot hiding bot hole cards until showdown. |
| `GameSnapshotTest.java` | Aidan | Wrote JUnit tests verifying defensive copying, state accuracy, and hidden bot card protection. |
| `GameHandler.java` | Will | Implemented core game engine managing deck/turn queues, dealing streets, pot logic, and showdown payouts. |
| `GameHandlerTest.java` | Will | Wrote JUnit tests covering hand dealing, out-of-order street exceptions, action application, and session resets. |
| `ComputerAction.java` | Will | Implemented bot decision-making logic for choosing legal actions and bet/raise sizing. |
| `ComputerActionTest.java` | Will | Wrote JUnit tests verifying legal bot action selection, chip bounds, and human-player exceptions. |
| `PokerController.java` | Will | Implemented main game loop, console input parsing/validation, and Model-View snapshot coordination. |
| `PokerControllerTest.java` | Will | Wrote unit tests verifying input format validation and controller flow. |
| `PlayerAction.java` | Glenn | Implemented per-turn legal action rules (`check`, `bet`, `raise`, `fold`) and state validation. |
| `PlayerActionTest.java` | Glenn | Wrote JUnit tests covering legal first-to-act vs. facing-bet moves and illegal action exceptions. |
| `PokerApp.java` | Glenn | Implemented console View rendering `GameSnapshot` state, prompts, and error messages without model coupling. |
| `CardBlackJack.java` | Glenn | Implemented immutable card representation with suit, rank (2-10) including aces(11 or 1) and face cards, and rank comparison logic. |
| `DealerBlackJack.java` | Glenn | Implemented dealer decision-making logic. |
| `DeckBlackJack.java` | Glenn | Uses CardBlackJack.java to create card objects to then be put into a deck|
| `GameBlackJack.java` | Glenn | Implemented core game mechanics and such as betting, hitting, or standing in a typical game of blackjack|
| `HandBlackJack.java` | Glenn | Evaluates hand of player if its over 21 or a bust and clears hands|
| `LinkedQueueBlackJack.java` | Glenn | Implemented custom generic singly linked queue (`enqueue`, `dequeue`, `peek`, `isEmpty`) for deck and turn order. |
| `MainBlackJack.java` | Glenn | Implements player's name and how many chips the play has|
| `PlayerBlackJack.java` | Glenn | Implemented player state management (chips, current bet, hand list, folded status. |


---

## GenAI Usage Note (Since Deliverable 4)
, Generative AI (Gemini / ChatGPT) was used strictly as a support tool to troubleshoot edge-case JUnit test failures, refine console formatting, and structure this `README.md`. All core data structures (`LinkedQueue<E>`), game logic, and test assertions were written, verified, and debugged by the team members listed above.
