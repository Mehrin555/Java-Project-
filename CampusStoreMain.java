import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class StoreItem implements Serializable {
    String name;
    int quantity;

    public StoreItem(String name, int quantity) {
        this.name = name;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return name + " (Stock: " + quantity + ")";
    }
}

public class CampusStoreMain {
    static ArrayList<StoreItem> facultyItems = new ArrayList<>();
    static ArrayList<StoreItem> studentItems = new ArrayList<>();
    static final String FACULTY_STORE_FILE = "faculty_store.dat";
    static final String STUDENT_STORE_FILE = "student_store.dat";

    public static void main(String[] args) {
        loadData(); // Load data from files
        displayMainMenu();
    }

    public static void displayMainMenu() {
        JFrame frame = new JFrame("Campus Store Management");
        frame.setSize(500, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        frame.add(panel);

        JLabel titleLabel = new JLabel("Campus Store Management", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(20));

        JButton facultyStoreButton = new JButton("Faculty Store");
        JButton studentStoreButton = new JButton("Student Store");
        JButton exitButton = new JButton("Exit");

        facultyStoreButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        studentStoreButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(facultyStoreButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(studentStoreButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(exitButton);

        facultyStoreButton.addActionListener(e -> displayStore("Faculty", facultyItems));
        studentStoreButton.addActionListener(e -> displayStore("Student", studentItems));
        exitButton.addActionListener(e -> {
            saveData(); // Save data before exiting
            frame.dispose();
        });

        frame.setVisible(true);
    }

    public static void displayStore(String storeType, ArrayList<StoreItem> storeItems) {
        JFrame frame = new JFrame(storeType + " Store Management");
        frame.setSize(700, 400);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        frame.add(panel);

        JLabel titleLabel = new JLabel(storeType + " Store Management", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(titleLabel, BorderLayout.NORTH);

        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Item Name", "Stock"}, 0);
        JTable table = new JTable(tableModel);
        updateTableModel(storeItems, tableModel); // Populate table initially

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // Search Bar
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> {
            String query = searchField.getText().trim().toLowerCase();
            ArrayList<StoreItem> filteredItems = new ArrayList<>();
            for (StoreItem item : storeItems) {
                if (item.name.toLowerCase().contains(query)) {
                    filteredItems.add(item);
                }
            }
            updateTableModel(filteredItems, tableModel);
        });

        // Buttons
        JButton requestButton = new JButton("Request Item");
        JButton addButton = new JButton("Add Item");
        JButton resetButton = new JButton("Reset");
        JButton backButton = new JButton("Back");

        // Reset the table to show all items
        resetButton.addActionListener(e -> updateTableModel(storeItems, tableModel));

        // Action Buttons
        requestButton.addActionListener(e -> requestItem(storeItems, storeType, tableModel));
        addButton.addActionListener(e -> addItem(storeItems, storeType, tableModel));
        backButton.addActionListener(e -> frame.dispose());

        // Add components to the button panel
        buttonPanel.add(new JLabel("Search: "));
        buttonPanel.add(searchField);
        buttonPanel.add(searchButton);
        buttonPanel.add(requestButton);
        buttonPanel.add(addButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(backButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    private static void updateTableModel(ArrayList<StoreItem> storeItems, DefaultTableModel tableModel) {
        tableModel.setRowCount(0); // Clear the table
        for (StoreItem item : storeItems) {
            tableModel.addRow(new Object[]{item.name, item.quantity});
        }
    }

    private static void requestItem(ArrayList<StoreItem> storeItems, String storeType, DefaultTableModel tableModel) {
        int selectedIndex = JOptionPane.showOptionDialog(
                null,
                "Select an item to request:",
                "Request Item",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                storeItems.stream().map(StoreItem::toString).toArray(String[]::new),
                null
        );

        if (selectedIndex != -1) {
            StoreItem item = storeItems.get(selectedIndex);

            String quantityInput = JOptionPane.showInputDialog("Enter the quantity you need:");
            try {
                int requestedQuantity = Integer.parseInt(quantityInput);

                if (requestedQuantity <= 0) {
                    JOptionPane.showMessageDialog(null, "Quantity must be greater than zero!");
                } else if (requestedQuantity > item.quantity) {
                    JOptionPane.showMessageDialog(null, "Sorry, only " + item.quantity + " units of " + item.name + " are available.");
                } else {
                    item.quantity -= requestedQuantity; // Deduct the requested quantity
                    tableModel.setValueAt(item.quantity, selectedIndex, 1); // Update table
                    JOptionPane.showMessageDialog(null, "Request successful! " + requestedQuantity + " units of " + item.name + " issued.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Invalid quantity! Please enter a number.");
            }
        }
    }

    private static void addItem(ArrayList<StoreItem> storeItems, String storeType, DefaultTableModel tableModel) {
        String itemName = JOptionPane.showInputDialog("Enter the name of the item to add:");
        if (itemName == null || itemName.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Item name cannot be empty!");
            return;
        }

        String quantityInput = JOptionPane.showInputDialog("Enter the quantity of the item:");
        try {
            int quantity = Integer.parseInt(quantityInput);
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(null, "Quantity must be greater than zero!");
                return;
            }

            StoreItem newItem = new StoreItem(itemName, quantity);
            storeItems.add(newItem);
            tableModel.addRow(new Object[]{newItem.name, newItem.quantity});
            JOptionPane.showMessageDialog(null, itemName + " added successfully to the " + storeType + " Store.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid quantity! Please enter a number.");
        }
    }

    private static void saveData() {
        try (ObjectOutputStream facultyOut = new ObjectOutputStream(new FileOutputStream(FACULTY_STORE_FILE));
             ObjectOutputStream studentOut = new ObjectOutputStream(new FileOutputStream(STUDENT_STORE_FILE))) {
            facultyOut.writeObject(facultyItems);
            studentOut.writeObject(studentItems);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void loadData() {
        try (ObjectInputStream facultyIn = new ObjectInputStream(new FileInputStream(FACULTY_STORE_FILE));
             ObjectInputStream studentIn = new ObjectInputStream(new FileInputStream(STUDENT_STORE_FILE))) {
            facultyItems = (ArrayList<StoreItem>) facultyIn.readObject();
            studentItems = (ArrayList<StoreItem>) studentIn.readObject();
        } catch (IOException | ClassNotFoundException e) {
            // Files may not exist on the first run, ignore the error
        }
    }
}