
import java.util.*;

class User {
    String name;

    User(String name) {
        this.name = name;
    }

    void login() {
        System.out.println("Welcome " + name);
    }
}

class Document {
    int id;
    String title;

    Document(int id, String title) {
        this.id = id;
        this.title = title;
    }

    void upload() {
        System.out.println(title + " uploaded successfully!");
    }

    void download() {
        System.out.println("Downloading: " + title);
    }

    void show() {
        System.out.println("ID: " + id + " | Title: " + title);
    }
}

class DocumentFactory {
    static Document createDocument(int id, String title) {
        return new Document(id, title);
    }
}

public class DMSMain {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ArrayList<Document> documents = new ArrayList<>();

        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        User user = new User(name);
        user.login();

        int choice;

        do {
            System.out.println("\n--- DOCUMENT MANAGEMENT SYSTEM ---");
            System.out.println("1. Upload Document");
            System.out.println("2. View Documents");
            System.out.println("3. Download Document");
            System.out.println("4. Delete Document");
            System.out.println("5. Exit");

            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter Document ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Document Title: ");
                    String title = sc.nextLine();

                    Document d = DocumentFactory.createDocument(id, title);

                    documents.add(d);
                    d.upload();
                    break;

                case 2:
                    if (documents.isEmpty()) {
                        System.out.println("No documents found!");
                    } else {
                        for (Document doc : documents) {
                            doc.show();
                        }
                    }
                    break;

                case 3:
                    System.out.print("Enter Document ID: ");
                    int searchId = sc.nextInt();

                    boolean found = false;

                    for (Document doc : documents) {
                        if (doc.id == searchId) {
                            doc.download();
                            found = true;
                            break;
                        }
                    }

                    if (!found)
                        System.out.println("Document not found!");
                    break;

                case 4:
                    System.out.print("Enter Document ID: ");
                    int deleteId = sc.nextInt();

                    boolean removed = documents.removeIf(
                            doc -> doc.id == deleteId);

                    System.out.println(
                            removed ? "Document deleted!" : "Document not found!");
                    break;

                case 5:
                    System.out.println("Thank you for using DMS!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 5);

        sc.close();
    }
}
