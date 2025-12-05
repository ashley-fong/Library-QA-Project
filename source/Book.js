class Book {
    static Status = {
        AVAILABLE: 'AVAILABLE',
        CHECKED_OUT: 'CHECKED_OUT',
        ON_HOLD: 'ON_HOLD'
    };

    constructor(title, author) {
        this.title = title;
        this.author = author;
        this.status = Book.Status.AVAILABLE;
        this.dueDate = null;
        this.holdQueue = [];
        this.reserved = null;
    }

    getTitle() {
        return this.title;
    }

    getAuthor() {
        return this.author;
    }

    getStatus() {
        return this.status;
    }

    setStatus(status) {
        this.status = status;
    }

    getDueDate() {
        return this.dueDate;
    }

    // adds 14 days to the given date
    setDueDate(date) {
        if (!date) {
            this.dueDate = null;
        } else {
            const newDate = new Date(date);
            newDate.setDate(newDate.getDate() + 14);
            this.dueDate = newDate;
        }
    }

    getReserved() {
        return this.reserved;
    }

    setReserved(borrower) {
        this.reserved = borrower;
    }

    getHoldQueue() {
        return this.holdQueue;
    }

    // enqueue a borrower to the hold queue
    addToHoldQueue(borrower) {
        this.holdQueue.push(borrower);
    }

    // dequeue a borrower from the hold queue
    removeFromHoldQueue() {
        return this.holdQueue.shift();
    }
}

module.exports = Book;
