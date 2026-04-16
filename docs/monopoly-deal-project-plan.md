# Monopoly Deal Java Maven Project Plan

## 1. Project Goal

Build a Java implementation of `Monopoly Deal` that satisfies the course document:

- correct game requirements elicitation
- clear object-oriented design
- at least five design pattern types
- testing of core methods
- Git-based teamwork evidence
- optional GUI preferred

This project should be implemented in **Java with Maven** and developed in phases:

- Phase 1: requirements, UML, project plan, work split
- Phase 2: implementation, tests, explanation, GitHub repository, demo

## 2. Confirmed Game Facts

Based on the referenced game information:

- players: `2-5`
- typical play time: about `15 minutes`
- deck size: `110 cards`
- win condition: first player to collect `3 complete property sets` of different colors
- turn structure:
  - draw `2` cards at start of turn
  - if player has `0` cards, draw `5` instead
  - play up to `3` cards
  - discard down to `7` cards at end of turn
- players pay only from cards on the table, not from hand
- no change is given when paying

Important card groups to model:

- property cards
- wild property cards
- money cards
- action cards
- rent cards
- house and hotel cards
- reaction card: `Just Say No`

## 3. Recommended Scope

To keep the project feasible and aligned with software engineering grading, implement in two layers:

### Core scope

- full game rules for 2-5 players
- turn management
- deck, discard, hand, bank, property area
- action resolution
- win detection
- text log of game events
- unit tests for rule engine

### Stretch scope

- JavaFX GUI
- AI player strategies
- save/load game
- replay log

Recommendation: finish the full **core scope** first, then add a lightweight GUI on top of the same domain model.

## 4. Functional Requirements

### User requirements

- As a player, I can start a new game with 2-5 players.
- As a player, I can draw cards, play cards, bank money, build property sets, and end my turn.
- As a player, I can use action cards to charge rent, steal, swap, or demand money.
- As a player, I can rearrange wild property cards during my own turn.
- As a player, I can see each player's bank, property sets, and hand count.
- As a player, I can be notified when an action is blocked by `Just Say No`.
- As a player, I can win immediately after forming 3 full sets on my turn.

### System requirements

- The system shall initialize a legal deck of 110 cards.
- The system shall enforce turn order and the 3-action limit.
- The system shall enforce hand-size discard to 7 cards.
- The system shall validate whether a card can be played in the current context.
- The system shall resolve payment rules correctly.
- The system shall prevent illegal steals from completed sets where rules disallow it.
- The system shall detect the win condition after every state-changing action.
- The system shall keep the game state consistent after action cancellation and counter-cancellation.

## 5. Non-Functional Requirements

- maintainable: small classes, low coupling, clear responsibilities
- testable: rule logic independent from GUI
- reusable: shared game engine for CLI and GUI
- extensible: new player types or optional rules can be added
- understandable: UML diagrams align with implementation
- robust: invalid moves should return controlled error messages, not crash

## 6. Suggested Architecture

Use a layered structure:

1. `domain`
   - pure game model
   - cards, players, sets, bank, deck, actions
2. `application`
   - game orchestration and use cases
   - turn flow, rule checking, action resolution
3. `ui`
   - CLI or JavaFX presentation
4. `persistence` optional
   - save/load or replay support

Recommended package layout:

```text
src/main/java/com/monopolydeal
  app/
  domain/card/
  domain/player/
  domain/state/
  domain/value/
  service/
  rule/
  factory/
  observer/
  ui/cli/
  ui/gui/
```

## 7. Core Classes

### Domain entities

- `Game`
- `Player`
- `Deck`
- `DiscardPile`
- `Hand`
- `Bank`
- `PropertyArea`
- `PropertySet`

### Card hierarchy

- `Card` interface or abstract class
- `PropertyCard`
- `WildPropertyCard`
- `MoneyCard`
- `ActionCard`
- `RentCard`
- `PassGoCard`
- `SlyDealCard`
- `ForcedDealCard`
- `DealBreakerCard`
- `DebtCollectorCard`
- `BirthdayCard`
- `JustSayNoCard`
- `HouseCard`
- `HotelCard`
- `DoubleRentCard`

### Supporting enums / value types

- `ColorGroup`
- `CardType`
- `TurnPhase`
- `ActionType`
- `GameStatus`

## 8. Recommended Design Patterns

The assignment explicitly expects pattern usage. A clean mapping is:

1. **Singleton**
   - `GameRules` or `CardCatalog`
   - one shared source for immutable rule definitions

2. **Facade**
   - `GameFacade`
   - simple API for UI:
     - `startGame(...)`
     - `playCard(...)`
     - `moveWildCard(...)`
     - `endTurn()`
     - `getGameView()`

3. **Observer**
   - `GameEventPublisher` and listeners
   - UI, logger, and replay recorder subscribe to events

4. **MVC**
   - Model: `Game`, `Player`, cards, rules
   - View: CLI view or JavaFX screens
   - Controller: turn commands from player/UI

5. **State**
   - `TurnState` hierarchy
   - examples:
     - `DrawPhaseState`
     - `ActionPhaseState`
     - `DiscardPhaseState`
     - `GameOverState`

6. **Strategy**
   - `PlayerStrategy`
   - `HumanStrategy`, `RandomAiStrategy`, `GreedyAiStrategy`

7. **Factory Method / Abstract Factory**
   - `CardFactory`
   - creates deck cards from card definitions

8. **Command**
   - `PlayCardCommand`, `BankCardCommand`, `EndTurnCommand`
   - useful for GUI, replay, and testing

You only need at least five pattern types. The safest submission is:

- Singleton
- Facade
- Observer
- MVC
- State
- Strategy

## 9. Rule Engine Design

Keep rules out of UI classes. A strong split is:

- `TurnManager`: controls draw, play count, discard, next player
- `ActionResolver`: resolves card effects
- `PaymentService`: decides how debt is paid
- `WinChecker`: checks 3 complete sets
- `MoveValidator`: checks legal moves before applying them

This separation helps with UML, testing, and avoiding large classes.

## 10. Suggested UML Deliverables

For Phase 1, prepare at least:

- `Use Case Diagram`
  - start game
  - draw cards
  - play card
  - bank card
  - collect rent
  - steal property
  - pay debt
  - end turn
  - win game

- `Class Diagram`
  - show card hierarchy
  - player/game relations
  - services and pattern-related classes

- `Sequence Diagrams`
  - player plays rent card
  - player uses `Just Say No`
  - player pays debt
  - system checks win condition

## 11. Testing Plan

Recommended test targets:

- deck initialization has correct card count
- dealing gives each player 5 cards
- turn starts with correct draw amount
- player cannot play more than 3 cards in one turn
- rent/payment resolution uses bank and properties only
- no change is given
- `Sly Deal` cannot steal from a completed set
- `Forced Deal` swaps valid properties only
- `Just Say No` cancels an action correctly
- chained `Just Say No` is resolved correctly
- win condition triggers only for 3 different complete sets
- end-turn discard reduces hand to 7

Priority: test rule-heavy methods, not trivial getters/setters.

## 12. Maven Recommendations

Recommended Maven structure:

```text
src/main/java
src/test/java
src/main/resources
src/test/resources
docs
```

Recommended future dependencies:

- JUnit 5 for unit testing
- AssertJ optional for readable assertions
- JavaFX if you implement GUI

Important engineering recommendation:

- keep the engine independent from JavaFX
- UI should call the engine through `GameFacade`

## 13. Incremental Delivery Plan

### Week 1

- elicit rules
- write functional and non-functional requirements
- identify use cases
- draft class diagram

### Week 2

- implement card model
- implement deck and player zones
- implement turn flow

### Week 3

- implement action resolution
- implement payment logic
- implement win detection

### Week 4

- write unit tests for core rules
- refactor responsibilities
- finalize class diagram against actual code

### Week 5

- add CLI or JavaFX GUI
- connect UI through facade/controller

### Week 6

- fix bugs
- improve test coverage
- prepare report and demo

## 14. Team Division Example

For a 5-person team, a good split is:

- Member 1: requirements, use cases, class diagram
- Member 2: card model and deck logic
- Member 3: turn manager and action resolver
- Member 4: tests and validation logic
- Member 5: GUI and integration

All members should also:

- review pull requests
- commit frequently
- update UML when implementation changes

## 15. Practical Advice For This Repository

Current repository is only a scaffold. The next sensible implementation order is:

1. create `com.monopolydeal` packages
2. implement immutable card definitions
3. implement `Player`, `Deck`, `Game`
4. implement `TurnManager` and `ActionResolver`
5. add `GameFacade`
6. add JUnit tests
7. add CLI first, GUI second

If you want the cleanest path to a high mark, do **CLI-first plus strong tests**, then add a small GUI on top rather than starting from GUI.
