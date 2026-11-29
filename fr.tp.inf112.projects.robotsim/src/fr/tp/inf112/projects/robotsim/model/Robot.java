package fr.tp.inf112.projects.robotsim.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Logger;

import com.fasterxml.jackson.annotation.JsonIgnore;

import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.canvas.model.impl.RGBColor;
import fr.tp.inf112.projects.robotsim.model.motion.Motion;
import fr.tp.inf112.projects.robotsim.model.path.FactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.shapes.CircularShape;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

public class Robot extends Component {

	private static final long serialVersionUID = -1218857231970296747L;

	private static final Logger LOGGER = Logger.getLogger(Robot.class.getName());

	private static final Style STYLE = new ComponentStyle(RGBColor.GREEN, RGBColor.BLACK, 3.0f, null);

	private static final Style BLOCKED_STYLE = new ComponentStyle(RGBColor.RED, RGBColor.BLACK, 3.0f,
			new float[] { 4.0f });

	private Battery battery;

	private int speed;

	private List<Component> targetComponents;

	@JsonIgnore
	private transient Iterator<Component> targetComponentsIterator;

	private Component currTargetComponent;

	@JsonIgnore
	private transient Iterator<Position> currentPathPositionsIter;

	private volatile boolean blocked;

	private volatile Position blockedTargetPosition;

	@JsonIgnore
	private transient SynchronizedPosition lockedPosition;

	private FactoryPathFinder pathFinder;

	public Robot() {
		this(null, null, null, null, null);
	}

	public Robot(final Factory factory,
			final FactoryPathFinder pathFinder,
			final CircularShape shape,
			final Battery battery,
			final String name) {
		super(factory, shape, name);

		this.pathFinder = pathFinder;

		this.battery = battery;

		targetComponents = new ArrayList<>();
		currTargetComponent = null;
		currentPathPositionsIter = null;
		speed = 5;
		blocked = false;
		blockedTargetPosition = null;
	}

	@Override
	public String toString() {
		return super.toString() + " battery=" + battery + "]";
	}

	public int getSpeed() {
		return speed;
	}

	protected void setSpeed(final int speed) {
		this.speed = speed;
	}

	public Position getBlockedTargetPosition() {
		return blockedTargetPosition;
	}

	/**
	 * Serialized so that the remote viewer also shows the robot in red when it has no path to its target.
	 */
	public boolean isBlocked() {
		return blocked;
	}

	public Battery getBattery() {
		return battery;
	}

	public Component getCurrTargetComponent() {
		return currTargetComponent;
	}

	public FactoryPathFinder getPathFinder() {
		return pathFinder;
	}

	public List<Component> getTargetComponents() {
		if (targetComponents == null) {
			targetComponents = new ArrayList<>();
		}

		return targetComponents;
	}

	public boolean addTargetComponent(final Component targetComponent) {
		return getTargetComponents().add(targetComponent);
	}

	public boolean removeTargetComponent(final Component targetComponent) {
		return getTargetComponents().remove(targetComponent);
	}

	@Override
	public boolean isMobile() {
		return true;
	}

	@Override
	public boolean behave() {
		if (getTargetComponents().isEmpty()) {
			return false;
		}

		if (currTargetComponent == null || hasReachedCurrentTarget()) {
			currTargetComponent = nextTargetComponentToVisit();

			computePathToCurrentTargetComponent();
		} else if (currentPathPositionsIter == null) {
			// The path is not persisted so it is lost when the model is read back
			computePathToCurrentTargetComponent();
		}

		return moveToNextPathPosition() != 0;
	}

	private Component nextTargetComponentToVisit() {
		if (targetComponentsIterator == null || !targetComponentsIterator.hasNext()) {
			targetComponentsIterator = getTargetComponents().iterator();
		}

		return targetComponentsIterator.hasNext() ? targetComponentsIterator.next() : null;
	}

	private Position findFreeNeighbouringPosition() {
		// One step on the path finder grid
		final int step = getFactory().getPathResolution();
		final int[] dx = { step, 0, -step, 0 };
		final int[] dy = { 0, step, 0, -step };
		final Position position = getPosition();

		for (int i = 0; i < dx.length; i++) {
			final Position neighbour = new Position(position.getxCoordinate() + dx[i],
					position.getyCoordinate() + dy[i]);

			final PositionedShape neighbourShape = new RectangularShape(neighbour.getxCoordinate(),
					neighbour.getyCoordinate(),
					step,
					step);

			if (getFactory().contains(neighbourShape) && !getFactory().hasObstacleAt(neighbourShape)
					&& getFactory().getMobileComponentAt(neighbour, this) == null) {
				return neighbour;
			}
		}

		return null;
	}

	private int moveToNextPathPosition() {
		if (lockedPosition == null) {
			final SynchronizedPosition currentPosition = getFactory().getSynchronizedPosition(getPosition());

			if (!currentPosition.tryLock()) {
				return 0;
			}

			lockedPosition = currentPosition;
		}

		final SynchronizedPosition leftPosition = lockedPosition;
		final Motion motion = computeMotion();
		int displacement = 0;

		if (motion != null) {
			displacement = motion.moveToTarget();

			// The robot has left its previous position so another robot can now move to it
			leftPosition.unlock();
		}

		if (displacement != 0) {
			notifyObservers();
		} else if (isLivelyLocked()) {
			final Position freeNeighbouringPosition = findFreeNeighbouringPosition();
			if (freeNeighbouringPosition != null) {
				blockedTargetPosition = freeNeighbouringPosition;
				displacement = moveToNextPathPosition();
				computePathToCurrentTargetComponent();
			}
		}
		return displacement;
	}

	/**
	 * Locks the specified position so that no other robot can move to it. Does not
	 * wait if the position is locked by another robot, because two robots waiting
	 * for the position of each other would never move again.
	 */
	private boolean lockPosition(final Position position) {
		final SynchronizedPosition synchronizedPosition = getFactory().getSynchronizedPosition(position);

		if (!synchronizedPosition.tryLock()) {
			return false;
		}

		final PositionedShape shape = new RectangularShape(position.getxCoordinate(),
				position.getyCoordinate(),
				2,
				2);

		// A robot that has not behaved yet has not locked its position
		if (getFactory().hasMobileComponentAt(shape, this)) {
			synchronizedPosition.unlock();

			return false;
		}

		lockedPosition = synchronizedPosition;

		return true;
	}

	@Override
	public void run() {
		try {
			super.run();
		} finally {
			if (lockedPosition != null) {
				lockedPosition.unlock();
				lockedPosition = null;
			}
		}
	}

	private void computePathToCurrentTargetComponent() {
		final List<Position> currentPathPositions = pathFinder.findPath(this, currTargetComponent);
		LOGGER.fine(() -> "Current robot positions: " + currentPathPositions);
		currentPathPositionsIter = currentPathPositions.iterator();
	}

	private Motion computeMotion() {
		if (blockedTargetPosition == null && !currentPathPositionsIter.hasNext()) {

			// There is no free path to the target
			blocked = true;

			return null;
		}

		blocked = false;

		final Position targetPosition = getTargetPosition();

		// If there is another robot, memorize the blocked target position for the next
		// run
		if (!lockPosition(targetPosition)) {
			this.blockedTargetPosition = targetPosition;

			return null;
		}

		this.blockedTargetPosition = null;

		return new Motion(getPosition(), targetPosition);
	}

	private Position getTargetPosition() {
		// If a target position was memorized, it means that the robot was blocked
		// during the last iteration
		// so it waited for another robot to pass. So try to move to this memorized
		// position otherwise move to
		// the next position from the path
		return this.blockedTargetPosition == null ? currentPathPositionsIter.next() : this.blockedTargetPosition;
	}

	@JsonIgnore
	public boolean isLivelyLocked() {
		if (blockedTargetPosition == null) {
			return false;
		}

		final Component otherComponent = getFactory().getMobileComponentAt(blockedTargetPosition,
				this);

		if (otherComponent instanceof Robot) {
			return getPosition().equals(((Robot) otherComponent).getBlockedTargetPosition());
		}

		return false;
	}

	private boolean hasReachedCurrentTarget() {
		return getPositionedShape().overlays(currTargetComponent.getPositionedShape());
	}

	@Override
	public boolean canBeOverlayed(final PositionedShape shape) {
		return true;
	}

	@Override
	public Style getStyle() {
		return blocked ? BLOCKED_STYLE : STYLE;
	}
}
