// server.js
const express = require("express");
const app = express();
const PORT = 3000;

app.get('/', (req, res) => {
  res.sendFile(__dirname + '/public/start.html');
});

// Middleware
app.use(express.json());

// Initialize the system
const LibrarySystem = require("./source/LibrarySystem");
let system = new LibrarySystem();
system.getInit().initializeLibrary();
system.getInit().initializeAccounts();

// login
app.post("/api/start", (req, res) => {
    const { username, password } = req.body;

    const success = system.welcome(username, password);

    if (!success) {
        return res.status(401).json({ error: "Invalid credentials" });
    }

    const borrower = system.getCurrentBorrower();

    res.json({
        message: "Login successful",
        user: {
            username: borrower.username,
            booksBorrowed: borrower.booksBorrowed.length,
            bookHolds: borrower.bookHolds.length
        }
    });
});

// Get all books
app.get("/api/catalogue", (req, res) => {
    const catalogue = system.getInit().getCatalogue();
    const books = [];

    for (let i = 0; i < catalogue.getCatalogueSize(); i++) {
        const book = catalogue.getBook(i);
        books.push({
            title: book.getTitle(),
            author: book.getAuthor(),
            status: book.getStatus(),
            dueDate: book.dueDate,
            reserved: book.reserved
        });
    }

    res.json(books); // send as JSON
});

// Get notification
app.get("/api/notification", (req, res) => {
    const username = req.query.username;

    const currUser = system.getInit().findByUsername(username); 
    const msg = currUser.getMessage();
    
    if (!msg || msg === null) {
        return res.json({ message: null });
    }

    res.json({
        message: msg
        // ,
        // user: {
        //     username: borrower.username,
        //     booksBorrowed: borrower.booksBorrowed.length,
        //     bookHolds: borrower.bookHolds.length
        // }
    });
});

app.post("/api/clearNotification", (req, res) => {
    const { username } = req.body;

    const currUser = system.getInit().findByUsername(username);

    if (!currUser) {
        return res.status(404).json({ error: "User not found" });
    }

    currUser.setMessage(null);

    res.json({ success: true });
});

// Borrow a book
app.post("/api/borrow", (req, res) => {
    const { username, bookTitle } = req.body;

    if (!username) {
        return res.status(401).json({ error: "Not logged in" });
    }

    const borrower = system.getInit().getAccounts().find(b => b.username === username);

    if (!borrower) {
        return res.status(404).json({ error: "User not found" });
    }

    // Set current user
    system.currentBorrower = borrower;

    const result = system.borrowBooks(bookTitle);

    if (!result.success) {
        return res.status(400).json({ error: result.message });
    }

    const borrowedBook = system.getInit().getCatalogue().findByTitle(bookTitle);

    res.json({
        message: `Borrowed "${bookTitle}" successfully. Due: ${borrowedBook.dueDate}`,
        book: {
            title: borrowedBook.title,
            author: borrowedBook.author,
            dueDate: borrowedBook.dueDate
        }
    });

    // Optional reset
    // system.currentBorrower = null;
});

// Get borrowed book count for a user
app.get("/api/borrowcount", (req, res) => {
    const username = req.query.username;

    // const username = req.query.username;
    if (!username) return res.status(401).json({ error: "Not logged in" });

    const borrower = system.getInit().findByUsername(username);
    if (!borrower) return res.status(404).json({ error: "User not found" });

    const count = borrower.getBorrowCount();
    
    if (!count) {
        return res.json({ message: null });
    }
    res.json({
        message: count
    });
});

// Get borrowed books for a user
app.get("/api/borrower", (req, res) => {
    const username = req.query.username;

    // const username = req.query.username;
    if (!username) return res.status(401).json({ error: "Not logged in" });

    const borrower = system.getInit().findByUsername(username);
    if (!borrower) return res.status(404).json({ error: "User not found" });

    res.json(borrower.getBooksBorrowed().map(book => ({
        title: book.getTitle(),
        author: book.getAuthor(),
        dueDate: book.getDueDate(),
    })));
});

// Get borrowed and held books for a user
app.get("/api/borrowerbooks", (req, res) => {
    const username = req.query.username;

    // const username = req.query.username;
    if (!username) return res.status(401).json({ error: "Not logged in" });

    const borrower = system.getInit().findByUsername(username);
    if (!borrower) return res.status(404).json({ error: "User not found" });

    res.json({
        booksBorrowed: borrower.getBooksBorrowed().map(book => ({
            title: book.getTitle(),
            author: book.getAuthor(),
            dueDate: book.getDueDate(),
        }))
        ,
        bookHolds: borrower.getBookHolds().map(book => ({
            title: book.getTitle(),
            author: book.getAuthor(),
        })),
    });
});

// Get borrowed books for a user
app.get("/api/borrowerholds", (req, res) => {
    const username = req.query.username;

    // const username = req.query.username;
    if (!username) return res.status(401).json({ error: "Not logged in" });

    const borrower = system.getInit().findByUsername(username);
    if (!borrower) return res.status(404).json({ error: "User not found" });

    res.json(borrower.getBookHolds().map(book => {
        const queue = book.getHoldQueue();
            
            // Find the position of THIS borrower inside the queue
            const position = queue.findIndex(b => b.username === username) + 1;

            return {
                title: book.getTitle(),
                author: book.getAuthor(),
                status: book.getStatus(),
                position: position
                // queueLength: queue.length     // 👈 optional extra info
            };
        }
    ))
});

// Get borrowed book count for a user
app.get("/api/holdcount", (req, res) => {
    const username = req.query.username;

    if (!username) return res.status(401).json({ error: "Not logged in" });

    const borrower = system.getInit().findByUsername(username);
    if (!borrower) return res.status(404).json({ error: "User not found" });

    const count = borrower.getBookHolds().length;
    
    if (!count) {
        return res.json({ message: null });
    }
    res.json({
        message: count
    });
});

// Return a book
app.post("/api/return", (req, res) => {
    const { username, bookTitle } = req.body;

    if (!username) {
        return res.status(401).json({ error: "Not logged in" });
    }

    const borrower = system.getInit().getAccounts().find(b => b.username === username);

    if (!borrower) {
        return res.status(404).json({ error: "User not found" });
    }

    // Set current user
    system.currentBorrower = borrower;

    const result = system.returnBook(bookTitle);

    if (!result.success) {
        return res.status(400).json({ error: result.message });
    }

    const returnedBook = system.getInit().getCatalogue().findByTitle(bookTitle);

    res.json({
        message: `Returned "${bookTitle}" successfully.`,
        book: {
            title: returnedBook.title,
            author: returnedBook.author
        }
    });

    // Optional reset
    // system.currentBorrower = null;
});

// Hold a book
app.post("/api/hold", (req, res) => {
    const { username, bookTitle } = req.body;

    if (!username) {
        return res.status(401).json({ error: "Not logged in" });
    }

    const borrower = system.getInit().getAccounts().find(b => b.username === username);

    if (!borrower) {
        return res.status(404).json({ error: "User not found" });
    }

    // Set current user
    system.currentBorrower = borrower;

    const heldBook = system.getInit().getCatalogue().findByTitle(bookTitle);

    const result = system.holdBook(heldBook);

    if (!result.success) {
        return res.status(400).json({ error: result.message });
    }

    res.json({
        message: `Hold on "${bookTitle}" successful. You are in position ${heldBook.holdQueue.length} in the queue.`,
        book: {
            title: heldBook.title,
            author: heldBook.author,
            status: heldBook.status,
            queue: heldBook.holdQueue.length
        }
    });

    // Optional reset
    // system.currentBorrower = null;
});

// logout 
app.post("/logout", (req, res) => {
    system.logout();
    res.json({ message: "Logged out" });
});

app.post('/api/reset', (req, res) => {
    system = new LibrarySystem();
    system.getInit().initializeLibrary();
    system.getInit().initializeAccounts();

    system.currentBorrower = null;

    res.json({ message: 'Library reset' });
});

app.use(express.static('public'));

// ----------------------------
app.listen(PORT, () => {
    console.log(`Library server running on http://localhost:${PORT}`);
});
