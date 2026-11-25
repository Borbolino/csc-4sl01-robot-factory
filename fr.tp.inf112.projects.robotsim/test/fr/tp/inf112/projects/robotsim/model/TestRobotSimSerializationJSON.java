package fr.tp.inf112.projects.robotsim.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.logging.Logger;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;

import fr.tp.inf112.projects.canvas.model.impl.BasicPoint;
import fr.tp.inf112.projects.graph.impl.BasicVertex;
import fr.tp.inf112.projects.robotsim.model.path.AbstractFactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.path.CustomDijkstraFactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.path.FactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.path.JGraphTDijkstraFactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.shapes.BasicPolygonShape;
import fr.tp.inf112.projects.robotsim.model.shapes.CircularShape;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

/**
 * Checks that the factory model can be converted into JSON text and back with Jackson.
 */
public class TestRobotSimSerializationJSON {

	private static final Logger LOGGER = Logger.getLogger(TestRobotSimSerializationJSON.class.getName());

	private final ObjectMapper objectMapper;

	public TestRobotSimSerializationJSON() {
		objectMapper = new ObjectMapper();

		final PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
				.allowIfSubType(PositionedShape.class.getPackageName())
				.allowIfSubType(Component.class.getPackageName())
				.allowIfSubType(BasicVertex.class.getPackageName())
				// Points of the conveyor polygon shape
				.allowIfSubType(BasicPoint.class.getPackageName())
				.allowIfSubType(ArrayList.class.getName())
				.allowIfSubType(LinkedHashSet.class.getName())
				.build();
		objectMapper.activateDefaultTyping(typeValidator, ObjectMapper.DefaultTyping.NON_FINAL);
	}

	/**
	 * The factory model of {@code SimulatorApplication.main()}.
	 */
	public static Factory createFactory() {
		final Factory factory = new Factory(200, 200, "Simple Test Puck Factory", 5);
		final Room room1 = new Room(factory, new RectangularShape(20, 20, 75, 75), "Production Room 1");
		new Door(room1, Room.WALL.BOTTOM, 10, 20, true, "Entrance");
		final Area area1 = new Area(room1, new RectangularShape(35, 35, 50, 50), "Production Area 1");
		final Machine machine1 = new Machine(area1, new RectangularShape(50, 50, 15, 15), "Machine 1");

		final Room room2 = new Room(factory, new RectangularShape(120, 22, 75, 75), "Production Room 2");
		new Door(room2, Room.WALL.LEFT, 10, 20, true, "Entrance");
		final Area area2 = new Area(room2, new RectangularShape(135, 35, 50, 50), "Production Area 1");
		final Machine machine2 = new Machine(area2, new RectangularShape(150, 50, 15, 15), "Machine 1");

		final int baselineSize = 3;
		final int xCoordinate = 10;
		final int yCoordinate = 165;
		final int width = 10;
		final int height = 30;
		final BasicPolygonShape conveyorShape = new BasicPolygonShape();
		conveyorShape.addPoint(new BasicPoint(xCoordinate, yCoordinate));
		conveyorShape.addPoint(new BasicPoint(xCoordinate + width, yCoordinate));
		conveyorShape.addPoint(new BasicPoint(xCoordinate + width, yCoordinate + height - baselineSize));
		conveyorShape.addPoint(new BasicPoint(xCoordinate + width + baselineSize, yCoordinate + height - baselineSize));
		conveyorShape.addPoint(new BasicPoint(xCoordinate + width + baselineSize, yCoordinate + height));
		conveyorShape.addPoint(new BasicPoint(xCoordinate - baselineSize, yCoordinate + height));
		conveyorShape.addPoint(new BasicPoint(xCoordinate - baselineSize, yCoordinate + height - baselineSize));
		conveyorShape.addPoint(new BasicPoint(xCoordinate, yCoordinate + height - baselineSize));
		final Conveyor conveyor1 = new Conveyor(factory, conveyorShape, "Conveyor 1");

		final Room chargingRoom = new Room(factory, new RectangularShape(125, 125, 50, 50), "Charging Room");
		new Door(chargingRoom, Room.WALL.RIGHT, 10, 20, false, "Entrance");
		final ChargingStation chargingStation = new ChargingStation(factory, new RectangularShape(150, 145, 15, 15),
				"Charging Station");

		final int factoryPathResolution = factory.getPathResolution();
		final FactoryPathFinder jgraphPahtFinder = new JGraphTDijkstraFactoryPathFinder(factory, factoryPathResolution);
		final Robot robot1 = new Robot(factory, jgraphPahtFinder, new CircularShape(5, 5, 2), new Battery(10),
				"Robot 1");
		robot1.addTargetComponent(machine1);
		robot1.addTargetComponent(machine2);
		robot1.addTargetComponent(conveyor1);
		robot1.addTargetComponent(chargingStation);

		final FactoryPathFinder customPathFinder = new CustomDijkstraFactoryPathFinder(factory, factoryPathResolution);
		final Robot robot2 = new Robot(factory, customPathFinder, new CircularShape(45, 5, 2), new Battery(10),
				"Robot 2");
		robot2.addTargetComponent(machine1);
		robot2.addTargetComponent(machine2);
		robot2.addTargetComponent(conveyor1);
		robot2.addTargetComponent(chargingStation);

		factory.setId("test.factory");

		return factory;
	}

	private Factory roundTrip(final Factory factory)
			throws JsonProcessingException {
		final String factoryAsJsonString = objectMapper.writeValueAsString(factory);
		LOGGER.info(factoryAsJsonString);

		final Factory roundTrip = objectMapper.readValue(factoryAsJsonString, Factory.class);
		LOGGER.info(roundTrip.toString());

		return roundTrip;
	}

	@Test
	public void testSerialization()
			throws JsonProcessingException {
		final Factory myFactory = createFactory();
		final Factory roundTrip = roundTrip(myFactory);

		// Everything that is serialized was read back: serializing again gives the same text
		assertEquals(objectMapper.writeValueAsString(myFactory), objectMapper.writeValueAsString(roundTrip));
		assertEquals(myFactory.toString(), roundTrip.toString());
	}

	@Test
	public void testReferencesAreRestored()
			throws JsonProcessingException {
		final Factory roundTrip = roundTrip(createFactory());
		final List<Component> components = roundTrip.getComponents();

		for (final Component component : components) {
			// @JsonBackReference, set by Jackson when reading the @JsonManagedReference list
			assertSame(roundTrip, component.getFactory(), component.getName());

			if (component instanceof Area) {
				assertContainsInstance(components, ((Area) component).getMachine());
			} else if (component instanceof Room) {
				((Room) component).getAreas().forEach(area -> assertContainsInstance(components, area));
				((Room) component).getDoors().forEach(door -> assertContainsInstance(components, door));
			} else if (component instanceof Robot) {
				final Robot robot = (Robot) component;
				robot.getTargetComponents().forEach(target -> assertContainsInstance(components, target));
				assertSame(roundTrip, ((AbstractFactoryPathFinder<?, ?>) robot.getPathFinder()).getFactoryModel());
			}
		}
	}

	@Test
	public void testRoundTripFactoryCanBeSimulated()
			throws JsonProcessingException, InterruptedException {
		final Factory roundTrip = roundTrip(createFactory());
		final List<Robot> robots = new ArrayList<>();
		final List<Position> startPositions = new ArrayList<>();

		for (final Component component : roundTrip.getComponents()) {
			if (component instanceof Robot) {
				robots.add((Robot) component);
				startPositions.add(new Position(component.getxCoordinate(), component.getyCoordinate()));
			}
		}

		assertFalse(robots.isEmpty());

		roundTrip.startSimulation();
		Thread.sleep(1000);
		roundTrip.stopSimulation();

		for (int index = 0; index < robots.size(); index++) {
			final Robot robot = robots.get(index);
			assertNotEquals(startPositions.get(index), robot.getPosition(), robot.getName() + " did not move");
		}
	}

	private static void assertContainsInstance(final List<Component> components,
			final Component component) {
		assertTrue(components.stream().anyMatch(candidate -> candidate == component),
				component + " is not the instance of the factory components");
	}
}
