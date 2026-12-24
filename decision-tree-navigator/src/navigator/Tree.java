package navigator;

import java.util.Scanner;

/**
 * A Tree is the decision tree of the automated help system. Every node holds a
 * question (message) and every child of a node is one possible answer (prompt).
 * The tree is built with addNode, can be printed in preorder and can be used
 * to run a question and answer session.
 *
 * No Java API data structure is used: the tree is made of TreeNode objects.
 */
public class Tree
{
    /**
     * The text written between the number and the text of a choice. Use ")" to
     * print "1) WM200"
     * instead of "1 WM200".
     */
    private static final String MARK=" ";

    private TreeNode root;

    /**
     * Constructs an empty tree.
     */
    public Tree()
    {
        root=null;
    }

    /**
     * Gets the root of the tree.
     *
     * @return the root, or null if the tree is empty
     */
    public TreeNode getRoot()
    {
        return root;
    }

    /**
     * Tests whether the tree is empty.
     *
     * @return true if the tree has no nodes
     */
    public boolean isEmpty()
    {
        return root==null;
    }

    /**
     * Adds a new node as a child of the node whose label is parentLabel. The
     * node is placed in the
     * left-most free child position (left, then middle, then right, ...).
     * If parentLabel is null and the tree is empty, the new node becomes the
     * root.
     *
     * @param label
     *    the label of the new node: one word, no spaces, not used by another
     *    node
     * @param prompt
     *    the prompt of the new node
     * @param message
     *    the message of the new node
     * @param parentLabel
     *    the label of the parent, or null to create the root
     * @return true if the node was added; false if an argument is invalid, the
     * label is already used,
     *    the parent does not exist, the parent is full or the tree already has
     *    a root
     */
    public boolean addNode(String label, String prompt, String message,
      String parentLabel)
    {
        if(label==null || prompt==null || message==null)
            return false;
        if (label.length() == 0 || !label.equals(label.trim())
          || label.indexOf(' ') != -1 || label.indexOf('\t') != -1)
            return false;
        if(getNodeReference(label)!=null)
            return false;

        TreeNode node=new TreeNode(label, prompt, message);
        if(parentLabel==null)
        {
            if(root!=null)
                return false;
            root=node;
            return true;
        }
        TreeNode parent=getNodeReference(parentLabel);
        if(parent==null)
            return false;
        return parent.addChild(node);
    }

    /**
     * Finds the node that has the given label (the tree is searched in
     * preorder).
     *
     * @param label
     *    the label to look for
     * @return the node, or null if no node has that label
     */
    public TreeNode getNodeReference(String label)
    {
        return find(root, label);
    }

    /**
     * Searches a subtree for a label.
     *
     * @param node
     *    the root of the subtree
     * @param label
     *    the label to look for
     * @return the node that has the label, or null
     */
    private TreeNode find(TreeNode node, String label)
    {
        if(node==null)
            return null;
        if(node.getLabel().equals(label))
            return node;
        for(int i=0;i<node.getChildCount();i++)
        {
            TreeNode found=find(node.getChild(i), label);
            if(found!=null)
                return found;
        }
        return null;
    }

    /**
     * Prints the label, the prompt and the message of every node, each on its
     * own line,
     * in preorder (the node, then the left, the middle and the right
     * subtrees...).
     */
    public void preOrder()
    {
        if(root==null)
        {
            System.out.println("The tree is empty.");
            return;
        }
        System.out.println("Traversing the tree in preorder:");
        preOrder(root);
    }

    /**
     * Prints a subtree in preorder.
     *
     * @param node
     *    the root of the subtree
     */
    private void preOrder(TreeNode node)
    {
        System.out.println("Label: "+node.getLabel());
        System.out.println("Prompt: "+node.getPrompt());
        System.out.println("Message: "+node.getMessage());
        System.out.println();
        for(int i=0;i<node.getChildCount();i++)
            preOrder(node.getChild(i));
    }

    /**
     * Starts a question and answer session that reads the answers from the
     * keyboard.
     * Use beginSession(Scanner) when the program already has a Scanner on
     * System.in.
     */
    public void beginSession()
    {
        beginSession(new Scanner(System.in));
    }

    /**
     * Runs a question and answer session. It starts at the root. At every node
     * that has children the
     * message is shown as a question and the prompt of every child is shown as
     * a numbered answer.
     * The user can type:
     *   the number of an answer to go to that child,
     *   0 to leave the session,
     *   B to go back to the previous question (not at the root),
     *   R to restart from the first question (not at the root).
     * When a leaf is reached its message is shown and the session ends.
     *
     * @param input
     *    the Scanner the answers are read from
     */
    public void beginSession(Scanner input)
    {
        if(root==null)
        {
            System.out.println("Error: there is no tree. "
              + "Please load a tree first (option L).");
            return;
        }

        System.out.println("Help Session Starting...");
        TreeNode current=root;
        boolean done=false;
        while(!done)
        {
            if(current.isLeaf())
            {
                System.out.println(current.getMessage());
                System.out.println();
                System.out.println(
                  "Thank you for using this automated help service!");
                System.out.println();
                done=true;
            }
            else
            {
                showQuestion(current);
                TreeNode next=askChoice(input, current);
                System.out.println();
                if(next==null)
                {
                    System.out.println("Exiting the help session.");
                    System.out.println();
                    done=true;
                }
                else
                    current=next;
            }
        }
    }

    /**
     * Shows the message of a node as a question, followed by the numbered
     * answers.
     *
     * @param node
     *    the node that has children
     */
    private void showQuestion(TreeNode node)
    {
        System.out.println(node.getMessage());
        for(int i=0;i<node.getChildCount();i++)
            System.out.println((i+1)+MARK+node.getChild(i).getPrompt());
        System.out.println("0"+MARK+"Exit Session.");
        if(node!=root)
        {
            System.out.println("B"+MARK+"Go back to the previous question.");
            System.out.println("R"+MARK+"Restart from the first question.");
        }
    }

    /**
     * Asks for a choice until a valid one is typed.
     *
     * @param input
     *    the Scanner the choice is read from
     * @param node
     *    the node whose question is shown
     * @return the node to go to next, or null if the user wants to leave the
     * session (or there is no more input)
     */
    private TreeNode askChoice(Scanner input, TreeNode node)
    {
        while(true)
        {
            System.out.print("Choice> ");
            if(!input.hasNextLine())
                return null;
            String line=input.nextLine().trim();

            if(line.equals("0"))
                return null;
            if(node!=root && line.equalsIgnoreCase("B"))
                return node.getParent();
            if(node!=root && line.equalsIgnoreCase("R"))
                return root;

            int number=toNumber(line);
            if(number>=1 && number<=node.getChildCount())
                return node.getChild(number-1);

            String extra="";
            if(node!=root)
                extra=", B or R";
            System.out.println("Invalid choice. Please enter a number "
              + "from 0 to "
              + node.getChildCount() + extra + ".");
        }
    }

    /**
     * Converts a text to a whole number.
     *
     * @param text
     *    the text to convert
     * @return the number, or -1 if the text is not a whole number
     */
    private int toNumber(String text)
    {
        try
        {
            return Integer.parseInt(text);
        }
        catch(NumberFormatException e)
        {
            return -1;
        }
    }

    /**
     * Prints the tree as an outline: every node is indented according to its
     * depth.
     * A question is shown as "label [prompt]: message" and a final answer as
     * "label [prompt] => message".
     */
    public void printOutline()
    {
        if(root==null)
        {
            System.out.println("The tree is empty.");
            return;
        }
        System.out.println("Outline of the tree:");
        printOutline(root, 0);
        System.out.println();
    }

    /**
     * Prints a subtree as an outline.
     *
     * @param node
     *    the root of the subtree
     * @param depth
     *    the depth of the node (0 for the root)
     */
    private void printOutline(TreeNode node, int depth)
    {
        String line="";
        for(int i=0;i<depth;i++)
            line+="    ";
        line+=node.getLabel();
        if(node!=root)
            line+=" ["+node.getPrompt()+"]";
        if(node.isLeaf())
            line+=" => "+node.getMessage();
        else
            line+=": "+node.getMessage();
        System.out.println(line);
        for(int i=0;i<node.getChildCount();i++)
            printOutline(node.getChild(i), depth+1);
    }

    /**
     * Prints some numbers about the tree: the number of nodes, the number of
     * leaves (final answers),
     * the number of levels and the largest number of children of one node.
     */
    public void printStatistics()
    {
        if(root==null)
        {
            System.out.println("The tree is empty.");
            return;
        }
        System.out.println("Statistics of the tree:");
        System.out.println("Number of nodes: "+countNodes(root));
        System.out.println("Number of leaves (final answers): "
          + countLeaves(root));
        System.out.println("Number of levels: "+countLevels(root));
        System.out.println("Most children of one node: "+mostChildren(root));
        System.out.println();
    }

    /**
     * Counts the nodes of a subtree.
     *
     * @param node
     *    the root of the subtree
     * @return the number of nodes
     */
    private int countNodes(TreeNode node)
    {
        int total=1;
        for(int i=0;i<node.getChildCount();i++)
            total+=countNodes(node.getChild(i));
        return total;
    }

    /**
     * Counts the leaves of a subtree.
     *
     * @param node
     *    the root of the subtree
     * @return the number of leaves
     */
    private int countLeaves(TreeNode node)
    {
        if(node.isLeaf())
            return 1;
        int total=0;
        for(int i=0;i<node.getChildCount();i++)
            total+=countLeaves(node.getChild(i));
        return total;
    }

    /**
     * Counts the levels of a subtree (a single node has 1 level).
     *
     * @param node
     *    the root of the subtree
     * @return the number of levels
     */
    private int countLevels(TreeNode node)
    {
        int deepest=0;
        for(int i=0;i<node.getChildCount();i++)
        {
            int levels=countLevels(node.getChild(i));
            if(levels>deepest)
                deepest=levels;
        }
        return deepest+1;
    }

    /**
     * Finds the largest number of children that a node of a subtree has.
     *
     * @param node
     *    the root of the subtree
     * @return the largest number of children
     */
    private int mostChildren(TreeNode node)
    {
        int most=node.getChildCount();
        for(int i=0;i<node.getChildCount();i++)
        {
            int other=mostChildren(node.getChild(i));
            if(other>most)
                most=other;
        }
        return most;
    }
}
