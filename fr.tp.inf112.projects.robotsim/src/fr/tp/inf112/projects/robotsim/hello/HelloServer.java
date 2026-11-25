package fr.tp.inf112.projects.robotsim.hello;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HelloServer {

	private static final Logger LOGGER = Logger.getLogger(HelloServer.class.getName());

	public static final int PORT = 8090;

	public static void main(String[] args) {
		try (ServerSocket serverSocket = new ServerSocket(PORT)) {
			LOGGER.info("Server listening on port " + PORT + "...");

			while (true) {
				final Socket socket = serverSocket.accept();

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
			final Object message = inputStream.readObject();
			LOGGER.info("Received '" + message + "' from " + socket.getRemoteSocketAddress() + ".");

			outputStream.writeObject("I received " + message + "! ");
			outputStream.flush();
		} catch (final IOException | ClassNotFoundException ex) {
			LOGGER.log(Level.SEVERE, "Could not process the client request.", ex);
		}
	}
}
