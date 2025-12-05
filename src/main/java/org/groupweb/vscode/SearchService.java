/*package org.groupweb.vscode;

import java.util.Collections;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    // optional web tree root (may be null)
    public WebNode root;

    // optional GoogleQuery bean (if present)
    @Autowired(required = false)
    private GoogleQuery googleQuery;

    // default constructor for Spring
    public SearchService() { }

    public SearchService(WebNode root) {
        this.root = root;
    }

    public void setRoot(WebNode root) {
        this.root = root;
    }

    // proxy search: prefer GoogleQuery if available
    public Map<String, String> search(String q) {
        if (q == null || q.trim().isEmpty()) return Collections.emptyMap();
        if (googleQuery != null) {
            try {
                Map<String, String> res = googleQuery.queryByApi(q);
                return res == null ? Collections.emptyMap() : res;
            } catch (Exception e) {
                return Collections.emptyMap();
            }
        }
        return Collections.emptyMap();
    }
}*/

package org.groupweb.vscode;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    @Autowired(required = false)
    private GoogleQuery googleQuery;

    public List<Map<String, String>> search(String q) {
        if (q == null || q.trim().isEmpty()) return Collections.emptyList();
        try {
            return googleQuery.queryByApiWithDetails(q);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
