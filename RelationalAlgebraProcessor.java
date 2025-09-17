import java.io.*;
import java.util.*;
import java.util.regex.*;

/**
 * Relational Algebra Query Processor
 * 
 * This program implements a complete relational algebra query processor that can:
 * - Read relation definitions from a text file
 * - Parse and execute relational algebra queries
 * - Support all major relational algebra operations
 * - Display results in formatted tables
 * 
 * Supported Operations:
 * - Selection (σ): Filter rows based on conditions
 * - Projection (π): Select specific columns
 * - Natural Join (⋈): Join tables on common columns
 * - Conditional Join (⋈): Join with explicit conditions
 * - Cartesian Product (×): Combine all rows from two tables
 * - Union (∪): Combine rows from two tables
 * - Intersection (∩): Find common rows between tables
 * - Difference (–): Find rows in first table but not in second
 * - Outer Joins (⟕, ⟖, ⟗): Include unmatched rows with NULLs
 * - Division (÷): Find rows that can be divided by another table
 * 
 * Usage: java RelationalAlgebraProcessor.java <input_file>
 */
public class RelationalAlgebraProcessor {
    
    /**
     * Represents a single row (tuple) in a relation.
     * Each tuple contains a set of attribute-value pairs.
     * 
     * Example: A tuple might represent a student with attributes:
     * - id: 1
     * - name: "John"
     * - email: "john@example.com"
     */
    public static class Tuple {
        // Map to store attribute names and their corresponding values
        private Map<String, Object> data;
        
        /**
         * Create an empty tuple
         */
        public Tuple() {
            this.data = new HashMap<String, Object>();
        }
        
        /**
         * Create a tuple with existing data
         * @param data Map containing attribute-value pairs
         */
        public Tuple(Map<String, Object> data) {
            this.data = new HashMap<String, Object>(data);
        }
        
        /**
         * Set a value for an attribute in this tuple
         * @param attribute The name of the attribute
         * @param value The value to store
         */
        public void set(String attribute, Object value) {
            data.put(attribute, value);
        }
        
        /**
         * Get the value of an attribute from this tuple
         * @param attribute The name of the attribute
         * @return The value of the attribute, or null if not found
         */
        public Object get(String attribute) {
            return data.get(attribute);
        }
        
        /**
         * Get all attribute names in this tuple
         * @return Set of attribute names
         */
        public Set<String> getAttributes() {
            return data.keySet();
        }
        
        /**
         * Create a deep copy of this tuple
         * @return A new tuple with the same data
         */
        public Tuple copy() {
            Map<String, Object> newData = new HashMap<String, Object>(data);
            return new Tuple(newData);
        }
        
        @Override
        public String toString() {
            return data.toString();
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            Tuple other = (Tuple) obj;
            return Objects.equals(data, other.data);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(data);
        }
    }
    
    /**
     * Represents a relational table (relation) with a name, columns, and rows.
     * A relation is essentially a table in a database.
     * 
     * Example: A Student relation might have:
     * - Name: "Student"
     * - Columns: ["id", "name", "email", "city"]
     * - Rows: Multiple tuples representing different students
     */
    public static class Relation {
        // The name of this relation (table name)
        private String name;
        // List of column names in this relation
        private List<String> columns;
        // List of tuples (rows) in this relation
        private List<Tuple> rows;
        
        /**
         * Create a new relation with the given name and columns
         * @param name The name of the relation
         * @param columns List of column names
         */
        public Relation(String name, List<String> columns) {
            this.name = name;
            this.columns = new ArrayList<String>(columns);
            this.rows = new ArrayList<Tuple>();
        }
        
        /**
         * Add a row (tuple) to this relation
         * @param row The tuple to add
         */
        public void addRow(Tuple row) {
            rows.add(row);
        }
        
        /**
         * Get the name of this relation
         * @return The relation name
         */
        public String getName() {
            return name;
        }
        
        /**
         * Get a copy of the column names
         * @return List of column names
         */
        public List<String> getColumns() {
            return new ArrayList<String>(columns);
        }
        
        /**
         * Get a copy of all rows in this relation
         * @return List of tuples
         */
        public List<Tuple> getRows() {
            return new ArrayList<Tuple>(rows);
        }
        
        /**
         * Get the number of rows in this relation
         * @return Number of rows
         */
        public int getRowCount() {
            return rows.size();
        }
        
        /**
         * Check if this relation has a specific column
         * @param columnName The name of the column to check
         * @return True if the column exists, false otherwise
         */
        public boolean hasColumn(String columnName) {
            return columns.contains(columnName);
        }
        
        /**
         * Create a deep copy of this relation
         * @return A new relation with the same name, columns, and data
         */
        public Relation copy() {
            Relation copy = new Relation(name, columns);
            for (Tuple row : rows) {
                copy.addRow(row.copy());
            }
            return copy;
        }
        
        /**
         * Convert this relation to a string representation
         * @return String showing the relation name, columns, and all rows
         */
        @Override
        public String toString() {
            StringBuilder result = new StringBuilder();
            result.append(name);
            result.append(" (");
            result.append(String.join(", ", columns));
            result.append(") = {\n");
            
            // Add each row to the string representation
            for (Tuple row : rows) {
                List<String> values = new ArrayList<String>();
                for (String column : columns) {
                    Object value = row.get(column);
                    if (value != null) {
                        values.add(value.toString());
                    } else {
                        values.add("null");
                    }
                }
                result.append("  ");
                result.append(String.join(", ", values));
                result.append("\n");
            }
            result.append("}");
            return result.toString();
        }
        
        /**
         * Print the relation as a nicely formatted table with borders
         * This creates a table-like output with proper alignment
         */
        public void printTable() {
            // Handle empty relations
            if (rows.isEmpty()) {
                System.out.println("Empty relation");
                return;
            }
            
            // Step 1: Calculate the width needed for each column
            // We need to find the maximum width between column name and all values
            Map<String, Integer> widths = new HashMap<String, Integer>();
            for (String column : columns) {
                // Start with the column name length
                widths.put(column, column.length());
                
                // Check all values in this column to find the maximum width
                for (Tuple row : rows) {
                    Object value = row.get(column);
                    String valueStr;
                    if (value != null) {
                        valueStr = value.toString();
                    } else {
                        valueStr = "null";
                    }
                    int currentWidth = widths.get(column);
                    if (valueStr.length() > currentWidth) {
                        widths.put(column, valueStr.length());
                    }
                }
            }
            
            // Step 2: Calculate total table width
            // Total = sum of all column widths + spaces between columns + border characters
            int totalWidth = 0;
            for (Integer width : widths.values()) {
                totalWidth += width;
            }
            totalWidth += 3 * (columns.size() - 1) + 4; // 3 spaces between columns + 4 for borders
            
            // Step 3: Print the top border
            System.out.print("+");
            for (int i = 0; i < totalWidth - 2; i++) {
                System.out.print("=");
            }
            System.out.println("+");
            
            // Step 4: Print column headers
            System.out.print("|");
            for (String column : columns) {
                int width = widths.get(column);
                System.out.printf(" %-" + width + "s |", column);
            }
            System.out.println();
            
            // Step 5: Print separator line between header and data
            System.out.print("+");
            for (int i = 0; i < totalWidth - 2; i++) {
                System.out.print("=");
            }
            System.out.println("+");
            
            // Step 6: Print all data rows
            for (Tuple row : rows) {
                System.out.print("|");
                for (String column : columns) {
                    Object value = row.get(column);
                    String valueStr;
                    if (value != null) {
                        valueStr = value.toString();
                    } else {
                        valueStr = "null";
                    }
                    int width = widths.get(column);
                    System.out.printf(" %-" + width + "s |", valueStr);
                }
                System.out.println();
            }
            
            // Step 7: Print the bottom border
            System.out.print("+");
            for (int i = 0; i < totalWidth - 2; i++) {
                System.out.print("=");
            }
            System.out.println("+");
        }
    }
    
    /**
     * Contains all relational algebra operations as static methods.
     * Each operation takes one or more relations as input and returns a new relation.
     * 
     * Operations supported:
     * - Selection (σ): Filter rows based on conditions
     * - Projection (π): Select specific columns
     * - Natural Join (⋈): Join tables on common columns
     * - Conditional Join (⋈): Join with explicit conditions
     * - Cartesian Product (×): Combine all rows from two tables
     * - Union (∪): Combine rows from two tables
     * - Intersection (∩): Find common rows between tables
     * - Difference (–): Find rows in first table but not in second
     * - Outer Joins (⟕, ⟖, ⟗): Include unmatched rows with NULLs
     * - Division (÷): Find rows that can be divided by another table
     */
    public static class Operations {
        
        /**
         * Selection operation: σcondition(relation)
         * 
         * Filters rows from a relation based on a condition.
         * Only rows that satisfy the condition are included in the result.
         * 
         * Example: σage > 25(Student) returns all students older than 25
         * 
         * @param relation The input relation to filter
         * @param condition The condition to apply (e.g., "age > 25", "name = 'John'")
         * @return A new relation containing only rows that satisfy the condition
         */
        public static Relation select(Relation relation, String condition) {
            String resultName = "σ(" + relation.getName() + ")";
            Relation result = new Relation(resultName, relation.getColumns());
            
            // Check each row to see if it satisfies the condition
            for (Tuple row : relation.getRows()) {
                if (evaluateCondition(row, condition)) {
                    result.addRow(row.copy());
                }
            }
            
            return result;
        }
        
        /**
         * Projection operation: πcolumns(relation)
         * 
         * Selects only specific columns from a relation.
         * Removes duplicate rows that might result from the projection.
         * 
         * Example: πname,email(Student) returns only name and email columns
         * 
         * @param relation The input relation
         * @param columns List of column names to select
         * @return A new relation containing only the specified columns
         */
        public static Relation project(Relation relation, List<String> columns) {
            String resultName = "π(" + relation.getName() + ")";
            Relation result = new Relation(resultName, columns);
            
            // Use list to preserve order while removing duplicates
            List<Tuple> uniqueRows = new ArrayList<Tuple>();
            for (Tuple row : relation.getRows()) {
                // Create a new tuple with only the specified columns
                Tuple projectedRow = new Tuple();
                for (String column : columns) {
                    projectedRow.set(column, row.get(column));
                }
                // Only add if we haven't seen this combination before
                if (!uniqueRows.contains(projectedRow)) {
                    uniqueRows.add(projectedRow);
                }
            }
            
            result.rows = uniqueRows;
            return result;
        }
        
        /**
         * Natural Join operation: relation1 ⋈ relation2
         * 
         * Joins two relations on their common columns.
         * Rows are combined when they have the same values in all common columns.
         * If there are no common columns, returns the cartesian product.
         * 
         * Example: Student ⋈ Takes joins students with their course enrollments
         * 
         * @param r1 First relation to join
         * @param r2 Second relation to join
         * @return A new relation containing the joined rows
         */
        public static Relation naturalJoin(Relation r1, Relation r2) {
            // Step 1: Find columns that exist in both relations
            Set<String> commonColumns = new HashSet<String>(r1.getColumns());
            commonColumns.retainAll(r2.getColumns());
            
            // If no common columns, return cartesian product instead
            if (commonColumns.isEmpty()) {
                return cartesianProduct(r1, r2);
            }
            
            // Step 2: Create the result schema (all columns from both relations)
            List<String> resultColumns = new ArrayList<String>(r1.getColumns());
            for (String column : r2.getColumns()) {
                if (!resultColumns.contains(column)) {
                    resultColumns.add(column);
                }
            }
            
            String resultName = "⋈(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, resultColumns);
            
            // Step 3: Perform the join by checking all combinations of rows
            for (Tuple row1 : r1.getRows()) {
                for (Tuple row2 : r2.getRows()) {
                    // If rows match on all common columns, combine them
                    if (rowsMatchOnColumns(row1, row2, commonColumns)) {
                        result.addRow(mergeRows(row1, row2));
                    }
                }
            }
            
            return result;
        }
        
        /**
         * Conditional Join: relation1 ⋈condition relation2 - Join with explicit condition
         */
        public static Relation conditionalJoin(Relation r1, Relation r2, String condition) {
            // Create result columns
            List<String> resultColumns = new ArrayList<String>(r1.getColumns());
            for (String column : r2.getColumns()) {
                if (!resultColumns.contains(column)) {
                    resultColumns.add(column);
                }
            }
            
            String resultName = "⋈(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, resultColumns);
            
            // Perform join
            for (Tuple row1 : r1.getRows()) {
                for (Tuple row2 : r2.getRows()) {
                    if (evaluateJoinCondition(row1, row2, condition)) {
                        result.addRow(mergeRows(row1, row2));
                    }
                }
            }
            
            return result;
        }
        
        /**
         * Cartesian Product: relation1 × relation2
         */
        public static Relation cartesianProduct(Relation r1, Relation r2) {
            List<String> resultColumns = new ArrayList<String>(r1.getColumns());
            resultColumns.addAll(r2.getColumns());
            
            String resultName = "×(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, resultColumns);
            
            for (Tuple row1 : r1.getRows()) {
                for (Tuple row2 : r2.getRows()) {
                    result.addRow(mergeRows(row1, row2));
                }
            }
            
            return result;
        }
        
        /**
         * Union: relation1 ∪ relation2
         */
        public static Relation union(Relation r1, Relation r2) {
            if (!areCompatible(r1, r2)) {
                throw new IllegalArgumentException("Relations must have compatible schemas for union");
            }
            
            String resultName = "∪(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, r1.getColumns());
            
            // Add all rows, removing duplicates
            List<Tuple> allRows = new ArrayList<Tuple>(r1.getRows());
            allRows.addAll(r2.getRows());
            
            List<Tuple> uniqueRows = new ArrayList<Tuple>();
            for (Tuple row : allRows) {
                if (!uniqueRows.contains(row)) {
                    uniqueRows.add(row);
                }
            }
            
            result.rows = uniqueRows;
            return result;
        }
        
        /**
         * Intersection: relation1 ∩ relation2
         */
        public static Relation intersection(Relation r1, Relation r2) {
            if (!areCompatible(r1, r2)) {
                throw new IllegalArgumentException("Relations must have compatible schemas for intersection");
            }
            
            String resultName = "∩(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, r1.getColumns());
            
            for (Tuple row : r1.getRows()) {
                if (r2.getRows().contains(row)) {
                    result.addRow(row.copy());
                }
            }
            
            return result;
        }
        
        /**
         * Difference operation: relation1 - relation2
         * 
         * Returns rows that are in the first relation but not in the second.
         * Both relations must have the same schema (same columns).
         * 
         * Example: πname(Student) - πname(Takes) returns students who don't take any courses
         * 
         * @param r1 First relation (the "minuend")
         * @param r2 Second relation (the "subtrahend")
         * @return A new relation containing rows in r1 but not in r2
         * @throws IllegalArgumentException if relations have different schemas
         */
        public static Relation difference(Relation r1, Relation r2) {
            // Check that both relations have the same schema
            if (!areCompatible(r1, r2)) {
                throw new IllegalArgumentException("Relations must have compatible schemas for difference");
            }
            
            String resultName = "–(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, r1.getColumns());
            
            // Find rows in r1 that are not in r2
            for (Tuple row : r1.getRows()) {
                if (!r2.getRows().contains(row)) {
                    result.addRow(row.copy());
                }
            }
            
            return result;
        }
        
        /**
         * Left Outer Join: relation1 ⟕condition relation2
         */
        public static Relation leftOuterJoin(Relation r1, Relation r2, String condition) {
            List<String> resultColumns = new ArrayList<String>(r1.getColumns());
            for (String column : r2.getColumns()) {
                if (!resultColumns.contains(column)) {
                    resultColumns.add(column);
                }
            }
            
            String resultName = "⟕(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, resultColumns);
            Set<Integer> matchedR2Indices = new HashSet<Integer>();
            
            for (Tuple row1 : r1.getRows()) {
                boolean matched = false;
                for (int i = 0; i < r2.getRows().size(); i++) {
                    Tuple row2 = r2.getRows().get(i);
                    if (evaluateJoinCondition(row1, row2, condition)) {
                        result.addRow(mergeRows(row1, row2));
                        matchedR2Indices.add(i);
                        matched = true;
                    }
                }
                
                if (!matched) {
                    Tuple nullRow = row1.copy();
                    for (String column : r2.getColumns()) {
                        nullRow.set(column, "NULL");
                    }
                    result.addRow(nullRow);
                }
            }
            
            return result;
        }
        
        /**
         * Right Outer Join: relation1 ⟖condition relation2
         */
        public static Relation rightOuterJoin(Relation r1, Relation r2, String condition) {
            List<String> resultColumns = new ArrayList<String>(r1.getColumns());
            for (String column : r2.getColumns()) {
                if (!resultColumns.contains(column)) {
                    resultColumns.add(column);
                }
            }
            
            String resultName = "⟖(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, resultColumns);
            Set<Integer> matchedR1Indices = new HashSet<Integer>();
            
            for (Tuple row2 : r2.getRows()) {
                boolean matched = false;
                for (int i = 0; i < r1.getRows().size(); i++) {
                    Tuple row1 = r1.getRows().get(i);
                    if (evaluateJoinCondition(row1, row2, condition)) {
                        result.addRow(mergeRows(row1, row2));
                        matchedR1Indices.add(i);
                        matched = true;
                    }
                }
                
                if (!matched) {
                    Tuple nullRow = row2.copy();
                    for (String column : r1.getColumns()) {
                        nullRow.set(column, "NULL");
                    }
                    result.addRow(nullRow);
                }
            }
            
            return result;
        }
        
        /**
         * Full Outer Join: relation1 ⟗condition relation2
         */
        public static Relation fullOuterJoin(Relation r1, Relation r2, String condition) {
            List<String> resultColumns = new ArrayList<String>(r1.getColumns());
            for (String column : r2.getColumns()) {
                if (!resultColumns.contains(column)) {
                    resultColumns.add(column);
                }
            }
            
            String resultName = "⟗(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, resultColumns);
            Set<Integer> matchedR1Indices = new HashSet<Integer>();
            Set<Integer> matchedR2Indices = new HashSet<Integer>();
            
            // Find matches
            for (int i = 0; i < r1.getRows().size(); i++) {
                Tuple row1 = r1.getRows().get(i);
                for (int j = 0; j < r2.getRows().size(); j++) {
                    Tuple row2 = r2.getRows().get(j);
                    if (evaluateJoinCondition(row1, row2, condition)) {
                        result.addRow(mergeRows(row1, row2));
                        matchedR1Indices.add(i);
                        matchedR2Indices.add(j);
                    }
                }
            }
            
            // Add unmatched rows from r1
            for (int i = 0; i < r1.getRows().size(); i++) {
                if (!matchedR1Indices.contains(i)) {
                    Tuple nullRow = r1.getRows().get(i).copy();
                    for (String column : r2.getColumns()) {
                        nullRow.set(column, "NULL");
                    }
                    result.addRow(nullRow);
                }
            }
            
            // Add unmatched rows from r2
            for (int j = 0; j < r2.getRows().size(); j++) {
                if (!matchedR2Indices.contains(j)) {
                    Tuple nullRow = r2.getRows().get(j).copy();
                    for (String column : r1.getColumns()) {
                        nullRow.set(column, "NULL");
                    }
                    result.addRow(nullRow);
                }
            }
            
            return result;
        }
        
        /**
         * Division: relation1 ÷ relation2
         */
        public static Relation division(Relation r1, Relation r2) {
            Set<String> r1Columns = new HashSet<String>(r1.getColumns());
            Set<String> r2Columns = new HashSet<String>(r2.getColumns());
            Set<String> resultColumns = new HashSet<String>(r1Columns);
            resultColumns.removeAll(r2Columns);
            
            if (resultColumns.isEmpty()) {
                throw new IllegalArgumentException("Division requires r1 to have columns not in r2");
            }
            
            List<String> resultColumnList = new ArrayList<String>(resultColumns);
            String resultName = "÷(" + r1.getName() + "," + r2.getName() + ")";
            Relation result = new Relation(resultName, resultColumnList);
            
            for (Tuple row1 : r1.getRows()) {
                Map<String, Object> resultValues = new HashMap<String, Object>();
                for (String column : resultColumns) {
                    resultValues.put(column, row1.get(column));
                }
                
                boolean canDivide = true;
                for (Tuple row2 : r2.getRows()) {
                    Map<String, Object> combinedValues = new HashMap<String, Object>(resultValues);
                    for (String column : r2Columns) {
                        combinedValues.put(column, row2.get(column));
                    }
                    
                    Tuple combinedRow = new Tuple(combinedValues);
                    if (!r1.getRows().contains(combinedRow)) {
                        canDivide = false;
                        break;
                    }
                }
                
                if (canDivide) {
                    Tuple resultRow = new Tuple(resultValues);
                    if (!result.getRows().contains(resultRow)) {
                        result.addRow(resultRow);
                    }
                }
            }
            
            return result;
        }
        
        /**
         * Evaluate a selection condition on a single row
         * 
         * This method checks if a row satisfies a given condition.
         * Supports comparison operators: =, !=, <, >, <=, >=
         * 
         * Examples:
         * - "age > 25" checks if the age column is greater than 25
         * - "name = 'John'" checks if the name column equals 'John'
         * 
         * @param row The row to evaluate the condition on
         * @param condition The condition string (e.g., "age > 25")
         * @return True if the row satisfies the condition, false otherwise
         */
        private static boolean evaluateCondition(Tuple row, String condition) {
            condition = condition.trim();
            
            // Try each comparison operator in order of specificity
            String[] operators = {"<=", ">=", "!=", "=", "<", ">"};
            for (String op : operators) {
                if (condition.contains(op)) {
                    // Split the condition into left and right parts
                    String[] parts = condition.split(op, 2);
                    if (parts.length == 2) {
                        Object leftValue = getValue(row, parts[0].trim());
                        Object rightValue = getValue(row, parts[1].trim());
                        return compareValues(leftValue, rightValue, op);
                    }
                }
            }
            
            // If no operator found, condition is not valid
            return false;
        }
        
        /**
         * Evaluate a join condition between two rows
         */
        private static boolean evaluateJoinCondition(Tuple row1, Tuple row2, String condition) {
            condition = condition.trim();
            
            String[] operators = {"<=", ">=", "!=", "=", "<", ">"};
            for (String op : operators) {
                if (condition.contains(op)) {
                    String[] parts = condition.split(op, 2);
                    if (parts.length == 2) {
                        Object leftValue = getValueFromRows(row1, row2, parts[0].trim());
                        Object rightValue = getValueFromRows(row1, row2, parts[1].trim());
                        return compareValues(leftValue, rightValue, op);
                    }
                }
            }
            
            return false;
        }
        
        /**
         * Get value from a row based on expression
         */
        private static Object getValue(Tuple row, String expression) {
            expression = expression.trim();
            
            // Handle quoted strings
            if ((expression.startsWith("'") && expression.endsWith("'")) ||
                (expression.startsWith("\"") && expression.endsWith("\""))) {
                return expression.substring(1, expression.length() - 1);
            }
            
            // Try to parse as number
            try {
                if (expression.contains(".")) {
                    return Double.parseDouble(expression);
                } else {
                    return Integer.parseInt(expression);
                }
            } catch (NumberFormatException e) {
                // Not a number, get from row
                return row.get(expression);
            }
        }
        
        /**
         * Get value from either row based on expression
         */
        private static Object getValueFromRows(Tuple row1, Tuple row2, String expression) {
            expression = expression.trim();
            
            // Handle quoted strings
            if ((expression.startsWith("'") && expression.endsWith("'")) ||
                (expression.startsWith("\"") && expression.endsWith("\""))) {
                return expression.substring(1, expression.length() - 1);
            }
            
            // Try to parse as number
            try {
                if (expression.contains(".")) {
                    return Double.parseDouble(expression);
                } else {
                    return Integer.parseInt(expression);
                }
            } catch (NumberFormatException e) {
                // Not a number, get from rows
                if (row1.getAttributes().contains(expression)) {
                    return row1.get(expression);
                } else if (row2.getAttributes().contains(expression)) {
                    return row2.get(expression);
                }
                return null;
            }
        }
        
        /**
         * Compare two values with given operator
         */
        private static boolean compareValues(Object val1, Object val2, String operator) {
            // Convert to same type for comparison
            if (val1 instanceof Number && val2 instanceof Number) {
                double d1 = ((Number) val1).doubleValue();
                double d2 = ((Number) val2).doubleValue();
                
                if (operator.equals("=")) {
                    return d1 == d2;
                } else if (operator.equals("!=")) {
                    return d1 != d2;
                } else if (operator.equals("<")) {
                    return d1 < d2;
                } else if (operator.equals(">")) {
                    return d1 > d2;
                } else if (operator.equals("<=")) {
                    return d1 <= d2;
                } else if (operator.equals(">=")) {
                    return d1 >= d2;
                }
            } else {
                // String comparison
                String s1;
                if (val1 != null) {
                    s1 = val1.toString();
                } else {
                    s1 = "";
                }
                String s2;
                if (val2 != null) {
                    s2 = val2.toString();
                } else {
                    s2 = "";
                }
                
                if (operator.equals("=")) {
                    return s1.equals(s2);
                } else if (operator.equals("!=")) {
                    return !s1.equals(s2);
                } else if (operator.equals("<")) {
                    return s1.compareTo(s2) < 0;
                } else if (operator.equals(">")) {
                    return s1.compareTo(s2) > 0;
                } else if (operator.equals("<=")) {
                    return s1.compareTo(s2) <= 0;
                } else if (operator.equals(">=")) {
                    return s1.compareTo(s2) >= 0;
                }
            }
            
            return false;
        }
        
        /**
         * Check if two rows match on common columns
         */
        private static boolean rowsMatchOnColumns(Tuple row1, Tuple row2, Set<String> commonColumns) {
            for (String column : commonColumns) {
                if (!Objects.equals(row1.get(column), row2.get(column))) {
                    return false;
                }
            }
            return true;
        }
        
        /**
         * Merge two rows into one
         */
        private static Tuple mergeRows(Tuple row1, Tuple row2) {
            Map<String, Object> mergedData = new HashMap<String, Object>(row1.data);
            mergedData.putAll(row2.data);
            return new Tuple(mergedData);
        }
        
        /**
         * Check if two relations have compatible schemas
         */
        private static boolean areCompatible(Relation r1, Relation r2) {
            return r1.getColumns().equals(r2.getColumns());
        }
    }
    
    /**
     * Parses and executes relational algebra queries.
     * 
     * This class takes a query string and converts it into a sequence of
     * relational algebra operations, then executes them to produce a result.
     * 
     * The parser handles:
     * - Nested operations with parentheses
     * - Operator precedence (difference has highest precedence)
     * - All relational algebra operations
     * - Complex expressions with multiple operations
     */
    public static class QueryParser {
        // Map of relation names to Relation objects
        private Map<String, Relation> relations;
        
        /**
         * Create a new query parser with the given relations
         * @param relations Map of relation names to Relation objects
         */
        public QueryParser(Map<String, Relation> relations) {
            this.relations = relations;
        }
        
        /**
         * Execute a query string and print the results
         * 
         * This method parses the query, executes it, and displays both
         * the raw result and a formatted table.
         * 
         * @param query The relational algebra query string
         * @return The result relation
         */
        public Relation executeQuery(String query) {
            System.out.println("Executing query: " + query);
            Relation result = parseAndExecute(query);
            System.out.println("Result:\n" + result);
            System.out.println("Result Table:");
            result.printTable();
            System.out.println();
            return result;
        }
        
        /**
         * Parse and execute a query string
         * 
         * This method handles the initial parsing by removing outer parentheses
         * and then delegating to the main parsing method.
         * 
         * @param query The query string to parse
         * @return The result relation
         */
        public Relation parseAndExecute(String query) {
            query = query.trim();
            
            // Remove outer parentheses that don't affect the meaning
            // Example: ((Student ⋈ Takes)) becomes (Student ⋈ Takes)
            while (query.startsWith("(") && query.endsWith(")")) {
                query = query.substring(1, query.length() - 1).trim();
            }
            
            return parseOperation(query);
        }
        
        /**
         * Parse a single operation from a query string
         * 
         * This is the main parsing method that handles operator precedence.
         * Operations are parsed in order of precedence (highest first):
         * 1. Difference (–, -)
         * 2. Selection (σ)
         * 3. Projection (π)
         * 4. Union (∪)
         * 5. Intersection (∩)
         * 6. Cartesian Product (×)
         * 7. Division (÷)
         * 8. Outer Joins (⟕, ⟖, ⟗)
         * 9. Natural Join (⋈)
         * 10. Conditional Join (⋈ with condition)
         * 
         * @param operation The operation string to parse
         * @return The result relation
         */
        private Relation parseOperation(String operation) {
            operation = operation.trim();
            
            // Difference: relation1 – relation2 or relation1 - relation2 (highest precedence)
            if (operation.contains("–") || operation.contains(" - ")) {
                String[] parts;
                if (operation.contains("–")) {
                    parts = operation.split("–");
                } else {
                    parts = operation.split(" - ");
                }
                if (parts.length == 2) {
                    Relation r1 = parseOperation(parts[0].trim());
                    Relation r2 = parseOperation(parts[1].trim());
                    return Operations.difference(r1, r2);
                }
            }
            
            // Selection: σcondition(relation)
            if (operation.startsWith("σ")) {
                int parenStart = operation.indexOf('(');
                if (parenStart != -1) {
                    String condition = operation.substring(1, parenStart).trim();
                    String innerOperation = extractParenthesizedContent(operation, parenStart);
                    Relation relation = parseOperation(innerOperation);
                    return Operations.select(relation, condition);
                }
            }
            
            // Projection: πcolumns(relation)
            if (operation.startsWith("π")) {
                int parenStart = operation.indexOf('(');
                if (parenStart != -1) {
                    String columnsStr = operation.substring(1, parenStart).trim();
                    String innerOperation = extractParenthesizedContent(operation, parenStart);
                    List<String> columns = Arrays.asList(columnsStr.split("\\s*,\\s*"));
                    Relation relation = parseOperation(innerOperation);
                    return Operations.project(relation, columns);
                }
            }
            
            // Union: relation1 ∪ relation2
            if (operation.contains("∪")) {
                String[] parts = operation.split("∪");
                if (parts.length == 2) {
                    Relation r1 = parseOperation(parts[0].trim());
                    Relation r2 = parseOperation(parts[1].trim());
                    return Operations.union(r1, r2);
                }
            }
            
            // Intersection: relation1 ∩ relation2
            if (operation.contains("∩")) {
                String[] parts = operation.split("∩");
                if (parts.length == 2) {
                    Relation r1 = parseOperation(parts[0].trim());
                    Relation r2 = parseOperation(parts[1].trim());
                    return Operations.intersection(r1, r2);
                }
            }
            
            // Cartesian Product: relation1 × relation2
            if (operation.contains("×")) {
                String[] parts = operation.split("×");
                if (parts.length == 2) {
                    Relation r1 = parseOperation(parts[0].trim());
                    Relation r2 = parseOperation(parts[1].trim());
                    return Operations.cartesianProduct(r1, r2);
                }
            }
            
            // Division: relation1 ÷ relation2
            if (operation.contains("÷") && !operation.contains("//")) {
                String[] parts = operation.split("÷");
                if (parts.length == 2) {
                    Relation r1 = parseOperation(parts[0].trim());
                    Relation r2 = parseOperation(parts[1].trim());
                    return Operations.division(r1, r2);
                }
            }
            
            // Left Outer Join: relation1 ⟕condition relation2
            if (operation.contains("⟕")) {
                Pattern pattern = Pattern.compile("⟕([^⟕]+)");
                Matcher matcher = pattern.matcher(operation);
                if (matcher.find()) {
                    String condition = matcher.group(1).trim();
                    String[] parts = operation.split("⟕" + condition);
                    if (parts.length == 2) {
                        Relation r1 = parseOperation(parts[0].trim());
                        Relation r2 = parseOperation(parts[1].trim());
                        return Operations.leftOuterJoin(r1, r2, condition);
                    }
                }
            }
            
            // Right Outer Join: relation1 ⟖condition relation2
            if (operation.contains("⟖")) {
                Pattern pattern = Pattern.compile("⟖([^⟖]+)");
                Matcher matcher = pattern.matcher(operation);
                if (matcher.find()) {
                    String condition = matcher.group(1).trim();
                    String[] parts = operation.split("⟖" + condition);
                    if (parts.length == 2) {
                        Relation r1 = parseOperation(parts[0].trim());
                        Relation r2 = parseOperation(parts[1].trim());
                        return Operations.rightOuterJoin(r1, r2, condition);
                    }
                }
            }
            
            // Full Outer Join: relation1 ⟗condition relation2
            if (operation.contains("⟗")) {
                Pattern pattern = Pattern.compile("⟗([^⟗]+)");
                Matcher matcher = pattern.matcher(operation);
                if (matcher.find()) {
                    String condition = matcher.group(1).trim();
                    String[] parts = operation.split("⟗" + condition);
                    if (parts.length == 2) {
                        Relation r1 = parseOperation(parts[0].trim());
                        Relation r2 = parseOperation(parts[1].trim());
                        return Operations.fullOuterJoin(r1, r2, condition);
                    }
                }
            }
            
            // Natural Join: relation1 ⋈ relation2
            if (operation.contains("⋈") && !operation.contains("=")) {
                String[] parts = operation.split("⋈");
                if (parts.length == 2) {
                    Relation r1 = parseOperation(parts[0].trim());
                    Relation r2 = parseOperation(parts[1].trim());
                    return Operations.naturalJoin(r1, r2);
                }
            }
            
            // Conditional Join: relation1 ⋈condition relation2
            if (operation.contains("⋈") && operation.contains("=")) {
                int joinPos = operation.indexOf('⋈');
                if (joinPos != -1) {
                    String afterJoin = operation.substring(joinPos + 1).trim();
                    String[] parts = afterJoin.split(" ", 2);
                    if (parts.length >= 2) {
                        String condition = parts[0].trim();
                        String secondPart = parts[1].trim();
                        String firstPart = operation.substring(0, joinPos).trim();
                        Relation r1 = parseOperation(firstPart);
                        Relation r2 = parseOperation(secondPart);
                        return Operations.conditionalJoin(r1, r2, condition);
                    }
                }
            }
            
            // If it's a relation name
            if (relations.containsKey(operation)) {
                return relations.get(operation);
            }
            
            throw new IllegalArgumentException("Unknown operation or relation: " + operation);
        }
        
        /**
         * Extract content within parentheses, handling nested parentheses
         */
        private String extractParenthesizedContent(String text, int startPos) {
            if (startPos >= text.length() || text.charAt(startPos) != '(') {
                return "";
            }
            
            int parenCount = 0;
            int start = startPos + 1;
            
            for (int i = start; i < text.length(); i++) {
                if (text.charAt(i) == '(') {
                    parenCount++;
                } else if (text.charAt(i) == ')') {
                    if (parenCount == 0) {
                        return text.substring(start, i);
                    }
                    parenCount--;
                }
            }
            
            return "";
        }
    }
    
    /**
     * Parses input files containing relation definitions and queries.
     * 
     * This class reads text files that contain:
     * 1. Relation definitions with their schemas and data
     * 2. Queries to execute
     * 
     * File format:
     * - Lines starting with "//" are comments
     * - Lines starting with "Query:" contain queries to execute
     * - Other lines define relations and their data
     */
    public static class FileParser {
        
        /**
         * Parse a file containing relation definitions and queries
         * 
         * The file should contain relation definitions in the format:
         * RelationName (col1, col2, col3) = {
         *   value1, value2, value3
         *   value4, value5, value6
         * }
         * 
         * And queries in the format:
         * Query: πname,email(σcity = 'Ottawa'(Student))
         * 
         * @param filename The name of the file to parse
         * @return Map of relation names to Relation objects
         * @throws IOException if there's an error reading the file
         */
        public static Map<String, Relation> parseFile(String filename) throws IOException {
            Map<String, Relation> relations = new HashMap<String, Relation>();
            List<String> queries = new ArrayList<String>();
            
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            try {
                String line;
                Relation currentRelation = null;
                List<String> currentColumns = null;
                
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    
                    // Skip empty lines and comments
                    if (line.isEmpty() || line.startsWith("//")) {
                        continue;
                    }
                    
                    // Check for query
                    if (line.toLowerCase().startsWith("query:")) {
                        String query = line.substring(6).trim();
                        queries.add(query);
                        continue;
                    }
                    
                    // Check for relation definition
                    if (line.contains("(") && line.contains(")") && !line.toLowerCase().startsWith("query:")) {
                        // Parse relation header: RelationName (col1, col2, ...) = {
                        int parenStart = line.indexOf('(');
                        int parenEnd = line.indexOf(')');
                        
                        if (parenStart != -1 && parenEnd != -1) {
                            String relationName = line.substring(0, parenStart).trim();
                            String columnsStr = line.substring(parenStart + 1, parenEnd).trim();
                            List<String> columns = Arrays.asList(columnsStr.split("\\s*,\\s*"));
                            
                            currentRelation = new Relation(relationName, columns);
                            currentColumns = columns;
                            relations.put(relationName, currentRelation);
                            continue;
                        }
                    }
                    
                    // Parse row data
                    if (currentRelation != null && !line.isEmpty()) {
                        // Remove trailing semicolon
                        if (line.endsWith(";")) {
                            line = line.substring(0, line.length() - 1);
                        }
                        
                        // Split by comma and create row
                        String[] values = line.split(",");
                        if (values.length == currentColumns.size()) {
                            Tuple row = new Tuple();
                            for (int i = 0; i < currentColumns.size(); i++) {
                                String value = values[i].trim();
                                // Try to convert to number
                                try {
                                    if (value.contains(".")) {
                                        row.set(currentColumns.get(i), Double.parseDouble(value));
                                    } else {
                                        row.set(currentColumns.get(i), Integer.parseInt(value));
                                    }
                                } catch (NumberFormatException e) {
                                    row.set(currentColumns.get(i), value);
                                }
                            }
                            currentRelation.addRow(row);
                        }
                    }
                }
            } finally {
                reader.close();
            }
            
            return relations;
        }
    }
    
    /**
     * Main method to run the relational algebra processor
     * 
     * This is the entry point of the program. It:
     * 1. Checks command line arguments
     * 2. Parses the input file to load relations
     * 3. Creates a query parser
     * 4. Reads and executes all queries from the file
     * 5. Handles errors gracefully
     * 
     * Usage: java RelationalAlgebraProcessor <input_file>
     * 
     * @param args Command line arguments (should contain exactly one filename)
     */
    public static void main(String[] args) {
        // Check that exactly one argument (filename) is provided
        if (args.length != 1) {
            System.out.println("Usage: java RelationalAlgebraProcessor <input_file>");
            System.exit(1);
        }
        
        String filename = args[0];
        
        System.out.println("Relational Algebra Query Processor");
        System.out.println("==================================");
        
        try {
            // Step 1: Parse the input file to load all relations
            Map<String, Relation> relations = FileParser.parseFile(filename);
            
            if (relations.isEmpty()) {
                System.out.println("No relations found in the input file.");
                return;
            }
            
            // Step 2: Create a query parser with the loaded relations
            QueryParser parser = new QueryParser(relations);
            
            // Step 3: Read the file again to find and execute queries
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    // Look for lines that start with "Query:"
                    if (line.toLowerCase().startsWith("query:")) {
                        String query = line.substring(6).trim();
                        try {
                            // Execute the query and display results
                            parser.executeQuery(query);
                        } catch (Exception e) {
                            // Handle any errors during query execution
                            System.out.println("Error executing query '" + query + "': " + e.getMessage());
                            System.out.println();
                        }
                    }
                }
            } finally {
                reader.close();
            }
            
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
}