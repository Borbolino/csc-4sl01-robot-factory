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

## If Kafka no longer starts

Stop Kafka and ZooKeeper and delete their data directories (`log.dirs` and `dataDir` in the configuration files):

```sh
rm -rf /tmp/kafka-logs /tmp/zookeeper
```
