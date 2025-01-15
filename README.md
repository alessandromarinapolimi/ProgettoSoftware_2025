# Progetto Software 2025

- Voto finale: 

Members of the project:
- Alessandro Marina (alessandro.marina@mail.polimi.it)

## Implemented features
Legend:

- 🟢: Implemented
- 🟡: Work in Progress
- 🔴: Not Implemented

| Feature                        | Status |
|--------------------------------|--------|
| UML                            | 🟢     |
| Network                        | 🟢     |
| Model (Complete Rules)         | 🟢     |
| Controller                     | 🟢     |
| Test                           | 🟢     |
| GUI                            | 🟢     |
| Persistence                    | 🟢     |
| Multiple Games                 | 🟢     |
| Chat                           | 🟢     |

## Advanced features
| Feature                         | Status |
|---------------------------------|--------|
| Persistence                     | 🟢     |
| Multiple Games                  | 🟢     |
| Chat                            | 🟢     |
| Resilience to Disconnections    | 🟡     |


## About the Project
The project involves developing a software version of the ancient Roman board game ROTA (also known as Terni Lapilli).
The final project includes:

- High-level UML diagrams illustrating the application's architecture and structure.
- Functional implementation of the game, ensuring it adheres to the traditional rules of ROTA.
- Documentation of the communication protocol between client and server for multiplayer functionality.
- Source code for the game implementation, ensuring clarity and modularity for future enhancements.
- Javadoc documentation generated directly from the codebase for easy reference.
- Unit tests to verify the correctness of key components and functionality.

## About ROTA (Terni Lapilli)
Experience the strategy and simplicity of ROTA, a traditional Roman board game and the ancient predecessor of Tic-Tac-Toe. Known for its accessibility and tactical depth, ROTA offers a compact yet engaging gameplay experience. This digital adaptation brings the ancient game to modern players, preserving its core mechanics while enhancing the experience with contemporary features such as matchmaking, lobby management, and a dynamic graphical interface.

Game Elements:
- Board: A circular layout divided into 8 outer positions and 1 central position.
- 3 White pebbles
- 3 Black pebbles


### How to play
The game consists in a jar file named ROTA.jar](deliveries/ROTA.jar) that can be started by command line. In order to start playing you'll need to start the Server and at least two Clients.

#### Server
```shell 
      & "C:\Program Files\Java\jdk-21\bin\java" "-jar" "ROTA.jar" "server"
```

#### Client
```shell 
      & "C:\Program Files\Java\jdk-21\bin\java" "-jar" "ROTA.jar" [ipParameter]
```
```shell 
      & "C:\Program Files\Java\jdk-21\bin\java" "-jar" "ROTA.jar" "gui" [ipParameter]
```

(If ipParameter is not given localhost "127.0.0.1" is used instead)
