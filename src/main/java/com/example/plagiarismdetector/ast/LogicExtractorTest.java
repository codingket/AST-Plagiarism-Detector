package com.example.plagiarismdetector.ast;

public class LogicExtractorTest {

    public static void main(String[] args) {


        String sourceCode = """
    class Example {
        public static int dayType(int day) {
            int result = 0;

            switch (day) {
                case 1:
                    result = 10;
                    break;
                case 2:
                    result = 20;
                    break;
                default:
                    result = -1;
            }

            return result;
        }
    }
    """;



        LogicExtractor extractor = new LogicExtractor();
        LogicRepresentation result = extractor.extract(sourceCode);

        System.out.println("Variables: " + result.getVariables());
        System.out.println("Operations: " + result.getOperations());
        System.out.println("Patterns: " + result.getPatterns());
        System.out.println("Conditions: " + result.getConditions());
        System.out.println("Outputs: " + result.getOutputs());
        System.out.println("Data flows: " + result.getDataflows());
        System.out.println("Control flows: " + result.getControlflows());
    }
}
