package com.document.documentparse;

public class StringTest {

    public String getSubstringFromLastSlashOrBackslash(String input) {
        int lastSlash = input.lastIndexOf('/');
        int lastBackslash = input.lastIndexOf('\\');
        int idx = Math.max(lastSlash, lastBackslash);
        return idx != -1 ? input.substring(idx) : input;
    }

    public static void main(String[] args) {
        StringTest service = new StringTest();
        System.out.println(service.getSubstringFromLastSlashOrBackslash("/opt/new_ftp/dig_extraction/AIE-2023")); // Output: \file.txt
        System.out.println(service.getSubstringFromLastSlashOrBackslash("/opt/new_ftp/dig_extraction/AIE-2023")); // Output: /file.txt
        // Output: file.txt
    }
}
