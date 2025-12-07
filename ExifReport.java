import java.io.FileWriter;

public class ExifReport {
    public static void generateReport(String fileName, ExifData data) throws Exception {
        FileWriter fw = new FileWriter("ExifOutput.txt");

        fw.write("========= EXIF FORENSIC REPORT =========\n");
        fw.write("File: " + fileName + "\n\n");

        fw.write("Camera Make: " + data.make + "\n");
        fw.write("Camera Model: " + data.model + "\n");
        fw.write("Timestamp: " + data.datetime + "\n");
        fw.write("Width: " + data.width + "\n");
        fw.write("Height: " + data.height + "\n");
        fw.write("Original Timestamp: " + data.dateTimeOriginal + "\n");
        fw.write("ISO: " + data.iso + "\n");
        fw.write("Aperture: " + data.fNumber + "\n");
        fw.write("Exposure Time: " + data.exposureTime + "\n");
        fw.write("Focal Length: " + data.focalLength + "\n");

        fw.write("\n--- GPS DATA ---\n");
        fw.write("Latitude: " + (data.gpsLat == null ? "N/A" : data.gpsLat) + "\n");
        fw.write("Longitude: " + (data.gpsLon == null ? "N/A" : data.gpsLon) + "\n");

        fw.write("\n--- FORENSIC FLAGS ---\n");
        if (data.datetime.equals("N/A"))
            fw.write("* Timestamp missing (possible tampering)\n");

        if (data.gpsLat == null && data.gpsLon == null)
            fw.write("* GPS data removed (common in privacy edits)\n");

        fw.close();
    }
}
