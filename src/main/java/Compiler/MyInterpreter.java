/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Compiler;

import com.fathzer.soft.javaluator.DoubleEvaluator;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author tianmei
 */
public class MyInterpreter {

    // marking comments
    final static String COMNTPRFX = "#";

    // atomic values
    final static String INTGR = "-?[0-9]+";
    final static String DECML = "-?[0-9]+\\.[0-9]+";
    final static String STRNG = "\"[^\"\\r\\n]*\"";
    final static String BOOLN = "true|false";

    // variable
    final static String IDENT = "[A-Za-z_][A-Za-z0-9_]*";

    // operator types
    final static String AOPRT = "\\+|-|\\*|\\/|\\(|\\)";
    final static String ROPRT = "<|>|<<|>>|<>|><";
    final static String LOPRT = "&&|\\|\\||!\b";          // leaving this one out for now

    // for expressions
    final static String AOPRND = "(" + IDENT + "|" + INTGR + "|" + DECML + ")";
    final static String BOPRND = "(" + AOPRND + "|" + BOOLN + ")";
    final static String OPRTR = "(" + AOPRT + "|" + ROPRT + ")";

    final static String EXPR
            = "(" + BOPRND + "(" + "\\s*" + OPRTR + "\\s*" + BOPRND + ")+" + ")";

    // for evaluating evals inside evals
    final static String OPRVL = "(" + BOPRND + "|" + EXPR + ")";
    final static String AEXPR
            = "(" + AOPRND + "(" + "\\s*" + "(" + AOPRT + ")" + "\\s*" + AOPRND + ")+" + ")";
    // this one allows arithmetic inside it as well
    final static String REXPR
            = "(" + OPRVL + "(" + "\\s*" + "(" + ROPRT + ")" + "\\s*" + OPRVL + ")+" + ")";

    final static String VALUE = "(?:"
            + IDENT + "|"
            + INTGR + "|"
            + DECML + "|"
            + STRNG + "|"
            + BOOLN + "|"
            + EXPR + ")";

    // keywords
    final static String DTYPE = "(int|dec|str|boo)";
    final static String KWORD = "(if|elif|else|endif|true|false|int|dec|str|boo)";

    // grammar rules
    final static String GRAMMAR_VAR = "\\s*" + DTYPE + "\\s+"
            + "(" + IDENT + ")\\s*<-\\s*"
            + "(" + VALUE + ")\\s*;\\s*";

    final static String GRAMMAR_PRN = "\\s*echo\\s*\\((.*)\\)\\s*;";

    final static String GRAMMAR_LOOP = "\\s*while\\s*\\((.*)\\)\\s*:";
    final static String GRAMMAR_COND = "\\s*(if|elif)\\s*\\((.*)\\)\\s*:";

    final static String GRAMMAR_IF = "\\s*if\\s*\\((.*)\\)\\s*:";
    final static String GRAMMAR_ELIF = "\\s*elif\\s*\\((.*)\\)\\s*:";
    final static String GRAMMAR_ELSE = "\\s*else\\s*:";

    // too tired of passing around this shit, 
    // so just give them the SSOT instead!!!!
    private static Stack<HashMap<String, Object>> VARIABLES = new Stack<>();
    private static Stack<HashMap<String, Object>> PRINTS = new Stack<>();
    private static Stack<HashMap<String, Object>> ERRORS = new Stack<>();

    // MAIN FUNCTION
    public static HashMap<String, Stack> compileCode(String sourceCode) {
        // return value
        HashMap<String, Stack> resultMap = new HashMap<>();

        Stack<HashMap<String, Object>> blocks = parseBlocks(sourceCode, 0);

        VARIABLES = new Stack<>();
        PRINTS = new Stack<>();
        ERRORS = new Stack<>();

        for (HashMap blk : blocks) {
            if (blk.containsKey("ERROR")) {
                ERRORS.add(blk);
            } else if (blk.containsKey("TEXT")) {
                PRINTS.add(blk);
            } else if (blk.containsKey("DTYPE")) {
                VARIABLES.add(blk);
            } else if (blk.containsKey("IF-STMT")) {
                Stack<HashMap<String, Object>> ifblocks = (Stack<HashMap<String, Object>>) blk.get("IF-STMT");
                for (HashMap ifblk : ifblocks) {
                    if (ifblk.containsKey("ERROR")) {
                        ERRORS.add(ifblk);
                    } else if (ifblk.containsKey("TEXT")) {
                        PRINTS.add(ifblk);
                    } else if (ifblk.containsKey("DTYPE")) {
                        VARIABLES.add(ifblk);
                    }
                }
            }

            resultMap.put("VARS", VARIABLES);
            resultMap.put("PRNT", PRINTS);
            resultMap.put("ERRS", ERRORS);
        }
        return resultMap;
    }

    public static Stack<HashMap<String, Object>> parseBlocks(String sourceCode, int startsAt) {
        // raw lines extracted from source code
        Stack<String> lines = new Stack<>();
        lines.addAll(Arrays.asList(sourceCode.split("\\n")));

        // storage for all the evaluations
        Stack<HashMap<String, Object>> blocks = new Stack<>();

        try {
            for (int i = 0; i < lines.size(); i++) {
                // skips whitespace, comments, and passes
                if (lines.elementAt(i).isBlank()
                        || lines.elementAt(i).strip().startsWith(COMNTPRFX)
                        || lines.elementAt(i).strip().matches("...")) {
                    continue;
                }

                if (lines.elementAt(i).strip().matches("^" + DTYPE + ".*")) {
                    HashMap<String, Object> hashMap = parseVariableAssignment(startsAt + i + 1, lines.elementAt(i).strip());
                    hashMap.put("LNUM", startsAt + i + 1);
                    blocks.push(hashMap);
                } else if (lines.elementAt(i).strip().matches("^echo.*")) {
                    HashMap<String, Object> hashMap = parsePrintStatement(startsAt + i + 1, lines.elementAt(i).strip());
                    hashMap.put("LNUM", startsAt + i + 1);
                    blocks.push(hashMap);
                } else if (lines.elementAt(i).strip().matches("^if.*")) {
                    StringBuilder sb = new StringBuilder();
                    while (!lines.elementAt(i).equals("endif")) {
                        sb.append(lines.elementAt(i)).append("\n");
                        i++;
                    }
                    if (i == lines.size() - 1 && !lines.elementAt(i).equals("endif")) {
                        HashMap<String, Object> hashMap = new HashMap<>();
                        hashMap.put("ERROR", "Missing 'endif' statement.");
                        hashMap.put("LNUM", startsAt + i + 1);
                        blocks.push(hashMap);
                    } else {
                        sb.append(lines.elementAt(i)).append("\n");
                        HashMap<String, Object> hashMap
                                = parseConditionStatement(startsAt + i + 1, sb.toString());
                        hashMap.put("LNUM", startsAt + i + 1);
                        blocks.push(hashMap);
                    }
                } else {
                    HashMap<String, Object> hashMap = new HashMap<>();
                    hashMap.put("ERROR", "Unable to parse line");
                    hashMap.put("LNUM", startsAt + i + 1);
                    blocks.push(hashMap);
                }
            }
            return blocks;
        } catch (Exception e) {
            HashMap<String, Object> hashMap = new HashMap<>();
            hashMap.put("ERROR", "Compilation failed.");
            blocks.push(hashMap);

            return blocks;
        }
    }

    public static HashMap<String, Object> parsePrintStatement(int lnum, String codeBlock) {
        // return value
        HashMap<String, Object> valueMap = new HashMap<>();

        Pattern p = Pattern.compile(GRAMMAR_PRN);
        Matcher m = p.matcher(codeBlock);

        if (!m.find()) {
            valueMap.put("ERROR", "INVALID SYNTAX: Invalid 'print' structure.");
            return valueMap;
        }
        // extracted string
        String extr = m.group(1);
        String stmt = "";

        if (extr.matches(IDENT) && !extr.matches(BOOLN)) {
            HashMap<String, Object> var = retrieveVariable(extr);
            if (var == null) {
                valueMap.put("ERROR", "Variable '" + extr + "' doesn't exist");
                return valueMap;
            }
            // extract needed information from retrieved variable
            var varValue = var.get("VALUE");
            int varLnum = (int) var.get("LNUM");
            if (lnum > varLnum) {
                extr = (String) varValue;
            }
        }

        if (extr.contains("\"")) {
            if (extr.matches("\\\"(.*)\\\"")) {
                // remove "" and extract inside string
                stmt = extr.replaceAll("\\\"", "");
            } else {
                valueMap.put("ERROR", "Missing [\"] at the start/end of string.");
                return valueMap;
            }
        } else if (extr.contains(INTGR + "|" + DECML + "|" + BOOLN)) {
            stmt = extr;    // print value as is
        } else if (extr.matches(EXPR)) {
            HashMap<String, Object> result = evaluateExpression(extr);
            if (result.containsKey("ERROR")) {
                return result;
            }
            stmt = String.valueOf(result.get("RESULT"));
        }

        valueMap.put("TEXT", stmt);
        return valueMap;
    }

    public static HashMap<String, Object> parseVariableAssignment(int lnum, String codeBlock) {
        // return value
        HashMap<String, Object> valueMap = new HashMap<>();

        Pattern p = Pattern.compile(GRAMMAR_VAR);
        Matcher m = p.matcher(codeBlock);

        if (!m.find()) {
            valueMap.put("ERROR", "INVALID SYNTAX: Invalid 'declaration' structure.");
            return valueMap;
        }
        String dtype = m.group(1);
        String ident = m.group(2);
        String value = m.group(3);

        boolean isTypeValid = false;

        if (ident.matches(KWORD)) {
            valueMap.put("ERROR", "'" + value + "' is a reserved keyword.");
            return valueMap;
        }

        // first filter out the values that match IDENT and EXPR
        // we will check for the dtype of expression again later
        if (value.matches(IDENT) && !value.matches(KWORD)) {
            HashMap<String, Object> var = retrieveVariable(value);
            if (var == null) {
                valueMap.put("ERROR", "Variable '" + value + "' doesn't exist.");
                return valueMap;
            }
            // extract all information from retrieved variable
            String varIdent = (String) var.get("IDENT");
            String varDtype = (String) var.get("DTYPE");
            var varValue = var.get("VALUE");
            int varLnum = (int) var.get("LNUM");

            if (dtype.equals(varDtype) && lnum > varLnum) {
                valueMap.put("DTYPE", varDtype);
                valueMap.put("IDENT", varIdent);
                valueMap.put("VALUE", varValue);

                return valueMap;
            }
        } else if (value.matches(EXPR)) {
            HashMap<String, Object> evalResult = evaluateExpression(value);
            if (evalResult.containsKey("ERROR")) {
                return evalResult;
            }
            if (dtype.equals("int")) {
                Double decVal = (Double) evalResult.get("RESULT");
                int intVal = decVal.intValue();
                value = String.valueOf(intVal);
            } else {
                value = String.valueOf(evalResult.get("RESULT"));
            }
        }

        switch (dtype) {
            case "int" -> {
                if (value.matches(INTGR)) {
                    isTypeValid = true;
                }
            }
            case "dec" -> {
                if (value.matches(DECML)) {
                    isTypeValid = true;
                }
            }
            case "str" -> {
                if (value.matches(STRNG)) {
                    isTypeValid = true;
                }
            }
            case "boo" -> {
                if (value.matches(BOOLN)) {
                    isTypeValid = true;
                }
            }
            default ->
                isTypeValid = false;
        }

        // set values for return
        if (isTypeValid) {
            valueMap.put("DTYPE", dtype);
            valueMap.put("IDENT", ident);
            valueMap.put("VALUE", value);
        } else {
            valueMap.put("ERROR", "Value does not match datatype.");
        }
        return valueMap;
    }

    public static HashMap<String, Object> parseConditionStatement(int lnum, String codeBlock) {
        // return value
        HashMap<String, Object> valueMap = new HashMap<>();

        Stack<String> lines = new Stack<>();
        lines.addAll(Arrays.asList(codeBlock.split("\\n")));

        Pattern p = Pattern.compile(GRAMMAR_COND);
        Matcher m = p.matcher(codeBlock);

        for (int i = 0; i < lines.size(); i++) {
            if (lines.elementAt(i).strip().matches(GRAMMAR_COND)) {
                if (!m.find()) {
                    valueMap.put("ERROR", "Invalid condition.");
                    valueMap.put("LNUM", lnum);
                    return valueMap;
                }

                String cond = m.group(2);
                if (cond.isBlank()) {
                    valueMap.put("ERROR", "Condition is blank.");
                    valueMap.put("LNUM", lnum);
                    return valueMap;
                }

                StringBuilder sb = new StringBuilder();
                String boolResult;

                HashMap<String, Object> result = new HashMap<>();
                if (cond.matches(BOOLN)) {
                    boolResult = cond;
                } else if (cond.matches(IDENT)) {
                    result = retrieveVariable(cond);
                    if (result == null) {
                        valueMap.put("ERROR", "Variable '" + cond + "' doesn't exist.");
                        valueMap.put("LNUM", lnum);
                        return valueMap;
                    }
                    boolResult = (String) result.get("VALUE");
                } else if (cond.matches(REXPR)) {
                    result = evaluateExpression(cond);
                    if (result.containsKey("ERROR")) {
                        result.put("LNUM", lnum);
                        return result;
                    }
                    boolResult = (String) result.get("RESULT");
                } else {
                    valueMap.put("ERROR", "Invalid condition.");
                    valueMap.put("LNUM", lnum);
                    return valueMap;
                }

                if (boolResult.equals("true")) {
                    i++;
                    while (!(lines.elementAt(i).strip().matches(GRAMMAR_ELIF)
                            || lines.elementAt(i).strip().matches(GRAMMAR_ELSE)
                            || lines.elementAt(i).strip().matches("\\s*endif\\s*"))) {
                        if (i < lines.size()) {
                            sb.append(lines.elementAt(i).strip()).append("\n");
                            i++;
                        } else {
                            break;
                        }
                    }

                    if (lines.elementAt(i).strip().matches(GRAMMAR_ELIF)
                            || lines.elementAt(i).strip().matches(GRAMMAR_ELSE)
                            || lines.elementAt(i).strip().matches("\\s*endif\\s*")) {
                        valueMap.put("IF-STMT", parseBlocks(sb.toString(), lnum));
                        break;
                    } else {
                        valueMap.put("ERROR", "Missing 'endif' statement.");
                        valueMap.put("LNUM", lnum);
                        return valueMap;
                    }
                } else if (boolResult.equals("false")) {
                    i++;
                    while (!(lines.elementAt(i).strip().matches(GRAMMAR_ELIF)
                            || lines.elementAt(i).strip().matches(GRAMMAR_ELSE)
                            || lines.elementAt(i).strip().matches("\\s*endif\\s*"))) {
                        if (i < lines.size()) {
                            sb.append(lines.elementAt(i).strip()).append("\n");
                            i++;
                        } else {
                            break;
                        }
                    }

                    if (!(lines.elementAt(i).strip().matches(GRAMMAR_ELIF)
                            || lines.elementAt(i).strip().matches(GRAMMAR_ELSE)
                            || lines.elementAt(i).strip().matches("\\s*endif\\s*"))) {

                        valueMap.put("ERROR", "Missing 'endif' statement.");
                        valueMap.put("LNUM", lnum);
                        return valueMap;
                    } else {
                        i--;
                    }
                }
            } else if (lines.elementAt(i).strip().matches(GRAMMAR_ELSE)) {
                StringBuilder sb = new StringBuilder();
                i++;
                while (!(lines.elementAt(i).strip().matches("\\s*endif\\s*"))) {
                    if (i < lines.size()) {
                        sb.append(lines.elementAt(i).strip()).append("\n");
                        i++;
                    } else {
                        break;
                    }
                }

                if (lines.elementAt(i).strip().matches("\\s*endif\\s*")) {
                    valueMap.put("IF-STMT", parseBlocks(sb.toString(), lnum));
                    break;
                } else {
                    valueMap.put("ERROR", "Missing 'endif' statement.");
                    valueMap.put("LNUM", lnum);
                    return valueMap;
                }
            } else if (lines.elementAt(i).strip().matches("\\s*endif\\s*")) {
                break;
            } else {
                valueMap.put("ERROR", "Invalid condition.");
                valueMap.put("LNUM", lnum);
                return valueMap;
            }
        }
        return valueMap;
    }

    // retrieve matching variables
    public static HashMap<String, Object> retrieveVariable(String identifier) {
        // return value
        HashMap<String, Object> variable = new HashMap<>();
        for (HashMap var : VARIABLES) {
            String varDtype = (String) var.get("DTYPE");
            String varIdent = (String) var.get("IDENT");
            var varValue = var.get("VALUE");
            int varLnum = (int) var.get("LNUM");

            if (identifier.equals(varIdent)) {
                variable.put("DTYPE", varDtype);
                variable.put("IDENT", varIdent);
                variable.put("VALUE", varValue);
                variable.put("LNUM", varLnum);

                return variable;
            }
        }
        // if none was found
        return null;
    }

    public static boolean integerToBoolean(int number) {
        return number == 1;
    }

    public static int booleanToInteger(String boolName) {
        if (boolName.equals("true")) {
            return 1;
        }
        return 0;
    }

    // convert into numbers to prep for evaluating expressions
    public static String sanitizeExpression(String expression) {
        String fstring = expression;
        for (String s : expression.split(OPRTR)) {
            s = s.strip();
            if (s.matches(BOOLN)) {
                fstring = fstring.replace(s,
                        String.valueOf(booleanToInteger(s)));
            } else if (s.matches(IDENT)) {
                HashMap<String, Object> variable = retrieveVariable(s);
                if (variable == null) {
                    return "Variable '" + s + "' doesn't exist.";
                }
                fstring = fstring.replace(s, String.valueOf(variable.get("VALUE")));
            }
        }
        return fstring;
    }

    public static HashMap<String, Object> evaluateExpression(String expression) {
        // return value
        HashMap<String, Object> result;

        // replace words into numeric values
        String sanitizedExpr = sanitizeExpression(expression);

        String fstring = sanitizedExpr;
        if (sanitizedExpr.split(ROPRT).length > 1) {
            for (String s : sanitizedExpr.split(ROPRT)) {
                s = s.strip();
                if (s.matches(AEXPR)) {
                    HashMap<String, Object> evalResult = evaluateArithmeticExpression(s);
                    if (evalResult.containsKey("ERROR")) {
                        return evalResult;
                    }
                    fstring = fstring.replace(s, String.valueOf(evalResult.get("RESULT")));
                }
            }
            result = evaluateRelationalExpression(fstring);
        } else {
            result = evaluateArithmeticExpression(fstring);
        }
        return result;
    }
    // uses Javaluator from Maven repository

    public static HashMap<String, Object> evaluateArithmeticExpression(String expression) {
        // return value
        HashMap<String, Object> result = new HashMap<>();

        try {
            DoubleEvaluator evaluator = new DoubleEvaluator();
            double evalResult = evaluator.evaluate(expression);

            result.put("RESULT", evalResult);
        } catch (Exception e) {
            result.put("ERROR", "Illegal arithmetic expression.");
        }
        return result;
    }

    public static HashMap<String, Object> evaluateRelationalExpression(String expression) {
        // return value
        HashMap<String, Object> result = new HashMap<>();

        if (!expression.matches(ROPRT)) {
            result.put("RESULT", expression);
        }

        try {
            char[] tokens = expression.toCharArray();

            Stack<String> operators = new Stack();
            Stack<Double> values = new Stack();

            for (int i = 0; i < tokens.length; i++) {
                if (Character.isWhitespace(tokens[i])) {
                    continue;
                }
                // build into a string and push into operands
                // until relational operator is encountered
                if (Character.isDigit(tokens[i]) || tokens[i] == '.') {
                    StringBuilder sb = new StringBuilder();
                    while (i < tokens.length
                            && (Character.isDigit(tokens[i]) || tokens[i] == '.')) {
                        sb.append(tokens[i]);
                        i++;
                    }

                    // last ditch attempt at trying to 'fix' 
                    // multiple points error; DO NOT REMOVE
                    Pattern p = Pattern.compile("(" + DECML + ").*");
                    Matcher m = p.matcher(sb.toString());

                    String val = sb.toString();
                    if (m.find()) {
                        val = m.group(1);
                    }
                    values.push(Double.valueOf(val));
                    i--; // decrement for the extra increment earlier
                } else if (tokens[i] == '(') {
                    operators.push(String.valueOf(tokens[i]));
                } else if (tokens[i] == ')') {
                    while (!operators.peek().equals("(")) {
                        values.push(applyRelationalOperator(
                                operators.pop(),
                                values.pop(),
                                values.pop()
                        ));
                    }
                    operators.pop(); // Pop the '('
                } else if (tokens[i] == '<'
                        || tokens[i] == '>') {
                    StringBuilder sb = new StringBuilder();

                    while (i < tokens.length
                            && tokens[i] == '<'
                            || tokens[i] == '>') {
                        sb.append(tokens[i]);
                        i++;
                    }
                    operators.push(sb.toString());
                    i--;
                }
            }
            while (!operators.isEmpty()) {
                values.push(applyRelationalOperator(
                        operators.pop(),
                        values.pop(),
                        values.pop()
                ));
            }
            String res = Boolean.toString(integerToBoolean(values.pop().intValue()));
            result.put("RESULT", res);
        } catch (Exception e) {
            result.put("ERROR", "Illegal relational expression.");
        }
        return result;
    }

    public static boolean hasPrecedence(String operator1, String operator2) {
        if (operator2 == "(" || operator2 == ")") {
            return false;
        }
        return (operator1 != "<" && operator1 != ">" && operator1 != "<<" && operator1 != ">>")
                || (operator2 != "<>" && operator2 != "><");
    }

    public static double applyRelationalOperator(String operator, double b, double a) {
        boolean result = false;

        switch (operator) {
            case "<" ->
                result = a < b;
            case ">" ->
                result = a > b;
            case "<<" ->
                result = a <= b;
            case ">>" ->
                result = a >= b;
            case "<>" ->
                result = a != b;
            case "><" ->
                result = a == b;

            default ->
                throw new AssertionError();
        }

        return booleanToInteger(String.valueOf(result));
    }
}
