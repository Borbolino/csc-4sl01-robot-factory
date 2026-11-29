# Robotic Factory Simulator

## Setup (once)

Import two projects into Eclipse:

- `fr.tp.inf112.projects.robotsim`: File > Import > Existing Projects into Workspace. Uncheck "Search for nested projects" and "Copy projects into workspace".
- `fr.tp.slr201.projects.robotsim.service.simulation`: File > Import > Maven > Existing Maven Projects. It shows up as `simulation`.

You also need Kafka 3.9.2 (https://kafka.apache.org/downloads). Unzip it anywhere.

## Local version (no Kafka, no servers)

Run `SimulatorApplication-local` (Run > Run Configurations). Then Animation > Start Animation.

## Distributed version

Start these in order, and wait for each one before starting the next.

1. ZooKeeper, in a terminal, from the Kafka folder:
   `bin/zookeeper-server-start.sh config/zookeeper.properties`
2. Kafka, in a second terminal:
   `bin/kafka-server-start.sh config/server.properties`
   Wait for `started (kafka.server.KafkaServer)`.
3. `PersistenceServer` (run configuration). Wait for `listening on port 8091`.
4. The microservice: in the `simulation` project, right-click `SimulationApplication.java` > Run As > Java Application. Wait for `Started SimulationApplication`.
5. `SimulatorApplication` (run configuration). The window opens.

In the window, do File > Save Canvas first and give it a name. The microservice loads the model from the persistence server by name, so Start won't work on an unsaved model. Then Animation > Start Animation. The robots start moving after about a second.

The robots stop for good at the conveyor, because the door to the charging station is closed. That's expected.

## Running it again

The microservice keeps every model it has simulated in memory. So if you click Start again on the same name, it continues the old run instead of starting over. To start fresh, stop the microservice (red square in its console), run it again, then File > Open Canvas and Start.

Only one microservice can run at a time. If the console says port 8080 is already in use, an old one is still running. Find its console in the Console view dropdown and stop it.

## Stopping

Stop the window, the microservice and `PersistenceServer` in Eclipse, then Kafka and ZooKeeper with Ctrl+C.

If Kafka won't start anymore, stop both and delete `/tmp/kafka-logs` and `/tmp/zookeeper`.
