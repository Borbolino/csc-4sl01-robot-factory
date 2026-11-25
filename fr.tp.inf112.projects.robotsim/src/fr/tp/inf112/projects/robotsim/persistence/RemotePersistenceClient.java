package fr.tp.inf112.projects.robotsim.persistence;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Sends requests to the persistence server and returns its responses.
 */
public class RemotePersistenceClient {

	private final String host;

	private final int port;

	public RemotePersistenceClient(final String host,
			final int port) {
		this.host = host;
		this.port = port;
	}

	public Object send(final Object request)
			throws IOException {
		try (Socket socket = new Socket(host, port);
				ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
				ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream())) {
			outputStream.writeObject(request);
			outputStream.flush();

			final Object response = inputStream.readObject();

			// The server reports a failure by sending back the exception
			if (response instanceof IOException) {
				throw new IOException(((IOException) response).getMessage(), (IOException) response);
			}

			return response;
		} catch (final ClassNotFoundException ex) {
			throw new IOException(ex);
		}
	}
}
