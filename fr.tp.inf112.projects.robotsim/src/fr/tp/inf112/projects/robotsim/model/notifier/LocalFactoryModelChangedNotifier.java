package fr.tp.inf112.projects.robotsim.model.notifier;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import fr.tp.inf112.projects.canvas.controller.Observer;

/**
 * Notifies observers running in the same program as the factory model.
 */
public class LocalFactoryModelChangedNotifier implements FactoryModelChangedNotifier {

	// Observers are added by the user interface thread while the robot threads notify them
	private final List<Observer> observers = new CopyOnWriteArrayList<>();

	@Override
	public void notifyObservers() {
		for (final Observer observer : observers) {
			observer.modelChanged();
		}
	}

	@Override
	public boolean addObserver(final Observer observer) {
		return !observers.contains(observer) && observers.add(observer);
	}

	@Override
	public boolean removeObserver(final Observer observer) {
		return observers.remove(observer);
	}
}
