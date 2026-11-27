package fr.tp.inf112.projects.robotsim.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonSetter;

import fr.tp.inf112.projects.canvas.controller.Observable;
import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.Figure;
import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.robotsim.model.notifier.FactoryModelChangedNotifier;
import fr.tp.inf112.projects.robotsim.model.notifier.LocalFactoryModelChangedNotifier;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

public class Factory extends Component implements Canvas, Observable {

	private static final long serialVersionUID = 5156526483612458192L;

	private static final ComponentStyle DEFAULT = new ComponentStyle(5.0f);

	@JsonManagedReference("factory-components")
	private List<Component> components;

	@JsonIgnore
	private transient FactoryModelChangedNotifier notifier;

	private transient volatile boolean simulationStarted;

	@JsonIgnore
	private transient Map<String, SynchronizedPosition> synchronizedPositions;

	private int pathResolution;

	public Factory() {
		this(0, 0, null, 5);
	}

	public Factory(final int width,
			final int height,
			final String name,
			final int pathResolution) {
		super(null, new RectangularShape(0, 0, width, height), name);

		this.pathResolution = pathResolution;
		components = new ArrayList<>();
		notifier = new LocalFactoryModelChangedNotifier();
		simulationStarted = false;
	}

	/**
	 * The notifier is not persisted, so a model read back uses a local notifier until another one is set.
	 */
	public FactoryModelChangedNotifier getNotifier() {
		if (notifier == null) {
			notifier = new LocalFactoryModelChangedNotifier();
		}

		return notifier;
	}

	public void setNotifier(final FactoryModelChangedNotifier notifier) {
		this.notifier = notifier;
	}

	@Override
	public boolean addObserver(Observer observer) {
		return getNotifier().addObserver(observer);
	}

	@Override
	public boolean removeObserver(Observer observer) {
		return getNotifier().removeObserver(observer);
	}

	@Override
	public void notifyObservers() {
		getNotifier().notifyObservers();
	}

	public boolean addComponent(final Component component) {
		if (components.add(component)) {
			notifyObservers();

			return true;
		}

		return false;
	}

	public boolean removeComponent(final Component component) {
		if (components.remove(component)) {
			notifyObservers();

			return true;
		}

		return false;
	}

	protected List<Component> getComponents() {
		return components;
	}

	@JsonIgnore
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public Collection<Figure> getFigures() {
		return (Collection) components;
	}

	public int getPathResolution() {
		return pathResolution;
	}

	public void setPathResolution(int pathResolution) {
		this.pathResolution = pathResolution;
	}

	@Override
	public String toString() {
		return super.toString() + " components=" + components + "]";
	}

	@JsonIgnore(false)
	@Override
	public boolean isSimulationStarted() {
		return simulationStarted;
	}

	@JsonSetter("simulationStarted")
	private void setSimulationStarted(final boolean simulationStarted) {
		this.simulationStarted = simulationStarted;
	}

	public void startSimulation() {
		if (!isSimulationStarted()) {
			this.simulationStarted = true;
			notifyObservers();

			behave();
		}
	}

	public void stopSimulation() {
		if (isSimulationStarted()) {
			this.simulationStarted = false;

			notifyObservers();
		}
	}

	@Override
	public boolean behave() {
		boolean behaved = true;

		for (final Component component : getComponents()) {
			new Thread(component).start();
		}

		return behaved;
	}

	@Override
	public Style getStyle() {
		return DEFAULT;
	}

	public boolean hasObstacleAt(final PositionedShape shape) {
		for (final Component component : getComponents()) {
			if (component.overlays(shape) && !component.canBeOverlayed(shape)) {
				return true;
			}
		}

		return false;
	}

	public boolean contains(final PositionedShape shape) {
		return shape.getxCoordinate() >= 0 && shape.getyCoordinate() >= 0
				&& shape.getxCoordinate() + shape.getWidth() <= getWidth()
				&& shape.getyCoordinate() + shape.getHeight() <= getHeight();
	}

	/**
	 * Returns the unique lockable position of the path grid cell that contains the
	 * specified position.
	 */
	public synchronized SynchronizedPosition getSynchronizedPosition(final Position position) {
		if (synchronizedPositions == null) {
			synchronizedPositions = new HashMap<>();
		}

		final int xIndex = Math.floorDiv(position.getxCoordinate(), pathResolution);
		final int yIndex = Math.floorDiv(position.getyCoordinate(), pathResolution);
		final String key = xIndex + "," + yIndex;

		return synchronizedPositions.computeIfAbsent(key,
				k -> new SynchronizedPosition(xIndex * pathResolution, yIndex * pathResolution));
	}

	public boolean hasMobileComponentAt(final PositionedShape shape,
			final Component movingComponent) {
		for (final Component component : getComponents()) {
			if (component != movingComponent && component.isMobile() && component.overlays(shape)) {
				return true;
			}
		}

		return false;
	}

	public Component getMobileComponentAt(final Position position,
			final Component ignoredComponent) {
		if (position == null) {
			return null;
		}

		return getMobileComponentAt(new RectangularShape(position.getxCoordinate(), position.getyCoordinate(), 2, 2),
				ignoredComponent);
	}

	public Component getMobileComponentAt(final PositionedShape shape,
			final Component ignoredComponent) {
		if (shape == null) {
			return null;
		}

		for (final Component component : getComponents()) {
			if (component != ignoredComponent && component.isMobile() && component.overlays(shape)) {
				return component;
			}
		}

		return null;
	}
}
