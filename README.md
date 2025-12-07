# MetaDataExtractor

A robust Java tool for extracting EXIF metadata from JPEG images. This tool dives deep into image files to retrieve standard EXIF tags, extended photographic details, and GPS coordinates.

## Features

- **Standard Metadata**: Extracts Camera Make, Model, Dimensions, and Timestamp.
- **Extended Details**: Retrieves ISO Speed, Aperture (F-Stop), Exposure Time, Focal Length, and Original DateTime.
- **GPS Forensics**: Decodes embedded GPS coordinates (Latitude/Longitude) to pinpoint where a photo was taken.
- **Binary Parsing**: Implements a custom recursive TIFF parser to handle complex EXIF structures correctly.
- **Report Generation**: Automatically generates an `ExifOutput.txt` report with the extracted data.

## Prerequisites

- Java Development Kit (JDK) installed (Java 8 or higher recommended).

## Installation & Compilation

1. Clone the repository or download the source files.
2. Navigate to the project directory.
3. Compile the Java files:

```bash
javac Main.java ExifParser.java ExifData.java ExifReport.java
```

## Usage

Run the compiled application:

```bash
java Main
```

When prompted, enter the path to a JPEG image file:

```text
Enter image path (JPEG only): DSCN0010.jpg
```

### Example Console Output

```text
========= IMAGE METADATA (EXIF) EXTRACTOR =========
Enter image path (JPEG only): DSCN0010.jpg

----- METADATA EXTRACTED -----
Camera Make: NIKON
Camera Model: COOLPIX P6000
Timestamp: 2008:11:01 21:15:07
Width: 640
Height: 480
GPS Longitude: 11.885126666663888
ISO: 64
Aperture: f/5.9
Exposure Time: 1/75s
Focal Length: 24 mm
Original Timestamp: 2008:10:22 16:28:39

Report saved successfully!
```

### Report Output

A file named `ExifOutput.txt` will be created (or overwritten) in the current directory containing the detailed report.

```text
========= EXIF FORENSIC REPORT =========
File: DSCN0010.jpg 

Camera Make: NIKON
Camera Model: COOLPIX P6000
Timestamp: 2008:11:01 21:15:07
...
--- GPS DATA ---
Latitude: 43.46744833333334
Longitude: 11.885126666663888
```

## Structure

- `Main.java`: Entry point of the application.
- `ExifParser.java`: Core logic for parsing binary EXIF/TIFF data.
- `ExifData.java`: Data model for storing extracted metadata.
- `ExifReport.java`: Handles generating the text report file.