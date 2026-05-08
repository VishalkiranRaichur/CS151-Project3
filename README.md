# CS151 Project 3 (JavaFX Maven) – Blackjack + Snake

## 1. Overview
This is my CS151 Project 3 game application built with **JavaFX** using a **Maven** project.  
It includes a simple “game manager” flow (login / create account) and two playable games:

- **Blackjack** (betting + hit/stand + dealer + computer players)
- **Snake** (movement + food + growth + collision + pause + restart)

I completed this project **individually** because I did not have a group.

## 2. Design
### Project structure (high-level)
- **`app`**: application entry point and launching the JavaFX app
- **`manager`**: view switching + toolbar navigation (Main Menu button)
- **`storage`**: reading/writing account and high score files
- **`blackjack`**: Blackjack game model + view
- **`snake`**: Snake game screen and entities
- **`utils`**: small helpers (encryption + music)

### Storage files
- **`user_accounts.txt`**: stores usernames and **encrypted passwords** (not plain text)
- **`high_scores.txt`**: stores scores for **Blackjack** and **Snake**

### OOP requirements (interfaces + inheritance + encapsulation)
I tried to keep the code simple, but still show OOP ideas:
- **Interfaces**
  - `blackjack.BlackjackStrategy` (computer hit/stand decisions)
  - `snake.DrawableEntity` (entities that return a `Rectangle` shape)
- **Inheritance**
  - `blackjack.ComputerPlayer extends BlackjackPlayer`
  - `snake.SnakeSegment extends SnakeEntity` and `snake.FoodEntity extends SnakeEntity`
- **Encapsulation**
  - fields are kept private, and access happens through methods (getters/setters where needed)

## 3. Installation Instructions
### Requirements
- **Java 22** (project is set to `maven.compiler.source/target = 22`)
- **Maven**

### Steps
1. Open the project folder in IntelliJ (or another Java IDE).
2. Let Maven download dependencies.
3. Run the app using one of these:

**Option A (Maven):**
```bash
mvn javafx:run
```

**Option B (IDE):**
Run the main class listed in `pom.xml` (`app.Main`).

## 4. Usage
### Login / Create Account
- Start the app and create an account (or login).
- Passwords are stored in `user_accounts.txt` using a simple reversible encryption method (extra credit).

### Main Menu
- Main Menu shows **Top 5 Blackjack** and **Top 5 Snake** scores.
- Choose **Play Blackjack** or **Play Snake**.
- The toolbar always has a **Main Menu** button to return.

### Blackjack
- Enter a bet and click **Start New Round**
- Use **Hit** / **Stand**
- There are **computer players** and a **dealer**
- **Save Game** shows an **encrypted save string** you can copy
- **Load Game** lets you paste the encrypted string to restore the round state

### Snake
- Use **arrow keys** to move
- Food spawns on the grid; eating food increases score and makes the snake grow
- Collision with walls or self ends the game
- **ESC** pauses/unpauses
- **Restart** resets score, snake, and food
- There are also **on-screen arrow buttons** as backup controls

## 5. Contributions
This was completed **individually**.  
No outside contributors.

## 6. Extra Credit
- **Encryption**
  - `utils.EncryptionUtil` uses a simple reversible method (**XOR + Base64**) so passwords are not stored as plain text.
  - Blackjack save strings are also shown in encrypted form.
- **Music**
  - `utils.MusicPlayer` plays **local mp3 files** using JavaFX `MediaPlayer`.
  - Blackjack and Snake use **different tracks** and music loops quietly.
  - Music switches when switching games, and stops when returning to Main Menu.

### Music file placement
Put your mp3 files here:
- `src/main/resources/music/blackjack.mp3`
- `src/main/resources/music/snake.mp3`

If the files are missing, the app will not crash (it just won’t play music).

## 7. Demo Video Link
Demo video (replace with your link):
- `PASTE_YOUR_DEMO_VIDEO_LINK_HERE`

