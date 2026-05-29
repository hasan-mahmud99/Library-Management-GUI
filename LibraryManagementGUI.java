import java.awt.*;
import java.util.*;
import java.nio.file.Path;
import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class LibraryManagementGUI {

    private static final Path DATA_FILE = Path.of("library-data.ser");
    private static Library library = Library.loadFromFile(DATA_FILE);
    private static Admin admin = new Admin("Admin1", 56, "123 Admin St");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LibraryManagementGUI::createAndShowLogin);
    }

    private static void saveLibrary() {
        if (library != null) {
            library.saveToFile(DATA_FILE);
        }
    }

    private static void attachSaveOnClose(JFrame frame) {
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveLibrary();
                frame.dispose();
                System.exit(0);
            }
        });
    }

   private static void createAndShowLogin() {
    JFrame frame = new JFrame("Library Management - Login");
    attachSaveOnClose(frame);
    frame.setSize(400, 300);

    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JPanel adminPanel = new JPanel(new GridBagLayout());
    adminPanel.setBorder(BorderFactory.createTitledBorder("Admin Login"));

    JLabel userLabel = new JLabel("Username:");
    JLabel passLabel = new JLabel("Password:");
    JTextField userField = new JTextField(15);
    JPasswordField passField = new JPasswordField(15);
    JButton loginButton = new JButton("Login as Admin");
    loginButton.setToolTipText("Login with Admin credentials");

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);

    gbc.gridx = 0; gbc.gridy = 0;
    adminPanel.add(userLabel, gbc);
    gbc.gridx = 1; gbc.gridy = 0;
    adminPanel.add(userField, gbc);

    gbc.gridx = 0; gbc.gridy = 1;
    adminPanel.add(passLabel, gbc);
    gbc.gridx = 1; gbc.gridy = 1;
    adminPanel.add(passField, gbc);

    gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    adminPanel.add(loginButton, gbc);

    loginButton.addActionListener(e -> {
        String username = userField.getText();
        String password = new String(passField.getPassword());
        if (admin.adminLogin(username, password)) {
            frame.dispose();
            showAdminPanel();
        } else {
            JOptionPane.showMessageDialog(frame, "Invalid admin credentials.\nHint: username is '" + admin.getName() + "' and password is 'admin123'.");
        }
    });

    JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    JButton userButton = new JButton("Login as User");
    userButton.setToolTipText("Login as User without authentication");
    userPanel.add(userButton);
    userButton.addActionListener(e -> {
        frame.dispose();
        showUserPanel();
    });

    JPanel exitPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    JButton exitButton = new JButton("Exit");
    exitButton.addActionListener(e -> {
        saveLibrary();
        System.exit(0);
    });
    exitPanel.add(exitButton);

    mainPanel.add(adminPanel, BorderLayout.CENTER);
    mainPanel.add(userPanel, BorderLayout.NORTH);
    mainPanel.add(exitPanel, BorderLayout.SOUTH);

    frame.add(mainPanel);
    frame.setVisible(true);
}


    private static void showAdminPanel() {
        JFrame frame = new JFrame("Admin Panel");
        attachSaveOnClose(frame);
        frame.setSize(600, 400);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton addUserButton = createButton("Add User", e -> addUserDialog());
        JButton addBookButton = createButton("Add Book", e -> addBookDialog());
        JButton displayBooksButton = createButton("Display Books", e -> displayBooksDialog());
        JButton addFromFileButton = createButton("Add From File", e -> addFromFileDialog());
        JButton searchBookButton = createButton("Search Book", e -> searchBookDialog());
        JButton availableBooksButton = createButton("Available Books", e -> availableBooksDialog());
        JButton userDetailsButton = createButton("User Details", e -> showUserDetailsDialog());
        JButton borrowedBooksButton = createButton("Borrowed Books", e -> showBorrowedBooksDialog());
        JButton backButton = createButton("Back", e -> { frame.dispose(); createAndShowLogin(); });
        JButton exitButton = createButton("Exit", e -> { saveLibrary(); System.exit(0); });

        panel.add(addUserButton);
        panel.add(addBookButton);
        panel.add(displayBooksButton);
        panel.add(addFromFileButton);
        panel.add(searchBookButton);
        panel.add(availableBooksButton);
        panel.add(userDetailsButton);
        panel.add(borrowedBooksButton);
        panel.add(backButton);
        panel.add(exitButton);

        frame.add(panel);
        frame.setVisible(true);
    }

    private static void showUserPanel() {
        JFrame frame = new JFrame("User Panel");
        attachSaveOnClose(frame);
        frame.setSize(400, 300);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton borrowBookButton = createButton("Borrow Book", e -> borrowBookDialog());
        JButton returnBookButton = createButton("Return Book", e -> returnBookDialog());
        JButton displayBooksButton = createButton("Display Books", e -> displayBooksDialog());
        JButton searchBookButton = createButton("Search Book", e -> searchBookDialog());
        JButton availableBooksButton = createButton("Available Books", e -> availableBooksDialog());
        JButton backButton = createButton("Back", e -> { frame.dispose(); createAndShowLogin(); });
        JButton exitButton = createButton("Exit", e -> { saveLibrary(); System.exit(0); });

        panel.add(borrowBookButton);
        panel.add(returnBookButton);
        panel.add(displayBooksButton);
        panel.add(searchBookButton);
        panel.add(availableBooksButton);
        panel.add(backButton);
        panel.add(exitButton);

        frame.add(panel);
        frame.setVisible(true);
    }

    private static JButton createButton(String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.addActionListener(action);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setToolTipText(text); 
        return button;
    }
    private static void showBookListDialog(ArrayList<Book> books, String title) {
    if (books.isEmpty()) {
        JOptionPane.showMessageDialog(null, "No books available in this category.");
        return;
    }

    String[] columnNames = {"Title", "Author", "ISBN"};

    String[][] data = new String[books.size()][3];
    for (int i = 0; i < books.size(); i++) {
        Book book = books.get(i);
        data[i][0] = book.getTitle();
        data[i][1] = book.getAuthor();
        data[i][2] = book.getIsbn();
    }

    JTable bookTable = new JTable(data, columnNames);
    bookTable.setFillsViewportHeight(true);
    bookTable.setRowHeight(25);
    bookTable.getTableHeader().setReorderingAllowed(false);

    JScrollPane scrollPane = new JScrollPane(bookTable);
    scrollPane.setPreferredSize(new Dimension(400, 200));

    JOptionPane.showMessageDialog(null, scrollPane, title, JOptionPane.PLAIN_MESSAGE);
}

    private static void addUserDialog() {
        JTextField nameField = new JTextField(10);
        JTextField ageField = new JTextField(5);
        JTextField addressField = new JTextField(15);

        int result = JOptionPane.showConfirmDialog(null, new Object[]{"Name:", nameField, "Age:", ageField, "Address:", addressField},
                "Add User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            String address = addressField.getText() == null ? "" : addressField.getText().trim();

            int age;
            try {
                age = Integer.parseInt(ageField.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Invalid age. Please enter a number.");
                return;
            }

            boolean ok = library.addUser(admin, name, age, address);
            if (ok) {
                saveLibrary();
                JOptionPane.showMessageDialog(null, "User added successfully.");
            } else {
                JOptionPane.showMessageDialog(null, "Could not add user (check inputs / duplicates).");
            }
        }
    }

    private static void addBookDialog() {
        JTextField titleField = new JTextField(10);
        JTextField authorField = new JTextField(10);
        JTextField isbnField = new JTextField(10);

        int result = JOptionPane.showConfirmDialog(null, new Object[]{"Title:", titleField, "Author:", authorField, "ISBN:", isbnField},
                "Add Book", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String title = titleField.getText() == null ? "" : titleField.getText().trim();
            String author = authorField.getText() == null ? "" : authorField.getText().trim();
            String isbn = isbnField.getText() == null ? "" : isbnField.getText().trim();

            boolean ok = library.addBook(admin, new Book(title, author, isbn));
            if (ok) {
                saveLibrary();
                JOptionPane.showMessageDialog(null, "Book added successfully.");
            } else {
                JOptionPane.showMessageDialog(null, "Could not add book (check inputs / duplicate ISBN).");
            }

        }
    }

    private static void addFromFileDialog() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select books file (CSV: title,author,isbn)");
        int choice = chooser.showOpenDialog(null);
        if (choice == JFileChooser.APPROVE_OPTION) {
            admin.addBooksFromFile(library, chooser.getSelectedFile().getAbsolutePath());
            saveLibrary();
            JOptionPane.showMessageDialog(null, "Imported books from file.");
        }
    }
private static void availableBooksDialog() {
    ArrayList<Book> availableBooks = library.getAvailableBooks();
    if (availableBooks.isEmpty()) {
        JOptionPane.showMessageDialog(null, "No available books.");
        return;
    }
    showBookListDialog(availableBooks, "Available Books");
}

 private static void searchBookDialog() {
    JTextField titleField = new JTextField(10);
    JTextField authorField = new JTextField(10);

   
        int result = JOptionPane.showConfirmDialog(null, new Object[]{"Title:", titleField, "Author:", authorField},
            "Search Book", JOptionPane.OK_CANCEL_OPTION);
    if (result == JOptionPane.OK_OPTION) {
        String title = titleField.getText() == null ? "" : titleField.getText().trim();
        String author = authorField.getText() == null ? "" : authorField.getText().trim();
        if (title.isEmpty() || author.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter both title and author.");
            return;
        }
        ArrayList<Book> books = library.getBooks();
        boolean found = false;

        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(title) && book.getAuthor().equalsIgnoreCase(author)) {
                JOptionPane.showMessageDialog(null, "Book Found:\n" + book.toString());
                found = true;
                break;  
            }
        }

        if (!found) {
            
            JOptionPane.showMessageDialog(null, "Book not found.");
        }
    }
}


private static void showUserDetailsDialog() {
    ArrayList<User> users = library.getUsers(); 
    if (users.isEmpty()) {
        JOptionPane.showMessageDialog(null, "No users registered.");
    } else {
        StringBuilder userList = new StringBuilder("Registered Users:\n");
        for (User user : users) {
            userList.append(user.toString()).append("\n");
        }
        JOptionPane.showMessageDialog(null, userList.toString());
    }
}


    private static void showBorrowedBooksDialog() {
        ArrayList<Book> borrowedBooks = library.getBorrowedBooks(admin);
        if (borrowedBooks == null || borrowedBooks.isEmpty()) {
        JOptionPane.showMessageDialog(null, "No book is borrowed");
        
    } else {
       showBookListDialog(borrowedBooks, "Borrowed Books");
    }
    }

  private static void borrowBookDialog() {
        JTextField titleField = new JTextField(10);
        JTextField authorField = new JTextField(10);
        JTextField isbnField = new JTextField(10);

        int result = JOptionPane.showConfirmDialog(null, new Object[]{"Title:", titleField, "Author:", authorField, "ISBN:", isbnField},
                "Borrow Book", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String title = titleField.getText() == null ? "" : titleField.getText().trim();
            String author = authorField.getText() == null ? "" : authorField.getText().trim();
            String isbn = isbnField.getText() == null ? "" : isbnField.getText().trim();

            if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill in title, author, and ISBN.");
                return;
            }
            RegularUser regularUser = new RegularUser("User1", 30, "123 User St");
            boolean ok = regularUser.borrowBook(library, title, author, isbn);
            if (ok) {
                saveLibrary();
                JOptionPane.showMessageDialog(null, "Book borrowed successfully!");
            } else {
                JOptionPane.showMessageDialog(null, "Could not borrow book (not found or already borrowed).");
            }
        }
    }


  private static void returnBookDialog() {
    JTextField titleField = new JTextField(10);
    JTextField authorField = new JTextField(10);
    JTextField isbnField = new JTextField(10);

    int result = JOptionPane.showConfirmDialog(null,
            new Object[]{"Title:", titleField, "Author:", authorField, "ISBN:", isbnField},
            "Return Book", JOptionPane.OK_CANCEL_OPTION);

    if (result == JOptionPane.OK_OPTION) {
        String title = titleField.getText() == null ? "" : titleField.getText().trim();
        String author = authorField.getText() == null ? "" : authorField.getText().trim();
        String isbn = isbnField.getText() == null ? "" : isbnField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please fill in title, author, and ISBN.");
            return;
        }

        RegularUser regularUser = new RegularUser("User1", 30, "123 User St");
        boolean ok = regularUser.returnBook(library, title, author, isbn);
        if (ok) {
            saveLibrary();
            JOptionPane.showMessageDialog(null, "Book returned successfully!");
        } else {
            JOptionPane.showMessageDialog(null, "This book was not borrowed or incorrect details.");
        }
    }
}



   private static void displayBooksDialog() {
    ArrayList<Book> books = library.getBooks();
    if (books.isEmpty()) {
        JOptionPane.showMessageDialog(null, "No books available.");
        return;
    }
    else
    showBookListDialog(books, "All Books");
}

}
