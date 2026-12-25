# ProgettoSoftware_2025: ROTA (Terni Lapilli)

![language](https://img.shields.io/badge/language-Java%2021-007396?style=flat-square&logo=openjdk&logoColor=white)
![Politecnico di Milano](https://img.shields.io/badge/Politecnico%20di%20Milano-Progetto%20Software-lightgrey?style=flat-square)

Multiplayer implementation of ROTA, an ancient Roman board game that predates Tic-Tac-Toe. Graphical
clients connect to one server, which runs several games at once, with in-game chat and saved
matches. The code follows the MVC architecture.

- Course: Progetto Software (Software Project)
- Academic year: 2024/2025
- Language: Java 21

## Author

- Alessandro Marina (alessandro.marina@mail.polimi.it)

## Implementation status

Legend:

- 🟢: Implemented
- 🟡: Work in progress
- 🔴: Not implemented

Required features:

| Feature                | Status |
|------------------------|--------|
| UML diagrams           | 🟢     |
| Network layer          | 🟢     |
| Model (complete rules) | 🟢     |
| Controller             | 🟢     |
| GUI                    | 🟢     |
| Tests                  | 🟢     |

Advanced features:

| Feature                      | Status |
|------------------------------|--------|
| Persistence                  | 🟢     |
| Multiple games               | 🟢     |
| Chat                         | 🟢     |
| Resilience to disconnections | 🟡     |

## Overview

The project is a software version of ROTA, playable over the network by two players. The deliverable
includes:

- High-level UML diagrams of the architecture and the structure of the application.
- A complete implementation of the game, with the traditional rules.
- Documentation of the client-server communication protocol used for multiplayer.
- Javadoc comments in the source code.
- A unit test of the winning condition.

## Game rules

ROTA is considered an ancestor of Tic-Tac-Toe. This version keeps the original rules and adds
matchmaking, lobby management, chat and a graphical interface.

Elements:

- Board: circular layout with 8 positions on the rim and 1 in the centre, 9 cells in total.
- 3 white pebbles.
- 3 black pebbles.

After the placement phase six of the nine cells are taken, and the three free ones leave room to
move.

Flow of a match:

1. Placement: players alternate turns and place their three pebbles on any free cell.
2. Movement: players alternate turns and slide one pebble along a line of the board to an adjacent
   free cell.
3. Victory: the first player to align their three pebbles in a row wins.

## How to run

A match needs one running server and two clients. Java 21 or later and Maven are required. All the
commands run from the root of the repository.

Server:

```shell
mvn compile exec:java "-Dexec.mainClass=it.polimi.progettosoftware.Launcher" "-Dexec.args=server"
```

Client on the same machine as the server:

```shell
mvn compile exec:java "-Dexec.mainClass=it.polimi.progettosoftware.Launcher"
```

Client on another machine, with the IP address of the server:

```shell
mvn compile exec:java "-Dexec.mainClass=it.polimi.progettosoftware.Launcher" "-Dexec.args=gui 192.168.1.10"
```

## Repository layout

| Path                  | Content                                                              |
| --------------------- | -------------------------------------------------------------------- |
| `src/main/java/`      | Server, client and graphical interface                               |
| `src/main/resources/` | FXML screens, style sheets and images                                |
| `src/test/java/`      | JUnit test of the board                                              |
| `deliveries/`         | UML diagram, project document and technical presentation, in Italian |
| `saves/`              | Saved matches, in JSON                                               |
| `pom.xml`             | Maven build                                                          |
