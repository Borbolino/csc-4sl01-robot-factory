package fr.tp.inf112.projects.robotsim.hello;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HelloClient {

	private static final Logger LOGGER = Logger.getLogger(HelloClient.class.getName());

	private static final String HOST = "localhost";

	public static void main(String[] args) {
		final String message = args.length > 0 ? String.join(" ", args) : "Hello World";

		try (Socket socket = new Socket(HOST, HelloServer.PORT);
				ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
				ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream())) {
			outputStream.writeObject(message);
			outputStream.flush();
			LOGGER.info("Sent '" + message + "' to the server.");

			LOGGER.info("Server response: '" + inputStream.readObject() + "'.");
		} catch (final IOException | ClassNotFoundException ex) {
			LOGGER.log(Level.SEVERE, "Could not communicate with the server.", ex);
		}
	}
}
