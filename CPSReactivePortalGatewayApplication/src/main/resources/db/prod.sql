INSERT INTO "public"."filter_definition" (filter_id,filter_name,filter_args) 
VALUES 
('session','SaveSession',''),
('secure','SecureHeaders',''),
('preserve','PreserveHostHeader','');


INSERT INTO "public"."route_definition" (route_id,route_uri_and_pred,route_order) 
VALUES 
('*','Wildcard placeholder - ignore',-100),
('CSS','http://njcfsapp-vp7.ny.cantor.com:11111,Path=/css/**',0),
('testing','http://tbcfsapp-vp2.ny.cantor.com:12343,Path=/testing/**',0),
('GridAPI','http://tbcfsapp-vp2.ny.cantor.com:8082,Path=/api/grid/**',0),
('GridUI','http://tbcfsapp-vp2.ny.cantor.com:8081,Path=/ui/grid/**',0);


INSERT INTO "public"."route_filters" (route_id,filter_id,filter_order) 
VALUES 
('*','secure',0),
('*','session',0),
('*','preserve',1);


