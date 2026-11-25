package fr.tp.inf112.projects.robotsim.persistence;

import java.io.IOException;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasChooser;
import fr.tp.inf112.projects.canvas.model.impl.AbstractCanvasPersistenceManager;

/**
 * Persistence manager that stores the factory models on the persistence server
 * instead of the local file system.
 */
public class RemoteFactoryPersistenceManager extends AbstractCanvasPersistenceManager {

	private final RemotePersistenceClient client;

	public RemoteFactoryPersistenceManager(final CanvasChooser canvasChooser,
			final RemotePersistenceClient client) {
		super(canvasChooser);

		this.client = client;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Canvas read(final String canvasId)
			throws IOException {
		return (Canvas) client.send(canvasId);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void persist(final Canvas canvasModel)
			throws IOException {
		client.send(canvasModel);
	}

	/**
	 * Not needed because it is never called by the simulator user interface.
	 */
	@Override
	public boolean delete(final Canvas canvasModel)
			throws IOException {
		return false;
	}
}
