package org.groupweb.vscode;

import java.io.IOException;
import java.util.ArrayList;

public class WordCounter {

    // attributes
    public WebNode root;

    // constructor
    public WordCounter(WebNode root) {
        this.root = root;
    }

    // Placeholder computeScore to satisfy callers while real logic is implemented.
    // Returns 0.0 for now. Declared to throw IOException to match callers' signatures.
    public double computeScore(ArrayList<Keyword> keywords) throws IOException {
        // TODO: implement real scoring using keywords and page content
        return 0.0;
    }
}