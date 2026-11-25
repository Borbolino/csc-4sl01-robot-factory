package fr.tp.inf112.projects.robotsim.persistence;

import java.io.IOException;

import javax.swing.JOptionPane;

import fr.tp.inf112.projects.canvas.view.FileCanvasChooser;

/**
 * Canvas chooser that lets the user choose among the model files of the
 * persistence server instead of the local file system.
 */
public class RemoteFileCanvasChooser extends FileCanvasChooser {

	private final String fileExtension;

	private final String documentTypeLabel;

	private final RemotePersistenceClient client;

	public RemoteFileCanvasChooser(final String fileExtension,
			final String documentTypeLabel,
			final RemotePersistenceClient client) {
		super(fileExtension, documentTypeLabel);

		this.fileExtension = fileExtension;
		this.documentTypeLabel = documentTypeLabel;
		this.client = client;
	}

	@Override
	protected String browseCanvases(final boolean open)
			throws IOException {
		if (open) {
			final String[] fileNames = (String[]) client.send(new ListCanvasesRequest(fileExtension));

			if (fileNames.length == 0) {
				JOptionPane.showMessageDialog(getViewer(),
						"There is no " + documentTypeLabel + " file on the server.",
						"Open " + documentTypeLabel,
						JOptionPane.INFORMATION_MESSAGE);

				return null;
			}

			return (String) JOptionPane.showInputDialog(getViewer(),
					documentTypeLabel + " file to open:",
					"Open " + documentTypeLabel,
					JOptionPane.QUESTION_MESSAGE,
					null,
					fileNames,
					fileNames[0]);
		}

		final String fileName = JOptionPane.showInputDialog(getViewer(),
				"Name of the " + documentTypeLabel + " file:",
				"Save " + documentTypeLabel,
				JOptionPane.QUESTION_MESSAGE);

		return fileName == null || fileName.isBlank() ? null : fileName.trim();
	}
}
