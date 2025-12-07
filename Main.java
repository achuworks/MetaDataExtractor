import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("========= IMAGE METADATA (EXIF) EXTRACTOR =========");
        System.out.print("Enter image path (JPEG only): ");
        String path = sc.nextLine();

        File img = new File(path);

        if (!img.exists()) {
            System.out.println("❌ File not found.");
            return;
        }

        try {
            ExifParser parser = new ExifParser();
            ExifData data = parser.readExif(img);

            if (data == null) {
                System.out.println("No EXIF metadata found.");
                return;
            }

            System.out.println("\n----- METADATA EXTRACTED -----");
            data.printToConsole();

            ExifReport.generateReport(img.getName(), data);
            System.out.println("\nReport saved successfully!");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
