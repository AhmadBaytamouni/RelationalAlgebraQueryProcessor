# Relational Algebra Query Processor

A Java implementation of relational algebra operations that can parse and execute queries from text files.

## Features

**Supported Operations:**
- Selection (σ) - Filter rows based on conditions
- Projection (π) - Select specific columns  
- Join (⋈) - Join tables on common columns
- Outer Joins (⟕, ⟖, ⟗) - Include unmatched rows with NULLs
- Cartesian Product (×) - Combine all rows from two tables
- Union (∪) - Combine rows from two tables
- Intersection (∩) - Find common rows between tables
- Difference (–) - Find rows in first table but not in second
- Division (÷) - Find rows that can be divided by another table

## Usage

### Run:
```bash
java RelationalAlgebraProcessor.java <file_name.txt>
```

## Input File Format

Create a text file with relation definitions and queries:

```text
// Define the Student relation
Student (id, name, email, city) = {
1, Alex, al@c.ca, Ottawa;
2, John, jo@c.ca, Ottawa;
3, Makela, ma@c.ca, Toronto
}

// Define the Takes relation
Takes (sid, cid, mark) = {
1, 1, 9;
1, 2, 10;
1, 3, 8;
2, 1, 8
}

// Define the Course relation
Course (id, title, hours) = {
1, Math, 0.5;
2, Physics, 0.5;
3, DBMS, 0.5
}

// Define Queries
// Query 1: π name, email (σ city='Ottawa' (Student))
Query: πname,email(σcity = 'Ottawa'(Student))

// Query 2: π email(σ name='Makela'(Student))
Query: πemail(σname = 'Makela'(Student))

// Query 3: π name, title, mark ((Student ⋈ student.id=Takes.sid Takes) ⋈ cid=Course.id Course)
Query: πname,title,mark(Student ⋈id=sid Takes ⋈cid=id Course)

// Query 4: π name((Student ⋈ Student.id=Takes.sid Takes))
Query: πname(Student ⋈id=sid Takes)

// Query 5: π name(Student) - π name((Student ⋈ Student.id=Takes.sid Takes))
Query: πname(Student) - πname(Student ⋈id=sid Takes)
```

## Extra Notes

**Things that might break the program:**

- **Missing commas** in relation definitions - each value must be separated by commas
- **Mismatched parentheses** in queries - make sure all parentheses are balanced
- **Invalid attribute names** - use the exact attribute names from relation definitions
- **String values without quotes** - use single quotes for string comparisons: `'Ottawa'`
- **Empty relations** - avoid defining relations with no data rows
- **Circular references** - don't reference relations that don't exist
