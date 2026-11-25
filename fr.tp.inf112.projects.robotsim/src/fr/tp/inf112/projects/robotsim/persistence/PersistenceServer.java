package fr.tp.inf112.projects.robotsim.persistence;

import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import fr.tp.inf112.projects.canvas.model.CanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.FactoryPersistenceManager;

/**
 * Server that saves and reads factory models on its file system. The type of
 * the object received from the client determines the operation: a
 * {@code String} is the identifier of a model to read, a {@code Factory} is a
 * model to persist and a {@code ListCanvasesRequest} asks for the names of the
 * existing model files.
 */
public class PersistenceServer {

	private static final Logger LOGGER = Logger.getLogger(PersistenceServer.class.getName());

	public static final int PORT = 8091;

	private static final CanvasPersistenceManager PERSISTENCE_MANAGER = new FactoryPersistenceManager(null);

	public static void main(String[] args) {
		try (ServerSocket serverSocket = new ServerSocket(PORT)) {
			LOGGER.info("Persistence server listening on port " + PORT + ", storing models in '"
					+ new File("").getAbsolutePath() + "'.");

			while (true) {
				final Socket socket = serverSocket.accept();

				// One thread per client so that a slow client does not block the others
				new Thread(() -> handleClient(socket)).start();
			}
		} catch (final IOException ex) {
			LOGGER.log(Level.SEVERE, "Could not listen on port " + PORT + ".", ex);
		}
	}

	private static void handleClient(final Socket socket) {
		try (socket;
				ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
				ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream())) {
			Object response;

			try {
				response = process(inputStream.readObject());
			} catch (final IOException | ClassNotFoundException ex) {
				LOGGER.log(Level.WARNING, "Could not process the client request.", ex);

				// The client is told about the failure by receiving the exception
				response = new IOException(ex.getMessage());
			}

			outputStream.writeObject(response);
			outputStream.flush();
		} catch (final IOException ex) {
			LOGGER.log(Level.SEVERE, "Could not communicate with the client.", ex);
		}
	}

	private static Object process(final Object request)
			throws IOException {
		if (request instanceof String) {
			final String canvasId = checkFileName((String) request);
			LOGGER.info("Reading factory model '" + canvasId + "'.");

			return PERSISTENCE_MANAGER.read(canvasId);
		}

		if (request instanceof Factory) {
			final Factory factory = (Factory) request;
			checkFileName(factory.getId());
			LOGGER.info("Persisting factory model '" + factory.getId() + "'.");
			PERSISTENCE_MANAGER.persist(factory);

			return Boolean.TRUE;
		}

		if (request instanceof ListCanvasesRequest) {
			final String fileSuffix = "." + ((ListCanvasesRequest) request).getFileExtension();
			final String[] fileNames = new File(".").list((directory, name) -> name.endsWith(fileSuffix));

			if (fileNames == null) {
				throw new IOException("Could not list the files of the server working directory.");
			}

			Arrays.sort(fileNames);
			LOGGER.info("Listing " + fileNames.length + " factory model(s).");

			return fileNames;
		}

		throw new IOException("Unsupported request " + request + ".");
	}

	/**
	 * Models are only stored directly in the working directory of the server, so
	 * an identifier must be a simple file name.
	 */
	private static String checkFileName(final String canvasId)
			throws IOException {
		if (canvasId == null || canvasId.isEmpty() || !canvasId.equals(new File(canvasId).getName())) {
			throw new IOException("Invalid factory model file name '" + canvasId + "'.");
		}

		return canvasId;
	}
}
