package fr.tp.inf112.projects.robotsim.persistence;

import java.io.Serializable;

/**
 * Request sent to the persistence server to obtain the names of the model files
 * of its working directory.
 */
public class ListCanvasesRequest implements Serializable {

	private static final long serialVersionUID = 4162387520031986203L;

	private final String fileExtension;

	public ListCanvasesRequest(final String fileExtension) {
		this.fileExtension = fileExtension;
	}

	public String getFileExtension() {
		return fileExtension;
	}
}
