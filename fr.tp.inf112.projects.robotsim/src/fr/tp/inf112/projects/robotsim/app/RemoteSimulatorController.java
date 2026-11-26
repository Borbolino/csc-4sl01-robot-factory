package fr.tp.inf112.projects.robotsim.app;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.FactoryJsonMapper;
import fr.tp.inf112.projects.robotsim.model.notifier.LocalFactoryModelChangedNotifier;

/**
 * Controller that runs the simulation in the simulation microservice instead of locally. The microservice reads
 * the factory model from the persistence server by its ID, so the model must have been saved there first.
 *
 * Since the simulated model is on the server, its observers are not notified of its changes: the controller
 * periodically reads the model from the microservice and shows it in the viewer. The viewer therefore observes
 * the controller rather than the model, which is replaced at each update.
 */
public class RemoteSimulatorController extends SimulatorController {

	private static final Logger LOGGER = Logger.getLogger(RemoteSimulatorController.class.getName());

	private static final long UPDATE_PERIOD_MILLIS = 100;

	private final String serviceHost;

	private final int servicePort;

	private final HttpClient httpClient;

	private final ObjectMapper objectMapper;

	private final LocalFactoryModelChangedNotifier viewerNotifier;

	public RemoteSimulatorController(final Factory factoryModel,
			final CanvasPersistenceManager persistenceManager,
			final String serviceHost,
			final int servicePort) {
		super(factoryModel, persistenceManager);

		this.serviceHost = serviceHost;
		this.servicePort = servicePort;
		httpClient = HttpClient.newHttpClient();
		objectMapper = FactoryJsonMapper.create();
		viewerNotifier = new LocalFactoryModelChangedNotifier();
	}

	@Override
	public boolean addObserver(final Observer observer) {
		return viewerNotifier.addObserver(observer);
	}

	@Override
	public boolean removeObserver(final Observer observer) {
		return viewerNotifier.removeObserver(observer);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void startAnimation() {
		final String factoryId = getCanvas().getId();

		if (factoryId == null) {
			LOGGER.warning("The factory model must be saved on the persistence server before it can be simulated.");

			return;
		}

		try {
			if (!Boolean.parseBoolean(callService("/simulation/start/" + factoryId))) {
				LOGGER.warning("The simulation microservice could not start factory model '" + factoryId + "'.");

				return;
			}
		} catch (final IOException | URISyntaxException ex) {
			LOGGER.log(Level.SEVERE, "Could not start the simulation of factory model '" + factoryId + "'.", ex);

			return;
		} catch (final InterruptedException ex) {
			Thread.currentThread().interrupt();

			return;
		}

		LOGGER.info("Started the remote simulation of factory model '" + factoryId + "'.");

		// Not in the calling (user interface) thread, which must stay free to refresh the viewer
		final Thread updater = new Thread(() -> updateViewer(factoryId), "Remote simulation viewer updater");
		updater.setDaemon(true);
		updater.start();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void stopAnimation() {
		final String factoryId = getCanvas().getId();

		try {
			callService("/simulation/stop/" + factoryId);
			LOGGER.info("Stopped the remote simulation of factory model '" + factoryId + "'.");
		} catch (final IOException | URISyntaxException ex) {
			LOGGER.log(Level.SEVERE, "Could not stop the simulation of factory model '" + factoryId + "'.", ex);
		} catch (final InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	/**
	 * Shows the model being simulated until the microservice reports that its simulation is stopped.
	 */
	private void updateViewer(final String factoryId) {
		try {
			do {
				setCanvas(getFactory(factoryId));

				Thread.sleep(UPDATE_PERIOD_MILLIS);
			} while (isAnimationRunning());
		} catch (final IOException | URISyntaxException ex) {
			LOGGER.log(Level.SEVERE, "Could not read the simulated factory model '" + factoryId + "'.", ex);
		} catch (final InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	private Factory getFactory(final String factoryId)
			throws IOException, URISyntaxException, InterruptedException {
		return objectMapper.readValue(callService("/simulation/" + factoryId), Factory.class);
	}

	/**
	 * Sends a GET request to the simulation microservice.
	 *
	 * @return the body of the response.
	 */
	private String callService(final String path)
			throws IOException, URISyntaxException, InterruptedException {
		// This constructor encodes the characters that are not allowed in URLs, e.g. spaces in file names
		final URI uri = new URI("http", null, serviceHost, servicePort, path, null, null);
		final HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();
		final HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			throw new IOException("GET " + uri + " failed with HTTP status " + response.statusCode() + ".");
		}

		return response.body();
	}

	/**
	 * Shows the factory model of a simulation event.
	 *
	 * @param factoryJson the factory model as JSON text.
	 */
	public void setCanvas(final String factoryJson) {
		try {
			setCanvas(objectMapper.readValue(factoryJson, Factory.class));
		} catch (final JsonProcessingException ex) {
			LOGGER.log(Level.SEVERE, "Could not read the factory model of a simulation event.", ex);
		}
	}

	/**
	 * Tells the viewer that the model has changed so that it refreshes its display.
	 */
	@Override
	public void setCanvas(final Canvas canvasModel) {
		super.setCanvas(canvasModel);

		viewerNotifier.notifyObservers();
	}
}
