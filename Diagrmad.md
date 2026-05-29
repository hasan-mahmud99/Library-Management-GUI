'''mermaid
flowchart TD
    A[Start] --> B{Login?}
    B -->|Admin| C[Admin Login]
    B -->|User| D[User Login]
    C --> E[Admin Panel]
    D --> F[User Panel]

    E --> G[Add User]
    E --> H[Add Book]
    E --> I[Display All Books]
    E --> J[Search Book]
    E --> K[Add Books From File]
    E --> L[View User Details]
    E --> M[View Borrowed Books]
    E --> N[Exit]

    F --> O[Borrow Book]
    F --> P[Return Book]
    F --> Q[Display All Books]
    F --> R[Search Book]
    F --> S[View Available Books]
    F --> T[Exit]

    G --> I
    H --> I
    I --> J
    K --> I
    L --> M
    O --> Q
    P --> Q
    Q --> R
    R --> S

    N --> A
    T --> A
