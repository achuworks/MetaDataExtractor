public class ExifData {
    public String make = "N/A";
    public String model = "N/A";
    public String datetime = "N/A";
    public int width = -1;
    public int height = -1;
    public Double gpsLat = null;
    public Double gpsLon = null;

    public String iso = "N/A";
    public String fNumber = "N/A";
    public String exposureTime = "N/A";
    public String focalLength = "N/A";
    public String dateTimeOriginal = "N/A";

    public void printToConsole() {
        System.out.println("Camera Make: " + make);
        System.out.println("Camera Model: " + model);
        System.out.println("Timestamp: " + datetime);
        System.out.println("Width: " + width);
        System.out.println("Height: " + height);

        if (gpsLat != null)
            System.out.println("GPS Latitude: " + gpsLat);

        if (gpsLon != null)
            System.out.println("GPS Longitude: " + gpsLon);

        System.out.println("ISO: " + iso);
        System.out.println("Aperture: " + fNumber);
        System.out.println("Exposure Time: " + exposureTime);
        System.out.println("Focal Length: " + focalLength);
        System.out.println("Original Timestamp: " + dateTimeOriginal);
    }
}
