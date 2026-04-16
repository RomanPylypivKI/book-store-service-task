INSERT INTO EMPLOYEES (ID, BIRTH_DATE, EMAIL, NAME, PASSWORD, PHONE, ROLE)
VALUES ('8b1f5c6e-2d9a-4c3b-a7e8-1f4d9b2c5a0e', '1990-05-15', 'john.doe@email.com', 'John Doe', '$2a$10$qmNEl8HdbaYtidJQAqIXbeVeRGTcdbwFdNYnFbw3ZRC12lDwLo0s2', '555-123-4567', 'EMPLOYEE'),
       ('3d7a9f2c-5e1b-48d6-b4c9-0e2a7f5d3b1c', '1985-09-20', 'jane.smith@email.com', 'Jane Smith', '$2a$10$SJRz1aUtWme6cS4eMj2Vrei5FHleis/uZ7mfk5hIcMmfsPNSwDsvW', '555-987-6543', 'EMPLOYEE'),
       ('6e2b4d8a-1c9f-47e5-a3d0-5b8c2f1e9a4d', '1978-03-08', 'bob.jones@email.com', 'Bob Jones', '$2a$10$XC3rZCM26dojnE5feygnQ.sLqcDxHs8SQJKPHv.w22z1l05BgsJDy', '555-321-6789', 'EMPLOYEE'),
       ('9a5c1e7b-4d2f-48b3-c6e0-2a9d8f3b1c5e', '1982-11-25', 'alice.white@email.com', 'Alice White', '$2a$10$kQm3C/q7n0IED/K3.yt9o.WdHf4XOVzDiRGz2qiNpybzSiwQ6wU3y', '555-876-5432', 'EMPLOYEE'),
       ('2f8d3a1e-7b6c-49a5-e4d2-1c0b9f5e8a3d', '1995-07-12', 'mike.wilson@email.com', 'Mike Wilson', '$2a$10$D3Z.x6Iw3iQdz8xsXTFlDu0WasM32qIQSlCe8jM0EwOFU7U90PRAu', '555-234-5678', 'EMPLOYEE'),
       ('7c4b9e2a-5f1d-40c8-b3a6-8e1d5f2c9b4a', '1989-01-30', 'sara.brown@email.com', 'Sara Brown', '$2a$10$OeWh492WrUF.j8Yh6G9PT.5Esc6FxZwqDrmr3IY0oNAQ4lGAPWaCe', '555-876-5433', 'EMPLOYEE'),
       ('1e6a8d3c-2b9f-45e7-a0c4-9f3b5d1e8a2c', '1975-06-18', 'tom.jenkins@email.com', 'Tom Jenkins', '$2a$10$uDaB1bvHCnuQ8e8mQj.8feauMEevNj0aGcIA7oEN1cCgvF10EnyhG', '555-345-6789', 'EMPLOYEE'),
       ('5b9c2f1e-8a4d-47b6-c1e3-0d5a9b2c8f7e', '1987-12-04', 'lisa.taylor@email.com', 'Lisa Taylor', '$2a$10$Rnhmbv15wDiIAh83URdtJuIiJCOac.VqCLc/hBUQtY.mxyZa/SSsO', '555-789-0123', 'EMPLOYEE'),
       ('4d1a5c9b-3e8f-42a1-d6b0-7e9f2a4c1b5d', '1992-08-22', 'david.wright@email.com', 'David Wright', '$2a$10$VDD6pFNOwMS.FkD38/WaUeUAMQg/foX2tUS2.350KlSDRueX4MyVO', '555-456-7890', 'EMPLOYEE'),
       ('0a3f8b2d-6c1e-459a-b7d4-1e5c9a8f2b3d', '1980-04-10', 'emily.harris@email.com', 'Emily Harris', '$2a$10$zeqNxmlWr.NMkIy9N9akAuNcLRs/.FIQsABejpoprUQO/mNNtJnli', '555-098-7654', 'EMPLOYEE');

INSERT INTO CLIENTS (ID, BALANCE, EMAIL, NAME, PASSWORD, ROLE)
VALUES ('c5e2a9d1-8b4f-43c7-9a0e-3d1b6f8c2a5e', 1000.00, 'client1@example.com', 'Medelyn Wright', '$2a$10$ml9ONQmig9.RE9zm8I5VceNYXHXYbVT.KbiJ2Z7dhh5V5GzmyFUV.','CLIENT'),
       ('f1b8c3d9-2e5a-40f6-b8a1-4c7e9d2b5a1c', 1500.50, 'client2@example.com', 'Landon Phillips', '$2a$10$e/MBlbg16aTqCCc3oXa5G.Asj4B6LLz9iAyZurqOZNPfgwNGpY1Ei', 'CLIENT'),
       ('e9d4a1b7-5c3f-48e2-a6b9-0c2d8f1e5a4b', 800.75, 'client3@example.com', 'Harmony Mason', '$2a$10$K4E0czri1kA/q6QU7Tfu0uI8n9DDc0tJ20MngQeuIPU11sMt6XCiu', 'CLIENT'),
       ('a2c6b9e1-4d8f-41a5-e3c7-9b0f2a5d8c1e', 1200.25, 'client4@example.com', 'Archer Harper', '$2a$10$6HmDmBh1.HQv4ccwft5X5.U96bYzYYEzWWwKO5jx8xPWoOF3BmZE6', 'CLIENT'),
       ('b7a1d5c2-9e4f-46b8-c0a3-5e2d1b9f8a4c', 900.80, 'client5@example.com', 'Kira Jacobs', '$2a$10$iGSqd98L/HmcjSlnTnr9tOr20iVbuVsf5IkDbQNVCoANT.xuWU/mS', 'CLIENT'),
       ('4f9a3d2e-1b8c-4a7f-9e6d-5c0b2a1f8d3e', 1100.60, 'client6@example.com', 'Maximus Kelly', '$2a$10$LHoqItMiHXxzNdhVHVRLd.USf78d2rgdPOwOXcRT9KIlR.H3nesDa', 'CLIENT'),
       ('a1c8e5d2-9b4f-47c3-8a0e-1d5f2b9c3a6e', 1300.45, 'client7@example.com', 'Sierra Mitchell', '$2a$10$GcVM6heNWddN8ygV6PP9wePejZp04zVdZCLG/SqZJqfJprcnC0nEm', 'CLIENT'),
       ('7b2d9a1c-5e8f-43b6-b0a4-9c1e3d5f8a2b', 950.30, 'client8@example.com', 'Quinton Saunders', '$2a$10$cQuw5pu.g2.t68hOt8.rou1PpL3adRVN6Pw0em44idNPVGWke749a', 'CLIENT'),
       ('d5e1a9b3-8c4f-46d2-a7e0-2b1f5c9a3d8e', 1050.90, 'client9@example.com', 'Amina Clarke', '$2a$10$xopnSUSEnENTUJqAqfiYN.QzLpJQsvWeC4pbX0EjXV/kXMaFVznPy', 'CLIENT'),
       ('2a8f3c1d-9e5b-41a6-8d0c-7b4e9f2a5d1c', 880.20, 'client10@example.com', 'Bryson Chavez', '$2a$10$VPPoH8IKAphu12UphuC2lef2R9eV7eW/jdtBO00xQd5H8PVCT5VVC', 'CLIENT');

INSERT INTO BOOKS (id, name, genre, age_group, price, publication_year, author, number_of_pages, characteristics,description, language)
VALUES ('f3b1a9d8-2c6e-45f7-9a4b-0e1d8c5a2b3f', 'The Hidden Treasure', 'Adventure', 'ADULT', 24.99, '2018-05-15', 'Emily White', 400, 'Mysterious journey','An enthralling adventure of discovery', 'ENGLISH'),
       ('9c5a2d1b-7e8f-44c3-b6a0-1f3d9e2a5b8c', 'Echoes of Eternity', 'Fantasy', 'TEEN', 16.50, '2011-01-15', 'Daniel Black', 350, 'Magical realms', 'A spellbinding tale of magic and destiny', 'ENGLISH'),
       ('6d2b8a1c-4f9e-47d5-8c3a-0e1b5f9d2a4c', 'Whispers in the Shadows', 'Mystery', 'ADULT', 29.95, '2018-08-11', 'Sophia Green', 450, 'Intriguing suspense','A gripping mystery that keeps you guessing', 'ENGLISH'),
       ('e1f5a9d2-3b8c-42e6-9a7f-1d0c8b5a3e2f', 'The Starlight Sonata', 'Romance', 'ADULT', 21.75, '2011-05-15', 'Michael Rose', 320, 'Heartwarming love story','A beautiful journey of love and passion', 'ENGLISH'),
       ('1b8c3d9a-5e2f-49b4-8c0d-7a1e5f2b9c3d', 'Beyond the Horizon', 'Science Fiction', 'CHILD', 18.99, '2004-05-15', 'Alex Carter', 280,'Interstellar adventure', 'An epic sci-fi adventure beyond the stars', 'ENGLISH'),
       ('c8a1d5e2-9b4f-46c7-a3e0-2d1b9f5c8a4e', 'Dancing with Shadows', 'Thriller', 'ADULT', 26.50, '2015-05-15', 'Olivia Smith', 380, 'Suspenseful twists','A thrilling tale of danger and intrigue', 'ENGLISH'),
       ('5f2d9a1c-8e3b-41f5-9d4a-0c7b2e8a1d5f', 'Voices in the Wind', 'Historical Fiction', 'ADULT', 32.00, '2017-05-15', 'William Turner', 500,'Rich historical setting', 'A compelling journey through time', 'ENGLISH'),
       ('8a3c1d9b-2e5f-47a6-8b0c-9d1e5f2a4b3d', 'Serenade of Souls', 'Fantasy', 'TEEN', 15.99, '2013-05-15', 'Isabella Reed', 330, 'Enchanting realms','A magical fantasy filled with wonder', 'ENGLISH'),
       ('b1d5e9a2-4c8f-43b7-a6e0-1f2d8c5a9b3e', 'Silent Whispers', 'Mystery', 'ADULT', 27.50, '2021-05-15', 'Benjamin Hall', 420, 'Intricate detective work','A mystery that keeps you on the edge', 'ENGLISH'),
       ('3e8f2a1c-9d5b-46e4-8a7c-0b1d9f5a2c3e', 'Whirlwind Romance', 'Romance', 'OTHER', 23.25, '2022-05-15', 'Emma Turner', 360, 'Passionate love affair','A romance that sweeps you off your feet', 'ENGLISH');
