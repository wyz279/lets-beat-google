package org.groupweb.vscode;

import java.io.IOException;
import java.util.ArrayList;

public class WebNode {

    // attributes
    public WebNode parent;
    public ArrayList<WebNode> children;
    public WebPage webPage; // child element
    public double nodeScore; // main element This node's score += all its children・s nodeScore

    // constructor
    public WebNode(WebPage webPage){
		this.webPage = webPage;
		this.children = new ArrayList<WebNode>();
	}

    // methods
    public void addChild(WebNode child){
		//add the WebNode to its children list
		this.children.add(child);
		child.parent = this;
	}
	
	public boolean isTheLastChild(){
		if(this.parent == null) return true;
		ArrayList<WebNode> siblings = this.parent.children;
		
		return this.equals(siblings.get(siblings.size() - 1));
	}

    // setter
    public void setNodeScore(ArrayList<Keyword> keywords) throws IOException{
		// 1. compute the score of this webPage
		webPage.setScore(keywords);         // ← 改成這裡
    	double webPageScore = webPage.score; // ← 從 score 屬性拿值		// 2. set this score to initialize nodeScore
		this.nodeScore = webPageScore;
		// 3. nodeScore must be the score of this webPage plus all children's nodeScore
		for(WebNode child : children){
			child.setNodeScore(keywords);
			this.nodeScore += child.nodeScore;
		}
	}

	// getter
	public int getDepth(){
		int retVal = 1;
		WebNode currNode = this;
		while(currNode.parent!=null){
			retVal ++;
			currNode = currNode.parent;
		}
		return retVal;
	}
}
