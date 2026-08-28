# ProgettoSoftware_2025 - ROTA (Terni Lapilli)

![Java](https://img.shields.io/badge/Java-21-007396?style=flat-square&logo=openjdk&logoColor=white)
![Politecnico di Milano](https://img.shields.io/badge/Politecnico%20di%20Milano-Progetto%20Software-lightgrey?style=flat-square)

Multiplayer implementation of ROTA, the ancient Roman board game that predates Tic-Tac-Toe, with
client-server networking, MVC architecture, graphical client, in-game chat,
multiple concurrent games and match persistence.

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
- A complete implementation of the game, faithful to the traditional rules.
- Documentation of the client-server communication protocol used for multiplayer.
- Source code organized in modular packages, so the game can be extended later.
- Javadoc documentation generated from the codebase.
- Unit tests covering the key components and behaviours.

## Game rules

ROTA is simple to learn but tactical, and is considered the ancient ancestor of Tic-Tac-Toe. This
digital adaptation keeps the original mechanics and adds matchmaking, lobby management, chat and a
graphical interface.

Elements:

- Board: circular layout with 8 positions on the rim and 1 in the centre, 9 cells in total.
- 3 white pebbles.
- 3 black pebbles.

Six pebbles on nine cells leave three cells free at any time, which is what makes movement possible
after the placement phase.

Flow of a match:

1. Placement: players alternate turns and place their three pebbles on any free cell.
2. Movement: players alternate turns and slide one pebble along a line of the board to an adjacent
   free cell.
3. Victory: the first player to align their three pebbles in a row wins.

## How to run

The deliverable is a single executable jar, [ROTA.jar](deliveries/ROTA.jar), started from the command
line. A match needs one running server and at least two clients. Java 21 or later is required.

Server:

```shell
java -jar ROTA.jar server
```

Command-line client:

```shell
java -jar ROTA.jar [ip]
```

Graphical client:

```shell
java -jar ROTA.jar gui [ip]
```

If `ip` is omitted, the client connects to `localhost` (`127.0.0.1`).

On Windows, if `java` is not on the `PATH`, call the executable with its full path:

```powershell
& "C:\Program Files\Java\jdk-21\bin\java" -jar ROTA.jar server
```
