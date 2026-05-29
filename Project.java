import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Scanner;

class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private int age;
    private String address;

    public User(String name, int age, String address) {
        this.name = name;
        this.address=address;
        this.age=age;
    }

    public String getName() {
        return name;
    }
    public int getAge() {
        return age;
    }
    public String getAddress() {
        return address;
    }

    @Override
    public String toString() {
        return "Name: " + name + ", Age: " + age + ", Address: " + address;
    }
   
}

class Admin extends User {
    private static final long serialVersionUID = 1L;
    private final String loginPassword;
    public Admin(String name, int age, String address) {
        super(name,age , address);
        this.loginPassword = "admin123";
    }
    public boolean adminLogin(String username, String password) {
        return getName().equals(username) && loginPassword.equals(password);
    }
    void addBook(Library library, String title, String author, String isbn) {
        Book book = new Book(title, author, isbn);
        library.addBook(this, book);
    }

//  public void addBook(Library library, String title, String author, String isbn) {
//         Book book = new Book(title, author, isbn);
//         library.addBook(book);
//  }

    public void displayBorrowedBooks(Library library) {
        ArrayList<Book> borrowedBooks = library.getBorrowedBooks(this);
        System.out.println("Borrowed books list:-");
        if (borrowedBooks != null) {
            for (Book book : borrowedBooks) {
                System.out.println("Title: " + book.getTitle() + ", Author: " + book.getAuthor() + ", ISBN: " + book.getIsbn());
            }
        }
    }

    public void addBooksFromFile(Library library, String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String title = parts[0].trim();
                    String author = parts[1].trim();
                    String isbn = parts[2].trim();
                    addBook(library,title, author, isbn);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
    // public void addUser(Library library, User user) {
    //     library.addUser(user);
    //     JOptionPane.showMessageDialog(null, "User added: " + user);
    // }
}


class RegularUser extends User {
    private static final long serialVersionUID = 1L;
    public RegularUser(String name, int age, String address) {
        super(name, age, address);
    }

    public boolean borrowBook(Library library, String title, String author, String isbn) {
        Book book = new Book(title, author, isbn);
        return library.borrowBook(this, book);
    }

    public boolean returnBook(Library library, String title, String author, String isbn) {
        Book book = new Book(title, author, isbn);
        return library.returnBook(this, book);
    }
}

class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    private String title;
    private String author;
    private String isbn;

    public Book(String title, String author, String isbn) {
        this.title = title == null ? "" : title.trim();
        this.author = author == null ? "" : author.trim();
        this.isbn = isbn == null ? "" : isbn.trim();
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    @Override
    public String toString() {
        return "Title: " + title + ", Author: " + author + ", ISBN: " + isbn;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book other = (Book) o;
        if (!isbn.isEmpty() && !other.isbn.isEmpty()) {
            return isbn.equalsIgnoreCase(other.isbn);
        }
        return title.equalsIgnoreCase(other.title) && author.equalsIgnoreCase(other.author);
    }

    @Override
    public int hashCode() {
        if (!isbn.isEmpty()) {
            return isbn.toLowerCase().hashCode();
        }
        return Objects.hash(title.toLowerCase(), author.toLowerCase());
    }
}

class Library implements Serializable {
    private static final long serialVersionUID = 1L;
    private ArrayList<Book> books;
    private ArrayList<User> users;
    private ArrayList<Book> borrowedBooks;

    public Library() {
        this.books = new ArrayList<>();
        this.users = new ArrayList<>();
        this.borrowedBooks = new ArrayList<>();
        books.add(new Book("The Help", "Kathryn Stockett", "9780425232200"));
        books.add(new Book("The Outsiders", "S.E. Hinton", "9780142407332"));
        books.add(new Book("The Road", "Cormac McCarthy", "9780307387899"));
        books.add(new Book("Gone with the Wind", "Margaret Mitchell", "9781451635621"));
        books.add(new Book("The Fault in Our Stars", "John Green", "9780142424179"));
        books.add(new Book("The Color Purple", "Alice Walker", "9780156028356"));
        books.add(new Book("The Shining", "Stephen King", "9780307743657"));
    }

    public static Library loadFromFile(Path file) {
        if (file == null || !Files.exists(file)) {
            return new Library();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file.toFile()))) {
            Object obj = in.readObject();
            if (obj instanceof Library) {
                Library lib = (Library) obj;
                lib.normalizeAfterLoad();
                return lib;
            }
        } catch (Exception e) {
            System.out.println("Could not load library data: " + e.getMessage());
        }
        return new Library();
    }

    public void saveToFile(Path file) {
        if (file == null) return;
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file.toFile()))) {
                out.writeObject(this);
            }
        } catch (Exception e) {
            System.out.println("Could not save library data: " + e.getMessage());
        }
    }

    private void normalizeAfterLoad() {
        if (books == null) books = new ArrayList<>();
        if (users == null) users = new ArrayList<>();
        if (borrowedBooks == null) borrowedBooks = new ArrayList<>();
        books.removeIf(Objects::isNull);
        users.removeIf(Objects::isNull);
        borrowedBooks.removeIf(Objects::isNull);
    }

     public ArrayList<User> getUsers() {
        return users;
    }

    public ArrayList<Book> getAvailableBooks() {
        ArrayList<Book> available = new ArrayList<>();
        for (Book book : books) {
            if (!borrowedBooks.contains(book)) {
                available.add(book);
            }
        }
        return available;
    }
    public void displayBooks() {
        for (Book book : books) {
            System.out.println("Title: " + book.getTitle() + ", Author: " + book.getAuthor() + ", ISBN: " + book.getIsbn());
        }
    }
    public void displayAvailableBooks(User user) {
        if (user instanceof Admin) {
            boolean availableBooks = false;
            for (Book book : books) {
                if (!borrowedBooks.contains(book)) {
                    System.out.println("Title: " + book.getTitle() + ", Author: " + book.getAuthor() + ", ISBN: " + book.getIsbn());
                    availableBooks = true;
                }
            }
            if (!availableBooks) {
                System.out.println("No books available.");
            }
        } else {
            System.out.println("Only admins can view available books.");
        }
    }
    public boolean addBook(User user, Book book) {
        if (user instanceof Admin) {
            if (book == null || (book.getTitle().isEmpty() && book.getAuthor().isEmpty() && book.getIsbn().isEmpty())) {
                System.out.println("Invalid book details.");
                return false;
            }
            if (!book.getIsbn().isEmpty()) {
                for (Book existing : books) {
                    if (existing.getIsbn().equalsIgnoreCase(book.getIsbn())) {
                        System.out.println("A book with this ISBN already exists.");
                        return false;
                    }
                }
            }
            this.books.add(book);
            return true;
        } else {
            System.out.println("Only admins can add books.");
            return false;
        }
    }

    public boolean addUser(User userr, String name, int age, String address) {
        if (userr instanceof Admin) {
            String trimmedName = name == null ? "" : name.trim();
            String trimmedAddress = address == null ? "" : address.trim();
            if (trimmedName.isEmpty() || trimmedAddress.isEmpty() || age <= 0) {
                System.out.println("Invalid user details.");
                return false;
            }
            for (User existing : users) {
                if (existing.getName().equalsIgnoreCase(trimmedName)) {
                    System.out.println("A user with this name already exists.");
                    return false;
                }
            }
            User user = new RegularUser(trimmedName, age, trimmedAddress);
            users.add(user);
            return true;
        } else {
            System.out.println("Only admins can add users.");
            return false;
        }
    }

    public User getUser(User user) {
        if (user instanceof Admin) {
            for (User u : users) {
                if (u instanceof RegularUser) {
                    System.out.println("Name: " + u.getName() + ", Age: " + u.getAge() + ", Address: " + u.getAddress());
                }
            }
        } else {
            System.out.println("Only admins can view user details.");
        }
        return null;
    }



    public boolean borrowBook(User user, Book bookToBorrow) {
        for (Book book : this.books) {
            if (book.getTitle().equalsIgnoreCase(bookToBorrow.getTitle()) &&
                    book.getAuthor().equalsIgnoreCase(bookToBorrow.getAuthor()) &&
                    book.getIsbn().equalsIgnoreCase(bookToBorrow.getIsbn())) {
                if (!this.borrowedBooks.contains(book)) {
                    this.borrowedBooks.add(book);
                    System.out.println("This book is successfully borrowed.");
                    return true;
                } else {
                    System.out.println("This book is already borrowed.");
                    return false;
                }
            }
        }
        System.out.println("This book is not available for borrowing.");
        return false;
    }
    public ArrayList<Book> getBorrowedBooks(User user) {
        if (user instanceof Admin) {
            return borrowedBooks;
        } else {
            System.out.println("Only admins can view borrowed books.");
            return null;
        }
    }
    public boolean returnBook(User user, Book bookToReturn) {
        for (int i = 0; i < this.borrowedBooks.size(); i++) {
            Book book = this.borrowedBooks.get(i);
            if (book.getTitle().equalsIgnoreCase(bookToReturn.getTitle()) &&
                    book.getAuthor().equalsIgnoreCase(bookToReturn.getAuthor()) &&
                    book.getIsbn().equalsIgnoreCase(bookToReturn.getIsbn())) {
                this.borrowedBooks.remove(i);
                return true;
            }
        }
        System.out.println("This book was not borrowed.");
        return false;
    }


    public void searchBook(String title) {
        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(title)) {
                System.out.println("Book found: " + "Title: " + book.getTitle() + ", Author: " + book.getAuthor() + ", ISBN: " + book.getIsbn());
                return;
            }
        }
        System.out.println("Book not found");
    }

    public void searchBook(String title, String author) {
        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(title) && book.getAuthor().equalsIgnoreCase(author)) {
                System.out.println("Book found: " + "Title: " + book.getTitle() + ", Author: " + book.getAuthor() + ", ISBN: " + book.getIsbn());
                return;
            }
        }
        System.out.println("Book not found");
    }


   public ArrayList<Book> getBooks() {
        return books; // Returns the list of books
    }
}

public class Project {
    public static void main(String[] args) {
        Library library = new Library();
        Admin admin = new Admin("Admin1",56,"UK");
        RegularUser regularUser = new RegularUser("Hasan", 22, "Senbag, Noakhali");
        String s, s1, s2;
        Scanner sc = new Scanner(System.in);
        Scanner scn=new Scanner(System.in);
        int a;
        int u;

        do {
            System.out.println("Are you Admin or User?");
            System.out.println("If Admin type 1 else type 2 (Enter 0 to exit)");

            while (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a valid integer.");
                sc.next();
            }
            a = sc.nextInt();

            switch (a) {
                case 0:
                    System.out.println("Exiting...");
                    break;
                case 1:
                    System.out.println("Enter admin username:");
                    String username = sc.next();
                    System.out.println("Enter admin password:");
                    String password = sc.next();

                    boolean isAuthenticated = admin.adminLogin(username, password);
                    if (!isAuthenticated) {
                        System.out.println("Invalid admin credentials.");
                        continue;
                    }
                    int b;
                    do {
                        System.out.println("Your Options:-");
                        System.out.println("1. Add user\t  2. Add book\n3. BorrowedBooks  4. AddFromFile\n5. SearchBook\t  6. DisplayBooks\n7. AvailableBooks 8. UserDetails\n9.Exit");

                        while (!sc.hasNextInt()) {
                            System.out.println("Invalid input. Please enter a valid integer.");
                            sc.next();
                        }
                        b = sc.nextInt();

                        switch (b) {
                            case 1:
                                System.out.println("Enter Name:");
                                s=scn.nextLine();
                                System.out.println("Enter Age:");
                                u=sc.nextInt();
                                System.out.println("Enter Address:");
                                s2=scn.nextLine();
                                library.addUser(admin, s, u, s2);
                                System.out.println("Admin: Adding User");
                                break;
                            case 2:
                                System.out.println("Enter the book title:");
                                s = scn.nextLine();
                                System.out.println("Enter the book author:");
                                s1 = scn.nextLine();
                                System.out.println("Enter the book ISBN:");
                                s2 = scn.nextLine();
                                admin.addBook(library, s,s1,s2);
                                System.out.println("Admin: Adding Book");
                                break;
                            case 3:
                                admin.displayBorrowedBooks(library);
                                System.out.println("Admin: Displaying Borrowed Books");
                                break;
                            case 4:
                                admin.addBooksFromFile(library, "C:\\Users\\HP\\Documents\\books.txt");
                                System.out.println("Admin: Adding Books from File");
                                break;
                            case 5:
                                System.out.println("Enter the book title:");
                                s = scn.nextLine();
                                library.searchBook(s);
                                System.out.println("Admin: Searching for a Book");
                                break;
                            case 6:
                                library.displayBooks();
                                System.out.println("Admin: Displaying Books");
                                break;
                            case 7:
                                library.displayAvailableBooks(admin);
                                break;
                            case 8:
                                library.getUser(admin);
                                break;
                            case 9:
                                System.out.println("Exiting Admin Menu...");
                                break;
                            default:
                                System.out.println("Wrong Input. Please try again");
                        }

                        if (b == 9) break;

                        System.out.println("1. Main menu\t 2. Exit\nType any to go back");

                        while (!sc.hasNextInt()) {
                            System.out.println("Invalid input. Please enter a valid integer.");
                            sc.next();
                        }
                        int c = sc.nextInt();

                        if (c == 1) break;
                        else if (c == 2) {
                            System.out.println("Exiting...");
                            break;
                        }
                    } while (true);
                    break;
                case 2:
                    int userOption;
                    do {
                        System.out.println("Your Options:-");
                        System.out.println("1. BorrowBook\t 2. ReturnBook\n3. SearchBook\t 4. DisplayBooks\t 5. Exit");

                        while (!sc.hasNextInt()) {
                            System.out.println("Invalid input. Please enter a valid integer.");
                            sc.next();
                        }
                        userOption = sc.nextInt();

                        switch (userOption) {
                            case 1:
                                System.out.println("Enter the book title:");
                                s = scn.nextLine();
                                System.out.println("Enter the book author:");
                                s1 = scn.nextLine();
                                System.out.println("Enter the book ISBN:");
                                s2 = scn.nextLine();
                                regularUser.borrowBook(library, s, s1, s2);
                                System.out.println("User: Borrowing a Book");
                                break;
                            case 2:
                                regularUser.returnBook(library, "Learning Java", "Hasan", "3570-8876-77");
                                System.out.println("User: Returning a Book");
                                break;
                            case 3:
                                System.out.println("Enter the book title:");
                                s = scn.nextLine();
                                System.out.println("Enter the book author:");
                                s1 = scn.nextLine();
                                library.searchBook(s,s1);
                                System.out.println("User: Searching for a Book");
                                break;
                            case 4:
                                library.displayBooks();
                                System.out.println("User: Displaying Books");
                                break;
                            case 5:
                                System.out.println("Exiting User Menu...");
                                break;
                            default:
                                System.out.println("Wrong Input. Please try again");
                        }

                        if (userOption == 5) break;

                        System.out.println("1. Main menu\t 2. Exit\nType any to go back");

                        while (!sc.hasNextInt()) {
                            System.out.println("Invalid input. Please enter a valid integer.");
                            sc.next();
                        }
                        int c = sc.nextInt();

                        if (c == 1) break;
                        else if (c == 2) {
                            System.out.println("Exiting...");
                            break;
                        }
                    } while (true);
                    break;
                default:
                    System.out.println("Wrong Input. Please try again");
            }
        } while (a != 0);

    }
}



