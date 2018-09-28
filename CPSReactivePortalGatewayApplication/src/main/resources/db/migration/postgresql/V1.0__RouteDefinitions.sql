CREATE TABLE route_definition
(
 route_id       VARCHAR(100) NOT NULL,
 route_uri_and_pred      VARCHAR(1000) NOT NULL,
 route_order    int DEFAULT 0,

 CONSTRAINT PK_route_definition PRIMARY KEY (route_id)
);

CREATE TABLE predicate_definition
(
 pred_id       VARCHAR(100) NOT NULL,
 pred_name      VARCHAR(100) NOT NULL,
 pred_args      VARCHAR(1000),

 CONSTRAINT PK_predicate_definition PRIMARY KEY (pred_id)
);

CREATE TABLE filter_definition
(
 filter_id      VARCHAR(100) NOT NULL,
 filter_name    VARCHAR(100) NOT NULL,
 filter_args    VARCHAR(1000),

 CONSTRAINT PK_filter_definition PRIMARY KEY (filter_id)
);

CREATE TABLE route_filters
(
 route_id       VARCHAR(100) NOT NULL,
 filter_id      VARCHAR(100) NOT NULL,
 filter_order   int NOT NULL,

 CONSTRAINT PK_route_filters PRIMARY KEY (route_id, filter_id),
 
 CONSTRAINT FK_route_filters_route FOREIGN KEY (route_id)
  REFERENCES route_definition(route_id),
  
 CONSTRAINT FK_route_filters_filter FOREIGN KEY (filter_id)
  REFERENCES filter_definition(filter_id)
);

CREATE TABLE route_predicates
(
 route_id       VARCHAR(100) NOT NULL,
 pred_id        VARCHAR(100) NOT NULL,
 pred_order     int NOT NULL,

 CONSTRAINT PK_route_predicates PRIMARY KEY (route_id, pred_id),
 
 CONSTRAINT FK_route_predicates_route FOREIGN KEY (route_id)
  REFERENCES route_definition(route_id),
  
 CONSTRAINT FK_route_predicates_predicate FOREIGN KEY (pred_id)
  REFERENCES predicate_definition(pred_id)
);
