import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import javax.swing.JFileChooser;

// USER CLASS
class User {
    String name;

    User(String name) {
        this.name = name;
    }

    void login() {
        // This is a welcome message, not real authentication.
        System.out.println("\nWelcome, " + name);
    }
}

// DOCUMENT CLASS
class Document {
    int id;
    String title;
    File file;

    Document(int id, File file) {
        this.id = id;
        this.title = file.getName();
        this.file = file;
    }

    boolean upload() {
        try {
            if (!file.isFile() || !file.canRead()) {
                System.out.println("Upload Error: Selected file is not readable.");
                return false;
            }

            File folder = new File("DMS_Uploads");

            if (!folder.exists() && !folder.mkdirs()) {
                System.out.println("Upload Error: Unable to create upload folder.");
                return false;
            }

            File destination = new File(folder, id + "_" + title);

            // Do not silently overwrite an existing uploaded document.
            if (destination.exists()) {
                System.out.println("Upload Error: A document with this ID and name already exists.");
                return false;
            }

            Files.copy(file.toPath(), destination.toPath());
            file = destination;

            System.out.println("Document uploaded successfully!");
            return true;

        } catch (IOException e) {
            System.out.println("Upload Error: " + e.getMessage());
            return false;
        }
    }

    void show() {
        System.out.println("ID: " + id + " | Name: " + title);
    }

    void download() {
        try {
            if (!file.isFile()) {
                System.out.println("File not found!");
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(title));

            int result = chooser.showSaveDialog(null);

            if (result == JFileChooser.APPROVE_OPTION) {
                File destination = chooser.getSelectedFile();

                // Avoid silently replacing a file chosen by the user.
                if (destination.exists()) {
                    System.out.println("Download Error: The selected destination already exists. Choose another name or location.");
                    return;
                }

                Files.copy(file.toPath(), destination.toPath());
                System.out.println("Download successful!");

            } else {
                System.out.println("Download cancelled!");
            }

        } catch (IOException e) {
            System.out.println("Download Error: " + e.getMessage());
        }
    }
}

// SIMPLE FACTORY
class DocumentFactory {
    static Document createDocument(int id, File file) {
        return new Document(id, file);
    }
}

// MAIN CLASS
public class DMSMain {

    private static int readInteger(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a whole number.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Document> documents = new ArrayList<>();

        System.out.println("================================");
        System.out.println(" DOCUMENT MANAGEMENT SYSTEM");
        System.out.println("================================");

        System.out.print("Enter your name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            name = "User";
        }

        User user = new User(name);
        user.login();

        int choice;

        do {
            System.out.println("\n========== DMS MENU ==========");
            System.out.println("1. Upload Document");
            System.out.println("2. View Documents");
            System.out.println("3. Download Document");
            System.out.println("4. Delete Document");
            System.out.println("5. Exit");

            choice = readInteger(sc, "\nEnter your choice: ");

            switch (choice) {

                // UPLOAD
                case 1: {
                    int id = readInteger(sc, "Enter Document ID: ");

                    if (id <= 0) {
                        System.out.println("Document ID must be greater than zero!");
                        break;
                    }

                    boolean duplicate = false;
                    for (Document d : documents) {
                        if (d.id == id) {
                            duplicate = true;
                            break;
                        }
                    }

                    if (duplicate) {
                        System.out.println("ID already exists!");
                        break;
                    }

                    JFileChooser chooser = new JFileChooser();
                    int result = chooser.showOpenDialog(null);

                    if (result == JFileChooser.APPROVE_OPTION) {
                        File selectedFile = chooser.getSelectedFile();
                        Document doc = DocumentFactory.createDocument(id, selectedFile);

                        // Add the document only when the copy really succeeds.
                        if (doc.upload()) {
                            documents.add(doc);
                        }
                    } else {
                        System.out.println("Upload cancelled!");
                    }

                    break;
                }

                // VIEW
                case 2:
                    if (documents.isEmpty()) {
                        System.out.println("No documents available!");
                    } else {
                        System.out.println("\nUploaded Documents:");
                        for (Document d : documents) {
                            d.show();
                        }
                    }
                    break;

                // DOWNLOAD
                case 3: {
                    int downloadId = readInteger(sc, "Enter Document ID: ");
                    boolean found = false;

                    for (Document d : documents) {
                        if (d.id == downloadId) {
                            d.download();
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println("Document not found!");
                    }
                    break;
                }

                // DELETE
                case 4: {
                    int deleteId = readInteger(sc, "Enter Document ID: ");
                    boolean deleted = false;
                    Iterator<Document> iterator = documents.iterator();

                    while (iterator.hasNext()) {
                        Document d = iterator.next();

                        if (d.id == deleteId) {
                            if (d.file.delete()) {
                                iterator.remove();
                                deleted = true;
                                System.out.println("Document deleted successfully!");
                            } else {
                                System.out.println("Unable to delete file!");
                            }
                            break;
                        }
                    }

                    if (!deleted) {
                        System.out.println("Document not found or could not be deleted!");
                    }
                    break;
                }

                // EXIT
                case 5:
                    System.out.println("\nThank you for using DMS!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 5);

        sc.close();
    }
}
