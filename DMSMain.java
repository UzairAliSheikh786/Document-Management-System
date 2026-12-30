import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;
import java.io.*;
import java.nio.file.*;
import javax.swing.JFileChooser;

// USER CLASS
class User {
    String name;

    User(String name) {
        this.name = name;
    }

    void login() {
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
            File folder = new File("DMS_Uploads");

            if (!folder.exists() && !folder.mkdirs()) {
                System.out.println("Upload Error: Unable to create upload folder.");
                return false;
            }

            File destination = new File(
                    folder, id + "_" + title);

            Files.copy(
                    file.toPath(),
                    destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            file = destination;

            System.out.println("Document uploaded successfully!");
            return true;

        } catch (IOException e) {
            System.out.println("Upload Error: " + e.getMessage());
            return false;
        }
    }

    void show() {
        System.out.println(
                "ID: " + id + " | Name: " + title);
    }

    void download() {
        try {
            if (!file.exists()) {
                System.out.println("File not found!");
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(title));

            int result = chooser.showSaveDialog(null);

            if (result == JFileChooser.APPROVE_OPTION) {

                File destination = chooser.getSelectedFile();

                Files.copy(
                        file.toPath(),
                        destination.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);

                System.out.println("Download successful!");

            } else {
                System.out.println("Download cancelled!");
            }

        } catch (IOException e) {
            System.out.println("Download Error: " + e.getMessage());
        }
    }
}

// FACTORY DESIGN PATTERN
class DocumentFactory {

    static Document createDocument(int id, File file) {
        return new Document(id, file);
    }
}

// MAIN CLASS
public class DMSMain {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ArrayList<Document> documents = new ArrayList<>();

        System.out.println("================================");
        System.out.println(" DOCUMENT MANAGEMENT SYSTEM");
        System.out.println("================================");

        System.out.print("Enter your name: ");
        String name = sc.nextLine();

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

            System.out.print("\nEnter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                // UPLOAD
                case 1:

                    System.out.print("Enter Document ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();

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

                        Document doc = DocumentFactory.createDocument(
                                id, selectedFile);

                        doc.upload();

                        if (doc.file.exists()) {
                            documents.add(doc);
                        }

                    } else {
                        System.out.println("Upload cancelled!");
                    }

                    break;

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
                case 3:

                    System.out.print("Enter Document ID: ");
                    int downloadId = sc.nextInt();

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

                // DELETE
                case 4:

                    System.out.print("Enter Document ID: ");
                    int deleteId = sc.nextInt();

                    boolean deleted = false;

                    Iterator<Document> iterator = documents.iterator();

                    while (iterator.hasNext()) {

                        Document d = iterator.next();

                        if (d.id == deleteId) {

                            if (d.file.delete()) {
                                iterator.remove();
                                deleted = true;
                                System.out.println(
                                        "Document deleted successfully!");
                            } else {
                                System.out.println(
                                        "Unable to delete file!");
                            }

                            break;
                        }
                    }

                    if (!deleted) {
                        System.out.println("Document not found!");
                    }

                    break;

                // EXIT
                case 5:

                    System.out.println(
                            "\nThank you for using DMS!");

                    break;

                default:

                    System.out.println("Invalid choice!");
            }

        } while (choice != 5);

        sc.close();
    }
}
