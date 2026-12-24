package navigator;

/**
 * A TreeNode is one node of the decision tree.
 *
 * Every node has a label (a one-word name used to build the tree),
 * a prompt(the text of the answer that leads to this node) and
 * a message (a question if the node has children, otherwise the final answer).
 *
 * The children are stored in an array, left justified: the first child is in
 * index 0 (left), the second in index 1 (middle) and so on.
 * A node can have at most MAX_CHILDREN children.
 * Every node also knows its parent, which is used to go back to the previous
 * question.
 */
public class TreeNode
{
    /**
     * The largest number of children a node can have (use 3 for a ternary
     * tree).
     */
    public static final int MAX_CHILDREN=9;

    private String label;
    private String prompt;
    private String message;
    private TreeNode[] children;
    private int childCount;
    private TreeNode parent;

    /**
     * Constructs a TreeNode that has no children and no parent.
     *
     * @param label
     *    the one-word name of the node
     * @param prompt
     *    the text of the answer that leads to this node
     * @param message
     *    the question (or final answer) that is shown at this node
     */
    public TreeNode(String label, String prompt, String message)
    {
        this.label=label;
        this.prompt=prompt;
        this.message=message;
        children=new TreeNode[MAX_CHILDREN];
        childCount=0;
        parent=null;
    }

    /**
     * Gets the label of this node.
     *
     * @return the label
     */
    public String getLabel()
    {
        return label;
    }

    /**
     * Sets the label of this node.
     *
     * @param label
     *    the new label
     */
    public void setLabel(String label)
    {
        this.label=label;
    }

    /**
     * Gets the prompt of this node.
     *
     * @return the prompt
     */
    public String getPrompt()
    {
        return prompt;
    }

    /**
     * Sets the prompt of this node.
     *
     * @param prompt
     *    the new prompt
     */
    public void setPrompt(String prompt)
    {
        this.prompt=prompt;
    }

    /**
     * Gets the message of this node.
     *
     * @return the message
     */
    public String getMessage()
    {
        return message;
    }

    /**
     * Sets the message of this node.
     *
     * @param message
     *    the new message
     */
    public void setMessage(String message)
    {
        this.message=message;
    }

    /**
     * Gets the parent of this node.
     *
     * @return the parent, or null if this node is the root
     */
    public TreeNode getParent()
    {
        return parent;
    }

    /**
     * Sets the parent of this node.
     *
     * @param parent
     *    the new parent, or null
     */
    public void setParent(TreeNode parent)
    {
        this.parent=parent;
    }

    /**
     * Gets the number of children of this node.
     *
     * @return the number of children (0 to MAX_CHILDREN)
     */
    public int getChildCount()
    {
        return childCount;
    }

    /**
     * Gets one child of this node. Index 0 is the left child, 1 the middle
     * child, 2 the right child, and so on.
     *
     * @param index
     *    the position of the child
     * @return the child, or null if there is no child at that position
     */
    public TreeNode getChild(int index)
    {
        if(index<0 || index>=childCount)
            return null;
        return children[index];
    }

    /**
     * Adds a child in the left-most free position (left first, then middle,
     * then right, ...).
     * The parent of the child is set to this node.
     *
     * @param child
     *    the node to add
     * @return true if the child was added, false if child is null or this node
     * already has MAX_CHILDREN children
     */
    public boolean addChild(TreeNode child)
    {
        if(child==null || childCount>=MAX_CHILDREN)
            return false;
        children[childCount]=child;
        childCount++;
        child.setParent(this);
        return true;
    }

    /**
     * Tests whether this node is a leaf.
     *
     * @return true if this node has no children
     */
    public boolean isLeaf()
    {
        return childCount==0;
    }
}
