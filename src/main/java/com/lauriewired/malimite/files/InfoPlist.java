package com.lauriewired.malimite.files;

import java.util.Map;
import javax.swing.tree.DefaultMutableTreeNode;

import com.lauriewired.malimite.utils.NodeOperations;
import com.lauriewired.malimite.utils.PlistUtils;
import com.lauriewired.malimite.utils.FileProcessing;
import com.dd.plist.NSDictionary;
import com.dd.plist.NSObject;
import com.dd.plist.PropertyListParser;
import java.io.File;
import java.nio.file.Files;

public class InfoPlist {
    private String infoPlistBundleExecutable = "";
    private String bundleIdentifier = "";

    public InfoPlist(DefaultMutableTreeNode infoPlistNode, String filePath, Map<String, String> fileEntriesMap) {
        try {
            String infoPlistPath = NodeOperations.buildFullPathFromNode(infoPlistNode);
            byte[] plistData;

            File file = new File(filePath);
            if (FileProcessing.isArchiveFile(file)) {
                // Handle archive files (IPA, ZIP, etc.)
                plistData = FileProcessing.readContentFromZip(filePath, fileEntriesMap.get(infoPlistPath));
            } else {
                // Handle directories and .app bundles
                String directPath = fileEntriesMap.get(infoPlistPath);
                plistData = Files.readAllBytes(new File(directPath).toPath());
            }

            if (PlistUtils.isBinaryPlist(plistData)) {
                // Handle binary plist
                NSObject plist = PropertyListParser.parse(plistData);
                infoPlistBundleExecutable = extractCFBundleExecutable(plist);
                bundleIdentifier = extractCFBundleIdentifier(plist);
            } else {
                // Handle XML plist
                String plistContent = new String(plistData);
                NSObject plist = PropertyListParser.parse(plistContent.getBytes());
                infoPlistBundleExecutable = extractCFBundleExecutable(plist);
                bundleIdentifier = extractCFBundleIdentifier(plist);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public InfoPlist() {
        this.infoPlistBundleExecutable = "unknown";
        this.bundleIdentifier = "unknown";
    }

    public static InfoPlist createEmpty() {
        return new InfoPlist();
    }

    /*
     * Takes in a binary or XML Info.plist and returns the CFBundleExecutable value
     */
    public static String extractCFBundleExecutable(NSObject plist) {
        String infoPlistBundleExecutable = "";

        if (plist instanceof NSDictionary) {
            NSDictionary dict = (NSDictionary) plist;
            NSObject executable = dict.objectForKey("CFBundleExecutable");
            if (executable != null) {
                infoPlistBundleExecutable = executable.toString();
            }
        }

        return infoPlistBundleExecutable;
    }

    /*
     * Takes in a binary or XML Info.plist and returns the CFBundleIdentifier value
     */
    public static String extractCFBundleIdentifier(NSObject plist) {
        String bundleIdentifier = "";

        if (plist instanceof NSDictionary) {
            NSDictionary dict = (NSDictionary) plist;
            NSObject identifier = dict.objectForKey("CFBundleIdentifier");
            if (identifier != null) {
                bundleIdentifier = identifier.toString();
            }
        }

        return bundleIdentifier;
    }

    public String getExecutableName() {
        return this.infoPlistBundleExecutable;
    }

    public void setExecutableName(String name) {
        this.infoPlistBundleExecutable = name;
    }

    public String getBundleIdentifier() {
        return this.bundleIdentifier;
    }
}