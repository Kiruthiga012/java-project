import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;

class Book implements Serializable {
    String id, title, author;
    double price;

    Book(String id, String title, String author, double price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.price = price;
    }

    // Proper fixed-width table formatting
    public String toString() {
        return String.format("| %-6s | %-30s | %-25s | ₹%-10.2f |", id, title, author, price);
    }
}

public class BookStore extends Frame implements ActionListener {

    Label titleLabel, l1, l2, l3, l4, l5;
    TextField t1, t2, t3, t4, tSearch;
    TextArea displayArea;
    Button addBtn, viewBtn, searchBtn, deleteBtn, clearBtn, exitBtn;

    ArrayList<Book> books = new ArrayList<>();
    final String FILE_NAME = "books.dat";

    BookStore() {
        setTitle("Book Store Management System");
        setSize(800, 600);
        setLayout(null);
        setBackground(new Color(240, 248, 255));

        titleLabel = new Label("Book Store Management System", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 51, 102));
        titleLabel.setBounds(150, 40, 500, 30);
        add(titleLabel);

        l1 = new Label("Book ID:");
        l2 = new Label("Title:");
        l3 = new Label("Author:");
        l4 = new Label("Price:");
        l5 = new Label("Search by ID:");

        t1 = new TextField();
        t2 = new TextField();
        t3 = new TextField();
        t4 = new TextField();
        tSearch = new TextField();

        displayArea = new TextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Consolas", Font.PLAIN, 14)); // keeps columns aligned

        addBtn = new Button("Add Book");
        viewBtn = new Button("View All");
        searchBtn = new Button("Search");
        deleteBtn = new Button("Delete");
        clearBtn = new Button("Clear");
        exitBtn = new Button("Exit");

        int yOffset = 80;
        l1.setBounds(50, yOffset + 40, 80, 30);
        l2.setBounds(50, yOffset + 80, 80, 30);
        l3.setBounds(50, yOffset + 120, 80, 30);
        l4.setBounds(50, yOffset + 160, 80, 30);
        l5.setBounds(50, yOffset + 210, 100, 30);

        t1.setBounds(150, yOffset + 40, 150, 30);
        t2.setBounds(150, yOffset + 80, 150, 30);
        t3.setBounds(150, yOffset + 120, 150, 30);
        t4.setBounds(150, yOffset + 160, 150, 30);
        tSearch.setBounds(150, yOffset + 210, 150, 30);

        addBtn.setBounds(350, yOffset + 40, 100, 30);
        viewBtn.setBounds(350, yOffset + 80, 100, 30);
        searchBtn.setBounds(350, yOffset + 120, 100, 30);
        deleteBtn.setBounds(350, yOffset + 160, 100, 30);
        clearBtn.setBounds(350, yOffset + 210, 100, 30);
        exitBtn.setBounds(460, yOffset + 210, 80, 30);

        displayArea.setBounds(50, yOffset + 260, 680, 250);

        add(l1); add(t1);
        add(l2); add(t2);
        add(l3); add(t3);
        add(l4); add(t4);
        add(l5); add(tSearch);
        add(addBtn); add(viewBtn); add(searchBtn); add(deleteBtn);
        add(clearBtn); add(exitBtn);
        add(displayArea);

        addBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        searchBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(this);
        exitBtn.addActionListener(this);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                saveBooks();
                System.exit(0);
            }
        });

        loadBooks();
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) addBook();
        else if (e.getSource() == viewBtn) viewBooks();
        else if (e.getSource() == searchBtn) searchBook();
        else if (e.getSource() == deleteBtn) deleteBook();
        else if (e.getSource() == clearBtn) clearFields();
        else if (e.getSource() == exitBtn) {
            saveBooks();
            System.exit(0);
        }
    }

    void saveBooks() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(books);
        } catch (Exception ex) {
            displayArea.setText("Error saving books: " + ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    void loadBooks() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            books = (ArrayList<Book>) ois.readObject();
        } catch (Exception ex) {
            books = new ArrayList<>();
        }
    }

    void addBook() {
        String id = t1.getText().trim();
        String title = t2.getText().trim();
        String author = t3.getText().trim();
        double price;

        try {
            price = Double.parseDouble(t4.getText().trim());
        } catch (Exception ex) {
            displayArea.setText("Invalid price!");
            return;
        }

        books.add(new Book(id, title, author, price));
        saveBooks();
        displayArea.setText("✅ Book added successfully!");
        clearFields();
    }

    void viewBooks() {
        if (books.isEmpty()) {
            displayArea.setText("No books available!");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append(String.format("| %-6s | %-30s | %-25s | %-10s |\n", "ID", "Title", "Author", "Price"));
        sb.append("--------------------------------------------------------------------------------\n");

        for (Book b : books)
            sb.append(b.toString()).append("\n");

        sb.append("--------------------------------------------------------------------------------\n");

        displayArea.setText(sb.toString());
    }

    void searchBook() {
        String searchId = tSearch.getText().trim();
        for (Book b : books) {
            if (b.id.equalsIgnoreCase(searchId)) {
                StringBuilder sb = new StringBuilder();
                sb.append("Book Found:\n\n");
                sb.append("--------------------------------------------------------------------------------\n");
                sb.append(String.format("| %-6s | %-30s | %-25s | %-10s |\n", "ID", "Title", "Author", "Price"));
                sb.append("--------------------------------------------------------------------------------\n");
                sb.append(b.toString()).append("\n");
                sb.append("--------------------------------------------------------------------------------\n");
                displayArea.setText(sb.toString());
                return;
            }
        }
        displayArea.setText("❌ Book not found!");
    }

    void deleteBook() {
        String delId = tSearch.getText().trim();
        Iterator<Book> itr = books.iterator();
        while (itr.hasNext()) {
            Book b = itr.next();
            if (b.id.equalsIgnoreCase(delId)) {
                itr.remove();
                saveBooks();
                displayArea.setText("✅ Book deleted successfully!");
                return;
            }
        }
        displayArea.setText("❌ Book not found!");
    }

    void clearFields() {
        t1.setText("");
        t2.setText("");
        t3.setText("");
        t4.setText("");
        tSearch.setText("");
    }

    public static void main(String[] args) {
        new BookStore();
    }
}
