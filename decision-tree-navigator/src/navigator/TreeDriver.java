package navigator;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Loads a decision tree from a text file, runs help sessions and displays
 * the tree in preorder.
 *
 * <p>Navigation features:</p>
 * <ul>
 *   <li>Each node supports up to nine children.</li>
 *   <li>B returns to the preceding question.</li>
 *   <li>R restarts at the root without leaving the session.</li>
 *   <li>V shows an indented outline with questions and final answers.</li>
 *   <li>S reports the node count, leaf count, depth in levels and maximum
 *       number of children.</li>
 *   <li>A failed load preserves the current tree. Format errors identify
 *       the problem and include line numbers where available.</li>
 * </ul>
 */
public class TreeDriver
{
    /**
     * The number of the line of the input file that was read last (blank lines
     * are counted).
     */
    private static int lineNumber;

    /**
     * Prevents instantiation of this command-line driver.
     */
    private TreeDriver()
    {
    }

    /**
     * Runs the menu until the user quits or input ends.
     *
     * @param args command-line arguments, which the program ignores
     */
    public static void main(String[] args)
    {
        Scanner input=new Scanner(System.in);
        Tree tree=null;
        boolean done=false;

        while(!done)
        {
            printMenu();
            System.out.print("Choice> ");
            if(!input.hasNextLine())
                break;
            String choice=input.nextLine().trim();

            if(choice.equalsIgnoreCase("L"))
            {
                Tree loaded=loadTree(input, tree!=null);
                if(loaded!=null)
                    tree=loaded;
            }
            else if(choice.equalsIgnoreCase("H"))
            {
                System.out.println();
                if(tree==null)
                    System.out.println("Error: there is no tree. "
                      + "Please load a tree first (option L).\n");
                else
                    tree.beginSession(input);
            }
            else if(choice.equalsIgnoreCase("T"))
            {
                System.out.println();
                if(tree==null)
                    System.out.println("Error: there is no tree. "
                      + "Please load a tree first (option L).\n");
                else
                    tree.preOrder();
            }
            else if(choice.equalsIgnoreCase("V"))
            {
                System.out.println();
                if(tree==null)
                    System.out.println("Error: there is no tree. "
                      + "Please load a tree first (option L).\n");
                else
                    tree.printOutline();
            }
            else if(choice.equalsIgnoreCase("S"))
            {
                System.out.println();
                if(tree==null)
                    System.out.println("Error: there is no tree. "
                      + "Please load a tree first (option L).\n");
                else
                    tree.printStatistics();
            }
            else if(choice.equalsIgnoreCase("Q"))
                done=true;
            else
                System.out.println(
                  "\nInvalid choice. Please type L, H, T, Q, V or S.\n");
        }
        System.out.println(
          "\nThank you for using our automated help services!");
    }

    /**
     * Prints the main menu.
     */
    private static void printMenu()
    {
        System.out.println("L - Load a Tree.");
        System.out.println("H - Begin a Help Session.");
        System.out.println("T - Traverse the Tree in preorder.");
        System.out.println("Q - Quit");
        System.out.println("Extra options: V - View outline, S - Statistics.");
    }

    /**
     * Asks for the name of an input file and builds a new tree from it.
     * Every problem is reported to the user and no tree is returned in that
     * case.
     *
     * @param input
     *    the Scanner the file name is read from
     * @param hasTree
     *    true if a tree is already loaded (it is kept when the new file cannot
     *    be read)
     * @return the new tree, or null if the tree could not be created
     */
    private static Tree loadTree(Scanner input, boolean hasTree)
    {
        System.out.print("\nEnter the file name> ");
        if(!input.hasNextLine())
            return null;
        String fileName=input.nextLine().trim();
        System.out.println();
        if(fileName.equals(""))
        {
            System.out.println("Error: no file name was entered. "
              + "No tree was created.\n");
            return null;
        }

        try
        {
            Tree tree=buildTree(fileName);
            System.out.println("Tree created successfully!\n");
            return tree;
        }
        catch(FileNotFoundException e)
        {
            System.out.println("Error: the file \"" + fileName
              + "\" could not be opened. Please check the name and try again.");
        }
        catch(InvalidTreeFormatException e)
        {
            System.out.println("Error in the input file \"" + fileName
              + "\": " + e.getMessage());
        }
        if(hasTree)
            System.out.println("No new tree was created. "
              + "The tree that was loaded before is still available.\n");
        else
            System.out.println("No tree was created.\n");
        return null;
    }

    /**
     * Builds a tree from an input file.
     *
     * The first three non-blank lines contain "root", its prompt and its
     * message. Each following group starts with a parent label and child
     * count, followed by the label, prompt and message for each child.
     * Blank lines are ignored.
     *
     * @param fileName
     *    the name of the input file
     * @return the new tree
     * @throws FileNotFoundException
     *    if the file cannot be opened
     * @throws InvalidTreeFormatException
     *    if the content of the file does not follow the format
     */
    private static Tree buildTree(String fileName)
      throws FileNotFoundException, InvalidTreeFormatException
    {
        Scanner in=new Scanner(new File(fileName));
        lineNumber=0;
        try
        {
            String label=nextLine(in);
            int labelLine=lineNumber;
            String prompt=nextLine(in);
            String message=nextLine(in);
            if(label==null || prompt==null || message==null)
                throw new InvalidTreeFormatException("The file must start "
                  + "with the label, prompt and message of the root node "
                  + "(three lines).");
            if (!"root".equals(label))
                throw new InvalidTreeFormatException("Line " + labelLine
                  + ": the first label must be \"root\".");
            Tree tree=new Tree();
            tree.addNode(label, prompt, message, null);

            String line=nextLine(in);
            while(line!=null)
            {
                String[] parts=line.split("\\s+");
                if(parts.length!=2)
                    throw new InvalidTreeFormatException("Line " + lineNumber
                      + ": expected \"<label> <number of children>\" "
                      + "but found \""
                      + line + "\".");
                String parentLabel=parts[0];
                int count;
                try
                {
                    count=Integer.parseInt(parts[1]);
                }
                catch(NumberFormatException e)
                {
                    throw new InvalidTreeFormatException("Line " + lineNumber
                      + ": \"" + parts[1]
                      + "\" is not a whole number of children.");
                }
                TreeNode parent=tree.getNodeReference(parentLabel);
                if(parent==null)
                    throw new InvalidTreeFormatException("Line " + lineNumber
                      + ": the label \"" + parentLabel
                      + "\" has not been defined before.");
                int remaining = TreeNode.MAX_CHILDREN - parent.getChildCount();
                if (count < 0 || count > remaining)
                    throw new InvalidTreeFormatException("Line " + lineNumber
                      + ": \"" + parentLabel + "\" cannot get " + count
                      + " children (a node has at most "
                      + TreeNode.MAX_CHILDREN + " children).");

                for(int i=1;i<=count;i++)
                {
                    label=nextLine(in);
                    labelLine=lineNumber;
                    prompt=nextLine(in);
                    message=nextLine(in);
                    if(label==null || prompt==null || message==null)
                        throw new InvalidTreeFormatException(
                          "The file ended while reading child " + i + " of \""
                          + parentLabel + "\" (each child needs three lines).");
                    if(!tree.addNode(label, prompt, message, parentLabel))
                        throw new InvalidTreeFormatException(
                          "Line " + labelLine + ": the node \"" + label
                          + "\" could not be added. " + reason(tree, label));
                }
                line=nextLine(in);
            }
            return tree;
        }
        finally
        {
            in.close();
        }
    }

    /**
     * Explains why a node could not be added.
     *
     * @param tree
     *    the tree that is being built
     * @param label
     *    the label of the node that could not be added
     * @return a short explanation
     */
    private static String reason(Tree tree, String label)
    {
        if(tree.getNodeReference(label)!=null)
            return "The label is already used by another node.";
        return "A label must be one word without spaces.";
    }

    /**
     * Reads the next line of the file that is not blank.
     *
     * @param in
     *    the Scanner of the file
     * @return the line without the spaces at both ends, or null at the end of
     * the file
     */
    private static String nextLine(Scanner in)
    {
        while(in.hasNextLine())
        {
            String line=in.nextLine();
            lineNumber++;
            if(lineNumber==1 && line.startsWith("\uFEFF"))
                line=line.substring(1);
            line=line.trim();
            if(!line.equals(""))
                return line;
        }
        return null;
    }
}
