# Robotic Factory Simulator

Final project for the CSC_4SL01_TP (Programmation Avancée et Gestion de Projet en Java) course at Télécom Paris

## Authors:

- KAKEYA Kim (@kakeyak)
- AGOSTINI João (@borbolino)

## Setup

Import two projects into Eclipse:

- `fr.tp.inf112.projects.robotsim`: File > Import > Existing Projects into Workspace. Uncheck "Search for nested projects" and "Copy projects into workspace".
- `fr.tp.slr201.projects.robotsim.service.simulation`: File > Import > Maven > Existing Maven Projects. It shows up as `simulation`.

Development used Kafka 3.9.2

## Execution

1. ZooKeeper:
   `bin/zookeeper-server-start.sh config/zookeeper.properties`
2. Kafka:
   `bin/kafka-server-start.sh config/server.properties`
3. `PersistenceServer` (run configuration in eclipse).
4. `simulation` project: right-click `SimulationApplication.java` > Run As > Java Application.
5. `SimulatorApplication` (run configuration in eclipse).

Do File > Save Canvas first and give it a name. The microservice loads the model from the persistence server by name, so Start won't work on an unsaved model. Then Animation > Start Animation.

## Re-run

The microservice keeps every model it has simulated in memory. So if you click Start again on the same name, it continues the old run instead of starting over. To restart, stop the microservice (red square in its console.) Run it again, then File > Open Canvas and Start.
