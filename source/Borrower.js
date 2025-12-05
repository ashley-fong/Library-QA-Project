class Borrower {
    constructor(username, password) {
        this.username = username;
        this.password = password;
        this.bookHolds = []; // array of Book objects
        this.booksBorrowed = []; // array of Book objects
        this.message = null;
    }

    getUsername() {
        return this.username;
    }

    getPassword() {
        return this.password;
    }

    getBorrowCount() {
        return this.booksBorrowed.length;
    }

    getBooksBorrowed() {
        return this.booksBorrowed;
    }

    addBooksBorrowed(book) {
        this.booksBorrowed.push(book);
    }

    hasBorrowed(book) {
        return this.booksBorrowed.includes(book);
    }

    addBookHold(book) {
        this.bookHolds.push(book);
    }

    getBookHolds() {
        return this.bookHolds;
    }

    hasHold(book) {
        return this.bookHolds.includes(book);
    }

    removeHold(book) {
        this.bookHolds = this.bookHolds.filter(b => b !== book);
    }


    getMessage() {
        return this.message;
    }

    setMessage(msg) {
        this.message = msg;
    }
}

module.exports = Borrower;
