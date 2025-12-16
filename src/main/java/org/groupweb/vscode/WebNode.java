package org.groupweb.vscode;

import java.io.IOException;
import java.util.ArrayList;

public class WebNode {

    // attributes
    public WebNode parent;
    public ArrayList<WebNode> children;
    public WebPage webPage; // child element
    public double nodeScore; // main element

    // constructor
    public WebNode(WebPage webPage){
        this.webPage = webPage;
        this.children = new ArrayList<WebNode>();
    }

    // methods
    public void addChild(WebNode child){
        this.children.add(child);
        child.parent = this;
    }
    
    public boolean isTheLastChild(){
        if(this.parent == null) return true;
        ArrayList<WebNode> siblings = this.parent.children;
        return this.equals(siblings.get(siblings.size() - 1));
    }

    // setter
    public void setNodeScore(ArrayList<Keyword> keywords) throws IOException {
        // ★★★ 修改這裡：直接使用 WordCounter 來算分 ★★★
        // 這樣才能確保用到我們剛剛寫的「防彈爬蟲」與「UTF-8 支援」
        WordCounter counter = new WordCounter(this); 
        this.webPage.score = counter.computeScore(keywords); // 呼叫 WordCounter 算分
        
        // 2. initialize nodeScore with self score
        this.nodeScore = this.webPage.score;

        // 3. accumulate weighted children nodeScore (postorder traversal)
        for(WebNode child : children){
            child.setNodeScore(keywords); // 遞迴先算孩子
            this.nodeScore += child.nodeScore * 0.6; // 加上孩子的 60% 分數
        }
    }

    // getter
    public int getDepth(){
        int retVal = 1;
        WebNode currNode = this;
        while(currNode.parent != null){
            retVal++;
            currNode = currNode.parent;
        }
        return retVal;
    }
}