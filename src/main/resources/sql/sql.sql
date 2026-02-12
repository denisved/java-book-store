INSERT INTO EMPLOYEES (BIRTH_DATE, EMAIL, NAME, PASSWORD, PHONE, IS_BLOCKED)
VALUES ('1990-05-15', 'john.doe@email.com', 'John Doe', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', '380991234567', false),
       ('1985-09-20', 'jane.smith@email.com', 'Jane Smith', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', '380991234568', false),
       ('1978-03-08', 'bob.jones@email.com', 'Bob Jones', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', '380991234569', false),
       ('1982-11-25', 'alice.white@email.com', 'Alice White', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', '380991234570', false),
       ('1995-07-12', 'mike.wilson@email.com', 'Mike Wilson', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', '380991234571', false),
       ('1989-01-30', 'sara.brown@email.com', 'Sara Brown', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', '380991234572', false),
       ('1975-06-18', 'tom.jenkins@email.com', 'Tom Jenkins', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', '380991234573', false),
       ('1987-12-04', 'lisa.taylor@email.com', 'Lisa Taylor', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', '380991234574', false),
       ('1992-08-22', 'david.wright@email.com', 'David Wright', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', '380991234575', false),
       ('1980-04-10', 'admin@email.com', 'Emily Harris', '$2a$10$C/dFIX7.UHewqlRQQFuiQ.I3m60EljXXx5FwR.Mu5lo6237Vl.pny', '380991234576', false);

INSERT INTO CLIENTS (BALANCE, EMAIL, NAME, PASSWORD, IS_BLOCKED)
VALUES (1000.00, 'client1@example.com', 'Medelyn Wright', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false),
       (1500.50, 'client2@example.com', 'Landon Phillips', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false),
       (800.75, 'client3@example.com', 'Harmony Mason', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false),
       (1200.25, 'client4@example.com', 'Archer Harper', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false),
       (900.80, 'client5@example.com', 'Kira Jacobs', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false),
       (1100.60, 'client6@example.com', 'Maximus Kelly', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false),
       (1300.45, 'client7@example.com', 'Sierra Mitchell', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false),
       (950.30, 'client8@example.com', 'Quinton Saunders', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false),
       (1050.90, 'client9@example.com', 'Amina Clarke', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false),
       (880.20, 'client10@example.com', 'Bryson Chavez', '$2a$10$5MJnjYo/MIoFclNzSWEq4.smNONLL4JsmItdqwwi6XRXREecnHeh.', false);

-- BOOKS
INSERT INTO BOOKS (name, genre, age_group, price, publication_year, author, number_of_pages, characteristics, description, language)
VALUES
('The Hidden Treasure', 'Adventure', 'ADULT', 24.99, '2018-05-15', 'Emily White', 400, 'Mysterious journey','An enthralling adventure of discovery', 'ENGLISH'),
('Echoes of Eternity', 'Fantasy', 'TEEN', 16.50, '2011-01-15', 'Daniel Black', 350, 'Magical realms', 'A spellbinding tale of magic and destiny', 'ENGLISH'),
('Whispers in the Shadows', 'Mystery', 'ADULT', 29.95, '2018-08-11', 'Sophia Green', 450, 'Intriguing suspense','A gripping mystery that keeps you guessing', 'ENGLISH'),
('The Starlight Sonata', 'Romance', 'ADULT', 21.75, '2011-05-15', 'Michael Rose', 320, 'Heartwarming love story','A beautiful journey of love and passion', 'ENGLISH'),
('Beyond the Horizon', 'Science Fiction', 'CHILD', 18.99, '2004-05-15', 'Alex Carter', 280,'Interstellar adventure', 'An epic sci-fi adventure beyond the stars', 'ENGLISH'),
('Dancing with Shadows', 'Thriller', 'ADULT', 26.50, '2015-05-15', 'Olivia Smith', 380, 'Suspenseful twists','A thrilling tale of danger and intrigue', 'ENGLISH'),
('Voices in the Wind', 'Historical Fiction', 'ADULT', 32.00, '2017-05-15', 'William Turner', 500,'Rich historical setting', 'A compelling journey through time', 'ENGLISH'),
('Serenade of Souls', 'Fantasy', 'TEEN', 15.99, '2013-05-15', 'Isabella Reed', 330, 'Enchanting realms','A magical fantasy filled with wonder', 'ENGLISH'),
('Silent Whispers', 'Mystery', 'ADULT', 27.50, '2021-05-15', 'Benjamin Hall', 420, 'Intricate detective work','A mystery that keeps you on the edge', 'ENGLISH'),
('Whirlwind Romance', 'Romance', 'OTHER', 23.25, '2022-05-15', 'Emma Turner', 360, 'Passionate love affair','A romance that sweeps you off your feet', 'ENGLISH'),
('Dune', 'Science Fiction', 'ADULT', 25.00, '1965-08-01', 'Frank Herbert', 412, 'Epic Saga', 'A story of spice, desert, and destiny', 'ENGLISH'),
('The Hobbit', 'Fantasy', 'TEEN', 14.50, '1937-09-21', 'J.R.R. Tolkien', 310, 'Adventure', 'A journey of a simple hobbit to a dragon mountain', 'ENGLISH'),
('Java: The Complete Reference', 'Science', 'ADULT', 55.00, '2018-12-12', 'Herbert Schildt', 1200, 'Programming', 'The definitive guide to Java programming', 'ENGLISH'),
('Clean Code', 'Science', 'ADULT', 40.00, '2008-08-01', 'Robert C. Martin', 464, 'Software Engineering', 'A handbook of agile software craftsmanship', 'ENGLISH'),
('Murder on the Orient Express', 'Mystery', 'ADULT', 12.99, '1934-01-01', 'Agatha Christie', 256, 'Detective', 'A classic Hercule Poirot mystery', 'ENGLISH'),
('Harry Potter and the Sorcerers Stone', 'Fantasy', 'CHILD', 19.99, '1997-06-26', 'J.K. Rowling', 223, 'Magic', 'The boy who lived enters a world of magic', 'ENGLISH'),
('1984', 'Science Fiction', 'ADULT', 15.00, '1949-06-08', 'George Orwell', 328, 'Dystopia', 'Big Brother is watching you', 'ENGLISH'),
('The Great Gatsby', 'Historical Fiction', 'ADULT', 10.99, '1925-04-10', 'F. Scott Fitzgerald', 180, 'Classic', 'A story of the Jazz Age in the United States', 'ENGLISH'),
('Atomic Habits', 'Science', 'ADULT', 22.00, '2018-10-16', 'James Clear', 320, 'Self-Help', 'Tiny Changes, Remarkable Results', 'ENGLISH'),
('Sapiens', 'Historical Fiction', 'ADULT', 24.00, '2011-01-01', 'Yuval Noah Harari', 443, 'Anthropology', 'A Brief History of Humankind', 'ENGLISH'),
('The Da Vinci Code', 'Thriller', 'ADULT', 18.50, '2003-03-18', 'Dan Brown', 489, 'Conspiracy', 'A murder in the Louvre reveals a sinister plot', 'ENGLISH'),
('It', 'Horror', 'ADULT', 28.00, '1986-09-15', 'Stephen King', 1138, 'Scary', 'A shape-shifting entity terrorizes a small town', 'ENGLISH'),
('Charlotte''s Web', 'Fantasy', 'CHILD', 9.99, '1952-10-15', 'E.B. White', 192, 'Animals', 'A friendship between a pig and a spider', 'ENGLISH'),
('Becoming', 'Historical Fiction', 'ADULT', 20.00, '2018-11-13', 'Michelle Obama', 448, 'Biography', 'The memoir of the former First Lady', 'ENGLISH'),
('Steve Jobs', 'Historical Fiction', 'ADULT', 25.00, '2011-10-24', 'Walter Isaacson', 656, 'Biography', 'The exclusive biography of the Apple founder', 'ENGLISH');