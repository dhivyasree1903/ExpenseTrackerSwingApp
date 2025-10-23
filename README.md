Java Swing Expense Tracker: Project Description

This project delivers a full-featured Expense Tracker application built entirely in Java, leveraging the Swing toolkit to provide a robust Graphical User Interface (GUI). 
Designed as a practical demonstration of object-oriented principles, the application effectively employs the Model-View-Controller (MVC) pattern within a single, cohesive source file.

The application’s core functionality allows users to seamlessly record and manage financial transactions, clearly categorized as either Income or Expense. 
User input is gathered via a dedicated "Add Transaction" tab featuring form fields for type, amount, description, category, and date. 
To ensure data integrity, the application utilizes modern Java libraries: java.time for reliable date management and java.math.BigDecimal for precise handling of currency, eliminating common floating-point errors.

A second tab, "View Transactions," serves as the central reporting dashboard. It presents all recorded entries in a sortable JTable and dynamically calculates and displays a real-time Financial Summary. 
This summary prominently features the Total Income, Total Expense, and the critical Net Balance, which is color-coded for quick financial health assessment (green for positive, red for negative).

Crucially, the system ensures data persistence through integrated File I/O, saving all transactions to a CSV file. 
This means data is automatically preserved across sessions, loading upon startup and saving immediately after every new entry. 
This project is not only a functional money management tool but also a solid exhibit of advanced Java concepts, including GUI programming, custom table models (AbstractTableModel), event handling, and robust data serialization.
It showcases the ability to develop a professional-grade, stand-alone desktop application.
