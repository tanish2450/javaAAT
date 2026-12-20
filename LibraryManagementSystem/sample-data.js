// Adds extra sample data to library_db. Safe to run more than once:
// records that already exist (same _id) are left untouched.
// Run:  mongosh mongodb://localhost:27017/library_db sample-data.js

function day(offset) {            // midnight local time, like LocalDate.atStartOfDay()
  const d = new Date();
  d.setHours(0, 0, 0, 0);
  d.setDate(d.getDate() + offset);
  return d;
}

function put(coll, docs) {
  let added = 0;
  docs.forEach(doc => {
    const r = db[coll].updateOne({ _id: doc._id }, { $setOnInsert: doc }, { upsert: true });
    added += r.upsertedCount;
  });
  print(coll + ": " + added + " added");
}

const book = (isbn, title, author, category, copies) =>
  ({ _id: isbn, title, author, category, totalCopies: copies, availableCopies: copies });

put("books", [
  book("9781118063330", "Operating System Concepts", "Abraham Silberschatz", "Operating Systems", 3),
  book("9780133594140", "Computer Networking: A Top-Down Approach", "Kurose and Ross", "Networks", 2),
  book("9780201633610", "Design Patterns", "Gamma, Helm, Johnson, Vlissides", "Software Engineering", 2),
  book("9780135957059", "The Pragmatic Programmer", "Hunt and Thomas", "Software Engineering", 2),
  book("9780134610993", "Artificial Intelligence: A Modern Approach", "Russell and Norvig", "Artificial Intelligence", 2),
  book("9780124077263", "Computer Organization and Design", "Patterson and Hennessy", "Computer Architecture", 3),
  book("9781118771334", "Data Structures and Algorithms in Java", "Michael T. Goodrich", "Computer Science", 4),
  book("9789387284494", "Let Us C", "Yashavant Kanetkar", "Programming", 5),
  book("9780073383095", "Discrete Mathematics and Its Applications", "Kenneth H. Rosen", "Mathematics", 3),
  book("9780596007126", "Head First Design Patterns", "Eric Freeman", "Software Engineering", 2),
  book("9780134757599", "Refactoring", "Martin Fowler", "Software Engineering", 1),
  book("9781593279288", "Python Crash Course", "Eric Matthes", "Programming", 3),
  book("9780321486813", "Compilers: Principles, Techniques and Tools", "Aho, Lam, Sethi, Ullman", "Computer Science", 2),
  book("9780321349606", "Java Concurrency in Practice", "Brian Goetz", "Programming", 2),
  book("9780133943030", "Software Engineering", "Ian Sommerville", "Software Engineering", 2),
  book("9780984782857", "Cracking the Coding Interview", "Gayle Laakmann McDowell", "Careers", 3),
  book("9780262035613", "Deep Learning", "Ian Goodfellow", "Artificial Intelligence", 1),
  book("9781491954461", "MongoDB: The Definitive Guide", "Bradshaw, Brazil, Chodorow", "Databases", 2)
]);

put("members", [
  { _id: "M104", name: "Karthik Gowda",   email: "karthik.gowda@example.com", type: "STUDENT" },
  { _id: "M105", name: "Sneha Patil",     email: "sneha.patil@example.com",   type: "STUDENT" },
  { _id: "M106", name: "Arjun Reddy",     email: "arjun.reddy@example.com",   type: "STUDENT" },
  { _id: "M107", name: "Divya Menon",     email: "divya.menon@example.com",   type: "STUDENT" },
  { _id: "M108", name: "Rohan Kulkarni",  email: "rohan.k@example.com",       type: "STUDENT" },
  { _id: "M109", name: "Ananya Bhat",     email: "ananya.bhat@example.com",   type: "STUDENT" },
  { _id: "M110", name: "Vikram Joshi",    email: "vikram.joshi@example.com",  type: "STUDENT" },
  { _id: "F203", name: "Dr. Kavitha Rao", email: "kavitha.rao@example.com",   type: "FACULTY" },
  { _id: "F204", name: "Prof. Anil Kumar", email: "anil.kumar@example.com",   type: "FACULTY" }
]);

// Loan days: STUDENT 14, FACULTY 30. Fine: Rs 2 per late day.
function issued(id, isbn, member, issuedAgo, loanDays) {
  return { _id: id, isbn, memberId: member, issueDate: day(-issuedAgo),
           dueDate: day(-issuedAgo + loanDays), returnDate: null,
           fine: Double(0), status: "ISSUED" };
}
function returned(id, isbn, member, issuedAgo, loanDays, returnedAgo) {
  const late = Math.max(0, (issuedAgo - loanDays) - returnedAgo);
  return { _id: id, isbn, memberId: member, issueDate: day(-issuedAgo),
           dueDate: day(-issuedAgo + loanDays), returnDate: day(-returnedAgo),
           fine: Double(late * 2), status: "RETURNED" };
}

put("transactions", [
  // books currently out (three of them overdue)
  issued("d1a2b3c4", "9781118063330", "M102", 20, 14),   // overdue 6 days
  issued("d2b3c4d5", "9780201633610", "M102", 3, 14),
  issued("d3c4d5e6", "9780133594140", "M104", 18, 14),   // overdue 4 days
  issued("d4d5e6f7", "9789387284494", "M105", 2, 14),
  issued("d5e6f708", "9781593279288", "M105", 6, 14),
  issued("d6f70819", "9780073383095", "M106", 9, 14),
  issued("d708192a", "9780132350884", "M107", 5, 14),
  issued("d8192a3b", "9780134610993", "F202", 10, 30),
  issued("d92a3b4c", "9780262035613", "F202", 10, 30),
  issued("da3b4c5d", "9780321486813", "F202", 4, 30),
  issued("db4c5d6e", "9780133943030", "F203", 35, 30),   // overdue 5 days
  issued("dc5d6e7f", "9780321349606", "F204", 7, 30),
  issued("dd6e7f80", "9781118771334", "M109", 1, 14),
  // returned loans (some late, with fines)
  returned("e1a2b3c4", "9780134685991", "M104", 30, 14, 20),  // on time
  returned("e2b3c4d5", "9780596009205", "M105", 40, 14, 20),  // 6 days late, Rs 12
  returned("e3c4d5e6", "9780135957059", "M108", 30, 14, 16),  // on time
  returned("e4d5e6f7", "9780134757599", "F201", 60, 30, 25),  // 5 days late, Rs 10
  returned("e5e6f708", "9780984782857", "M103", 25, 14, 8),   // 3 days late, Rs 6
  returned("e6f70819", "9781491954461", "M110", 15, 14, 12),  // on time
  returned("e70819a2", "9780124077263", "F203", 45, 30, 14)   // 1 day late, Rs 2
]);

// Keep availableCopies consistent: total copies minus copies currently issued.
db.books.find().forEach(b => {
  const out = db.transactions.countDocuments({ isbn: b._id, status: "ISSUED" });
  db.books.updateOne({ _id: b._id }, { $set: { availableCopies: b.totalCopies - out } });
});

print("Totals -> books: " + db.books.countDocuments() +
      ", members: " + db.members.countDocuments() +
      ", transactions: " + db.transactions.countDocuments());
