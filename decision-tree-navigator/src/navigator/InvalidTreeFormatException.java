package navigator;

/**
 * Thrown when the input file does not follow the required format
 */
public class InvalidTreeFormatException extends RuntimeException
{
    /**
     * Constructs an exception with a message describing the error in the file.
     *
     * @param message
     *    a description of the problem
     */
    public InvalidTreeFormatException(String message)
    {
        super(message);
    }
}
