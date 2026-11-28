package Funcs;

public class ImmediateHandler {
    public static final String BINARY_PREFIX = "0b";
    public static final String HEXADECIMAL_PREFIX = "0x";
    public static final char NEGATIVE_PREFIX = '-';
    public static final char CHAR_PREFIX = '\'';
    public static final int PREFIX_END_INDEX = 3;
    public static final int NEGATIVE_END_INDEX = 2;
    public static final int DELIMITER_END_INDEX = 1;

    //Takes a negative value and shortens the value to represent the same value in a given number of bits.
    //If it cannot be represented within the bit range, returns -1.
    //If the value is not negative, returns the number itself.
    public int shortenNegative(int value, int bitCount){
        if (value >= 0) { return value; }
        else if (Math.pow(2, bitCount - 1) < (-value)) { return -1; }
        else { return ((int) Math.pow(2, bitCount) - (-value)); } //To make it easier to understand.
    }

    //Takes an immediate operand and turns it into an integer.
    //If no such prefix exist, the NumberFormatException must be handled.
    public int parseImmediateToInt(String lastOperand){
        if (lastOperand.length() < 2) throw new NumberFormatException("must be non-empty.\n");
        boolean isNegative = lastOperand.charAt(1) == NEGATIVE_PREFIX;
        String immediateString = lastOperand.substring(1, Math.min((isNegative ? NEGATIVE_END_INDEX : PREFIX_END_INDEX), lastOperand.length()));
        long immediateValue;

        int operandLen = lastOperand.length();
        if (lastOperand.charAt(1) == CHAR_PREFIX && lastOperand.charAt(operandLen-1) == CHAR_PREFIX) {
            if (operandLen == 4) {
                char c = lastOperand.charAt(2);
                if (c == '\\' || c == '\'') throw new NumberFormatException("cannot be ''' or '\\', use the escaped-versions instead.\n");
                else if (c >= 128) throw new NumberFormatException("must be an ASCII character.\n");
                return (int) lastOperand.charAt(2);
            }
            else if (operandLen == 5 && lastOperand.charAt(2) == '\\') {
                return switch (lastOperand.charAt(3)) {
                    case '0' -> '\0';
                    case 's' -> ' ';
                    case 't' -> '\t';
                    case '\\' -> '\\';
                    case 'n' -> '\n';
                    case '\'' -> '\'';
                    default -> throw new NumberFormatException("must be a valid escaping character.\n");
                };
            }
            else throw new NumberFormatException();
        }

        switch (immediateString) {
            case BINARY_PREFIX ->
                    immediateValue =
                            Long.parseUnsignedLong(lastOperand.substring(PREFIX_END_INDEX), 2);
            case HEXADECIMAL_PREFIX ->
                    immediateValue =
                            Long.parseUnsignedLong(lastOperand.substring(PREFIX_END_INDEX), 16);
            default -> immediateValue = Long.parseUnsignedLong(lastOperand.substring((isNegative ? NEGATIVE_END_INDEX : DELIMITER_END_INDEX)));
        }

        if (immediateValue > (isNegative ? 0x80000000L : 0xFFFFFFFFL)) throw new NumberFormatException("must be within the range of 32-bits.\n");

        return (int) (immediateValue * (isNegative ? -1 : 1));
    }

    public boolean isInRange(int immediateValue, int immediateMaxBits, boolean negativeAllowed){
        if (immediateValue >= Math.pow(2, immediateMaxBits) || (!negativeAllowed && (immediateValue < 0))) { return false; }
        else return immediateValue >= 0 || (Math.pow(2, immediateMaxBits - 1) >= (-immediateValue));
    }
}
