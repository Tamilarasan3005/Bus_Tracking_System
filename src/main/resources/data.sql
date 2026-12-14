INSERT IGNORE INTO routes (id, name) VALUES (1, 'Gandhipuram to Airport'), (2, 'Ukkadam to Saravanampatti');
INSERT IGNORE INTO stops (route_id, seq, name) VALUES
(1,0,'Gandhipuram'),(1,1,'Lakshmi Mills'),(1,2,'Peelamedu'),(1,3,'Hope College'),(1,4,'Airport'),
(2,0,'Ukkadam'),(2,1,'Town Hall'),(2,2,'Gandhipuram'),(2,3,'Ganapathy'),(2,4,'Saravanampatti');
INSERT IGNORE INTO buses (id, number, route_id, current_stop) VALUES (1,'TN38 A 1001',1,1), (2,'TN38 B 2002',2,2);
