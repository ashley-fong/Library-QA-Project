const Initializations = require('./Initializations');
const Book = require('./Book');
const Borrower = require('./Borrower');

class LibrarySystem {
    constructor() {
        this.init = new Initializations();
        this.currentBorrower = null;
    }

    getInit() {
        return this.init;
    }

    getCurrentBorrower() {
        return this.currentBorrower;
    }

    // login via username and password
    welcome(username, password) {
        return this.authenticate(username, password);
    }

    authenticate(username, password) {
        const borrower = this.init.getAccounts().find(
            (b) => b.username === username && b.password === password
        );
        if (borrower) {
            this.currentBorrower = borrower;
            return true;
        }
        return false;
    }

    // display catalogue for borrower
    displayCatalogue() {
        return this.init.getCatalogue().catalogue.map((b) => {
            const status =
                b.getReserved() === this.currentBorrower
                    ? Book.Status.AVAILABLE
                    : b.getStatus();
            return {
                title: b.getTitle(),
                author: b.getAuthor(),
                status: status,
                dueDate: b.getDueDate(),
            };
        });
    }

    borrowBooks(title) {
        const currBook = this.init.getCatalogue().findByTitle(title);
        if (!currBook) return { success: false, message: 'Book not found' };

        if (this.currentBorrower.hasHold(currBook)) {
            return { success: false, message: 'You already have a hold on this book' };
        }

        if (this.currentBorrower.hasBorrowed(currBook)) {
            return { success: false, message: 'You already borrowed this book' };
        }

        if (currBook.getStatus() !== Book.Status.AVAILABLE && 
            (currBook.getReserved() !== this.currentBorrower && currBook.getReserved() !== null)) {
            this.holdBook(currBook);
            return { success: false, message: 'Book unavailable; hold placed' };
        }

        return this.borrowBook(title);
    }

    borrowBook(title) {
        const currBook = this.init.getCatalogue().findByTitle(title);
        if (!currBook) return { success: false, message: 'Book not found' };

        if (
            (currBook.getStatus() === Book.Status.AVAILABLE && !currBook.getReserved()) ||
            (currBook.getStatus() === Book.Status.ON_HOLD &&
                currBook.getReserved() === this.currentBorrower)
        ) {
            if (this.currentBorrower.getBorrowCount() >= 3) {
                return { success: false, message: 'Borrow limit reached (3 books)' };
            }

            currBook.setDueDate(new Date());
            currBook.setStatus(Book.Status.CHECKED_OUT);
            this.currentBorrower.addBooksBorrowed(currBook);
            currBook.setReserved(null);
            this.currentBorrower.setMessage(null);
            return {
                success: true,
                message: `Borrowed "${title}". Due: ${currBook.getDueDate()}`,
            };
        }

        return { success: false, message: 'Unable to borrow book' };
    }

    returnBook(title) {
        if (!this.currentBorrower) return { success: false, message: 'Not logged in' };
        const currBook = this.currentBorrower.getBooksBorrowed().find(
            (b) => b.getTitle() === title
        );
        if (!currBook)
            return { success: false, message: 'You do not have this book borrowed' };

        this.reserveBooks(currBook);
        this.currentBorrower.getBooksBorrowed().splice(
            this.currentBorrower.getBooksBorrowed().indexOf(currBook),
            1
        );
        currBook.setDueDate(null);
        currBook.setStatus(currBook.getStatus() === Book.Status.ON_HOLD ? Book.Status.ON_HOLD : Book.Status.AVAILABLE);

        return { success: true, message: `Returned "${title}"` };
    }

    reserveBooks(book) {
        if (book.getHoldQueue().length === 0) {
            book.setStatus(Book.Status.AVAILABLE);
            return;
        }

        book.setStatus(Book.Status.ON_HOLD);
        const reserved = book.getHoldQueue().shift();
        book.setReserved(reserved);
        reserved.removeHold(book);
        reserved.setMessage(
            `"${book.getTitle()}" by ${book.getAuthor()} is available for you to borrow.`
        );
    }

    holdBook(book) {
        this.currentBorrower.addBookHold(book);
        book.getHoldQueue().push(this.currentBorrower);
        book.setStatus(Book.Status.ON_HOLD);
        return { success: true, message: `Hold placed on "${book.getTitle()}"` };
    }

    logout() {
        this.currentBorrower = null;
        return { success: true, message: 'Logged out successfully' };
    }
}

module.exports = LibrarySystem;
