import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class ExifParser {

    private boolean isLittleEndian;

    public ExifData readExif(File file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file)) {
            if (fis.read() != 0xFF || fis.read() != 0xD8) {
                throw new Exception("Not a valid JPEG file");
            }

            while (true) {
                int marker = fis.read();
                if (marker == -1) break;

                if (marker != 0xFF) continue;

                int type = fis.read();
                if (type == -1) break;

                int lenHigh = fis.read();
                int lenLow = fis.read();
                int length = (lenHigh << 8) | lenLow;

                if (length < 2) throw new Exception("Invalid segment length");

                if (type == 0xE1) {
                    byte[] payload = fis.readNBytes(length - 2);
                    return parseExifPayload(payload);
                } else {
                    long skipped = fis.skip(length - 2);
                    if (skipped != length - 2) break;
                }
            }
        }
        return null;
    }

    private ExifData parseExifPayload(byte[] data) {
        if (data.length < 6) return null;

        String header = new String(data, 0, 6, StandardCharsets.US_ASCII);
        if (!header.equals("Exif\0\0")) return null;

        int tiffStart = 6;
        
        
        if (data[tiffStart] == 0x49 && data[tiffStart + 1] == 0x49) {
            isLittleEndian = true;
        } else if (data[tiffStart] == 0x4D && data[tiffStart + 1] == 0x4D) {
            isLittleEndian = false;
        } else {
            return null; 
        }

        int check = read16(data, tiffStart + 2);
        if (check != 42) return null;

        int ifdOffset = read32(data, tiffStart + 4);
        if (ifdOffset < 8) return null; 

        return parseIFD(new ExifData(), data, tiffStart, tiffStart + ifdOffset);
    }

    private ExifData parseIFD(ExifData meta, byte[] data, int tiffStart, int ifdOffset) {
        
        if (ifdOffset >= data.length) return meta;

        int numEntries = read16(data, ifdOffset);
        int currentOffset = ifdOffset + 2;

        for (int i = 0; i < numEntries; i++) {
            if (currentOffset + 12 > data.length) break;

            int tag = read16(data, currentOffset);
            int type = read16(data, currentOffset + 2);
            int count = read32(data, currentOffset + 4);
           
            int ptrToValue = currentOffset + 8;
            int valueLen = count * getBytesPerComponent(type);

            byte[] valueBytes;
            if (valueLen > 4) {
                int valOffset = read32(data, ptrToValue);
                if (tiffStart + valOffset + valueLen > data.length) {
                    currentOffset += 12; 
                    continue;
                }
                valueBytes = Arrays.copyOfRange(data, tiffStart + valOffset, tiffStart + valOffset + valueLen);
            } else {
                valueBytes = Arrays.copyOfRange(data, ptrToValue, ptrToValue + valueLen);
            }

            processTag(meta, data, tiffStart, tag, type, valueBytes);

            currentOffset += 12;
        }
        return meta;
    }

    private void processTag(ExifData meta, byte[] data, int tiffStart, int tag, int type, byte[] val) {
        switch (tag) {
            case 0x010F: 
                meta.make = parseString(val);
                break;
            case 0x0110: 
                meta.model = parseString(val);
                break;
            case 0x0132: 
                meta.datetime = parseString(val);
                break;
            case 0x0100: 
                meta.width = parseInt(val, type);
                break;
            case 0x0101: 
                meta.height = parseInt(val, type);
                break;
            case 0xA002: 
                meta.width = parseInt(val, type);
                break;
            case 0xA003: 
                meta.height = parseInt(val, type);
                break;
            case 0x8769: 
                int offset = parseInt(val, type);
                if (offset > 0) {
                     parseIFD(meta, data, tiffStart, tiffStart + offset);
                }
                break;
            case 0x8827: 
                meta.iso = String.valueOf(parseInt(val, type));
                break;
            case 0x829D: 
                meta.fNumber = "f/" + parseRationalString(val, type);
                break;
            case 0x829A: 
                Double et = parseRational(val, type);
                if (et != null) {
                   if (et < 1) meta.exposureTime = "1/" + (int)(1/et) + "s";
                   else meta.exposureTime = et + "s";
                }
                break;
            case 0x920A: 
                meta.focalLength = parseRationalString(val, type) + " mm";
                break;
            case 0x9003:
                meta.dateTimeOriginal = parseString(val);
                break;

            case 0x8825:
                int gpsOffset = parseInt(val, type);
                if (gpsOffset > 0) {
                    parseIFD(meta, data, tiffStart, tiffStart + gpsOffset);
                }
                break;
            case 0x0002:
                meta.gpsLat = parseGPSCoordinate(val, type);
                break;
            case 0x0004:
                meta.gpsLon = parseGPSCoordinate(val, type);
                break;
            case 0x0001:
                String latRef = parseString(val);
                if ("S".equalsIgnoreCase(latRef) && meta.gpsLat != null) meta.gpsLat = -meta.gpsLat;
                break;
            case 0x0003:
                String lonRef = parseString(val);
                if ("W".equalsIgnoreCase(lonRef) && meta.gpsLon != null) meta.gpsLon = -meta.gpsLon;
                break;
        }
    }

    private String parseString(byte[] data) {
        String s = new String(data, StandardCharsets.UTF_8);
        return s.trim().replace("\0", "");
    }

    private int parseInt(byte[] data, int type) {
        if (type == 3) { 
            return read16(data, 0);
        } else if (type == 4) { 
            return read32(data, 0);
        }
         return -1;
    }

    private int getBytesPerComponent(int type) {
        switch (type) {
            case 1: return 1;
            case 2: return 1; 
            case 3: return 2; 
            case 4: return 4; 
            case 5: return 8; 
            case 7: return 1; 
            default: return 1;
        }
    }

    private Double parseRational(byte[] data, int type) {
        if (type != 5 && type != 10) return null; 

        int num = read32(data, 0);
        int den = read32(data, 4);

        if (den == 0) return 0.0;
        return (double) num / den;
    }

    private String parseRationalString(byte[] data, int type) {
        Double d = parseRational(data, type);
        if (d == null) return "N/A";
        if (d % 1 == 0) return String.valueOf(d.intValue());
        return String.format("%.1f", d);
    }

    private Double parseGPSCoordinate(byte[] val, int type) {
       
        if (val.length < 24) return null;

        double degrees = parseRational(Arrays.copyOfRange(val, 0, 8), 5);
        double minutes = parseRational(Arrays.copyOfRange(val, 8, 16), 5);
        double seconds = parseRational(Arrays.copyOfRange(val, 16, 24), 5);

        return degrees + (minutes / 60.0) + (seconds / 3600.0);
    }


    private int read16(byte[] buf, int offset) {
        if (offset + 1 >= buf.length) return 0;
        int b1 = buf[offset] & 0xFF;
        int b2 = buf[offset + 1] & 0xFF;
        if (isLittleEndian) {
            return (b2 << 8) | b1;
        } else {
            return (b1 << 8) | b2;
        }
    }

    private int read32(byte[] buf, int offset) {
        if (offset + 3 >= buf.length) return 0;
        int b1 = buf[offset] & 0xFF;
        int b2 = buf[offset + 1] & 0xFF;
        int b3 = buf[offset + 2] & 0xFF;
        int b4 = buf[offset + 3] & 0xFF;

        if (isLittleEndian) {
            return (b4 << 24) | (b3 << 16) | (b2 << 8) | b1;
        } else {
            return (b1 << 24) | (b2 << 16) | (b3 << 8) | b4;
        }
    }
}
