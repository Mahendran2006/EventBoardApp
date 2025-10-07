// Import necessary Swing and AWT classes for building the GUI.
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.JTextComponent;
import java.awt.*;
// Import IO classes for file handling.
import java.io.File;
import java.io.IOException;
// Import utility classes for data structures.
import java.util.ArrayList;
import java.util.List;

/**
 * EventBoardApp is the main class for the application, extending JFrame to act as the main window.
 * It provides a GUI for users to add/delete events and attach media files with detailed notes.
 */
public class EventBoardApp extends JFrame {
    // --- Member Variables ---
    private final DefaultTableModel eventModel; // The data model for the event table, handles rows and columns.
    private final JTable eventTable; // The table component that displays the events.
    private final List<Media> mediaList = new ArrayList<>(); // A list to store all added media objects.

    // --- UI Constants ---
    private static final Color PRIMARY_BG = new Color(240, 240, 245); // A light grey for the main background.
    private static final Color SECONDARY_BG = new Color(150, 150, 150); // A darker grey for button panels.
    private static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14); // Standard font for readability.

    /**
     * The constructor sets up the entire main GUI of the application.
     * It initializes the frame, table, buttons, and layouts.
     */
    public EventBoardApp() {
        // --- Main Window (JFrame) Setup ---
        setTitle("Event Board");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE); // Ensures the app closes when the window is closed.
        setLocationRelativeTo(null); // Centers the window on the screen.
        getContentPane().setBackground(PRIMARY_BG); // Sets the main background color.

        // --- Event Table Setup ---
        String[] cols = {"Event Title", "Date", "Details"}; // Define column headers.
        eventModel = new DefaultTableModel(cols, 0); // Create a table model with 0 initial rows.
        eventTable = new JTable(eventModel);
        eventTable.setRowHeight(20);
        eventTable.setFont(BODY_FONT);
        eventTable.getTableHeader().setFont(BODY_FONT.deriveFont(Font.BOLD, 15f)); // Make header font bold and larger.
        eventTable.setRowSorter(new TableRowSorter<>(eventModel)); // Enable sorting by clicking on column headers.

        // --- Component Initialization ---
        JScrollPane scrollPane = new JScrollPane(eventTable); // Add the table to a scroll pane so it's scrollable.
        JButton addEventBtn = new JButton("Add Event");
        JButton deleteEventBtn = new JButton("Delete Event");
        JButton addMediaBtn = new JButton("Add Media");
        JButton viewMediaBtn = new JButton("View Media (0)"); // The count will be updated dynamically.

        // --- Button Panel Setup ---
        JPanel buttonPanel = new JPanel(); // A panel to hold the action buttons.
        buttonPanel.setBackground(SECONDARY_BG);
        buttonPanel.add(addEventBtn);
        buttonPanel.add(deleteEventBtn);
        buttonPanel.add(addMediaBtn);
        buttonPanel.add(viewMediaBtn);

        // --- Layout Management ---
        // Add components to the main frame's content pane using BorderLayout.
        add(scrollPane, BorderLayout.CENTER); // Table takes up the main area.
        add(buttonPanel, BorderLayout.SOUTH); // Buttons are at the bottom.

        // --- Action Listeners ---
        // Connect button clicks to their respective methods using lambda expressions.
        addEventBtn.addActionListener(_ -> addEvent());
        deleteEventBtn.addActionListener(_ -> deleteEvent());
        addMediaBtn.addActionListener(_ -> addMedia(viewMediaBtn));
        viewMediaBtn.addActionListener(_ -> showMediaList(viewMediaBtn));
    }

    /**
     * Opens a dialog window to get input from the user for a new event.
     * If the input is valid, it adds the new event as a row to the table.
     */
    private void addEvent() {
        // --- Create Input Fields for the Dialog ---
        JTextField title = new JTextField();
        JTextField date = new JTextField();
        JTextArea details = new JTextArea(4, 20);
        // Apply the standard font to all input components.
        for (JTextComponent comp : new JTextComponent[]{title, date, details}) comp.setFont(BODY_FONT);

        // --- Build the Dialog Panel ---
        JPanel panel = new JPanel(new GridLayout(0, 1)); // Use GridLayout for a simple vertical layout.
        panel.add(new JLabel("Event Title:"));
        panel.add(title);
        panel.add(new JLabel("Date (MM/DD/YYYY):"));
        panel.add(date);
        panel.add(new JLabel("Details:"));
        panel.add(new JScrollPane(details)); // Add details JTextArea to a scroll pane.

        // --- Show Dialog and Process Input ---
        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Event", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION && !title.getText().trim().isEmpty()) {
            // If user clicks OK and the title is not empty, add a new row to the table model.
            eventModel.addRow(new Object[]{title.getText(), date.getText(), details.getText()});
        } else if (result == JOptionPane.OK_OPTION) {
            // If user clicks OK but the title is empty, show an error message.
            JOptionPane.showMessageDialog(this, "Title cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Deletes the currently selected row from the event table.
     * Shows an error message if no row is selected.
     */
    private void deleteEvent() {
        int selected = eventTable.getSelectedRow(); // Get the index of the selected row in the view.
        if (selected >= 0) {
            // If a row is selected, convert its index to the model index (in case of sorting)
            // and remove it from the model.
            eventModel.removeRow(eventTable.convertRowIndexToModel(selected));
        } else {
            JOptionPane.showMessageDialog(this, "Select an event to delete.");
        }
    }

    /**
     * Opens a JFileChooser to allow the user to select a media file.
     * It then determines the file type and opens the media editor.
     * @param viewMediaBtn The button whose text needs to be updated after adding media.
     */
    private void addMedia(JButton viewMediaBtn) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Media File");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            String path = file.getAbsolutePath().toLowerCase();
            // --- Determine Media Type by File Extension ---
            String type = path.endsWith(".jpg") || path.endsWith(".png") || path.endsWith(".jpeg") ? "Image"
                    : path.endsWith(".mp3") || path.endsWith(".wav") ? "Audio"
                    : path.endsWith(".mp4") || path.endsWith(".mkv") ? "Video" : "Other";
            // Open the editor for the user to add more info.
            openMediaEditor(type, file.getAbsolutePath(), viewMediaBtn);
        }
    }

    /**
     * Opens a detailed editor dialog for a newly added media file.
     * This dialog allows the user to add a title, description, and detailed notes.
     * @param type The type of media ("Image", "Audio", "Video").
     * @param path The absolute file path of the media.
     * @param viewMediaBtn The button to update with the new media count.
     */
    private void openMediaEditor(String type, String path, JButton viewMediaBtn) {
        // --- Editor Dialog Setup ---
        JDialog editor = new JDialog(this, "Media Info Editor", true); // `true` makes it a modal dialog.
        editor.setSize(800, 500);
        editor.setLocationRelativeTo(this);
        editor.getContentPane().setBackground(PRIMARY_BG);
        editor.setLayout(new BorderLayout(10, 10));

        // --- Top Panel for Basic Info ---
        JTextField titleField = new JTextField();
        JTextField descField = new JTextField();
        titleField.setFont(BODY_FONT);
        descField.setFont(BODY_FONT);

        JPanel topPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        topPanel.setBackground(PRIMARY_BG);
        topPanel.add(new JLabel("Media Type:"));
        topPanel.add(new JLabel(type)); // Display the determined media type.
        topPanel.add(new JLabel("Title:"));
        topPanel.add(titleField);
        topPanel.add(new JLabel("Short Description:"));
        topPanel.add(descField);

        // --- Center Panel for Detailed Notes ---
        JPanel tablePanel = new JPanel();
        tablePanel.setLayout(new BoxLayout(tablePanel, BoxLayout.Y_AXIS)); // Vertical layout for notes.
        tablePanel.setBackground(PRIMARY_BG);
        JScrollPane scrollPane = new JScrollPane(tablePanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Detailed Notes"));
        List<JTextArea> textAreas = new ArrayList<>(); // List to hold all note text areas.

        // --- Bottom Panel for Actions ---
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(SECONDARY_BG);
        JButton addRow = new JButton("Add Note");
        JButton highlight = new JButton("Highlight Selected");
        JButton saveBtn = new JButton("Save Media Info");
        buttonPanel.add(addRow);
        buttonPanel.add(highlight);
        buttonPanel.add(saveBtn);

        // --- Functionality for Adding New Note Areas ---
        // A Runnable to dynamically create and add a new JTextArea for notes.
        Runnable addNewRow = () -> {
            JTextArea textArea = new JTextArea(3, 50);
            textArea.setFont(BODY_FONT);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textAreas.add(textArea); // Add to our list.
            tablePanel.add(new JScrollPane(textArea)); // Add to the panel.
            tablePanel.revalidate(); // Refresh the panel layout.
        };
        addNewRow.run(); // Add the first note area by default.
        addRow.addActionListener(_ -> addNewRow.run()); // Add more on button click.

        // --- Functionality for Highlighting Text ---
        highlight.addActionListener(_ -> {
            for (JTextArea ta : textAreas) {
                if (ta.getSelectedText() != null && !ta.getSelectedText().isEmpty()) {
                    try {
                        // Use the JTextArea's highlighter to paint the selected text yellow.
                        ta.getHighlighter().addHighlight(ta.getSelectionStart(), ta.getSelectionEnd(),
                                new DefaultHighlighter.DefaultHighlightPainter(Color.YELLOW));
                    } catch (Exception ignored) {} // Ignored for simplicity.
                }
            }
        });

        // --- Functionality for Saving Media Info ---
        saveBtn.addActionListener(_ -> {
            String title = titleField.getText().trim();
            if (title.isEmpty()) { // Validate that title is not empty.
                JOptionPane.showMessageDialog(editor, "Title cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return; // Stop the save process.
            }
            // --- Consolidate All Notes into a Single String ---
            StringBuilder fullText = new StringBuilder(descField.getText().trim());
            fullText.append("\n\n---\n\n"); // Separator between description and detailed notes.
            for (JTextArea ta : textAreas) fullText.append(ta.getText()).append("\n");

            // --- Create Media Object and Update UI ---
            mediaList.add(new Media(type, title, path, fullText.toString().trim()));
            viewMediaBtn.setText("View Media (" + mediaList.size() + ")"); // Update the button text.
            JOptionPane.showMessageDialog(editor, "Media saved successfully!");
            editor.dispose(); // Close the editor dialog.
        });

        // --- Add Panels to Dialog and Show ---
        editor.add(topPanel, BorderLayout.NORTH);
        editor.add(scrollPane, BorderLayout.CENTER);
        editor.add(buttonPanel, BorderLayout.SOUTH);
        editor.setVisible(true);
    }

    /**
     * Displays a dialog showing a list of all added media files.
     * Each file is displayed as a "card" with its info and actions.
     * @param viewMediaBtn The button whose text might need updating if media is deleted.
     */
    private void showMediaList(JButton viewMediaBtn) {
        // --- Gallery Dialog Setup ---
        JDialog dialog = new JDialog(this, "Media Gallery", true);
        dialog.setSize(900, 600);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(PRIMARY_BG);
        dialog.setLayout(new BorderLayout());

        JPanel mediaPanel = new JPanel();
        mediaPanel.setLayout(new BoxLayout(mediaPanel, BoxLayout.Y_AXIS)); // Vertical layout for media cards.
        mediaPanel.setBackground(PRIMARY_BG);

        if (mediaList.isEmpty()) {
            // If no media, just show a message.
            dialog.add(new JLabel("No media files have been added yet.", SwingConstants.CENTER), BorderLayout.CENTER);
        } else {
            // --- Loop Through Media List and Create a Card for Each ---
            for (int i = 0; i < mediaList.size(); i++) {
                Media m = mediaList.get(i);
                final int index = i; // Use a final variable for the lambda expression below.

                // --- Card Panel Setup ---
                JPanel card = new JPanel(new BorderLayout(10, 10));
                card.setBorder(BorderFactory.createLineBorder(SECONDARY_BG, 1));
                card.setBackground(Color.WHITE);
                card.setMaximumSize(new Dimension(850, 150)); // Constrain card size.

                // --- Media Info Text Area ---
                JTextArea info = new JTextArea("Title: " + m.getTitle() + "\nType: " + m.getType() +
                        "\nDescription:\n" + m.getDescription());
                info.setFont(BODY_FONT);
                info.setEditable(false);
                info.setLineWrap(true);
                info.setWrapStyleWord(true);
                JScrollPane infoScroll = new JScrollPane(info);

                // --- Media Action Panel (West) ---
                JPanel mediaActionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
                if (m.getType().equals("Image")) {
                    // For images, display a scaled thumbnail.
                    ImageIcon icon = new ImageIcon(m.getPath());
                    Image scaled = icon.getImage().getScaledInstance(120, 100, Image.SCALE_SMOOTH);
                    mediaActionPanel.add(new JLabel(new ImageIcon(scaled)));
                } else {
                    // For audio/video, show a play button.
                    JButton playBtn = new JButton("▶ Play " + m.getType());
                    playBtn.addActionListener(_ -> {
                        try {
                            // Use AWT Desktop to open the file with the default system application.
                            Desktop.getDesktop().open(new File(m.getPath()));
                        } catch (IOException | IllegalArgumentException ex) {
                            JOptionPane.showMessageDialog(dialog, "Cannot open media file: " + ex.getMessage());
                        }
                    });
                    mediaActionPanel.add(playBtn);
                }

                // --- Delete Button (East) ---
                JButton delBtn = new JButton("🗑 Delete");
                delBtn.addActionListener(_ -> {
                    mediaList.remove(index); // Remove from the list.
                    viewMediaBtn.setText("View Media (" + mediaList.size() + ")"); // Update button text.
                    dialog.dispose(); // Close the current dialog.
                    showMediaList(viewMediaBtn); // Re-open the dialog to show the updated list.
                });

                // --- Assemble the Card ---
                card.add(mediaActionPanel, BorderLayout.WEST);
                card.add(infoScroll, BorderLayout.CENTER);
                card.add(delBtn, BorderLayout.EAST);
                mediaPanel.add(card); // Add the complete card to the main panel.
                mediaPanel.add(Box.createVerticalStrut(10)); // Add some spacing between cards.
            }
        }

        dialog.add(new JScrollPane(mediaPanel), BorderLayout.CENTER); // Add the panel of cards to the dialog.
        dialog.setVisible(true);
    }

    /**
     * The main entry point of the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // Attempt to set the UI's look and feel to match the native operating system.
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {} // If it fails, the default look and feel will be used.

        // Schedule the creation of the GUI on the Event Dispatch Thread (EDT).
        // This is the standard and safe way to start a Swing application.
        SwingUtilities.invokeLater(() -> new EventBoardApp().setVisible(true));
    }
}

/**
 * A simple Plain Old Java Object (POJO) class to store data for a single media file.
 * This acts as a data container.
 */
class Media {
    private final String type, title, path, description;

    public Media(String type, String title, String path, String description) {
        this.type = type;
        this.title = title;
        this.path = path;
        this.description = description;
    }

    // --- Getter Methods ---
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getPath() { return path; }
    public String getDescription() { return description; }
}
