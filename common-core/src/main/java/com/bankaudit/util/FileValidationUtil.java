package com.bankaudit.util;

public final class FileValidationUtil {

    private FileValidationUtil() {
        // prevent instantiation
    }

    public static boolean isValidFileType(String filename, String[] allowedTypes) {
        if (filename == null || allowedTypes == null) {
            return false;
        }
        String extension = getFileExtension(filename);
        if (extension == null) {
            return false;
        }
        for (String type : allowedTypes) {
            if (type.equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }

    public static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return null;
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return null;
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }

    public static boolean isFileSizeValid(long size, long maxSize) {
        return size > 0 && size <= maxSize;
    }
}
