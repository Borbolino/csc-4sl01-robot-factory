# Kafka for the event-driven simulator (exercise 4)

Kafka **3.9.2** with ZooKeeper, as in the exercise. 3.9 is the last Kafka line that still runs with ZooKeeper
(4.x is KRaft only), and 3.9.2 is the `kafka-clients` version used by Spring Boot 3.5.16, so the broker, the
simulation microservice and the simulator viewer all use the same Kafka version.

## Install

```sh
mkdir -p ~/opt && cd ~/opt
curl -O https://archive.apache.org/dist/kafka/3.9.2/kafka_2.13-3.9.2.tgz
curl -O https://archive.apache.org/dist/kafka/3.9.2/kafka_2.13-3.9.2.tgz.sha512
shasum -a 512 kafka_2.13-3.9.2.tgz   # compare with the .sha512 file
tar xzf kafka_2.13-3.9.2.tgz
```

In `kafka_2.13-3.9.2/config/server.properties`, make sure the listener is on localhost:

```properties
listeners=PLAINTEXT://localhost:9092
```

## Start (one terminal each, from `~/opt/kafka_2.13-3.9.2`)

```sh
bin/zookeeper-server-start.sh config/zookeeper.properties
bin/kafka-server-start.sh config/server.properties
```

## Test topic

```sh
bin/kafka-topics.sh --create --topic my-test-topic --bootstrap-server localhost:9092
bin/kafka-console-consumer.sh --topic my-test-topic --from-beginning --bootstrap-server localhost:9092
bin/kafka-console-producer.sh --topic my-test-topic --bootstrap-server localhost:9092
```

Lines typed in the producer terminal appear in the consumer terminal.

## Simulation topics

The simulation microservice creates one topic per simulated factory model, named `simulation-<factory id>`.
To follow the events of a model:

```sh
bin/kafka-console-consumer.sh --topic simulation-test.factory --bootstrap-server localhost:9092
```

## Running the event-driven simulator

Start, in this order:

1. ZooKeeper and the Kafka broker (see above)
2. `PersistenceServer` (launch configuration in `fr.tp.inf112.projects.robotsim/config/` or `.vscode/launch.json`)
3. The simulation microservice: `./mvnw spring-boot:run` in `fr.tp.slr201.projects.robotsim.service.simulation`
   (or the "SimulationApplication (microservice)" VS Code launch)
4. `SimulatorApplication` (distributed by default)

In the simulator window, save the model first (File › Save): the microservice reads it from the persistence
server by its name. Then Animation › Start: the robots move as the simulation events arrive, and Animation › Stop
ends the simulation. While it runs, the events can be followed with the console consumer of the previous section.

## If Kafka no longer starts

Stop Kafka and ZooKeeper and delete their data directories (`log.dirs` and `dataDir` in the configuration files):

```sh
rm -rf /tmp/kafka-logs /tmp/zookeeper
```
