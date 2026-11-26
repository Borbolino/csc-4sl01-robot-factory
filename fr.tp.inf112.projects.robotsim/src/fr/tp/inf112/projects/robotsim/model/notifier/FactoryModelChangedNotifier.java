package fr.tp.inf112.projects.robotsim.model.notifier;

import fr.tp.inf112.projects.canvas.controller.Observer;

/**
 * Tells the observers of a factory model (e.g. the simulator viewer) that the model data has changed.
 */
public interface FactoryModelChangedNotifier {

	void notifyObservers();

	boolean addObserver(Observer observer);

	boolean removeObserver(Observer observer);
}
